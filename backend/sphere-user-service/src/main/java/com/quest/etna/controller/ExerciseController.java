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
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;
import com.quest.etna.client.StorageClient;
import com.quest.etna.client.IAServiceClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import com.quest.etna.dto.ExerciseGenerationDto;
import org.springframework.scheduling.annotation.Async;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/exercise")
public class ExerciseController {

  @Autowired
  private ExerciseService exerciseService;

  @Autowired
  private StorageClient storageClient;

  @Autowired
  private IAServiceClient iaServiceClient;

  @Value("${ia.service.url}")
  private String iaServiceUrl;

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

  @PostMapping("/generate")
  public ResponseEntity<?> generateExercise(
      @RequestParam("file") MultipartFile file,
      @RequestParam(value = "lang", defaultValue = "fr") String lang) {
      // 1. Appel service Python pour générer le PDF
      byte[] pdfBytes = iaServiceClient.generateExercisePdf(file, lang);
      // 2. Upload asynchrone sur Minio
      CompletableFuture.runAsync(() -> {
          try {
              storageClient.uploadGeneratedPdf(pdfBytes, "exercises.pdf");
          } catch (Exception e) {
              // Log l'erreur mais ne bloque pas la réponse au front
              e.printStackTrace();
          }
      });
      // 3. Retourner le PDF généré directement
      return ResponseEntity.ok()
          .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=exercises.pdf")
          .contentType(MediaType.APPLICATION_PDF)
          .body(pdfBytes);
  }
}