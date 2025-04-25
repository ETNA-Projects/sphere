package com.quest.etna.controller;

import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.RegisterRequest;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping
public class AuthenticationController {

    private final UserRepository userRepository;

    public AuthenticationController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        String username = request.getUsername();
        String password = request.getPassword();

        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return ResponseEntity
                    .badRequest()
                    .body(Map.of("error", "Username and password must not be empty"));
        }

        Optional<User> existingUser = userRepository.findByUsername(username.toLowerCase());
        if (existingUser.isPresent()) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "Username already exists"));
        }

        User newUser = new User();
        newUser.setUsername(username.toLowerCase());
        newUser.setPassword(password);
        newUser.setRole(UserRole.ROLE_USER);

        User savedUser = userRepository.save(newUser);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new UserRegisterDto(savedUser));
    }
}
