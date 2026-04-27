package com.oes.dao;

import com.oes.utils.DatabaseConnection;
import com.oes.utils.User;
import com.oes.utils.PasswordUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * User DAO Class
 * Handles all database operations for users
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class UserDAO {
    
    /**
     * Register a new user (student)
     * @param user User object to register
     * @param password Plain text password
     * @return true if registration successful, false otherwise
     */
    public static boolean registerUser(User user, String password) {
        String query = "INSERT INTO users (username, password, email, full_name, phone, gender, enrollment_number, branch, semester, status) " +
                       "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'Active')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, user.getUsername());
            pstmt.setString(2, PasswordUtils.hashPassword(password));
            pstmt.setString(3, user.getEmail());
            pstmt.setString(4, user.getFullName());
            pstmt.setString(5, null);  // phone (optional)
            pstmt.setString(6, null);  // gender (optional)
            pstmt.setString(7, user.getEnrollmentNumber());
            pstmt.setString(8, user.getBranch());
            pstmt.setInt(9, user.getSemester());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Authenticate user with username and password
     * @param username Username
     * @param password Plain text password
     * @param userType Type of user (Student or Admin)
     * @return User object if authentication successful, null otherwise
     */
    public static User authenticateUser(String username, String password, String userType) {
        String query = "";
        
        if ("Admin".equals(userType)) {
            query = "SELECT * FROM admin WHERE username = ?";
        } else {
            query = "SELECT * FROM users WHERE username = ? AND status = 'Active'";
        }
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                
                if (PasswordUtils.verifyPassword(password, storedPassword)) {
                    User user = new User();
                    // Each table has a different PK column name — read the correct one
                    if ("Admin".equals(userType)) {
                        user.setUserId(rs.getInt("admin_id"));
                    } else {
                        user.setUserId(rs.getInt("user_id"));
                    }
                    user.setUsername(rs.getString("username"));
                    user.setEmail(rs.getString("email"));
                    user.setFullName(rs.getString("full_name"));
                    user.setUserType(userType);
                    
                    if ("Student".equals(userType)) {
                        user.setEnrollmentNumber(rs.getString("enrollment_number"));
                        user.setBranch(rs.getString("branch"));
                        user.setSemester(rs.getInt("semester"));
                        user.setStatus(rs.getString("status"));
                    }
                    
                    return user;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Get user by ID
     * @param userId User ID
     * @return User object if found, null otherwise
     */
    public static User getUserById(int userId) {
        String query = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setEnrollmentNumber(rs.getString("enrollment_number"));
                user.setBranch(rs.getString("branch"));
                user.setSemester(rs.getInt("semester"));
                user.setStatus(rs.getString("status"));
                user.setUserType("Student");
                
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Check if username already exists
     * @param username Username to check
     * @return true if username exists, false otherwise
     */
    public static boolean usernameExists(String username) {
        String query = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    /**
     * Get all students
     * @return List of all students
     */
    public static List<User> getAllStudents() {
        String query = "SELECT * FROM users";
        List<User> students = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setFullName(rs.getString("full_name"));
                user.setEnrollmentNumber(rs.getString("enrollment_number"));
                user.setBranch(rs.getString("branch"));
                user.setSemester(rs.getInt("semester"));
                user.setStatus(rs.getString("status"));
                
                students.add(user);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return students;
    }
    
    /**
     * Update user status
     * @param userId User ID
     * @param status New status
     * @return true if update successful, false otherwise
     */
    public static boolean updateUserStatus(int userId, String status) {
        String query = "UPDATE users SET status = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
