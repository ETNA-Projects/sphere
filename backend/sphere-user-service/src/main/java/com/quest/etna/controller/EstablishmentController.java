package com.quest.etna.controller;

import com.quest.etna.dto.EstablishmentDto;
import com.quest.etna.model.User;
import com.quest.etna.service.EstablishmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/establishment")
public class EstablishmentController {

  @Autowired
  private EstablishmentService establishmentService;

  @GetMapping
  public ResponseEntity<List<EstablishmentDto>> getAll(Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(establishmentService.getAll(user));
  }

  @GetMapping("/{id}")
  public ResponseEntity<EstablishmentDto> getById(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(establishmentService.getById(id, user));
  }

  @PostMapping
  public ResponseEntity<EstablishmentDto> create(@RequestBody EstablishmentDto establishmentDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.status(HttpStatus.CREATED).body(establishmentService.create(establishmentDto, user));
  }

  @PutMapping("/{id}")
  public ResponseEntity<EstablishmentDto> update(@PathVariable int id, @RequestBody EstablishmentDto establishmentDto,
      Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(establishmentService.update(id, establishmentDto, user));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<Void> delete(@PathVariable int id, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    establishmentService.delete(id, user);
    return ResponseEntity.noContent().build();
  }

  @GetMapping("/search")
  public ResponseEntity<List<EstablishmentDto>> searchByName(@RequestParam String name, Authentication authentication) {
    User user = (User) authentication.getPrincipal();
    return ResponseEntity.ok(establishmentService.searchByName(name, user));
  }
}