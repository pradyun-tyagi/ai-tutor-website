package com.aitutor.model;

public class TutorResponse {

    private String topic;
    private String lesson;
    private String summary;

    public TutorResponse() {
    }

    public TutorResponse(String topic, String lesson, String summary) {
        this.topic = topic;
        this.lesson = lesson;
        this.summary = summary;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getLesson() {
        return lesson;
    }

    public void setLesson(String lesson) {
        this.lesson = lesson;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }
}
