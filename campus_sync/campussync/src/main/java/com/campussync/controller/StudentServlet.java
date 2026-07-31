package com.campussync.controller;

import com.campussync.dao.AttendanceDAO;
import com.campussync.dao.StudentDAO;
import com.campussync.model.Student;
import com.campussync.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GET  /api/students              — list all students for dept
 * GET  /api/students?section=A    — filter by section
 * GET  /api/students/{id}         — student profile + subject-wise attendance
 */
@WebServlet("/api/students/*")
public class StudentServlet extends HttpServlet {

    private final StudentDAO     stuDao = new StudentDAO();
    private final AttendanceDAO  attDao = new AttendanceDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        int deptId = 1; // from session

        String pathInfo = req.getPathInfo(); // null or "/{id}"

        try {
            if (pathInfo != null && pathInfo.length() > 1) {
                // Single student profile
                int studentId = Integer.parseInt(pathInfo.substring(1));
                Student s = stuDao.getStudentById(studentId);
                if (s == null) {
                    JsonUtil.writeError(res, 404, "Student not found");
                    return;
                }
                Map<String, Object> profile = new LinkedHashMap<>();
                profile.put("student",      s);
                profile.put("subjectWise",  attDao.getSubjectWiseSummary(studentId));
                JsonUtil.writeJson(res, profile);

            } else {
                // Student list — optionally filtered by section
                String section = req.getParameter("section");
                List<Student> students = section != null
                        ? stuDao.getStudentsBySection(deptId, section)
                        : stuDao.getStudentsByDept(deptId);
                JsonUtil.writeJson(res, students);
            }
        } catch (NumberFormatException e) {
            JsonUtil.writeError(res, 400, "Invalid student ID");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, "Server error: " + e.getMessage());
        }
    }
}
