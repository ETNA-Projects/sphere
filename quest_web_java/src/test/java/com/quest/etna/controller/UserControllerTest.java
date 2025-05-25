package com.quest.etna.controller;

import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.dto.UserFullDto;
import com.quest.etna.model.User;
import com.quest.etna.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

  @InjectMocks
  private UserController userController;

  @Mock
  private UserService userService;

  @Mock
  private Authentication authentication;

  private User mockUser;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    mockUser = new User();
    mockUser.setId(1);
    mockUser.setUsername("testuser");
  }

  @Test
  void testGetAllUsers_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    UserRegisterDto dto = new UserRegisterDto();
    dto.setUsername("john");
    List<UserRegisterDto> dtos = List.of(dto);
    when(userService.getAllUsers(mockUser)).thenReturn(dtos);

    // When
    ResponseEntity<List<UserRegisterDto>> response = userController.getAllUsers(authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(dtos, response.getBody());
    verify(userService).getAllUsers(mockUser);
  }

  @Test
  void testGetAllUsers_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    when(userService.getAllUsers(null)).thenThrow(new NullPointerException("Not authenticated"));

    // When / Then
    NullPointerException exception = assertThrows(NullPointerException.class, () -> {
      userController.getAllUsers(authentication);
    });
    assertEquals("Not authenticated", exception.getMessage());
  }

  @Test
  void testGetUserById_success() {
    // Given
    UserRegisterDto dto = new UserRegisterDto();
    dto.setUsername("john");
    when(userService.getUserById(2)).thenReturn(dto);

    // When
    ResponseEntity<?> response = userController.getUserById(2);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(dto, response.getBody());
    verify(userService).getUserById(2);
  }

  @Test
  void testGetUserById_notFound() {
    // Given
    when(userService.getUserById(99)).thenThrow(new RuntimeException("User not found"));

    // When / Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      userController.getUserById(99);
    });
    assertEquals("User not found", exception.getMessage());
  }

  @Test
  void testGetUserFullById_success() {
    // Given
    UserFullDto fullDto = new UserFullDto();
    fullDto.setUsername("john");
    when(userService.getUserFullById(2)).thenReturn(fullDto);

    // When
    ResponseEntity<?> response = userController.getUserFullById(2);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(fullDto, response.getBody());
    verify(userService).getUserFullById(2);
  }

  @Test
  void testGetUserFullById_notFound() {
    // Given
    when(userService.getUserFullById(99)).thenThrow(new RuntimeException("User not found"));

    // When / Then
    RuntimeException exception = assertThrows(RuntimeException.class, () -> {
      userController.getUserFullById(99);
    });
    assertEquals("User not found", exception.getMessage());
  }

  @Test
  void testUpdateUser_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    Map<String, Object> updates = Map.of("username", "updatedUser");
    UserRegisterDto updatedDto = new UserRegisterDto();
    updatedDto.setUsername("updatedUser");
    when(userService.updateUser(1, updates, mockUser)).thenReturn(updatedDto);

    // When
    ResponseEntity<?> response = userController.updateUser(1, updates, authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(updatedDto, response.getBody());
    verify(userService).updateUser(1, updates, mockUser);
  }

  @Test
  void testUpdateUser_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    Map<String, Object> updates = Map.of("username", "updatedUser");
    when(userService.updateUser(1, updates, null)).thenThrow(new NullPointerException("Not authenticated"));

    // When / Then
    NullPointerException exception = assertThrows(NullPointerException.class, () -> {
      userController.updateUser(1, updates, authentication);
    });
    assertEquals("Not authenticated", exception.getMessage());
  }

  @Test
  void testUpdateUserFull_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    UserFullDto fullDto = new UserFullDto();
    fullDto.setUsername("updatedUserFull");
    when(userService.updateUserFull(1, fullDto, mockUser)).thenReturn(fullDto);

    // When
    ResponseEntity<?> response = userController.updateUserFull(1, fullDto, authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(fullDto, response.getBody());
    verify(userService).updateUserFull(1, fullDto, mockUser);
  }

  @Test
  void testUpdateUserFull_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    UserFullDto fullDto = new UserFullDto();
    when(userService.updateUserFull(1, fullDto, null)).thenThrow(new NullPointerException("Not authenticated"));

    // When / Then
    NullPointerException exception = assertThrows(NullPointerException.class, () -> {
      userController.updateUserFull(1, fullDto, authentication);
    });
    assertEquals("Not authenticated", exception.getMessage());
  }

  @Test
  void testDeleteUser_authenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(mockUser);
    Map<String, Boolean> deleteResult = Map.of("success", true);
    when(userService.deleteUser(1, mockUser)).thenReturn(deleteResult);

    // When
    ResponseEntity<?> response = userController.deleteUser(1, authentication);

    // Then
    assertEquals(200, response.getStatusCode().value());
    assertEquals(deleteResult, response.getBody());
    verify(userService).deleteUser(1, mockUser);
  }

  @Test
  void testDeleteUser_notAuthenticated() {
    // Given
    when(authentication.getPrincipal()).thenReturn(null);
    when(userService.deleteUser(1, null)).thenThrow(new NullPointerException("Not authenticated"));

    // When / Then
    NullPointerException exception = assertThrows(NullPointerException.class, () -> {
      userController.deleteUser(1, authentication);
    });
    assertEquals("Not authenticated", exception.getMessage());
  }
}