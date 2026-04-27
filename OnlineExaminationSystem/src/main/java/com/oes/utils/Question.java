package com.oes.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Question Model Class
 * Represents a question in an exam
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class Question {
    private int questionId;
    private int examId;
    private int subjectId;
    private String questionText;
    private String questionType; // MCQ, True/False
    private int marks;
    private String difficultyLevel; // Easy, Medium, Hard
    private String imageUrl;
    private List<QuestionOption> options;
    
    // Constructors
    public Question() {
        this.options = new ArrayList<>();
    }
    
    public Question(String questionText, String questionType, int marks) {
        this.questionText = questionText;
        this.questionType = questionType;
        this.marks = marks;
        this.options = new ArrayList<>();
    }
    
    // Getters and Setters
    public int getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }
    
    public int getExamId() {
        return examId;
    }
    
    public void setExamId(int examId) {
        this.examId = examId;
    }
    
    public int getSubjectId() {
        return subjectId;
    }
    
    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }
    
    public String getQuestionText() {
        return questionText;
    }
    
    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }
    
    public String getQuestionType() {
        return questionType;
    }
    
    public void setQuestionType(String questionType) {
        this.questionType = questionType;
    }
    
    public int getMarks() {
        return marks;
    }
    
    public void setMarks(int marks) {
        this.marks = marks;
    }
    
    public String getDifficultyLevel() {
        return difficultyLevel;
    }
    
    public void setDifficultyLevel(String difficultyLevel) {
        this.difficultyLevel = difficultyLevel;
    }
    
    public String getImageUrl() {
        return imageUrl;
    }
    
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
    
    public List<QuestionOption> getOptions() {
        return options;
    }
    
    public void setOptions(List<QuestionOption> options) {
        this.options = options;
    }
    
    public void addOption(QuestionOption option) {
        this.options.add(option);
    }
    
    public QuestionOption getCorrectOption() {
        for (QuestionOption option : options) {
            if (option.isCorrect()) {
                return option;
            }
        }
        return null;
    }
}
