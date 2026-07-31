package com.campussync.controller;

import com.campussync.dao.LeaveRequestDAO;
import com.campussync.util.JsonUtil;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

/**
 * GET  /api/approvals         — list all leave/OD requests for faculty dept
 * POST /api/approvals/{id}    — approve or reject  { status: "approved"|"rejected" }
 */
@WebServlet("/api/approvals/*")
public class ApprovalsServlet extends HttpServlet {

    private final LeaveRequestDAO dao = new LeaveRequestDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int deptId = 1;
        try {
            String filter = req.getParameter("status"); // "pending" | null = all
            var list = "pending".equals(filter)
                    ? dao.getPendingByDept(deptId)
                    : dao.getAllByDept(deptId);
            JsonUtil.writeJson(res, list);
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        int facultyId = 1;
        try {
            String path = req.getPathInfo();
            if (path == null || path.length() < 2) {
                JsonUtil.writeError(res, 400, "Missing leave ID in path");
                return;
            }
            int leaveId = Integer.parseInt(path.substring(1));
            JsonObject body = JsonParser.parseReader(req.getReader()).getAsJsonObject();
            String status   = body.get("status").getAsString();

            if (!status.equals("approved") && !status.equals("rejected")) {
                JsonUtil.writeError(res, 400, "Invalid status value");
                return;
            }
            boolean ok = dao.updateStatus(leaveId, status, facultyId);
            JsonUtil.writeResult(res, ok, ok ? "Request " + status : "Update failed");
        } catch (Exception e) {
            e.printStackTrace();
            JsonUtil.writeError(res, 500, e.getMessage());
        }
    }
}
