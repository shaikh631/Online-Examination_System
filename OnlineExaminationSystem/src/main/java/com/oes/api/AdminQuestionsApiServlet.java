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

@WebServlet("/api/admin/questions")
public class AdminQuestionsApiServlet extends HttpServlet {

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

        String examIdParam = request.getParameter("examId");
        if (examIdParam != null && !examIdParam.isEmpty()) {
            // Return questions for a specific exam
            try {
                int examId = Integer.parseInt(examIdParam);
                List<Question> questions = QuestionDAO.getQuestionsForExam(examId);
                result.put("questions", questions);
                result.put("examId", examId);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("error", "Invalid examId");
            }
        } else {
            // Return all exams so user can select one
            List<Exam> exams = ExamDAO.getAllExams();
            result.put("exams", exams);
        }

        out.print(gson.toJson(result));
    }

    @Override
    protected void doDelete(HttpServletRequest request, HttpServletResponse response)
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

        String questionIdParam = request.getParameter("questionId");
        if (questionIdParam == null || questionIdParam.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "questionId is required");
            out.print(gson.toJson(result));
            return;
        }

        try {
            int questionId = Integer.parseInt(questionIdParam);
            boolean deleted = QuestionDAO.deleteQuestion(questionId);
            result.put("success", deleted);
            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                result.put("error", "Question not found or could not be deleted");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid questionId");
        }

        out.print(gson.toJson(result));
    }
}
