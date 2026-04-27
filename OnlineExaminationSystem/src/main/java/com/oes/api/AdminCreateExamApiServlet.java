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
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/api/admin/exam/create")
public class AdminCreateExamApiServlet extends HttpServlet {

    private Gson gson = new Gson();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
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
        
        try {
            Exam exam = new Exam();
            exam.setExamName(request.getParameter("examName"));
            exam.setSubjectId(Integer.parseInt(request.getParameter("subjectId")));
            exam.setTotalQuestions(Integer.parseInt(request.getParameter("totalQuestions")));
            exam.setTotalMarks(Integer.parseInt(request.getParameter("totalMarks")));
            exam.setDurationMinutes(Integer.parseInt(request.getParameter("durationMinutes")));
            exam.setPassingMarks(Integer.parseInt(request.getParameter("passingMarks")));
            
            String dateStr = request.getParameter("examDate");
            if (dateStr != null && !dateStr.isEmpty()) {
                exam.setExamDate(dateFormat.parse(dateStr));
            }
            
            exam.setStartTime(request.getParameter("startTime"));
            exam.setEndTime(request.getParameter("endTime"));
            exam.setInstructions(request.getParameter("instructions"));
            
            exam.setShuffleQuestions("true".equalsIgnoreCase(request.getParameter("shuffleQuestions")));
            exam.setShowResultsImmediately("true".equalsIgnoreCase(request.getParameter("showResultsImmediately")));
            
            int examId = ExamDAO.createExam(exam);
            
            if (examId > 0) {
                result.put("success", true);
                result.put("examId", examId);
                result.put("message", "Exam created successfully.");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("success", false);
                result.put("error", "Failed to create exam in database.");
            }
            
        } catch (NumberFormatException | ParseException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "Invalid input format: " + e.getMessage());
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("success", false);
            result.put("error", "Server error: " + e.getMessage());
        }
        
        out.print(gson.toJson(result));
    }
}
