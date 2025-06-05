package com.quest.etna.controller;

import com.quest.etna.dto.ClassroomDto;
import com.quest.etna.model.User;
import com.quest.etna.service.ClassroomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/classroom")
public class ClassroomController {

  @Autowired
  private ClassroomService classroomService;

  @GetMapping
  public ResponseEntity<List<ClassroomDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<ClassroomDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<ClassroomDto> create(@RequestBody ClassroomDto classroomDto, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(classroomService.create(classroomDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<ClassroomDto> update(@PathVariable int id, @RequestBody ClassroomDto classroomDto,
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
  public ResponseEntity<List<ClassroomDto>> getByEstablishment(@PathVariable int establishmentId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getByEstablishment(establishmentId, user));
  }

  @GetMapping("/teacher/{teacherId}")
  public ResponseEntity<List<ClassroomDto>> getByMainTeacher(@PathVariable int teacherId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.getByMainTeacher(teacherId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<ClassroomDto>> searchByName(@RequestParam String name, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(classroomService.searchByName(name, user));
  }
}