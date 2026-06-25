package com.aitutor.service;

import com.aitutor.model.QuestionRequest;
import com.aitutor.model.QuestionResponse;
import com.aitutor.model.QuizRequest;
import com.aitutor.model.QuizResponse;
import com.aitutor.model.TutorResponse;
import com.aitutor.model.UserProgress;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class TutorService {

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${gemini.api.url}")
    private String apiUrl;

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.model}")
    private String model;

    public TutorResponse generateLesson(String topic) {
        String prompt = "Create a brief, learner-friendly lesson overview for: " + topic + ". " +
                "Format: Start with a 2-3 sentence overview explaining what " + topic + " is. " +
                "Then list 3-4 key concepts. Keep the total response under 300 words. " +
                "Make it easy to understand for beginners.";
        String lesson = callAiService(prompt);
        return new TutorResponse(topic, lesson, "Review the lesson above and then take the quiz.");
    }

    public QuizResponse generateQuiz(QuizRequest request) {
        String prompt = "Based on this lesson overview:\n\n[LESSON CONTEXT]\n\n" +
                "Generate exactly 3 important quiz questions about " + request.getTopic() + ". " +
                "Format each question as 'Q1. [Question]', 'Q2. [Question]', 'Q3. [Question]'. " +
                "Focus on key concepts and main ideas. " +
                "These should test understanding of the overview material.";
        String quizText = callAiService(prompt);
        return new QuizResponse(request.getTopic(), quizText, "Answer the questions below based on the lesson overview.");
    }

    public QuestionResponse answerQuestion(QuestionRequest request) {
        String prompt = "Student asked: " + request.getQuestion() + ". " +
                "Provide a clear, helpful answer and include an example if appropriate.";
        String answer = callAiService(prompt);
        return new QuestionResponse(request.getUserId(), request.getQuestion(), answer);
    }

    public UserProgress getProgress(String userId) {
        UserProgress progress = new UserProgress();
        progress.setUserId(userId);
        progress.setProgress(42);
        progress.setCurrentTopic("Introduction to AI tutoring");
        progress.setCompletedLessons(3);
        progress.setScore(78);
        progress.setBadge("Getting Started");
        return progress;
    }

    private String callAiService(String prompt) {
        try {
            Map<String, Object> requestPayload = new HashMap<>();
            requestPayload.put("model", model);
            requestPayload.put("input", prompt);

            String requestBody = objectMapper.writeValueAsString(requestPayload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(apiUrl))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                    .timeout(Duration.ofSeconds(20))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return parseAiResponse(response.body());
            }
            return "AI service returned status " + response.statusCode() + ": " + response.body();
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            return "AI service unavailable. Please try again later.";
        }
    }

    private String parseAiResponse(String responseBody) throws IOException {
        JsonNode root = objectMapper.readTree(responseBody);
        if (root.has("output") && root.path("output").isArray() && root.path("output").size() > 0) {
            JsonNode firstOutput = root.path("output").get(0);
            if (firstOutput.has("content") && firstOutput.path("content").isArray()) {
                StringBuilder combined = new StringBuilder();
                for (JsonNode item : firstOutput.path("content")) {
                    if (item.has("text")) {
                        combined.append(item.path("text").asText());
                    }
                }
                if (combined.length() > 0) {
                    return combined.toString().trim();
                }
            }
        }
        if (root.has("choices") && root.path("choices").isArray() && root.path("choices").size() > 0) {
            JsonNode message = root.path("choices").get(0).path("message");
            if (message.has("content") && message.path("content").isTextual()) {
                return message.path("content").asText().trim();
            }
        }
        return root.toString();
    }
}
