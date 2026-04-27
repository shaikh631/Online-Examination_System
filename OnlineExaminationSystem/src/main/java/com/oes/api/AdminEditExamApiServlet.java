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

@WebServlet("/api/admin/exam/edit")
public class AdminEditExamApiServlet extends HttpServlet {

    private Gson gson = new Gson();

    /**
     * GET — Fetch exam data for editing
     */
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
            if (exam == null) {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                result.put("error", "Exam not found");
            } else {
                result.put("exam", exam);
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid examId");
        }

        out.print(gson.toJson(result));
    }

    /**
     * POST — Update exam details
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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

        String action = request.getParameter("action");

        // Handle status update actions
        if ("publish".equals(action) || "close".equals(action) || "draft".equals(action)) {
            String examIdStr = request.getParameter("examId");
            if (examIdStr == null) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("error", "Missing examId");
                out.print(gson.toJson(result));
                return;
            }
            try {
                int examId = Integer.parseInt(examIdStr);
                String newStatus = "publish".equals(action) ? "Published" :
                                   "close".equals(action) ? "Closed" : "Draft";
                boolean updated = ExamDAO.updateExamStatus(examId, newStatus);
                result.put("success", updated);
                if (updated) result.put("message", "Exam status changed to " + newStatus);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                result.put("error", "Invalid examId");
            }
            out.print(gson.toJson(result));
            return;
        }

        // Handle full exam update
        try {
            int examId = Integer.parseInt(request.getParameter("examId"));
            String examName = request.getParameter("examName");
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            int totalQuestions = Integer.parseInt(request.getParameter("totalQuestions"));
            int totalMarks = Integer.parseInt(request.getParameter("totalMarks"));
            int durationMinutes = Integer.parseInt(request.getParameter("durationMinutes"));
            int passingMarks = Integer.parseInt(request.getParameter("passingMarks"));
            String examDateStr = request.getParameter("examDate");
            String startTime = request.getParameter("startTime");
            String endTime = request.getParameter("endTime");
            String instructions = request.getParameter("instructions");
            boolean shuffleQuestions = "true".equals(request.getParameter("shuffleQuestions")) ||
                                      "on".equals(request.getParameter("shuffleQuestions"));
            boolean showResultsImmediately = "true".equals(request.getParameter("showResultsImmediately")) ||
                                             "on".equals(request.getParameter("showResultsImmediately"));

            Exam exam = new Exam();
            exam.setExamId(examId);
            exam.setExamName(examName);
            exam.setSubjectId(subjectId);
            exam.setTotalQuestions(totalQuestions);
            exam.setTotalMarks(totalMarks);
            exam.setDurationMinutes(durationMinutes);
            exam.setPassingMarks(passingMarks);
            exam.setStartTime(startTime);
            exam.setEndTime(endTime);
            exam.setInstructions(instructions);
            exam.setShuffleQuestions(shuffleQuestions);
            exam.setShowResultsImmediately(showResultsImmediately);

            if (examDateStr != null && !examDateStr.isEmpty()) {
                try {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    exam.setExamDate(sdf.parse(examDateStr));
                } catch (ParseException e) {
                    // leave date null
                }
            }

            boolean updated = ExamDAO.updateExam(exam);
            result.put("success", updated);
            if (updated) {
                result.put("message", "Exam updated successfully");
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("error", "Failed to update exam");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid input values");
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            result.put("error", "Server error: " + e.getMessage());
        }

        out.print(gson.toJson(result));
    }

    /**
     * DELETE — Delete an exam
     */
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

        String examIdStr = request.getParameter("examId");
        if (examIdStr == null) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Missing examId parameter");
            out.print(gson.toJson(result));
            return;
        }

        try {
            int examId = Integer.parseInt(examIdStr);
            boolean deleted = ExamDAO.deleteExam(examId);
            result.put("success", deleted);
            if (!deleted) {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                result.put("error", "Failed to delete exam. It may have associated data.");
            } else {
                result.put("message", "Exam deleted successfully");
            }
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            result.put("error", "Invalid examId");
        }

        out.print(gson.toJson(result));
    }
}
