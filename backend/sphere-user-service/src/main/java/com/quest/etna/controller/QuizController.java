package com.quest.etna.controller;

import com.quest.etna.dto.QuizRequestDto;
import com.quest.etna.dto.QuizResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.service.QuizService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/quiz")
public class QuizController {

  @Autowired
  private QuizService quizService;

  @GetMapping
  public ResponseEntity<List<QuizResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<QuizResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<QuizResponseDto> create(@RequestBody QuizRequestDto quizDto, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(quizService.create(quizDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<QuizResponseDto> update(@PathVariable int id, @RequestBody QuizRequestDto quizDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.update(id, quizDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    quizService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/chapter/{chapterId}")
  public ResponseEntity<List<QuizResponseDto>> getByChapter(@PathVariable int chapterId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.getByChapter(chapterId, user));
  }

  @GetMapping("/creator/{creatorId}")
  public ResponseEntity<List<QuizResponseDto>> getByCreator(@PathVariable int creatorId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.getByCreator(creatorId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<QuizResponseDto>> searchByTitle(@RequestParam String title,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(quizService.searchByTitle(title, user));
  }
}