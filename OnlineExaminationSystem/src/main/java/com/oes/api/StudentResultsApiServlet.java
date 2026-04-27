package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.ResultDAO;
import com.oes.utils.Result;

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

@WebServlet("/api/student/results")
public class StudentResultsApiServlet extends HttpServlet {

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
        if (session == null || session.getAttribute("userId") == null || !"Student".equals(session.getAttribute("userType"))) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            result.put("error", "Unauthorized access");
            out.print(gson.toJson(result));
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        List<Result> results = ResultDAO.getResultsByUser(userId);
        
        // Enrich results with exam names
        java.util.List<Map<String, Object>> enriched = new java.util.ArrayList<>();
        for (Result r : results) {
            Map<String, Object> map = new HashMap<>();
            map.put("resultId", r.getResultId());
            map.put("examId", r.getExamId());
            map.put("obtainedMarks", r.getObtainedMarks());
            map.put("totalMarks", r.getTotalMarks());
            map.put("percentage", r.getPercentage());
            map.put("status", r.getStatus());
            map.put("generatedAt", r.getGeneratedAt());
            
            com.oes.utils.Exam e = com.oes.dao.ExamDAO.getExamById(r.getExamId());
            map.put("examName", e != null ? e.getExamName() : "Unknown Exam");
            enriched.add(map);
        }
        
        result.put("results", enriched);
        out.print(gson.toJson(result));
    }
}
