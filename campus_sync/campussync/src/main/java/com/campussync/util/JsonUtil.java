package com.campussync.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public final class JsonUtil {

    public static final Gson GSON = new GsonBuilder()
            .serializeNulls()
            .setDateFormat("yyyy-MM-dd")
            .create();

    private JsonUtil() {}

    /** Write any object as JSON with 200 OK. */
    public static void writeJson(HttpServletResponse res, Object data) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(HttpServletResponse.SC_OK);
        res.getWriter().write(GSON.toJson(data));
    }

    /** Write a simple {success, message} response. */
    public static void writeResult(HttpServletResponse res, boolean success, String message)
            throws IOException {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("message", message);
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(success ? HttpServletResponse.SC_OK : HttpServletResponse.SC_BAD_REQUEST);
        res.getWriter().write(GSON.toJson(map));
    }

    /** Write a 400/500 error JSON. */
    public static void writeError(HttpServletResponse res, int status, String message)
            throws IOException {
        Map<String, Object> map = new HashMap<>();
        map.put("success", false);
        map.put("error",   message);
        res.setContentType("application/json;charset=UTF-8");
        res.setStatus(status);
        res.getWriter().write(GSON.toJson(map));
    }
}
