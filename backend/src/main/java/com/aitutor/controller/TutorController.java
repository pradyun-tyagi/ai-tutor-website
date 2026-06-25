package com.aitutor.controller;

import com.aitutor.model.QuestionRequest;
import com.aitutor.model.QuestionResponse;
import com.aitutor.model.QuizRequest;
import com.aitutor.model.QuizResponse;
import com.aitutor.model.TutorResponse;
import com.aitutor.model.UserProgress;
import com.aitutor.service.TutorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutor")
public class TutorController {

    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping("/lesson")
    public ResponseEntity<TutorResponse> getLesson(@RequestParam String topic) {
        return ResponseEntity.ok(tutorService.generateLesson(topic));
    }

    @PostMapping("/quiz")
    public ResponseEntity<QuizResponse> generateQuiz(@Valid @RequestBody QuizRequest request) {
        return ResponseEntity.ok(tutorService.generateQuiz(request));
    }

    @PostMapping("/question")
    public ResponseEntity<QuestionResponse> askQuestion(@Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(tutorService.answerQuestion(request));
    }

    @GetMapping("/progress")
    public ResponseEntity<UserProgress> getProgress(@RequestParam String userId) {
        return ResponseEntity.ok(tutorService.getProgress(userId));
    }
}
