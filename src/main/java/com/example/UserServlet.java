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
import java.sql.PreparedStatement;
import java.sql.ResultSet;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void init() {
        String sql = "CREATE TABLE IF NOT EXISTS users (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY," +
                     "name VARCHAR(100) NOT NULL," +
                     "email VARCHAR(100) NOT NULL)";
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.execute();
        } catch (Exception e) {
            System.err.println("DB init error: " + e.getMessage());
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String name = request.getParameter("name");
        if (name == null) name = "Guest";

        HttpSession session = request.getSession();
        session.setAttribute("username", name);

        Cookie cookie = new Cookie("username", name);
        cookie.setMaxAge(60 * 60);
        response.addCookie(cookie);

        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<h1>Hello, " + name + "!</h1>");
        out.println("<p>Session id: " + session.getId() + "</p>");

        String idParam = request.getParameter("id");
        if (idParam != null) {
            try {
                User user = userDAO.getUserById(Integer.parseInt(idParam));
                if (user != null) {
                    out.println("<p>Found: " + user.getId() + " / " + user.getName() + " / " + user.getEmail() + "</p>");
                } else {
                    out.println("<p>User not found</p>");
                }
            } catch (Exception e) {
                out.println("<p>DB error: " + e.getMessage() + "</p>");
            }
            return;
        }

        try (Connection conn = DBConfig.getConnection();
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

    // POST /user — створити нового користувача
    // Тіло: username, email
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");
        String email    = request.getParameter("email");

        HttpSession session = request.getSession();
        session.setAttribute("username", username);

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try {
            userDAO.createUser(new User(username, email));
            out.println("{\"status\": \"ok\", \"action\": \"create\", \"sessionId\": \"" + session.getId() + "\"}");
        } catch (Exception e) {
            out.println("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }

    // PUT /user — оновити існуючого користувача
    // Тіло: id, username, email
    protected void doPut(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam  = request.getParameter("id");
        String username = request.getParameter("username");
        String email    = request.getParameter("email");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try {
            User user = new User(username, email);
            user.setId(Integer.parseInt(idParam));
            userDAO.updateUser(user);
            out.println("{\"status\": \"ok\", \"action\": \"update\"}");
        } catch (Exception e) {
            out.println("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }

    // DELETE /user?id=1 — видалити користувача за id
    protected void doDelete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String idParam = request.getParameter("id");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try {
            userDAO.deleteUser(Integer.parseInt(idParam));
            out.println("{\"status\": \"ok\", \"action\": \"delete\"}");
        } catch (Exception e) {
            out.println("{\"status\": \"error\", \"message\": \"" + e.getMessage() + "\"}");
        }
    }
}
