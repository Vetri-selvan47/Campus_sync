package com.campussync.controller;

import com.campussync.util.DBUtil;
import com.campussync.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;
import java.util.*;

/**
 * GET /api/timetable?facultyId=1
 * Returns the weekly timetable for the faculty grouped by day and period.
 */
@WebServlet("/api/timetable")
public class TimetableServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        String sql = """
            SELECT tt.tt_id, tt.day_of_week, tt.period_no, tt.room, tt.section,
                   sub.subject_code, sub.subject_name, sub.is_lab
            FROM timetable tt
            JOIN subjects sub ON tt.subject_id = sub.subject_id
            WHERE tt.faculty_id = ? AND tt.academic_year = '2025-26'
            ORDER BY FIELD(tt.day_of_week,'Monday','Tuesday','Wednesday',
                           'Thursday','Friday','Saturday'), tt.period_no
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            List<Map<String,Object>> list = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("ttId",       rs.getInt("tt_id"));
                    row.put("day",        rs.getString("day_of_week"));
                    row.put("periodNo",   rs.getInt("period_no"));
                    row.put("room",       rs.getString("room"));
                    row.put("section",    rs.getString("section"));
                    row.put("subjectCode",rs.getString("subject_code"));
                    row.put("subjectName",rs.getString("subject_name"));
                    row.put("isLab",      rs.getBoolean("is_lab"));
                    list.add(row);
                }
            }
            JsonUtil.writeJson(res, list);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }
}
