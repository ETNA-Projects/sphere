package com.quest.etna.service;

import com.quest.etna.config.JwtTokenUtil;
import com.quest.etna.dto.AuthenticationRequestDto;
import com.quest.etna.dto.AuthenticationResponseDto;
import com.quest.etna.dto.RefreshTokenRequestDto;
import com.quest.etna.dto.UserRegisterDto;
import com.quest.etna.exception.ForbiddenException;
import com.quest.etna.exception.ResourceNotFoundException;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

  @InjectMocks
  private AuthenticationService authenticationService;

  @Mock
  private UserRepository userRepository;

  @Mock
  private JwtTokenUtil jwtTokenUtil;

  @Mock
  private PasswordEncoder passwordEncoder;

  @Mock
  private AuthenticationManager authenticationManager;

  @Mock
  private Authentication authentication;

  private User user;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);

    user = new User();
    user.setId(1);
    user.setUsername("testuser");
    user.setPassword("encodedPassword");
    user.setRole(UserRole.ROLE_STUDENT);
  }

  // ----------- REGISTER --------------

  @Test
  void testRegister_Success_User() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("NewUser");
    request.setPassword("password");
    request.setIsAdmin(false);

    when(userRepository.findByUsername("newuser")).thenReturn(Optional.empty());
    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
      User saved = invocation.getArgument(0, User.class);
      saved.setId(99);
      return saved;
    });

    UserRegisterDto result = authenticationService.register(request);

    assertEquals("newuser", result.getUsername());
    assertEquals(UserRole.ROLE_STUDENT, result.getRole());
    verify(userRepository).findByUsername("newuser");
    verify(userRepository).save(any(User.class));
  }

  @Test
  void testRegister_Success_Admin() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("adminUser");
    request.setPassword("password");
    request.setIsAdmin(true);

    when(userRepository.findByUsername("adminuser")).thenReturn(Optional.empty());
    when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
    when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
      User saved = invocation.getArgument(0, User.class);
      saved.setId(100);
      return saved;
    });

    UserRegisterDto result = authenticationService.register(request);

    assertEquals("adminuser", result.getUsername());
    assertEquals(UserRole.ROLE_ADMIN, result.getRole());
  }

  @Test
  void testRegister_UsernameAlreadyExists() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("existing");
    request.setPassword("1234");
    request.setIsAdmin(false);

    when(userRepository.findByUsername("existing")).thenReturn(Optional.of(user));
    ForbiddenException ex = assertThrows(ForbiddenException.class, () -> authenticationService.register(request));
    assertEquals("Username already exists", ex.getMessage());
  }

  @Test
  void testRegister_BlankUsernameOrPassword() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("");
    request.setPassword("password");
    IllegalArgumentException ex1 = assertThrows(IllegalArgumentException.class,
        () -> authenticationService.register(request));
    assertEquals("Username and password must not be empty", ex1.getMessage());

    request.setUsername("user");
    request.setPassword("");
    IllegalArgumentException ex2 = assertThrows(IllegalArgumentException.class,
        () -> authenticationService.register(request));
    assertEquals("Username and password must not be empty", ex2.getMessage());

    request.setUsername(null);
    request.setPassword("pass");
    IllegalArgumentException ex3 = assertThrows(IllegalArgumentException.class,
        () -> authenticationService.register(request));
    assertEquals("Username and password must not be empty", ex3.getMessage());
  }

  // --------- AUTHENTICATE -----------

  @Test
  void testAuthenticate_Success() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("testuser");
    request.setPassword("password");

    when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
    when(jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().toString()))).thenReturn("accessToken");
    when(jwtTokenUtil.generateRefreshToken(user.getId())).thenReturn("refreshToken");

    // CORRECTION ICI :
    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenReturn(mock(Authentication.class));

    AuthenticationResponseDto response = authenticationService.authenticate(request);

    assertEquals("accessToken", response.getAccessToken());
    assertEquals("refreshToken", response.getRefreshToken());
    verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
  }

  @Test
  void testAuthenticate_UserNotFound() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("notfound");
    request.setPassword("pass");

    // CORRECTION ICI :
    when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
        .thenReturn(mock(Authentication.class));
    when(userRepository.findByUsername("notfound")).thenReturn(Optional.empty());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
        () -> authenticationService.authenticate(request));
    assertEquals("User not found", ex.getMessage());
  }

  @Test
  void testAuthenticate_BadCredentials() {
    AuthenticationRequestDto request = new AuthenticationRequestDto();
    request.setUsername("testuser");
    request.setPassword("badpass");

    doThrow(new BadCredentialsException("Bad credentials")).when(authenticationManager)
        .authenticate(any(UsernamePasswordAuthenticationToken.class));

    ForbiddenException ex = assertThrows(ForbiddenException.class, () -> authenticationService.authenticate(request));
    assertEquals("Invalid credentials", ex.getMessage());
  }

  // --------- REFRESH TOKEN -----------

  @Test
  void testRefreshToken_Success() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto();
    request.setRefreshToken("refreshToken");

    when(jwtTokenUtil.isRefreshTokenValid("refreshToken")).thenReturn(true);
    when(jwtTokenUtil.getUserIdFromToken("refreshToken")).thenReturn("1");
    when(userRepository.findById(1)).thenReturn(Optional.of(user));
    when(jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().toString())))
        .thenReturn("newAccessToken");

    AuthenticationResponseDto response = authenticationService.refreshToken(request);

    assertEquals("newAccessToken", response.getAccessToken());
    assertEquals("refreshToken", response.getRefreshToken());
  }

  @Test
  void testRefreshToken_InvalidToken() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto();
    request.setRefreshToken("badToken");

    when(jwtTokenUtil.isRefreshTokenValid("badToken")).thenReturn(false);

    ForbiddenException ex = assertThrows(ForbiddenException.class, () -> authenticationService.refreshToken(request));
    assertEquals("Invalid refresh token", ex.getMessage());
  }

  @Test
  void testRefreshToken_UserNotFound() {
    RefreshTokenRequestDto request = new RefreshTokenRequestDto();
    request.setRefreshToken("refreshToken");

    when(jwtTokenUtil.isRefreshTokenValid("refreshToken")).thenReturn(true);
    when(jwtTokenUtil.getUserIdFromToken("refreshToken")).thenReturn("2");
    when(userRepository.findById(2)).thenReturn(Optional.empty());

    ResourceNotFoundException ex = assertThrows(ResourceNotFoundException.class,
        () -> authenticationService.refreshToken(request));
    assertEquals("User not found", ex.getMessage());
  }

  // --------- GET CURRENT USER -----------

  @Test
  void testGetCurrentUser_Success() {
    when(authentication.getPrincipal()).thenReturn(user);
    UserRegisterDto dto = authenticationService.getCurrentUser(authentication);
    assertEquals(user.getUsername(), dto.getUsername());
    assertEquals(user.getRole(), dto.getRole());
  }
}