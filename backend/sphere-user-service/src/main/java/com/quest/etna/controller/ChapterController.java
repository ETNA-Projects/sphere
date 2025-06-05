package com.quest.etna.controller;

import com.quest.etna.dto.ChapterDto;
import com.quest.etna.model.User;
import com.quest.etna.service.ChapterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/chapter")
public class ChapterController {

  @Autowired
  private ChapterService chapterService;

  @GetMapping
  public ResponseEntity<List<ChapterDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ChapterDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<ChapterDto> create(@RequestBody ChapterDto chapterDto, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(chapterService.create(chapterDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ChapterDto> update(@PathVariable int id, @RequestBody ChapterDto chapterDto,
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
  public ResponseEntity<List<ChapterDto>> getByCourse(@PathVariable int courseId, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.getByCourse(courseId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<ChapterDto>> searchByName(@RequestParam String name, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(chapterService.searchByName(name, user));
  }
}