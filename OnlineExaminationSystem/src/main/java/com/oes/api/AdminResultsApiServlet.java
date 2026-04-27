package com.oes.api;

import com.google.gson.Gson;
import com.oes.dao.ExamDAO;
import com.oes.dao.ResultDAO;
import com.oes.dao.UserDAO;
import com.oes.utils.Exam;
import com.oes.utils.Result;
import com.oes.utils.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/admin/results")
public class AdminResultsApiServlet extends HttpServlet {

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

        List<Exam> exams = ExamDAO.getAllExams();

        // Build enriched results list across all exams
        List<Map<String, Object>> enrichedResults = new ArrayList<>();
        if (exams != null) {
            for (Exam exam : exams) {
                List<Result> examResults = ResultDAO.getResultsByExam(exam.getExamId());
                for (Result r : examResults) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("resultId", r.getResultId());
                    row.put("examId", r.getExamId());
                    row.put("examName", exam.getExamName());
                    row.put("userId", r.getUserId());

                    // Fetch student name
                    User student = UserDAO.getUserById(r.getUserId());
                    row.put("studentName", student != null ? student.getFullName() : "Unknown");
                    row.put("enrollmentNumber", student != null ? student.getEnrollmentNumber() : "N/A");

                    row.put("obtainedMarks", r.getObtainedMarks());
                    row.put("totalMarks", r.getTotalMarks());
                    row.put("percentage", r.getPercentage());
                    row.put("status", r.getStatus());
                    row.put("generatedAt", r.getGeneratedAt() != null ? r.getGeneratedAt().toString() : "N/A");
                    enrichedResults.add(row);
                }
            }
        }

        result.put("results", enrichedResults);
        result.put("totalResults", enrichedResults.size());
        out.print(gson.toJson(result));
    }
}
