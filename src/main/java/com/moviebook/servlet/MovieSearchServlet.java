package com.moviebook.servlet;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.moviebook.db.DBUtil;
import com.moviebook.model.Movie;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "MovieSearchServlet", urlPatterns = "/api/movies")
public class MovieSearchServlet extends HttpServlet {
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String q = req.getParameter("q");
        if (q != null) {
            q = q.trim();
        }
        if (q != null && q.isEmpty()) {
            q = null;
        }

        String sql;
        if (q == null) {
            sql = "SELECT id, title, genre, duration_mins, language, description FROM movies ORDER BY title";
        } else {
            sql = "SELECT id, title, genre, duration_mins, language, description FROM movies "
                    + "WHERE title LIKE ? OR genre LIKE ? OR language LIKE ? OR description LIKE ? "
                    + "ORDER BY title";
        }

        List<Movie> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (q != null) {
                String like = "%" + q + "%";
                ps.setString(1, like);
                ps.setString(2, like);
                ps.setString(3, like);
                ps.setString(4, like);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movie m = new Movie();
                    m.setId(rs.getInt("id"));
                    m.setTitle(rs.getString("title"));
                    m.setGenre(rs.getString("genre"));
                    m.setDurationMins(rs.getInt("duration_mins"));
                    m.setLanguage(rs.getString("language"));
                    m.setDescription(rs.getString("description"));
                    list.add(m);
                }
            }
        } catch (SQLException e) {
            getServletContext().log("MovieSearchServlet DB error", e);
            resp.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            resp.setContentType("application/json; charset=UTF-8");
            Map<String, String> err = new LinkedHashMap<>();
            err.put("error", "Database error: " + e.getMessage()
                    + ". Ensure MySQL is running, schema is loaded, and db.properties matches your DB user/password.");
            resp.getWriter().write(GSON.toJson(err));
            return;
        }

        resp.setContentType("application/json; charset=UTF-8");
        resp.getWriter().write(GSON.toJson(list));
    }
}
