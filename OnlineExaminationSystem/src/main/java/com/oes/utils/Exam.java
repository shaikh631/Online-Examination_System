package com.oes.utils;

import java.util.Date;

/**
 * Exam Model Class
 * Represents an exam in the system
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class Exam {
    private int examId;
    private String examName;
    private int subjectId;
    private int totalQuestions;
    private int totalMarks;
    private int durationMinutes;
    private int passingMarks;
    private Date examDate;
    private String startTime;
    private String endTime;
    private String status; // Draft, Published, Closed, Ongoing
    private String instructions;
    private boolean shuffleQuestions;
    private boolean showResultsImmediately;
    
    // Constructors
    public Exam() {
    }
    
    public Exam(String examName, int subjectId, int totalQuestions, int totalMarks, int durationMinutes, int passingMarks) {
        this.examName = examName;
        this.subjectId = subjectId;
        this.totalQuestions = totalQuestions;
        this.totalMarks = totalMarks;
        this.durationMinutes = durationMinutes;
        this.passingMarks = passingMarks;
    }
    
    // Getters and Setters
    public int getExamId() {
        return examId;
    }
    
    public void setExamId(int examId) {
        this.examId = examId;
    }
    
    public String getExamName() {
        return examName;
    }
    
    public void setExamName(String examName) {
        this.examName = examName;
    }
    
    public int getSubjectId() {
        return subjectId;
    }
    
    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }
    
    public int getTotalQuestions() {
        return totalQuestions;
    }
    
    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    
    public int getTotalMarks() {
        return totalMarks;
    }
    
    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }
    
    public int getDurationMinutes() {
        return durationMinutes;
    }
    
    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
    
    public int getPassingMarks() {
        return passingMarks;
    }
    
    public void setPassingMarks(int passingMarks) {
        this.passingMarks = passingMarks;
    }
    
    public Date getExamDate() {
        return examDate;
    }
    
    public void setExamDate(Date examDate) {
        this.examDate = examDate;
    }
    
    public String getStartTime() {
        return startTime;
    }
    
    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }
    
    public String getEndTime() {
        return endTime;
    }
    
    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getInstructions() {
        return instructions;
    }
    
    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
    
    public boolean isShuffleQuestions() {
        return shuffleQuestions;
    }
    
    public void setShuffleQuestions(boolean shuffleQuestions) {
        this.shuffleQuestions = shuffleQuestions;
    }
    
    public boolean isShowResultsImmediately() {
        return showResultsImmediately;
    }
    
    public void setShowResultsImmediately(boolean showResultsImmediately) {
        this.showResultsImmediately = showResultsImmediately;
    }
}
