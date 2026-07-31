package com.campussync.controller;

import com.campussync.dao.AttendanceDAO;
import com.campussync.dao.StudentDAO;
import com.campussync.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GET /api/reports?facultyId=1&deptId=1
 * Returns subject-wise attendance report + students below 75%
 */
@WebServlet("/api/reports")
public class ReportServlet extends HttpServlet {

    private final AttendanceDAO attDao = new AttendanceDAO();
    private final StudentDAO    stuDao = new StudentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        int deptId    = 1;
        try {
            List<Map<String,Object>> subjectReport = attDao.getSubjectReport(facultyId);

            // Students below 75%
            List<?> allStudents = stuDao.getStudentsByDept(deptId);
            List<?> lowAtt = allStudents.stream()
                    .filter(s -> ((com.campussync.model.Student) s).getAttendancePct() < 75
                              && ((com.campussync.model.Student) s).getTotalClasses() > 0)
                    .toList();

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("subjectReport", subjectReport);
            result.put("lowAttendance", lowAtt);
            JsonUtil.writeJson(res, result);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }
}
