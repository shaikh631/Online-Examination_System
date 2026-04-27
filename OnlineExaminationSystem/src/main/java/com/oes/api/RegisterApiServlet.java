package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.UserDAO;
import com.oes.utils.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/register")
public class RegisterApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();

        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String fullName = request.getParameter("fullName");
        String enrollmentNumber = request.getParameter("enrollmentNumber");
        String branch = request.getParameter("branch");
        String semesterStr = request.getParameter("semester");

        // Validate required fields
        if (username == null || username.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty() ||
            enrollmentNumber == null || enrollmentNumber.trim().isEmpty() ||
            branch == null || branch.trim().isEmpty() ||
            semesterStr == null || semesterStr.trim().isEmpty()) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "All fields are required.");
            out.print(gson.toJson(result));
            return;
        }

        // Validate password length
        if (password.length() < 6) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "Password must be at least 6 characters.");
            out.print(gson.toJson(result));
            return;
        }

        // Parse semester
        int semester;
        try {
            semester = Integer.parseInt(semesterStr.trim());
            if (semester < 1 || semester > 8) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "Semester must be between 1 and 8.");
            out.print(gson.toJson(result));
            return;
        }

        // Check if username already exists
        if (UserDAO.usernameExists(username.trim())) {
            response.setStatus(HttpServletResponse.SC_CONFLICT);
            result.put("success", false);
            result.put("error", "Username already taken. Please choose another.");
            out.print(gson.toJson(result));
            return;
        }

        // Build user object
        User user = new User();
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setFullName(fullName.trim());
        user.setEnrollmentNumber(enrollmentNumber.trim());
        user.setBranch(branch.trim());
        user.setSemester(semester);

        boolean registered = UserDAO.registerUser(user, password);

        if (registered) {
            result.put("success", true);
            result.put("message", "Account created successfully! You can now log in.");
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("error", "Registration failed. Email or enrollment number may already be in use.");
        }

        out.print(gson.toJson(result));
    }
}
