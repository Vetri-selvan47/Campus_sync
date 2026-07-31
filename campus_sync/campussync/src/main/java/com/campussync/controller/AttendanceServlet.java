package com.campussync.controller;

import com.campussync.dao.AttendanceDAO;
import com.campussync.model.AttendanceRecord;
import com.campussync.util.DBUtil;
import com.campussync.util.JsonUtil;
import com.google.gson.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.*;

/**
 * GET  /api/attendance?date=YYYY-MM-DD&subjectId=1&section=A
 *      — returns existing attendance records for that session
 *
 * POST /api/attendance
 *      Body: { date, subjectId, section, periodNo, facultyId,
 *              records: [{studentId, status}, ...] }
 *      — bulk upsert attendance
 *
 * GET  /api/attendance/subjects?section=A
 *      — subjects taught by this faculty for that section
 */
@WebServlet("/api/attendance/*")
public class AttendanceServlet extends HttpServlet {

    private final AttendanceDAO attDao = new AttendanceDAO();
    private final Gson          gson   = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        String pathInfo = req.getPathInfo();

        try {
            if ("/subjects".equals(pathInfo)) {
                // Return subjects for a section
                String section  = req.getParameter("section");
                int    facultyId = 1;  // from session
                JsonUtil.writeJson(res, getSubjects(facultyId, section));
                return;
            }

            String date      = req.getParameter("date");
            int    subjectId = Integer.parseInt(req.getParameter("subjectId"));
            String section   = req.getParameter("section");

            List<AttendanceRecord> records =
                    attDao.getByDateSubjectSection(date, subjectId, section);
            JsonUtil.writeJson(res, records);

        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        req.setCharacterEncoding("UTF-8");
        try {
            JsonObject body = JsonParser.parseReader(req.getReader()).getAsJsonObject();

            String  date      = body.get("date").getAsString();
            int     subjectId = body.get("subjectId").getAsInt();
            int     periodNo  = body.get("periodNo").getAsInt();
            int     facultyId = body.has("facultyId") ? body.get("facultyId").getAsInt() : 1;
            JsonArray arr     = body.getAsJsonArray("records");

            List<AttendanceRecord> records = new ArrayList<>();
            for (JsonElement el : arr) {
                JsonObject obj = el.getAsJsonObject();
                AttendanceRecord r = new AttendanceRecord();
                r.setStudentId(obj.get("studentId").getAsInt());
                r.setSubjectId(subjectId);
                r.setFacultyId(facultyId);
                r.setAttDate(date);
                r.setPeriodNo(periodNo);
                r.setStatus(obj.get("status").getAsString());
                records.add(r);
            }

            int saved = attDao.saveAttendanceBulk(records);
            JsonUtil.writeResult(res, true,
                    "Attendance saved: " + saved + " record(s) updated");

        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, "Failed to save: " + e.getMessage());
        }
    }

    // ── helper: fetch subjects for this faculty/section ──────────────────────
    private List<Map<String,Object>> getSubjects(int facultyId, String section)
            throws Exception {
        String sql = """
            SELECT sub.subject_id, sub.subject_code, sub.subject_name, sub.is_lab
            FROM subjects sub
            JOIN faculty_subjects fs ON sub.subject_id = fs.subject_id
            WHERE fs.faculty_id = ? AND fs.section = ?
            ORDER BY sub.subject_name
            """;
        List<Map<String,Object>> list = new ArrayList<>();
        try (Connection c  = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1,    facultyId);
            ps.setString(2, section != null ? section : "A");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("subjectId",   rs.getInt("subject_id"));
                    row.put("subjectCode", rs.getString("subject_code"));
                    row.put("subjectName", rs.getString("subject_name"));
                    row.put("isLab",       rs.getBoolean("is_lab"));
                    list.add(row);
                }
            }
        }
        return list;
    }
}
