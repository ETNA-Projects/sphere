package com.quest.etna.controller;

import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.UserFullDto;
import com.quest.etna.model.User;
import com.quest.etna.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<UserRegisterDto>> getAllUsers(Authentication auth) {
        return ResponseEntity.ok(userService.getAllUsers((User) auth.getPrincipal()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/{id}/full")
    public ResponseEntity<?> getUserFullById(@PathVariable int id) {
        return ResponseEntity.ok(userService.getUserFullById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(
            @PathVariable int id,
            @RequestBody Map<String, Object> updates,
            Authentication auth) {
        return ResponseEntity.ok(userService.updateUser(id, updates, (User) auth.getPrincipal()));
    }

    @PutMapping("/{id}/full")
    public ResponseEntity<?> updateUserFull(
            @PathVariable int id,
            @RequestBody UserFullDto updatedData,
            Authentication auth) {
        return ResponseEntity.ok(userService.updateUserFull(id, updatedData, (User) auth.getPrincipal()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable int id, Authentication auth) {
        userService.deleteUser(id, (User) auth.getPrincipal());
        return ResponseEntity.noContent().build();
    }
}
