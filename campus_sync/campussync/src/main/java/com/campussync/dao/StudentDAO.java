package com.campussync.dao;

import com.campussync.model.Student;
import com.campussync.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    // ── List all students for a faculty's dept ──────────────────────────────
    public List<Student> getStudentsByDept(int deptId) throws SQLException {
        String sql = """
            SELECT s.*, d.dept_name,
                   COALESCE(v.total_classes, 0)  AS total_classes,
                   COALESCE(v.present_count, 0)  AS present_count,
                   COALESCE(v.attendance_pct, 0) AS attendance_pct
            FROM students s
            JOIN departments d ON s.dept_id = d.dept_id
            LEFT JOIN (
                SELECT student_id,
                       COUNT(*)             AS total_classes,
                       SUM(status = 'P')    AS present_count,
                       ROUND(SUM(status='P')/COUNT(*)*100,1) AS attendance_pct
                FROM attendance
                GROUP BY student_id
            ) v ON s.student_id = v.student_id
            WHERE s.dept_id = ? AND s.is_active = 1
            ORDER BY s.section, s.name
            """;
        List<Student> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── Get students by section ─────────────────────────────────────────────
    public List<Student> getStudentsBySection(int deptId, String section) throws SQLException {
        String sql = """
            SELECT s.*, d.dept_name,
                   COALESCE(v.total_classes, 0)  AS total_classes,
                   COALESCE(v.present_count, 0)  AS present_count,
                   COALESCE(v.attendance_pct, 0) AS attendance_pct
            FROM students s
            JOIN departments d ON s.dept_id = d.dept_id
            LEFT JOIN (
                SELECT student_id,
                       COUNT(*)             AS total_classes,
                       SUM(status = 'P')    AS present_count,
                       ROUND(SUM(status='P')/COUNT(*)*100,1) AS attendance_pct
                FROM attendance
                GROUP BY student_id
            ) v ON s.student_id = v.student_id
            WHERE s.dept_id = ? AND s.section = ? AND s.is_active = 1
            ORDER BY s.name
            """;
        List<Student> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            ps.setString(2, section);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── Get single student by ID ─────────────────────────────────────────────
    public Student getStudentById(int studentId) throws SQLException {
        String sql = """
            SELECT s.*, d.dept_name,
                   COALESCE(v.total_classes, 0)  AS total_classes,
                   COALESCE(v.present_count, 0)  AS present_count,
                   COALESCE(v.attendance_pct, 0) AS attendance_pct
            FROM students s
            JOIN departments d ON s.dept_id = d.dept_id
            LEFT JOIN (
                SELECT student_id,
                       COUNT(*)             AS total_classes,
                       SUM(status = 'P')    AS present_count,
                       ROUND(SUM(status='P')/COUNT(*)*100,1) AS attendance_pct
                FROM attendance
                GROUP BY student_id
            ) v ON s.student_id = v.student_id
            WHERE s.student_id = ?
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // ── Dashboard stats ─────────────────────────────────────────────────────
    public int countStudentsByDept(int deptId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE dept_id = ? AND is_active = 1";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public double getAvgAttendanceByDept(int deptId) throws SQLException {
        String sql = """
            SELECT ROUND(AVG(pct),1) FROM (
                SELECT ROUND(SUM(a.status='P')/COUNT(*)*100,1) AS pct
                FROM attendance a
                JOIN students s ON a.student_id = s.student_id
                WHERE s.dept_id = ?
                GROUP BY a.student_id
            ) sub
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    // ── Internal mapper ─────────────────────────────────────────────────────
    private Student map(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("student_id"));
        s.setRegNumber(rs.getString("reg_number"));
        s.setName(rs.getString("name"));
        s.setFatherName(rs.getString("father_name"));
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setSection(rs.getString("section"));
        s.setYear(rs.getInt("year"));
        s.setBatch(rs.getString("batch"));
        s.setDeptId(rs.getInt("dept_id"));
        s.setDeptName(rs.getString("dept_name"));
        s.setCgpa(rs.getDouble("cgpa"));
        s.setActive(rs.getBoolean("is_active"));
        s.setTotalClasses(rs.getInt("total_classes"));
        s.setPresentCount(rs.getInt("present_count"));
        s.setAttendancePct(rs.getDouble("attendance_pct"));
        return s;
    }
}
