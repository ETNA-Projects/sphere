package com.quest.etna.controller;

import com.quest.etna.dto.AddressDto;
import com.quest.etna.model.User;
import com.quest.etna.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @GetMapping
    public ResponseEntity<List<AddressDto>> getAll(Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        List<AddressDto> addresses = addressService.getAll(currentUser);
        return ResponseEntity.ok(addresses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AddressDto> getById(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        AddressDto dto = addressService.getById(id, currentUser);
        return ResponseEntity.ok(dto);
    }

    @PostMapping
    public ResponseEntity<AddressDto> create(@Valid @RequestBody AddressDto addressDto, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        AddressDto saved = addressService.create(addressDto, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AddressDto> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> updates,
            Authentication auth) {

        User currentUser = (User) auth.getPrincipal();
        AddressDto updated = addressService.update(id, updates, currentUser);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Boolean>> delete(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Map<String, Boolean> result = addressService.delete(id, currentUser);
        return ResponseEntity.ok(result);
    }
}
