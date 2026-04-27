package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.ExamDAO;
import com.oes.dao.QuestionDAO;
import com.oes.utils.Exam;
import com.oes.utils.Question;
import com.oes.utils.QuestionOption;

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

@WebServlet("/api/admin/question/add")
public class AdminAddQuestionApiServlet extends HttpServlet {

    private Gson gson = new Gson();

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
            int examId = Integer.parseInt(request.getParameter("examId"));
            String questionText = request.getParameter("questionText");
            int marks = Integer.parseInt(request.getParameter("marks"));
            String difficultyLevel = request.getParameter("difficultyLevel");
            String questionType = request.getParameter("questionType");
            
            if (questionType == null) questionType = "MCQ";
            
            Exam exam = ExamDAO.getExamById(examId);
            if (exam == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                result.put("error", "Exam not found");
                out.print(gson.toJson(result));
                return;
            }
            
            Question question = new Question();
            question.setExamId(examId);
            question.setSubjectId(exam.getSubjectId());
            question.setQuestionText(questionText);
            question.setMarks(marks);
            question.setDifficultyLevel(difficultyLevel);
            question.setQuestionType(questionType);
            
            int questionId = QuestionDAO.addQuestion(question);
            
            if (questionId > 0) {
                // Add options
                String[] letters = {"A", "B", "C", "D"};
                String correctLetter = request.getParameter("correctOption");
                
                boolean optionsSuccess = true;
                for (String letter : letters) {
                    String optionText = request.getParameter("option" + letter);
                    if (optionText != null && !optionText.isEmpty()) {
                        QuestionOption option = new QuestionOption();
                        option.setQuestionId(questionId);
                        option.setOptionText(optionText);
                        option.setOptionLetter(letter.charAt(0));
                        option.setCorrect(letter.equals(correctLetter));
                        
                        if (!QuestionDAO.addOption(questionId, option)) {
                            optionsSuccess = false;
                        }
                    }
                }
                
                if (optionsSuccess) {
                    result.put("success", true);
                    result.put("message", "Question added successfully.");
                } else {
                    result.put("success", true);
                    result.put("message", "Question added, but some options failed to save.");
                }
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("success", false);
                result.put("error", "Failed to save question.");
            }
            
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("success", false);
            result.put("error", "Invalid input: " + e.getMessage());
        }
        
        out.print(gson.toJson(result));
    }
}
