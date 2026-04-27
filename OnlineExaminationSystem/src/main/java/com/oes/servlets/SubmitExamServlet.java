package com.oes.servlets;

import com.oes.dao.QuestionDAO;
import com.oes.dao.ResultDAO;
import com.oes.utils.DatabaseConnection;
import com.oes.utils.Question;
import com.oes.utils.QuestionOption;
import com.oes.utils.Result;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Submit Exam Servlet
 * Handles exam submission and answer evaluation
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
@WebServlet("/SubmitExamServlet")
public class SubmitExamServlet extends HttpServlet {
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/index.html");
            return;
        }
        
        int userId = (Integer) session.getAttribute("userId");
        int examId = Integer.parseInt(request.getParameter("examId"));
        
        // Get registration ID
        int registrationId = getRegistrationId(userId, examId);
        
        if (registrationId <= 0) {
            response.sendRedirect(request.getContextPath() + "/student/dashboard.html?error=Invalid exam registration");
            return;
        }
        
        // Get all questions for exam
        List<Question> questions = QuestionDAO.getQuestionsForExam(examId);
        
        // Evaluate answers
        int correctCount = 0;
        int attemptedCount = 0;
        int obtainedMarks = 0;
        
        for (Question question : questions) {
            String answerKey = "answer_" + question.getQuestionId();
            String selectedOptionId = request.getParameter(answerKey);
            
            if (selectedOptionId != null && !selectedOptionId.isEmpty()) {
                attemptedCount++;
                
                // Check if answer is correct
                QuestionOption correctOption = question.getCorrectOption();
                if (correctOption != null && correctOption.getOptionId() == Integer.parseInt(selectedOptionId)) {
                    correctCount++;
                    obtainedMarks += question.getMarks();
                }
            }
            
            // Save answer to database
            saveAnswer(registrationId, question.getQuestionId(), selectedOptionId);
        }
        
        // Calculate result
        int totalQuestions = questions.size();
        int incorrectCount = attemptedCount - correctCount;
        int unansweredCount = totalQuestions - attemptedCount;
        int totalMarks = calculateTotalMarks(examId);
        int passingMarks = getPassingMarks(examId);
        
        Result result = new Result(examId, userId, totalQuestions, attemptedCount, 
                                   correctCount, incorrectCount, unansweredCount, 
                                   obtainedMarks, totalMarks, passingMarks);
        result.setRegistrationId(registrationId);
        
        // Save result to database
        if (ResultDAO.saveResult(result)) {
            // Update exam registration status
            updateRegistrationStatus(registrationId, "Completed");
            
            // Redirect to result page
            response.sendRedirect(request.getContextPath() + "/student/my-results.html");
        } else {
            response.sendRedirect(request.getContextPath() + "/student/dashboard.html?error=Error submitting exam");
        }
    }
    
    /**
     * Get registration ID for user and exam
     */
    private int getRegistrationId(int userId, int examId) {
        String query = "SELECT registration_id FROM exam_registrations WHERE user_id = ? AND exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("registration_id");
            } else {
                // Auto-register if not found
                String insertQuery = "INSERT INTO exam_registrations (user_id, exam_id, status, attended) VALUES (?, ?, 'Registered', TRUE)";
                try (PreparedStatement insertStmt = conn.prepareStatement(insertQuery, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    insertStmt.setInt(1, userId);
                    insertStmt.setInt(2, examId);
                    int affectedRows = insertStmt.executeUpdate();
                    if (affectedRows > 0) {
                        ResultSet generatedKeys = insertStmt.getGeneratedKeys();
                        if (generatedKeys.next()) {
                            return generatedKeys.getInt(1);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Save answer to database
     */
    private void saveAnswer(int registrationId, int questionId, String selectedOptionId) {
        String query = "INSERT INTO answers (registration_id, question_id, selected_option_id) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, registrationId);
            pstmt.setInt(2, questionId);
            
            if (selectedOptionId != null && !selectedOptionId.isEmpty()) {
                pstmt.setInt(3, Integer.parseInt(selectedOptionId));
            } else {
                pstmt.setNull(3, java.sql.Types.INTEGER);
            }
            
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Calculate total marks for an exam
     */
    private int calculateTotalMarks(int examId) {
        String query = "SELECT SUM(marks) FROM questions WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Get passing marks for an exam
     */
    private int getPassingMarks(int examId) {
        String query = "SELECT passing_marks FROM exams WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("passing_marks");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Update registration status
     */
    private void updateRegistrationStatus(int registrationId, String status) {
        String query = "UPDATE exam_registrations SET status = ?, completed_at = NOW() WHERE registration_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, registrationId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
