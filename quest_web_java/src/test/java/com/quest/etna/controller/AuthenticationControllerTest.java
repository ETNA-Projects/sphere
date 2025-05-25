package com.quest.etna.controller;

import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.RefreshTokenRequestDto;
import com.quest.etna.service.AuthenticationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.ContextConfiguration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ContextConfiguration
class AuthenticationControllerTest {

  @InjectMocks
  private AuthenticationController authenticationController;

  @Mock
  private AuthenticationService authenticationService;

  @Mock
  private Authentication authentication;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testRegister_success() {
    // Given
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    UserRegisterDto registeredUser = new UserRegisterDto();
    registeredUser.setUsername("testuser");
    when(authenticationService.register(request)).thenReturn(registeredUser);

    // When
    ResponseEntity<UserRegisterDto> response = authenticationController.register(request);

    // Then
    assertEquals(201, response.getStatusCode().value());
    assertEquals(registeredUser, response.getBody());
    verify(authenticationService).register(request);
  }

  @Test
  void testRegister_fail() {
    // Given
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    when(authenticationService.register(request)).thenThrow(new RuntimeException("Registration failed"));

    // When / Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      authenticationController.register(request);
    });
    assertEquals("Registration failed", exception.getMessage());
    verify(authenticationService).register(request);
  }

  @Test
  void testLogin_success() {
    // Given
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    AuthenticationResponseDto responseDto = new AuthenticationResponseDto();
    responseDto.setAccessToken("access-token");
    responseDto.setRefreshToken("refresh-token");
    when(authenticationService.authenticate(request)).thenReturn(responseDto);

    // When
    ResponseEntity<AuthenticationResponseDto> response = authenticationController.login(request);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(responseDto, response.getBody());
    verify(authenticationService).authenticate(request);
  }

  @Test
  void testLogin_fail() {
    // Given
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    when(authenticationService.authenticate(request)).thenThrow(new RuntimeException("Bad credentials"));

    // When / Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      authenticationController.login(request);
    });
    assertEquals("Bad credentials", exception.getMessage());
    verify(authenticationService).authenticate(request);
  }

  @Test
  void testRefresh_success() {
    // Given
    RefreshTokenRequestDto request = new RefreshTokenRequestDto();
    request.setRefreshToken("refresh-token");
    AuthenticationResponseDto responseDto = new AuthenticationResponseDto();
    responseDto.setAccessToken("new-access-token");
    responseDto.setRefreshToken("new-refresh-token");
    when(authenticationService.refreshToken(request)).thenReturn(responseDto);

    // When
    ResponseEntity<AuthenticationResponseDto> response = authenticationController.refresh(request);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(responseDto, response.getBody());
    verify(authenticationService).refreshToken(request);
  }

  @Test
  void testRefresh_fail() {
    // Given
    RefreshTokenRequestDto request = new RefreshTokenRequestDto();
    request.setRefreshToken("invalid-refresh-token");
    when(authenticationService.refreshToken(request)).thenThrow(new RuntimeException("Invalid refresh token"));

    // When / Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      authenticationController.refresh(request);
    });
    assertEquals("Invalid refresh token", exception.getMessage());
    verify(authenticationService).refreshToken(request);
  }

  @Test
  void testMe_authenticated() {
    // Given
    UserRegisterDto user = new UserRegisterDto();
    user.setUsername("me");
    when(authenticationService.getCurrentUser(authentication)).thenReturn(user);

    // When
    ResponseEntity<UserRegisterDto> response = authenticationController.me(authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(user, response.getBody());
    verify(authenticationService).getCurrentUser(authentication);
  }

  @Test
  void testMe_notAuthenticated() {
    // Given
    when(authenticationService.getCurrentUser(null)).thenThrow(new NullPointerException("No authentication"));

    // When / Then
    NullPointerException exception = assertThrows(NullPointerException.class, () -> {
      authenticationController.me(null);
    });
    assertEquals("No authentication", exception.getMessage());
  }
}