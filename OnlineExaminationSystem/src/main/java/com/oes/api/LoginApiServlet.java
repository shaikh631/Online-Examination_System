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
import java.util.Map;

@WebServlet("/api/login")
public class LoginApiServlet extends HttpServlet {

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
        String userType = request.getParameter("userType");
        
        if (username == null || username.isEmpty() || password == null || password.isEmpty() || userType == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "Please fill all fields");
            out.print(gson.toJson(result));
            return;
        }
        
        User user = UserDAO.authenticateUser(username, password, userType);
        
        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("userType", userType);
            
            if ("Student".equals(userType)) {
                session.setAttribute("enrollmentNumber", user.getEnrollmentNumber());
                session.setAttribute("branch", user.getBranch());
                result.put("redirect", "student/dashboard.html");
            } else {
                result.put("redirect", "admin/dashboard.html");
            }
            result.put("success", true);
            result.put("user", user);
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("success", false);
            result.put("error", "Invalid username or password");
        }
        out.print(gson.toJson(result));
    }
}
