package com.quest.etna.controller;

import com.quest.etna.dto.QuizQuestionDto;
import com.quest.etna.model.User;
import com.quest.etna.service.QuizQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz-question")
public class QuizQuestionController {

  @Autowired
  private QuizQuestionService quizQuestionService;

  @GetMapping
  public ResponseEntity<List<QuizQuestionDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizQuestionService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<QuizQuestionDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizQuestionService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<QuizQuestionDto> create(@RequestBody QuizQuestionDto questionDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(quizQuestionService.create(questionDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<QuizQuestionDto> update(@PathVariable int id, @RequestBody QuizQuestionDto questionDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizQuestionService.update(id, questionDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    quizQuestionService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/quiz/{quizId}")
  public ResponseEntity<List<QuizQuestionDto>> getByQuiz(@PathVariable int quizId, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizQuestionService.getByQuiz(quizId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<QuizQuestionDto>> searchByStatement(@RequestParam String statement,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizQuestionService.searchByStatement(statement, user));
  }
}