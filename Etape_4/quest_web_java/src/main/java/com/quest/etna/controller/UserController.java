package main.java.com.quest.etna.controller;

import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.dto.UserRegisterDto;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getAllUsers(Authentication auth) {
        User currentUser = (User) auth.getPrincipal();

        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            List<UserRegisterDto> users = new ArrayList<>();
            userRepository.findAll().forEach(user -> users.add(new UserRegisterDto(user)));
            return ResponseEntity.ok(users);
        }

        // ROLE_USER peut consulter tous les profils
        List<UserRegisterDto> users = new ArrayList<>();
        userRepository.findAll().forEach(user -> users.add(new UserRegisterDto(user)));
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable int id, Authentication auth) {
        Optional<User> optUser = userRepository.findById(id);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        return ResponseEntity.ok(new UserRegisterDto(optUser.get()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable int id, @RequestBody Map<String, Object> updates, Authentication auth) {
        Optional<User> optUser = userRepository.findById(id);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        User targetUser = optUser.get();
        User currentUser = (User) auth.getPrincipal();

        if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        if (updates.containsKey("username")) {
            targetUser.setUsername((String) updates.get("username"));
        }

        // Seul un ADMIN peut changer le rôle
        if (updates.containsKey("role") && currentUser.getRole().equals(UserRole.ROLE_ADMIN)) {
            try {
                targetUser.setRole(UserRole.valueOf((String) updates.get("role")));
            } catch (IllegalArgumentException e) {
                return ResponseEntity.badRequest().body(Map.of("error", "Invalid role"));
            }
        }

        userRepository.save(targetUser);
        return ResponseEntity.ok(new UserRegisterDto(targetUser));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable int id, Authentication auth) {
        Optional<User> optUser = userRepository.findById(id);
        if (optUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
        }

        User targetUser = optUser.get();
        User currentUser = (User) auth.getPrincipal();

        if (!currentUser.getRole().equals(UserRole.ROLE_ADMIN) && currentUser.getId() != targetUser.getId()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        userRepository.delete(targetUser);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
