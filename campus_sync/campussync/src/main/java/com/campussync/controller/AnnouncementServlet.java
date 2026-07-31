package com.campussync.controller;

import com.campussync.dao.AnnouncementDAO;
import com.campussync.model.Announcement;
import com.campussync.util.JsonUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * GET    /api/announcements        — list announcements for this faculty
 * POST   /api/announcements        — create new announcement
 * DELETE /api/announcements/{id}   — delete announcement
 */
@WebServlet("/api/announcements/*")
public class AnnouncementServlet extends HttpServlet {

    private final AnnouncementDAO dao = new AnnouncementDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        try {
            JsonUtil.writeJson(res, dao.getByFaculty(facultyId));
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        req.setCharacterEncoding("UTF-8");
        try {
            JsonObject body = JsonParser.parseReader(req.getReader()).getAsJsonObject();

            Announcement ann = new Announcement();
            ann.setFacultyId(facultyId);
            ann.setTitle(body.get("title").getAsString().trim());
            ann.setBody(body.get("body").getAsString().trim());
            ann.setCategory(body.has("category") ? body.get("category").getAsString() : "info");
            ann.setTargetSection(body.has("targetSection") ? body.get("targetSection").getAsString() : "All");

            if (ann.getTitle().isEmpty() || ann.getBody().isEmpty()) {
                JsonUtil.writeError(res, 400, "Title and body are required");
                return;
            }
            int newId = dao.insert(ann);
            ann.setAnnId(newId);
            JsonUtil.writeJson(res, ann);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        try {
            String path = req.getPathInfo();
            int annId   = Integer.parseInt(path.substring(1));
            boolean ok  = dao.delete(annId, facultyId);
            JsonUtil.writeResult(res, ok, ok ? "Deleted" : "Not found");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }
}
