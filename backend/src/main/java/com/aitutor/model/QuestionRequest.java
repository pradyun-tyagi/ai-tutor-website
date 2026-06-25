package com.aitutor.model;

import jakarta.validation.constraints.NotBlank;

public class QuestionRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String question;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}
