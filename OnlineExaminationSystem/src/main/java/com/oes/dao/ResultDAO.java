package com.oes.dao;

import com.oes.utils.DatabaseConnection;
import com.oes.utils.Result;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Result DAO Class
 * Handles all database operations for results
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class ResultDAO {
    
    /**
     * Save exam result
     * @param result Result object
     * @return true if save successful, false otherwise
     */
    public static boolean saveResult(Result result) {
        String query = "INSERT INTO results (registration_id, exam_id, user_id, total_questions, attempted_questions, " +
                       "correct_answers, incorrect_answers, unanswered, obtained_marks, total_marks, percentage, passing_marks, status) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, result.getRegistrationId());
            pstmt.setInt(2, result.getExamId());
            pstmt.setInt(3, result.getUserId());
            pstmt.setInt(4, result.getTotalQuestions());
            pstmt.setInt(5, result.getAttemptedQuestions());
            pstmt.setInt(6, result.getCorrectAnswers());
            pstmt.setInt(7, result.getIncorrectAnswers());
            pstmt.setInt(8, result.getUnanswered());
            pstmt.setInt(9, result.getObtainedMarks());
            pstmt.setInt(10, result.getTotalMarks());
            pstmt.setDouble(11, result.getPercentage());
            pstmt.setInt(12, result.getPassingMarks());
            pstmt.setString(13, result.getStatus());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get result by result ID
     * @param resultId Result ID
     * @return Result object if found, null otherwise
     */
    public static Result getResultById(int resultId) {
        String query = "SELECT * FROM results WHERE result_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, resultId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToResult(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get result for a user in a specific exam
     * @param userId User ID
     * @param examId Exam ID
     * @return Result object if found, null otherwise
     */
    public static Result getResultByUserAndExam(int userId, int examId) {
        String query = "SELECT * FROM results WHERE user_id = ? AND exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToResult(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all results for a user
     * @param userId User ID
     * @return List of results for the user
     */
    public static List<Result> getResultsByUser(int userId) {
        String query = "SELECT * FROM results WHERE user_id = ? ORDER BY generated_at DESC";
        List<Result> results = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToResult(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return results;
    }
    
    /**
     * Get all results for an exam
     * @param examId Exam ID
     * @return List of results for the exam
     */
    public static List<Result> getResultsByExam(int examId) {
        String query = "SELECT * FROM results WHERE exam_id = ? ORDER BY generated_at DESC";
        List<Result> results = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                results.add(mapResultSetToResult(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return results;
    }
    
    /**
     * Get total number of students appeared in exam
     * @param examId Exam ID
     * @return Count of students
     */
    public static int getTotalAppearedStudents(int examId) {
        String query = "SELECT COUNT(*) FROM results WHERE exam_id = ?";
        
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
     * Get number of passed students in exam
     * @param examId Exam ID
     * @return Count of passed students
     */
    public static int getPassedStudents(int examId) {
        String query = "SELECT COUNT(*) FROM results WHERE exam_id = ? AND status = 'Pass'";
        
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
     * Get average marks for an exam
     * @param examId Exam ID
     * @return Average marks
     */
    public static double getAverageMarks(int examId) {
        String query = "SELECT AVG(obtained_marks) FROM results WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                double avg = rs.getDouble(1);
                return avg > 0 ? avg : 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return 0;
    }
    
    /**
     * Helper method to map ResultSet to Result object
     */
    private static Result mapResultSetToResult(ResultSet rs) throws SQLException {
        Result result = new Result();
        result.setResultId(rs.getInt("result_id"));
        result.setRegistrationId(rs.getInt("registration_id"));
        result.setExamId(rs.getInt("exam_id"));
        result.setUserId(rs.getInt("user_id"));
        result.setTotalQuestions(rs.getInt("total_questions"));
        result.setAttemptedQuestions(rs.getInt("attempted_questions"));
        result.setCorrectAnswers(rs.getInt("correct_answers"));
        result.setIncorrectAnswers(rs.getInt("incorrect_answers"));
        result.setUnanswered(rs.getInt("unanswered"));
        result.setObtainedMarks(rs.getInt("obtained_marks"));
        result.setTotalMarks(rs.getInt("total_marks"));
        result.setPercentage(rs.getDouble("percentage"));
        result.setPassingMarks(rs.getInt("passing_marks"));
        result.setStatus(rs.getString("status"));
        result.setGeneratedAt(rs.getTimestamp("generated_at"));
        
        return result;
    }
}
