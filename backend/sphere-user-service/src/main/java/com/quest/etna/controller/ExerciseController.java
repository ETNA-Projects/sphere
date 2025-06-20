package com.quest.etna.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.quest.etna.dto.ExerciseRequestDto;
import com.quest.etna.dto.ExerciseResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.service.ExerciseService;

@RestController
@RequestMapping("/exercise")
public class ExerciseController {

  @Autowired
  private ExerciseService exerciseService;

  @GetMapping
  public ResponseEntity<List<ExerciseResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ExerciseResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<ExerciseResponseDto> create(@RequestBody ExerciseRequestDto exerciseDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.create(exerciseDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ExerciseResponseDto> update(@PathVariable int id, @RequestBody ExerciseRequestDto exerciseDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.update(id, exerciseDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    exerciseService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/chapter/{chapterId}")
  public ResponseEntity<List<ExerciseResponseDto>> getByChapter(@PathVariable int chapterId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.getByChapter(chapterId, user));
  }

  @GetMapping("/creator/{creatorId}")
  public ResponseEntity<List<ExerciseResponseDto>> getByCreator(@PathVariable int creatorId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.getByCreator(creatorId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<ExerciseResponseDto>> searchByTitle(@RequestParam String title,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(exerciseService.searchByTitle(title, user));
  }
}