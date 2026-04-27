package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.ExamDAO;
import com.oes.dao.QuestionDAO;
import com.oes.utils.Exam;
import com.oes.utils.Question;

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

@WebServlet("/api/student/exam/questions")
public class StudentExamQuestionsApiServlet extends HttpServlet {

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
        
        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Missing examId parameter");
            out.print(gson.toJson(result));
            return;
        }
        
        try {
            int examId = Integer.parseInt(examIdStr);
            Exam exam = ExamDAO.getExamById(examId);
            
            if (exam == null || (!"Published".equals(exam.getStatus()) && !"Ongoing".equals(exam.getStatus()))) {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                result.put("error", "This exam is not currently available.");
                out.print(gson.toJson(result));
                return;
            }
            
            List<Question> questions = QuestionDAO.getQuestionsForExam(examId);
            
            // SECURITY: Strip correct answer information before sending to student
            for (Question q : questions) {
                if (q.getOptions() != null) {
                    for (com.oes.utils.QuestionOption opt : q.getOptions()) {
                        opt.setCorrect(false); // Hide the truth
                    }
                }
            }
            
            result.put("exam", exam);
            result.put("questions", questions);
            
            out.print(gson.toJson(result));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid examId parameter");
            out.print(gson.toJson(result));
        }
    }
}
