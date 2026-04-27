package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.UserDAO;
import com.oes.utils.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/admin/students")
public class AdminStudentsApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"Admin".equals(session.getAttribute("userType"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Unauthorized access");
            out.print(gson.toJson(result));
            return;
        }

        List<User> students = UserDAO.getAllStudents();
        result.put("students", students);
        result.put("totalStudents", students.size());
        out.print(gson.toJson(result));
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"Admin".equals(session.getAttribute("userType"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Unauthorized access");
            out.print(gson.toJson(result));
            return;
        }

        String action = request.getParameter("action");
        String userIdParam = request.getParameter("userId");
        String status = request.getParameter("status");

        if ("updateStatus".equals(action) && userIdParam != null && status != null) {
            try {
                int userId = Integer.parseInt(userIdParam);
                boolean updated = UserDAO.updateUserStatus(userId, status);
                result.put("success", updated);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("error", "Invalid userId");
            }
        } else {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid request");
        }

        out.print(gson.toJson(result));
    }
}
