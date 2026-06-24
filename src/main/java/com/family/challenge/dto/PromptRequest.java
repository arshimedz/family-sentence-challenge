package com.family.challenge.dto;

public class PromptRequest {

    private String question;
    private Long userId;

    public PromptRequest() {}

    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}