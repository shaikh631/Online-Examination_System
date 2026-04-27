package com.oes.dao;

import com.oes.utils.DatabaseConnection;
import com.oes.utils.Question;
import com.oes.utils.QuestionOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Question DAO Class
 * Handles all database operations for questions
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class QuestionDAO {
    
    /**
     * Add a question to an exam
     * @param question Question object
     * @return Question ID if created, -1 if failed
     */
    public static int addQuestion(Question question) {
        String query = "INSERT INTO questions (exam_id, subject_id, question_text, question_type, marks, difficulty_level, image_url) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, PreparedStatement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, question.getExamId());
            pstmt.setInt(2, question.getSubjectId());
            pstmt.setString(3, question.getQuestionText());
            pstmt.setString(4, question.getQuestionType());
            pstmt.setInt(5, question.getMarks());
            pstmt.setString(6, question.getDifficultyLevel());
            pstmt.setString(7, question.getImageUrl());
            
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
     * Add option to a question
     * @param questionId Question ID
     * @param option QuestionOption object
     * @return true if successful, false otherwise
     */
    public static boolean addOption(int questionId, QuestionOption option) {
        String query = "INSERT INTO question_options (question_id, option_text, option_letter, is_correct) " +
                       "VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, questionId);
            pstmt.setString(2, option.getOptionText());
            pstmt.setString(3, String.valueOf(option.getOptionLetter()));
            pstmt.setBoolean(4, option.isCorrect());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Get question by ID with all options
     * @param questionId Question ID
     * @return Question object if found, null otherwise
     */
    public static Question getQuestionById(int questionId) {
        String query = "SELECT * FROM questions WHERE question_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Question question = mapResultSetToQuestion(rs);
                
                // Get options for this question
                List<QuestionOption> options = getOptionsForQuestion(questionId);
                question.setOptions(options);
                
                return question;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get all questions for an exam
     * @param examId Exam ID
     * @return List of questions for the exam
     */
    public static List<Question> getQuestionsForExam(int examId) {
        String query = "SELECT * FROM questions WHERE exam_id = ? ORDER BY question_id";
        List<Question> questions = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, examId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Question question = mapResultSetToQuestion(rs);
                
                // Get options for this question
                List<QuestionOption> options = getOptionsForQuestion(question.getQuestionId());
                question.setOptions(options);
                
                questions.add(question);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return questions;
    }
    
    /**
     * Get options for a question
     * @param questionId Question ID
     * @return List of options
     */
    public static List<QuestionOption> getOptionsForQuestion(int questionId) {
        String query = "SELECT * FROM question_options WHERE question_id = ? ORDER BY option_letter";
        List<QuestionOption> options = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                QuestionOption option = new QuestionOption();
                option.setOptionId(rs.getInt("option_id"));
                option.setQuestionId(rs.getInt("question_id"));
                option.setOptionText(rs.getString("option_text"));
                option.setOptionLetter(rs.getString("option_letter").charAt(0));
                option.setCorrect(rs.getBoolean("is_correct"));
                
                options.add(option);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return options;
    }
    
    /**
     * Delete question and its options
     * @param questionId Question ID
     * @return true if delete successful, false otherwise
     */
    public static boolean deleteQuestion(int questionId) {
        String query = "DELETE FROM questions WHERE question_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, questionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Update question
     * @param question Question object with updated values
     * @return true if update successful, false otherwise
     */
    public static boolean updateQuestion(Question question) {
        String query = "UPDATE questions SET question_text = ?, marks = ?, difficulty_level = ? WHERE question_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, question.getQuestionText());
            pstmt.setInt(2, question.getMarks());
            pstmt.setString(3, question.getDifficultyLevel());
            pstmt.setInt(4, question.getQuestionId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Helper method to map ResultSet to Question object
     */
    private static Question mapResultSetToQuestion(ResultSet rs) throws SQLException {
        Question question = new Question();
        question.setQuestionId(rs.getInt("question_id"));
        question.setExamId(rs.getInt("exam_id"));
        question.setSubjectId(rs.getInt("subject_id"));
        question.setQuestionText(rs.getString("question_text"));
        question.setQuestionType(rs.getString("question_type"));
        question.setMarks(rs.getInt("marks"));
        question.setDifficultyLevel(rs.getString("difficulty_level"));
        question.setImageUrl(rs.getString("image_url"));
        
        return question;
    }
}
