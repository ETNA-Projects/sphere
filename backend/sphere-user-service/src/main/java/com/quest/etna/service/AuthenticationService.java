package com.quest.etna.service;

import com.quest.etna.config.JwtTokenUtil;
import com.quest.etna.interfaces.IAuthenticationService;
import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.dto.RefreshTokenRequestDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.model.User;
import com.quest.etna.model.EstablishmentUser;
import com.quest.etna.model.Admin;
import com.quest.etna.model.Teacher;
import com.quest.etna.model.Student;
import com.quest.etna.repositories.UserRepository;
import com.quest.etna.repositories.EstablishmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AuthenticationService implements IAuthenticationService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @Autowired
  private PasswordEncoder passwordEncoder;

  @Autowired
  private AuthenticationManager authenticationManager;

  @Autowired
  private EstablishmentRepository establishmentRepository;

  @Override
  public UserRegisterDto register(AuthenticationRequestDto request) {
    if (request.getUsername() == null || request.getPassword() == null ||
        request.getUsername().isBlank() || request.getPassword().isBlank()) {
      throw new IllegalArgumentException("Username and password must not be empty");
    }

    if (request.getEstablishmentId() == null) {
      throw new IllegalArgumentException("Establishment ID is required");
    }

    userRepository.findByUsername(request.getUsername().toLowerCase()).ifPresent(user -> {
      throw new ForbiddenException("Username already exists");
    });

    User newUser;
    switch (request.getRole()) {
      case ROLE_TEACHER -> newUser = new Teacher();
      case ROLE_STUDENT -> newUser = new Student();
      case ROLE_ADMIN -> newUser = new Admin();
      case ROLE_ESTABLISHMENT -> newUser = new EstablishmentUser();
      default -> throw new IllegalArgumentException("Rôle inconnu ou non supporté");
    }

    newUser.setUsername(request.getUsername().toLowerCase());
    newUser.setPassword(passwordEncoder.encode(request.getPassword()));
    newUser.setRole(request.getRole());
    newUser.setEstablishment(establishmentRepository.findById(request.getEstablishmentId())
        .orElseThrow(() -> new ResourceNotFoundException("Establishment not found")));
    return new UserRegisterDto(userRepository.save(newUser));
  }

  @Override
  public AuthenticationResponseDto authenticate(AuthenticationRequestDto request) {
    try {
      authenticationManager.authenticate(
          new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
    } catch (BadCredentialsException ex) {
      throw new ForbiddenException("Invalid credentials");
    }

    User user = userRepository.findByUsername(request.getUsername().toLowerCase())
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().toString()));
    String refreshToken = jwtTokenUtil.generateRefreshToken(user.getId());

    return new AuthenticationResponseDto(accessToken, refreshToken);
  }

  @Override
  public AuthenticationResponseDto refreshToken(RefreshTokenRequestDto request) {
    if (!jwtTokenUtil.isRefreshTokenValid(request.getRefreshToken())) {
      throw new ForbiddenException("Invalid refresh token");
    }

    String userId = jwtTokenUtil.getUserIdFromToken(request.getRefreshToken());
    User user = userRepository.findById(Integer.parseInt(userId))
        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

    String newAccessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().toString()));
    return new AuthenticationResponseDto(newAccessToken, request.getRefreshToken());
  }

  public UserRegisterDto getCurrentUser(Authentication authentication) {
    return new UserRegisterDto((User) authentication.getPrincipal());
  }
}
