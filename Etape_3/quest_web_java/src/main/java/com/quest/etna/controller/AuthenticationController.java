package com.quest.etna.controller;

import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.service.JwtUserDetailsService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.beans.factory.annotation.Autowired;

import com.quest.etna.config.JwtTokenUtil;
import com.quest.etna.dto.UserMeDto;

import com.quest.etna.model.User;
import com.quest.etna.repositories.UserRepository;
import java.util.Map;
import java.util.HashMap;
import java.util.List;
import org.springframework.security.core.GrantedAuthority;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;

@RestController
@RequestMapping
public class AuthenticationController {

    private final UserRepository userRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    @Autowired
    private JwtUserDetailsService userDetailsService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthenticationController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestParam String username, @RequestParam String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Username and password must not be empty\"}");
        }

        Optional<User> existingUser = userRepository.findByUsername(username.toLowerCase());
        if (existingUser.isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body("{\"error\": \"Username already exists\"}");
        }

        User newUser = new User();
        newUser.setUsername(username.toLowerCase());
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(UserRole.ROLE_USER);

        User savedUser = userRepository.save(newUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new UserRegisterDto(savedUser));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<?> authenticate(@RequestBody AuthenticationRequestDto request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

            var user = userDetailsService.loadUserByUsername(request.getUsername());
            var token = jwtTokenUtil.generateToken(user.getUsername());

            return ResponseEntity.ok(new AuthenticationResponseDto(token));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body("{\"error\": \"Invalid credentials\"}");
        }
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Unauthorized"));
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof UserDetails userDetails)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid user details"));
        }

        List<String> roles = userDetails.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        return ResponseEntity.ok(new UserMeDto(userDetails.getUsername(), roles));
    }
}
