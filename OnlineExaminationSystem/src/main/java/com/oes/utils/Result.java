package com.oes.utils;

import java.util.Date;

/**
 * Result Model Class
 * Represents exam result of a student
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class Result {
    private int resultId;
    private int registrationId;
    private int examId;
    private int userId;
    private int totalQuestions;
    private int attemptedQuestions;
    private int correctAnswers;
    private int incorrectAnswers;
    private int unanswered;
    private int obtainedMarks;
    private int totalMarks;
    private double percentage;
    private int passingMarks;
    private String status; // Pass or Fail
    private Date generatedAt;
    
    // Constructors
    public Result() {
    }
    
    public Result(int examId, int userId, int totalQuestions, int attemptedQuestions, 
                  int correctAnswers, int incorrectAnswers, int unanswered, 
                  int obtainedMarks, int totalMarks, int passingMarks) {
        this.examId = examId;
        this.userId = userId;
        this.totalQuestions = totalQuestions;
        this.attemptedQuestions = attemptedQuestions;
        this.correctAnswers = correctAnswers;
        this.incorrectAnswers = incorrectAnswers;
        this.unanswered = unanswered;
        this.obtainedMarks = obtainedMarks;
        this.totalMarks = totalMarks;
        this.passingMarks = passingMarks;
        this.percentage = totalMarks > 0 ? (double) obtainedMarks / totalMarks * 100 : 0.0;
        this.status = obtainedMarks >= passingMarks ? "Pass" : "Fail";
    }
    
    // Getters and Setters
    public int getResultId() {
        return resultId;
    }
    
    public void setResultId(int resultId) {
        this.resultId = resultId;
    }
    
    public int getRegistrationId() {
        return registrationId;
    }
    
    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }
    
    public int getExamId() {
        return examId;
    }
    
    public void setExamId(int examId) {
        this.examId = examId;
    }
    
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public int getAttemptedQuestions() {
        return attemptedQuestions;
    }
    
    public void setAttemptedQuestions(int attemptedQuestions) {
        this.attemptedQuestions = attemptedQuestions;
    }
    
    public int getCorrectAnswers() {
        return correctAnswers;
    }
    
    public void setCorrectAnswers(int correctAnswers) {
        this.correctAnswers = correctAnswers;
    }
    
    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }
    
    public void setIncorrectAnswers(int incorrectAnswers) {
        this.incorrectAnswers = incorrectAnswers;
    }
    
    public int getUnanswered() {
        return unanswered;
    }
    
    public void setUnanswered(int unanswered) {
        this.unanswered = unanswered;
    }
    
    public int getObtainedMarks() {
        return obtainedMarks;
    }
    
    public void setObtainedMarks(int obtainedMarks) {
        this.obtainedMarks = obtainedMarks;
    }
    
    public int getTotalMarks() {
        return totalMarks;
    }
    
    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }
    
    public double getPercentage() {
        return percentage;
    }
    
    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }
    
    public int getPassingMarks() {
        return passingMarks;
    }
    
    public void setPassingMarks(int passingMarks) {
        this.passingMarks = passingMarks;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public Date getGeneratedAt() {
        return generatedAt;
    }
    
    public void setGeneratedAt(Date generatedAt) {
        this.generatedAt = generatedAt;
    }
}
