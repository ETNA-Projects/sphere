package com.quest.etna.controller;

import com.quest.etna.dto.CourseRequestDto;
import com.quest.etna.dto.CourseResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/course")
public class CourseController {

  @Autowired
  private CourseService courseService;

  @GetMapping
  public ResponseEntity<List<CourseResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<CourseResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<CourseResponseDto> create(@RequestBody CourseRequestDto courseDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(courseService.create(courseDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<CourseResponseDto> update(@PathVariable int id, @RequestBody CourseRequestDto courseDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.update(id, courseDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    courseService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/classroom/{classroomId}")
  public ResponseEntity<List<CourseResponseDto>> getByClassroom(@PathVariable int classroomId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.getByClassroom(classroomId, user));
  }

  @GetMapping("/creator/{creatorId}")
  public ResponseEntity<List<CourseResponseDto>> getByCreator(@PathVariable int creatorId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.getByCreator(creatorId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<CourseResponseDto>> searchByName(@RequestParam String name,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(courseService.searchByName(name, user));
  }
}