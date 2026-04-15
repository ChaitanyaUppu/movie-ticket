package com.moviebook.servlet;

import com.moviebook.db.DBUtil;
import org.mindrot.jbcrypt.BCrypt;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet(name = "RegisterServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = trim(req.getParameter("username"));
        String email = trim(req.getParameter("email"));
        String password = req.getParameter("password");

        if (username.isEmpty() || email.isEmpty() || password == null || password.isEmpty()) {
            resp.sendRedirect("register.html?error=missing");
            return;
        }
        if (password.length() < 6) {
            resp.sendRedirect("register.html?error=short");
            return;
        }

        String hash = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = DBUtil.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)")) {
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, hash);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                resp.sendRedirect("register.html?error=taken");
                return;
            }
            getServletContext().log("Register DB error", e);
            resp.sendRedirect("register.html?error=db");
            return;
        }

        resp.sendRedirect("login.html?registered=1");
    }

    private static String trim(String s) {
        return s == null ? "" : s.trim();
    }
}
