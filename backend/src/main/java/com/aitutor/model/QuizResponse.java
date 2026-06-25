package com.aitutor.model;

public class QuizResponse {

    private String topic;
    private String quizText;
    private String instructions;

    public QuizResponse() {
    }

    public QuizResponse(String topic, String quizText, String instructions) {
        this.topic = topic;
        this.quizText = quizText;
        this.instructions = instructions;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getQuizText() {
        return quizText;
    }

    public void setQuizText(String quizText) {
        this.quizText = quizText;
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }
}
