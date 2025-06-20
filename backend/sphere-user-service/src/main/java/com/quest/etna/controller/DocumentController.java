package com.quest.etna.controller;

import com.quest.etna.dto.DocumentRequestDto;
import com.quest.etna.dto.DocumentResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/document")
public class DocumentController {

  @Autowired
  private DocumentService documentService;

  @GetMapping
  public ResponseEntity<List<DocumentResponseDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<DocumentResponseDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<DocumentResponseDto> create(@RequestBody DocumentRequestDto documentDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(documentService.create(documentDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<DocumentResponseDto> update(@PathVariable int id, @RequestBody DocumentRequestDto documentDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.update(id, documentDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    documentService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/chapter/{chapterId}")
  public ResponseEntity<List<DocumentResponseDto>> getByChapter(@PathVariable int chapterId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.getByChapter(chapterId, user));
  }

  @GetMapping("/creator/{creatorId}")
  public ResponseEntity<List<DocumentResponseDto>> getByCreator(@PathVariable int creatorId,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.getByCreator(creatorId, user));
  }

  @GetMapping("/search")
  public ResponseEntity<List<DocumentResponseDto>> searchByFileName(@RequestParam String fileName,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(documentService.searchByFileName(fileName, user));
  }
}