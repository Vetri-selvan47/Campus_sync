package com.campussync.dao;

import com.campussync.model.Announcement;
import com.campussync.util.DBUtil;

import java.sql.*;
import java.util.*;

public class AnnouncementDAO {

    public List<Announcement> getByFaculty(int facultyId) throws SQLException {
        String sql = """
            SELECT a.*, f.name AS faculty_name
            FROM announcements a
            JOIN faculty f ON a.faculty_id = f.faculty_id
            WHERE a.faculty_id = ?
            ORDER BY a.created_at DESC
            """;
        List<Announcement> list = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public int insert(Announcement ann) throws SQLException {
        String sql = """
            INSERT INTO announcements (faculty_id, title, body, category, target_section)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1,    ann.getFacultyId());
            ps.setString(2, ann.getTitle());
            ps.setString(3, ann.getBody());
            ps.setString(4, ann.getCategory());
            ps.setString(5, ann.getTargetSection());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean delete(int annId, int facultyId) throws SQLException {
        String sql = "DELETE FROM announcements WHERE ann_id = ? AND faculty_id = ?";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, annId);
            ps.setInt(2, facultyId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countRecent(int facultyId) throws SQLException {
        String sql = """
            SELECT COUNT(*) FROM announcements
            WHERE faculty_id = ?
              AND created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY)
            """;
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Announcement map(ResultSet rs) throws SQLException {
        Announcement a = new Announcement();
        a.setAnnId(rs.getInt("ann_id"));
        a.setFacultyId(rs.getInt("faculty_id"));
        a.setFacultyName(rs.getString("faculty_name"));
        a.setTitle(rs.getString("title"));
        a.setBody(rs.getString("body"));
        a.setCategory(rs.getString("category"));
        a.setTargetSection(rs.getString("target_section"));
        a.setCreatedAt(rs.getString("created_at"));
        return a;
    }
}
