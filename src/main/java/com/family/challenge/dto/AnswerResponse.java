package com.family.challenge.dto;

public class AnswerResponse {

    private Long id;
    private String text;
    private Long userId;
    private String username;
    private Long promptId;

    public AnswerResponse() {
    }

    public AnswerResponse(Long id, String text, Long userId, String username, Long promptId) {
        this.id = id;
        this.text = text;
        this.userId = userId;
        this.username = username;
        this.promptId = promptId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getPromptId() {
        return promptId;
    }

    public void setPromptId(Long promptId) {
        this.promptId = promptId;
    }
}
