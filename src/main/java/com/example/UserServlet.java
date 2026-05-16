package com.example;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    @Override
    public void init() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY," +
                     "name VARCHAR(100) NOT NULL," +
                     "email VARCHAR(100) NOT NULL)";
        try (Connection conn = DriverManager.getConnection(DBConfig.URL, DBConfig.USER, DBConfig.PASS);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.execute();
        } catch (Exception e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // параметр запиту (?name=...)
        String name = request.getParameter("name");
        if (name == null) name = "Guest";

        // сесія
        HttpSession session = request.getSession();
        session.setAttribute("username", name);

        // кука
        Cookie cookie = new Cookie("username", name);
        cookie.setMaxAge(60 * 60); // 1 година
        response.addCookie(cookie);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h1>Hello, " + name + "!</h1>");
        out.println("<p>Session id: " + session.getId() + "</p>");
        out.println("<p>Cookie set: username=" + name + "</p>");

        try (Connection conn = DriverManager.getConnection(DBConfig.URL, DBConfig.USER, DBConfig.PASS);
             PreparedStatement stmt = conn.prepareStatement("SELECT id, name, email FROM users");
             ResultSet rs = stmt.executeQuery()) {

            out.println("<h2>Users:</h2><ul>");
            while (rs.next()) {
                out.println("<li>" + rs.getInt("id") + " / " + rs.getString("name") + " / " + rs.getString("email") + "</li>");
            }
            out.println("</ul>");
        } catch (Exception e) {
            out.println("<p>DB error: " + e.getMessage() + "</p>");
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String email    = request.getParameter("email");

        HttpSession session = request.getSession();
        session.setAttribute("username", username);

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try (Connection conn = DriverManager.getConnection(DBConfig.URL, DBConfig.USER, DBConfig.PASS);
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (name, email) VALUES (?, ?)")) {

            stmt.setString(1, username);
            stmt.setString(2, email);
            stmt.executeUpdate();

            out.println("{\"status\": \"ok\", \"username\": \"" + username + "\", \"sessionId\": \"" + session.getId() + "\"}");
        } catch (Exception e) {
            out.println("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
}
