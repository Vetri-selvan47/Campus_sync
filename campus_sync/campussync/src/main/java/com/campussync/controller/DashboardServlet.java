package com.campussync.controller;

import com.campussync.dao.*;
import com.campussync.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/dashboard
 * Returns top-level stats for the logged-in faculty's department.
 *
 * For now, faculty_id / dept_id are hard-coded to 1 pending a real
 * session / JWT layer. Replace with session.getAttribute("facultyId") etc.
 */
@WebServlet("/api/dashboard")
public class DashboardServlet extends HttpServlet {

    private final StudentDAO     stuDao  = new StudentDAO();
    private final LeaveRequestDAO lvDao  = new LeaveRequestDAO();
    private final AnnouncementDAO annDao = new AnnouncementDAO();
    private final AttendanceDAO   attDao = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        // TODO: extract from session once auth is wired
        int facultyId = 1;
        int deptId    = 1;

        try {
            Map<String, Object> data = new LinkedHashMap<>();
            data.put("totalStudents",   stuDao.countStudentsByDept(deptId));
            data.put("pendingLeaves",   lvDao.countPending(deptId));
            data.put("recentAnn",       annDao.countRecent(facultyId));
            data.put("avgAttendance",   stuDao.getAvgAttendanceByDept(deptId));
            data.put("monthlyChart",    attDao.getMonthlyStats(facultyId));
            data.put("announcements",   annDao.getByFaculty(facultyId));

            JsonUtil.writeJson(res, data);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, "Server error: " + e.getMessage());
        }
    }
}
