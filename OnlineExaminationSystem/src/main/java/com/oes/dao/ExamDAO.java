package com.oes.dao;

import com.oes.utils.DatabaseConnection;
import com.oes.utils.Exam;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Exam DAO Class
 * Handles all database operations for exams
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class ExamDAO {
    
    /**
     * Create a new exam
     * @param exam Exam object
     * @return Exam ID if created, -1 if failed
     */
    public static int createExam(Exam exam) {
        String query = "INSERT INTO exams (exam_name, subject_id, total_questions, total_marks, duration_minutes, passing_marks, " +
                       "exam_date, start_time, end_time, status, instructions, shuffle_questions, show_results_immediately) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Draft', ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, exam.getExamName());
            pstmt.setInt(2, exam.getSubjectId());
            pstmt.setInt(3, exam.getTotalQuestions());
            pstmt.setInt(4, exam.getTotalMarks());
            pstmt.setInt(5, exam.getDurationMinutes());
            pstmt.setInt(6, exam.getPassingMarks());
            pstmt.setDate(7, exam.getExamDate() != null ? new java.sql.Date(exam.getExamDate().getTime()) : null);
            pstmt.setString(8, exam.getStartTime());
            pstmt.setString(9, exam.getEndTime());
            pstmt.setString(10, exam.getInstructions());
            pstmt.setBoolean(11, exam.isShuffleQuestions());
            pstmt.setBoolean(12, exam.isShowResultsImmediately());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return -1;
    }
    
    /**
     * Get exam by ID
     * @param examId Exam ID
     * @return Exam object if found, null otherwise
     */
    public static Exam getExamById(int examId) {
        String query = "SELECT * FROM exams WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToExam(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all published exams
     * @return List of published exams
     */
    public static List<Exam> getPublishedExams() {
        String query = "SELECT * FROM exams WHERE status IN ('Published', 'Ongoing') ORDER BY exam_date DESC";
        List<Exam> exams = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                exams.add(mapResultSetToExam(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return exams;
    }
    
    /**
     * Get all exams (for admin)
     * @return List of all exams
     */
    public static List<Exam> getAllExams() {
        String query = "SELECT * FROM exams ORDER BY exam_date DESC";
        List<Exam> exams = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                exams.add(mapResultSetToExam(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return exams;
    }
    
    /**
     * Update exam
     * @param exam Exam object with updated values
     * @return true if update successful, false otherwise
     */
    public static boolean updateExam(Exam exam) {
        String query = "UPDATE exams SET exam_name = ?, subject_id = ?, total_questions = ?, total_marks = ?, " +
                       "duration_minutes = ?, passing_marks = ?, exam_date = ?, start_time = ?, end_time = ?, " +
                       "instructions = ?, shuffle_questions = ?, show_results_immediately = ? WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, exam.getExamName());
            pstmt.setInt(2, exam.getSubjectId());
            pstmt.setInt(3, exam.getTotalQuestions());
            pstmt.setInt(4, exam.getTotalMarks());
            pstmt.setInt(5, exam.getDurationMinutes());
            pstmt.setInt(6, exam.getPassingMarks());
            pstmt.setDate(7, exam.getExamDate() != null ? new java.sql.Date(exam.getExamDate().getTime()) : null);
            pstmt.setString(8, exam.getStartTime());
            pstmt.setString(9, exam.getEndTime());
            pstmt.setString(10, exam.getInstructions());
            pstmt.setBoolean(11, exam.isShuffleQuestions());
            pstmt.setBoolean(12, exam.isShowResultsImmediately());
            pstmt.setInt(13, exam.getExamId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Publish exam (change status to Published)
     * @param examId Exam ID
     * @return true if publish successful, false otherwise
     */
    public static boolean publishExam(int examId) {
        return updateExamStatus(examId, "Published");
    }
    
    /**
     * Close exam (change status to Closed)
     * @param examId Exam ID
     * @return true if close successful, false otherwise
     */
    public static boolean closeExam(int examId) {
        return updateExamStatus(examId, "Closed");
    }
    
    /**
     * Update exam status
     * @param examId Exam ID
     * @param status New status
     * @return true if update successful, false otherwise
     */
    public static boolean updateExamStatus(int examId, String status) {
        String query = "UPDATE exams SET status = ? WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, examId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Delete exam
     * @param examId Exam ID
     * @return true if delete successful, false otherwise
     */
    public static boolean deleteExam(int examId) {
        String query = "DELETE FROM exams WHERE exam_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Exam object
     */
    private static Exam mapResultSetToExam(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setExamId(rs.getInt("exam_id"));
        exam.setExamName(rs.getString("exam_name"));
        exam.setSubjectId(rs.getInt("subject_id"));
        exam.setTotalQuestions(rs.getInt("total_questions"));
        exam.setTotalMarks(rs.getInt("total_marks"));
        exam.setDurationMinutes(rs.getInt("duration_minutes"));
        exam.setPassingMarks(rs.getInt("passing_marks"));
        exam.setExamDate(rs.getDate("exam_date"));
        exam.setStartTime(rs.getString("start_time"));
        exam.setEndTime(rs.getString("end_time"));
        exam.setStatus(rs.getString("status"));
        exam.setInstructions(rs.getString("instructions"));
        exam.setShuffleQuestions(rs.getBoolean("shuffle_questions"));
        exam.setShowResultsImmediately(rs.getBoolean("show_results_immediately"));
        
        return exam;
    }
}
