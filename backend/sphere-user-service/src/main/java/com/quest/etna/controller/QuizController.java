package com.quest.etna.controller;

import com.quest.etna.dto.QuizDto;
import com.quest.etna.model.User;
import com.quest.etna.model.Quiz;
import com.quest.etna.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class QuizController {

  @Autowired
  private QuizService quizService;

  private User getUserFromAuth(Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
    }
    return (User) authentication.getPrincipal();
  }

  @GetMapping
  public ResponseEntity<List<QuizDto>> getAll(Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<QuizDto> getById(@PathVariable int id, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<QuizDto> create(@RequestBody QuizDto quizDto, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.status(HttpStatus.CREATED).body(quizService.create(quizDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<QuizDto> update(@PathVariable int id, @RequestBody QuizDto quizDto,
      Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.update(id, quizDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    quizService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/chapter/{chapterId}")
  public ResponseEntity<List<QuizDto>> getByChapter(@PathVariable int chapterId, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.getByChapter(chapterId, user));
  }

  @GetMapping("/creator/{creatorId}")
  public ResponseEntity<List<QuizDto>> getByCreator(@PathVariable int creatorId, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.getByCreator(creatorId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<QuizDto>> searchByTitle(@RequestParam String title, Authentication authentication) {
    User user = getUserFromAuth(authentication);
    return ResponseEntity.ok(quizService.searchByTitle(title, user));
  }
}