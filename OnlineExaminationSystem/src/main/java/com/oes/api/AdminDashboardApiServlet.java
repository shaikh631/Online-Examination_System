package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.ExamDAO;
import com.oes.utils.Exam;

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

@WebServlet("/api/admin/dashboard")
public class AdminDashboardApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();
        Map<String, Object> result = new HashMap<>();
        
        // Authorization check
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null || !"Admin".equals(session.getAttribute("userType"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Unauthorized access");
            out.print(gson.toJson(result));
            return;
        }
        
        List<Exam> exams = ExamDAO.getAllExams();
        
        int publishedCount = 0;
        int draftCount = 0;
        if (exams != null) {
            for (Exam e : exams) {
                if ("Published".equals(e.getStatus())) publishedCount++;
                else if ("Draft".equals(e.getStatus())) draftCount++;
            }
        }
        
        result.put("totalExams", exams != null ? exams.size() : 0);
        result.put("publishedExams", publishedCount);
        result.put("draftExams", draftCount);
        
        // Return up to 5 recent exams
        if (exams != null && exams.size() > 5) {
            result.put("recentExams", exams.subList(0, 5));
        } else {
            result.put("recentExams", exams);
        }
        
        out.print(gson.toJson(result));
    }
}
