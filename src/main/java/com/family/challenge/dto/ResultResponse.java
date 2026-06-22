package com.family.challenge.dto;

public class ResultResponse {

    private Long answerId;
    private String text;
    private String username;
    private long voteCount;
    private int rank;

    public ResultResponse() {
    }

    public ResultResponse(Long answerId, String text, String username, long voteCount) {
        this.answerId = answerId;
        this.text = text;
        this.username = username;
        this.voteCount = voteCount;
    }

    public Long getAnswerId() {
        return answerId;
    }

    public void setAnswerId(Long answerId) {
        this.answerId = answerId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(long voteCount) {
        this.voteCount = voteCount;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }
}
