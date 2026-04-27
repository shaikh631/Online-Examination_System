package com.oes.utils;

/**
 * QuestionOption Model Class
 * Represents an option for a question
 * 
 * @author Online Examination System Team
 * @version 1.0
 */
public class QuestionOption {
    private int optionId;
    private int questionId;
    private String optionText;
    private char optionLetter; // A, B, C, D
    private boolean correct;
    
    // Constructors
    public QuestionOption() {
    }
    
    public QuestionOption(String optionText, char optionLetter, boolean correct) {
        this.optionText = optionText;
        this.optionLetter = optionLetter;
        this.correct = correct;
    }
    
    // Getters and Setters
    public int getOptionId() {
        return optionId;
    }
    
    public void setOptionId(int optionId) {
        this.optionId = optionId;
    }
    
    public int getQuestionId() {
        return questionId;
    }
    
    public void setQuestionId(int questionId) {
        this.questionId = questionId;
    }
    
    public String getOptionText() {
        return optionText;
    }
    
    public void setOptionText(String optionText) {
        this.optionText = optionText;
    }
    
    public char getOptionLetter() {
        return optionLetter;
    }
    
    public void setOptionLetter(char optionLetter) {
        this.optionLetter = optionLetter;
    }
    
    public boolean isCorrect() {
        return correct;
    }
    
    public void setCorrect(boolean correct) {
        this.correct = correct;
    }
}
