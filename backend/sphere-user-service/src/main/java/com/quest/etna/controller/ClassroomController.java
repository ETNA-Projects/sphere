package com.quest.etna.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.quest.etna.dto.ClassroomRequestDto;
import com.quest.etna.dto.ClassroomResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.service.ClassroomService;

@RestController
@RequestMapping("/classroom")
public class ClassroomController {

  @Autowired
  private ClassroomService classroomService;

  @GetMapping
  public ResponseEntity<List<ClassroomResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ClassroomResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getById(id, user));
  }

  @GetMapping("/my-classrooms")
  public ResponseEntity<List<ClassroomResponseDto>> getMyClassrooms(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getMyClassrooms(user));
  }

  @PostMapping
  public ResponseEntity<ClassroomResponseDto> create(@RequestBody ClassroomRequestDto classroomDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(classroomService.create(classroomDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ClassroomResponseDto> update(@PathVariable int id,
      @RequestBody ClassroomRequestDto classroomDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.update(id, classroomDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    classroomService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/establishment/{establishmentId}")
  public ResponseEntity<List<ClassroomResponseDto>> getByEstablishment(@PathVariable int establishmentId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getByEstablishment(establishmentId, user));
  }

  @GetMapping("/teacher/{teacherId}")
  public ResponseEntity<List<ClassroomResponseDto>> getByMainTeacher(@PathVariable int teacherId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getByMainTeacher(teacherId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<ClassroomResponseDto>> searchByName(@RequestParam String name,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.searchByName(name, user));
  }
}