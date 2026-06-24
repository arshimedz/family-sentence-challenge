package com.family.challenge.dto;

import java.time.LocalDateTime;

public class PromptResponse {

    private Long id;
    private String question;
    private LocalDateTime createdAt;
    private String createdBy;

    public PromptResponse() {}

    public PromptResponse(Long id, String question, LocalDateTime createdAt, String createdBy) {
        this.id = id;
        this.question = question;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}