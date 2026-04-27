package com.oes.servlets;

import com.oes.dao.UserDAO;
import com.oes.utils.User;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Login Servlet
 * Handles user authentication for both admin and students
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String userType = request.getParameter("userType");
        
        // Validate input
        if (username == null || username.isEmpty() || password == null || password.isEmpty() || userType == null) {
            request.setAttribute("error", "Please fill all fields");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
            return;
        }
        
        // Authenticate user
        User user = UserDAO.authenticateUser(username, password, userType);
        
        if (user != null) {
            // Create session
            HttpSession session = request.getSession();
            session.setAttribute("userId", user.getUserId());
            session.setAttribute("username", user.getUsername());
            session.setAttribute("fullName", user.getFullName());
            session.setAttribute("userType", userType);
            
            if ("Student".equals(userType)) {
                session.setAttribute("enrollmentNumber", user.getEnrollmentNumber());
                session.setAttribute("branch", user.getBranch());
                response.sendRedirect("student/dashboard.jsp");
            } else {
                response.sendRedirect("admin/dashboard.jsp");
            }
        } else {
            request.setAttribute("error", "Invalid username or password");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.sendRedirect("/index.jsp");
    }
}
