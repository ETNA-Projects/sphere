package com.quest.etna.controller;

import com.quest.etna.service.QuizGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/quiz")
public class QuizGenerationController {

    @Autowired
    private QuizGenerationService quizGenerationService;

    @PostMapping
    public ResponseEntity<Map<String, Object>> generateQuiz(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", defaultValue = "fr") String language
    ) throws IOException {
        Map<String, Object> quizJson = quizGenerationService.generateQuiz(file, language);
        return ResponseEntity.ok(quizJson);
    }
} 