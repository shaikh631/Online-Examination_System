package com.oes.dao;

import com.oes.utils.DatabaseConnection;
import com.oes.utils.Subject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {
    
    public static List<Subject> getAllSubjects() {
        String query = "SELECT * FROM subjects ORDER BY subject_name ASC";
        List<Subject> subjects = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Subject subject = new Subject();
                subject.setSubjectId(rs.getInt("subject_id"));
                subject.setSubjectCode(rs.getString("subject_code"));
                subject.setSubjectName(rs.getString("subject_name"));
                subject.setDescription(rs.getString("description"));
                subject.setCredits(rs.getInt("credits"));
                subject.setTotalQuestions(rs.getInt("total_questions"));
                subjects.add(subject);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return subjects;
    }
}
