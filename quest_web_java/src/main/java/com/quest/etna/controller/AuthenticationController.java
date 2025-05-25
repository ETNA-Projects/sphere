package com.quest.etna.controller;

import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.RefreshTokenRequestDto;
import com.quest.etna.service.AuthenticationService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
public class AuthenticationController {

    @Autowired
    private AuthenticationService authService;

    @PostMapping("/register")
    public ResponseEntity<UserRegisterDto> register(@RequestBody AuthenticationRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/authenticate")
    public ResponseEntity<AuthenticationResponseDto> login(@RequestBody AuthenticationRequestDto request) {
        return ResponseEntity.ok(authService.authenticate(request));
    }

    @PostMapping("/auth/refresh")
    public ResponseEntity<AuthenticationResponseDto> refresh(@RequestBody RefreshTokenRequestDto request) {
        return ResponseEntity.ok(authService.refreshToken(request));
    }

    @GetMapping("/me")
    public ResponseEntity<UserRegisterDto> me(Authentication auth) {
        return ResponseEntity.ok(authService.getCurrentUser(auth));
    }
}
