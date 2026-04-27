package com.oes.api;

import com.google.gson.Gson;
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

@WebServlet("/api/auth/me")
public class AuthApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();
        
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            String userType = (String) session.getAttribute("userType");
            int userId = (Integer) session.getAttribute("userId");
            
            // For students, check if still active
            if ("Student".equals(userType)) {
                com.oes.utils.User user = com.oes.dao.UserDAO.getUserById(userId);
                if (user == null || !"Active".equals(user.getStatus())) {
                    session.invalidate();
                    result.put("authenticated", false);
                    result.put("error", "Account is no longer active");
                    out.print(gson.toJson(result));
                    return;
                }
            }
            
            result.put("authenticated", true);
            result.put("userId", userId);
            result.put("username", session.getAttribute("username"));
            result.put("fullName", session.getAttribute("fullName"));
            result.put("userType", userType);
            // Always send these; they'll be null for Admin but that's fine
            if (session.getAttribute("enrollmentNumber") != null) {
                result.put("enrollmentNumber", session.getAttribute("enrollmentNumber"));
            }
            if (session.getAttribute("branch") != null) {
                result.put("branch", session.getAttribute("branch"));
            }
        } else {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("authenticated", false);
        }
        
        out.print(gson.toJson(result));
    }
}
