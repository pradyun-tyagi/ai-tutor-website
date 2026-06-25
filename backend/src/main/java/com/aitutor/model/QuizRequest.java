package com.aitutor.model;

import jakarta.validation.constraints.NotBlank;

public class QuizRequest {

    @NotBlank
    private String topic;

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }
}
