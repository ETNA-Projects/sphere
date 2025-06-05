package com.quest.etna.controller;

import com.quest.etna.dto.QuizAnswerDto;
import com.quest.etna.model.User;
import com.quest.etna.service.QuizAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz-answer")
public class QuizAnswerController {

  @Autowired
  private QuizAnswerService quizAnswerService;

  @GetMapping
  public ResponseEntity<List<QuizAnswerDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<QuizAnswerDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<QuizAnswerDto> create(@RequestBody QuizAnswerDto answerDto, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(quizAnswerService.create(answerDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<QuizAnswerDto> update(@PathVariable int id, @RequestBody QuizAnswerDto answerDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.update(id, answerDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    quizAnswerService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/question/{questionId}")
  public ResponseEntity<List<QuizAnswerDto>> getByQuestion(@PathVariable int questionId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.getByQuestion(questionId, user));
  }

  @GetMapping("/correct/{correct}")
  public ResponseEntity<List<QuizAnswerDto>> getByCorrect(@PathVariable boolean correct,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.getByCorrect(correct, user));
  }

  @GetMapping("/question/{questionId}/correct/{correct}")
  public ResponseEntity<List<QuizAnswerDto>> getByQuestionAndCorrect(@PathVariable int questionId,
      @PathVariable boolean correct, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizAnswerService.getByQuestionAndCorrect(questionId, correct, user));
  }
}