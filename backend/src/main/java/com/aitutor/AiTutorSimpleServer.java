package com.aitutor;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URL;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiTutorSimpleServer {
    private static final int PORT = 8080;
    private static final String GEMINI_API_KEY = System.getenv("GEMINI_API_KEY");
    private static final String GEMINI_API_URL_TEMPLATE = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=%s";

    public static void main(String[] args) throws Exception {
        if (GEMINI_API_KEY == null || GEMINI_API_KEY.isBlank()) {
            System.err.println("Error: GEMINI_API_KEY environment variable is not set. Set this secret before running the server.");
            System.exit(1);
        }

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);
        
        server.createContext("/api/tutor/lesson", new LessonHandler());
        server.createContext("/api/tutor/quiz", new QuizHandler());
        server.createContext("/api/tutor/question", new QuestionHandler());
        server.createContext("/api/tutor/progress", new ProgressHandler());
        
        server.setExecutor(null);
        server.start();
        System.out.println("AI Tutor Backend running on http://localhost:" + PORT);
    }

    static class LessonHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String topic = "AI basics";
                if (query != null) {
                    Pattern pattern = Pattern.compile("topic=([^&]*)");
                    Matcher matcher = pattern.matcher(query);
                    if (matcher.find()) {
                        topic = java.net.URLDecoder.decode(matcher.group(1), StandardCharsets.UTF_8);
                    }
                }
                
                String prompt = "Create a brief, learner-friendly lesson overview for: " + topic + ". " +
                        "Format: Start with a 2-3 sentence overview explaining what " + topic + " is. " +
                        "Then list 3-4 key concepts. Keep the total response under 300 words. " +
                        "Make it easy to understand for beginners.";
                String lesson = callGeminiAPI(prompt);
                
                String response = "{\"topic\":\"" + escapeJson(topic) + "\",\"lesson\":\"" + escapeJson(lesson) + "\",\"instruction\":\"Review the lesson above and then take the quiz.\"}";
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    static class QuizHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String topic = extractJsonValue(body, "topic", "AI basics");
                
                String prompt = "Generate exactly 3 important quiz questions about " + topic + ". " +
                        "Format each question as 'Q1. [Question]', 'Q2. [Question]', 'Q3. [Question]'. " +
                        "Focus on key concepts and main ideas. Make them test understanding of core concepts.";
                String quizText = callGeminiAPI(prompt);
                
                String response = "{\"topic\":\"" + escapeJson(topic) + "\",\"quizText\":\"" + escapeJson(quizText) + "\",\"instruction\":\"Answer the questions below based on the lesson overview.\"}";
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    static class QuestionHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("POST".equals(exchange.getRequestMethod())) {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                String userId = extractJsonValue(body, "userId", "unknown");
                String question = extractJsonValue(body, "question", "No question");
                
                String prompt = "Student asked: " + question + ". " +
                        "Provide a clear, helpful answer. Include an example if appropriate.";
                String answer = callGeminiAPI(prompt);
                
                String response = "{\"userId\":\"" + escapeJson(userId) + "\",\"question\":\"" + escapeJson(question) + "\",\"answer\":\"" + escapeJson(answer) + "\"}";
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    static class ProgressHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery();
                String userId = "student-1";
                if (query != null) {
                    Pattern pattern = Pattern.compile("userId=([^&]*)");
                    Matcher matcher = pattern.matcher(query);
                    if (matcher.find()) {
                        userId = java.net.URLDecoder.decode(matcher.group(1), StandardCharsets.UTF_8);
                    }
                }
                
                String response = "{\"userId\":\"" + escapeJson(userId) + "\",\"progress\":42,\"currentTopic\":\"Introduction to AI tutoring\",\"completedLessons\":3,\"score\":78,\"badge\":\"Getting Started\"}";
                sendJsonResponse(exchange, 200, response);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            }
        }
    }

    static String callGeminiAPI(String prompt) {
        try {
            String requestBody = "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJsonForAPI(prompt) + "\"}]}]}";
            
            String geminiApiUrl = String.format(GEMINI_API_URL_TEMPLATE, GEMINI_API_KEY);
            URL url = new URL(geminiApiUrl);
            URLConnection connection = url.openConnection();
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(30000);
            
            try (OutputStream os = connection.getOutputStream()) {
                os.write(requestBody.getBytes(StandardCharsets.UTF_8));
            }
            
            StringBuilder responseContent = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    responseContent.append(line);
                }
            } catch (IOException e) {
                // Try to read error stream
                try (BufferedReader reader = new BufferedReader(
                        new InputStreamReader(((java.net.HttpURLConnection) connection).getErrorStream(), StandardCharsets.UTF_8))) {
                    String line;
                    StringBuilder errorContent = new StringBuilder();
                    while ((line = reader.readLine()) != null) {
                        errorContent.append(line);
                    }
                    System.err.println("Gemini API Error Response: " + errorContent.toString());
                }
                throw e;
            }
            
            String response = responseContent.toString();
            return extractGeminiResponse(response);
        } catch (Exception e) {
            System.err.println("Error calling Gemini API: " + e.getMessage());
            e.printStackTrace();
            return "Unable to generate content at this time. Please try again later.";
        }
    }

    static String extractGeminiResponse(String jsonResponse) {
        try {
            Pattern pattern = Pattern.compile("\"text\"\\s*:\\s*\"([^\"]*)\"");
            Matcher matcher = pattern.matcher(jsonResponse);
            if (matcher.find()) {
                String text = matcher.group(1);
                return unescapeJson(text);
            }
        } catch (Exception e) {
            System.err.println("Error parsing Gemini response: " + e.getMessage());
        }
        return "Unable to parse response.";
    }

    static void sendJsonResponse(HttpExchange exchange, int statusCode, String jsonResponse) throws IOException {
        byte[] responseBytes = jsonResponse.getBytes(StandardCharsets.UTF_8);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
        
        exchange.sendResponseHeaders(statusCode, responseBytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(responseBytes);
        os.close();
    }
    
    static String extractJsonValue(String json, String key, String defaultValue) {
        Pattern pattern = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"");
        Matcher matcher = pattern.matcher(json);
        return matcher.find() ? matcher.group(1) : defaultValue;
    }
    
    static String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
    
    static String escapeJsonForAPI(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", " ")
                  .replace("\r", " ");
    }
    
    static String unescapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\n", "\n")
                  .replace("\\r", "\r")
                  .replace("\\t", "\t")
                  .replace("\\\"", "\"")
                  .replace("\\\\", "\\");
    }
}


