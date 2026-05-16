package com.example;

import javax.servlet.annotation.WebServlet;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/user")
public class UserServlet extends HttpServlet {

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
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String username = request.getParameter("username");

        HttpSession session = request.getSession();
        session.setAttribute("username", username);

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();
        out.println("{\"status\": \"ok\", \"username\": \"" + username + "\", \"sessionId\": \"" + session.getId() + "\"}");
    }
}
