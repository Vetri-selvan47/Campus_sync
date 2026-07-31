package com.campussync.dao;

import com.campussync.model.LeaveRequest;
import com.campussync.util.DBUtil;

import java.sql.*;
import java.util.*;

public class LeaveRequestDAO {

    // ── All pending requests for faculty's dept ──────────────────────────────
    public List<LeaveRequest> getPendingByDept(int deptId) throws SQLException {
        String sql = """
            SELECT lr.*, s.name AS student_name, s.reg_number, s.section
            FROM leave_requests lr
            JOIN students s ON lr.student_id = s.student_id
            WHERE s.dept_id = ? AND lr.status = 'pending'
            ORDER BY lr.applied_at DESC
            """;
        return fetch(sql, deptId);
    }

    // ── All requests (any status) for faculty's dept ─────────────────────────
    public List<LeaveRequest> getAllByDept(int deptId) throws SQLException {
        String sql = """
            SELECT lr.*, s.name AS student_name, s.reg_number, s.section
            FROM leave_requests lr
            JOIN students s ON lr.student_id = s.student_id
            WHERE s.dept_id = ?
            ORDER BY lr.applied_at DESC
            """;
        return fetch(sql, deptId);
    }

    // ── Approve or reject ────────────────────────────────────────────────────
    public boolean updateStatus(int leaveId, String status, int reviewedBy) throws SQLException {
        String sql = """
            UPDATE leave_requests
            SET status = ?, reviewed_by = ?, reviewed_at = NOW()
            WHERE leave_id = ?
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2,    reviewedBy);
            ps.setInt(3,    leaveId);
            return ps.executeUpdate() > 0;
        }
    }

    // ── Count pending ────────────────────────────────────────────────────────
    public int countPending(int deptId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM leave_requests lr
            JOIN students s ON lr.student_id = s.student_id
            WHERE s.dept_id = ? AND lr.status = 'pending'
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // ── Internal fetch helper ────────────────────────────────────────────────
    private List<LeaveRequest> fetch(String sql, int deptId) throws SQLException {
        List<LeaveRequest> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, deptId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    private LeaveRequest map(ResultSet rs) throws SQLException {
        LeaveRequest lr = new LeaveRequest();
        lr.setLeaveId(rs.getInt("leave_id"));
        lr.setStudentId(rs.getInt("student_id"));
        lr.setStudentName(rs.getString("student_name"));
        lr.setRegNumber(rs.getString("reg_number"));
        lr.setSection(rs.getString("section"));
        lr.setLeaveType(rs.getString("leave_type"));
        lr.setFromDate(rs.getString("from_date"));
        lr.setToDate(rs.getString("to_date"));
        lr.setNoOfDays(rs.getInt("no_of_days"));
        lr.setReason(rs.getString("reason"));
        lr.setSupportingDoc(rs.getString("supporting_doc"));
        lr.setStatus(rs.getString("status"));
        lr.setAppliedAt(rs.getString("applied_at"));
        int rev = rs.getInt("reviewed_by");
        lr.setReviewedBy(rs.wasNull() ? null : rev);
        lr.setReviewedAt(rs.getString("reviewed_at"));
        return lr;
    }
}
