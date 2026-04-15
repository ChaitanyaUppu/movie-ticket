package com.moviebook.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moviebook.db.DBUtil;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * GET /api/health — checks DB; use in browser or curl while debugging.
 */
@WebServlet(name = "HealthServlet", urlPatterns = "/api/health")
public class HealthServlet extends HttpServlet {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setCharacterEncoding("UTF-8");
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("app", "ok");
        try (Connection conn = DBUtil.getConnection();
             Statement st = conn.createStatement()) {
            st.execute("SELECT 1");
            body.put("database", "ok");
            resp.setStatus(HttpServletResponse.SC_OK);
        } catch (SQLException e) {
            body.put("database", "error");
            body.put("hint", "Start MySQL, create DB from sql/schema.sql, match db.url / db.user / db.password in db.properties, then rebuild WAR.");
            body.put("detail", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
        }
        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().write(GSON.toJson(body));
    }
}
