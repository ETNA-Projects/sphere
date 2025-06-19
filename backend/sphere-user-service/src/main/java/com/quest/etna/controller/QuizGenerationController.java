package com.quest.etna.controller;

import com.quest.etna.model.User;
import com.quest.etna.model.Quiz;
import com.quest.etna.service.QuizGenerationService;
import com.quest.etna.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/quiz")
public class QuizGenerationController {

    @Autowired
    private QuizGenerationService quizGenerationService;

    @Autowired
    private QuizService quizService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> generateQuiz(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", defaultValue = "fr") String language,
            Authentication authentication
    ) throws IOException {
        User user = (User) authentication.getPrincipal();
        Map<String, Object> quizJson = quizGenerationService.generateQuiz(file, language, user);
        return ResponseEntity.ok(quizJson);
    }

    @GetMapping("/{id}")
    public ResponseEntity<String> getQuizJsonById(@PathVariable int id, Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        Quiz quiz = quizService.getQuizEntityById(id, user);
        return ResponseEntity.ok(quiz.getContentData());
    }
} 