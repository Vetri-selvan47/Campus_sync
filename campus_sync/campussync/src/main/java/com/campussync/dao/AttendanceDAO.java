package com.campussync.dao;

import com.campussync.model.AttendanceRecord;
import com.campussync.util.DBUtil;

import java.sql.*;
import java.util.*;

public class AttendanceDAO {

    // ── Bulk upsert attendance (INSERT … ON DUPLICATE KEY UPDATE) ──────────
    public int saveAttendanceBulk(List<AttendanceRecord> records) throws SQLException {
        String sql = """
            INSERT INTO attendance (student_id, subject_id, faculty_id, att_date, period_no, status)
            VALUES (?, ?, ?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE status = VALUES(status), marked_at = CURRENT_TIMESTAMP
            """;
        int total = 0;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            c.setAutoCommit(false);
            for (AttendanceRecord r : records) {
                ps.setInt(1,    r.getStudentId());
                ps.setInt(2,    r.getSubjectId());
                ps.setInt(3,    r.getFacultyId());
                ps.setString(4, r.getAttDate());
                ps.setInt(5,    r.getPeriodNo());
                ps.setString(6, r.getStatus());
                ps.addBatch();
            }
            int[] counts = ps.executeBatch();
            c.commit();
            for (int n : counts) total += n;
        }
        return total;
    }

    // ── Get attendance for a specific date/subject/section ─────────────────
    public List<AttendanceRecord> getByDateSubjectSection(
            String date, int subjectId, String section) throws SQLException {
        String sql = """
            SELECT a.*, s.name AS student_name, s.reg_number,
                   sub.subject_code, sub.subject_name
            FROM attendance a
            JOIN students s  ON a.student_id  = s.student_id
            JOIN subjects sub ON a.subject_id = sub.subject_id
            WHERE a.att_date = ? AND a.subject_id = ? AND s.section = ?
            ORDER BY s.name
            """;
        List<AttendanceRecord> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setInt(2,    subjectId);
            ps.setString(3, section);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    // ── Subject-wise attendance summary for a student ───────────────────────
    public List<Map<String,Object>> getSubjectWiseSummary(int studentId) throws SQLException {
        String sql = """
            SELECT sub.subject_id, sub.subject_code, sub.subject_name,
                   COUNT(a.att_id)               AS total_classes,
                   SUM(a.status = 'P')            AS present_count,
                   ROUND(SUM(a.status='P')/COUNT(a.att_id)*100,1) AS attendance_pct
            FROM attendance a
            JOIN subjects sub ON a.subject_id = sub.subject_id
            WHERE a.student_id = ?
            GROUP BY sub.subject_id
            ORDER BY sub.subject_name
            """;
        List<Map<String,Object>> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("subjectId",     rs.getInt("subject_id"));
                    row.put("subjectCode",   rs.getString("subject_code"));
                    row.put("subjectName",   rs.getString("subject_name"));
                    row.put("totalClasses",  rs.getInt("total_classes"));
                    row.put("presentCount",  rs.getInt("present_count"));
                    row.put("attendancePct", rs.getDouble("attendance_pct"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    // ── Monthly attendance stats for chart (past 6 months) ──────────────────
    public List<Map<String,Object>> getMonthlyStats(int facultyId) throws SQLException {
        String sql = """
            SELECT DATE_FORMAT(a.att_date,'%b') AS mon,
                   DATE_FORMAT(a.att_date,'%Y-%m') AS ym,
                   COUNT(*)                    AS total,
                   SUM(a.status = 'P')         AS present,
                   ROUND(SUM(a.status='P')/COUNT(*)*100,1) AS pct
            FROM attendance a
            WHERE a.faculty_id = ?
              AND a.att_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
            GROUP BY ym, mon
            ORDER BY ym
            """;
        List<Map<String,Object>> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("month",   rs.getString("mon"));
                    row.put("total",   rs.getInt("total"));
                    row.put("present", rs.getInt("present"));
                    row.put("pct",     rs.getDouble("pct"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    // ── Subject-wise class report for faculty ────────────────────────────────
    public List<Map<String,Object>> getSubjectReport(int facultyId) throws SQLException {
        String sql = """
            SELECT sub.subject_id, sub.subject_code, sub.subject_name,
                   COUNT(DISTINCT a.att_date)   AS total_classes,
                   COUNT(DISTINCT a.student_id) AS total_students,
                   ROUND(SUM(a.status='P')/COUNT(*)*100,1) AS avg_att_pct,
                   SUM(CASE WHEN a.status<>'P' THEN 1 ELSE 0 END) AS absent_count
            FROM attendance a
            JOIN subjects sub ON a.subject_id = sub.subject_id
            WHERE a.faculty_id = ?
            GROUP BY sub.subject_id
            ORDER BY sub.subject_name
            """;
        List<Map<String,Object>> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    row.put("subjectId",    rs.getInt("subject_id"));
                    row.put("subjectCode",  rs.getString("subject_code"));
                    row.put("subjectName",  rs.getString("subject_name"));
                    row.put("totalClasses", rs.getInt("total_classes"));
                    row.put("totalStudents",rs.getInt("total_students"));
                    row.put("avgAttPct",    rs.getDouble("avg_att_pct"));
                    row.put("absentCount",  rs.getInt("absent_count"));
                    list.add(row);
                }
            }
        }
        return list;
    }

    private AttendanceRecord map(ResultSet rs) throws SQLException {
        AttendanceRecord r = new AttendanceRecord();
        r.setAttId(rs.getInt("att_id"));
        r.setStudentId(rs.getInt("student_id"));
        r.setStudentName(rs.getString("student_name"));
        r.setRegNumber(rs.getString("reg_number"));
        r.setSubjectId(rs.getInt("subject_id"));
        r.setSubjectCode(rs.getString("subject_code"));
        r.setSubjectName(rs.getString("subject_name"));
        r.setFacultyId(rs.getInt("faculty_id"));
        r.setAttDate(rs.getString("att_date"));
        r.setPeriodNo(rs.getInt("period_no"));
        r.setStatus(rs.getString("status"));
        return r;
    }
}
