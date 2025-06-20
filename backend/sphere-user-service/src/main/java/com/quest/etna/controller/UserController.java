package com.quest.etna.controller;

import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.UserFullDto;
import com.quest.etna.dto.AssignUserToEstablishmentDto;
import com.quest.etna.dto.CreateUserDto;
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

    @PostMapping
    public ResponseEntity<UserRegisterDto> createUser(@RequestBody CreateUserDto createUserDto, Authentication auth) {
        UserRegisterDto createdUser = userService.createUser(createUserDto, (User) auth.getPrincipal());
        return ResponseEntity.ok(createdUser);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @GetMapping("/{id}/full")
    public ResponseEntity<?> getUserFullById(@PathVariable int id) {
        return ResponseEntity.ok(userService.getUserFullById(id));
    }

    @GetMapping("/establishment/{establishmentId}/students")
    public ResponseEntity<List<UserFullDto>> getStudentsByEstablishment(
            @PathVariable int establishmentId,
            Authentication auth) {
        return ResponseEntity.ok(userService.getStudentsByEstablishment(establishmentId, (User) auth.getPrincipal()));
    }

    @GetMapping("/classroom/{classroomId}/users")
    public ResponseEntity<List<UserFullDto>> getUsersByClassroom(
            @PathVariable int classroomId,
            Authentication auth) {
        return ResponseEntity.ok(userService.getUsersByClassroom(classroomId, (User) auth.getPrincipal()));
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

    @PutMapping("/{userId}/establishment/{establishmentId}")
    public ResponseEntity<UserRegisterDto> assignUserToEstablishment(
            @PathVariable int userId,
            @PathVariable int establishmentId,
            Authentication auth) {
        UserRegisterDto updatedUser = userService.assignUserToEstablishment(
                userId,
                establishmentId,
                (User) auth.getPrincipal());
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/assign-establishment")
    public ResponseEntity<UserRegisterDto> assignUserToEstablishmentWithBody(
            @RequestBody AssignUserToEstablishmentDto assignmentDto,
            Authentication auth) {
        UserRegisterDto updatedUser = userService.assignUserToEstablishment(
                assignmentDto.getUserId(),
                assignmentDto.getEstablishmentId(),
                (User) auth.getPrincipal());
        return ResponseEntity.ok(updatedUser);
    }
}
