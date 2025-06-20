package com.quest.etna.controller;

import java.util.List;

import com.quest.etna.dto.ChapterRequestDto;
import com.quest.etna.dto.ChapterResponseDto;
import com.quest.etna.model.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.quest.etna.service.ChapterService;

@RestController
@RequestMapping("/chapter")
public class ChapterController {

  @Autowired
  private ChapterService chapterService;

  @GetMapping
  public ResponseEntity<List<ChapterResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ChapterResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<ChapterResponseDto> create(@RequestBody ChapterRequestDto chapterDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(chapterService.create(chapterDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ChapterResponseDto> update(@PathVariable int id, @RequestBody ChapterRequestDto chapterDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.update(id, chapterDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    chapterService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/course/{courseId}")
  public ResponseEntity<List<ChapterResponseDto>> getByCourse(@PathVariable int courseId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getByCourse(courseId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<ChapterResponseDto>> searchByName(@RequestParam String name,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.searchByName(name, user));
  }
}