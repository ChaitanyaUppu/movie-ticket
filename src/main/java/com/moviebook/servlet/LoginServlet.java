package com.moviebook.servlet;

import com.moviebook.db.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String password = req.getParameter("password");

        if (username.isEmpty() || password == null || password.isEmpty()) {
            resp.sendRedirect("login.html?error=missing");
            return;
        }

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id, password_hash FROM users WHERE username = ?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    resp.sendRedirect("login.html?error=invalid");
                    return;
                }
                String hash = rs.getString("password_hash");
                if (!BCrypt.checkpw(password, hash)) {
                    resp.sendRedirect("login.html?error=invalid");
                    return;
                }
                int userId = rs.getInt("id");
                HttpSession session = req.getSession(true);
                session.setAttribute("userId", userId);
                session.setAttribute("username", username);
                resp.sendRedirect("movies.html");
            }
        } catch (SQLException e) {
            getServletContext().log("Login DB error", e);
            resp.sendRedirect("login.html?error=db");
            return;
        }
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
