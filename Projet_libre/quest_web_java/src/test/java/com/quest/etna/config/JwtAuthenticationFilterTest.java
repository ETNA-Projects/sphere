package com.quest.etna.config;

import com.quest.etna.model.User;
import com.quest.etna.service.JwtUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.quest.etna.model.UserRole;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {

  @Mock
  private JwtTokenUtil jwtTokenUtil;

  @Mock
  private JwtUserDetailsService userDetailsService;

  @Mock
  private HttpServletRequest request;

  @Mock
  private HttpServletResponse response;

  @Mock
  private FilterChain filterChain;

  private JwtAuthenticationFilter filter;

  private User user;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    filter = new JwtAuthenticationFilter(jwtTokenUtil, userDetailsService);

    user = new User();
    user.setId(42);
    user.setUsername("test");
    user.setPassword("password");
    user.setRole(UserRole.ROLE_STUDENT);
  }

  @Test
  void testShouldNotFilter_authenticateRoute() {
    when(request.getRequestURI()).thenReturn("/authenticate");
    assertTrue(filter.shouldNotFilter(request));
  }

  @Test
  void testShouldNotFilter_registerRoute() {
    when(request.getRequestURI()).thenReturn("/register");
    assertTrue(filter.shouldNotFilter(request));
  }

  @Test
  void testShouldNotFilter_refreshRoute() {
    when(request.getRequestURI()).thenReturn("/auth/refresh");
    assertTrue(filter.shouldNotFilter(request));
  }

  @Test
  void testShouldNotFilter_otherRoute() {
    when(request.getRequestURI()).thenReturn("/user/me");
    assertFalse(filter.shouldNotFilter(request));
  }

  @Test
  void testDoFilterInternal_NoAuthHeader() throws ServletException, IOException {
    when(request.getHeader("Authorization")).thenReturn(null);

    filter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  @Test
  void testDoFilterInternal_InvalidAuthHeader() throws ServletException, IOException {
    when(request.getHeader("Authorization")).thenReturn("Basic abcdefg");

    filter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  @Test
  void testDoFilterInternal_TokenNullUserId() throws ServletException, IOException {
    when(request.getHeader("Authorization")).thenReturn("Bearer sometoken");
    when(jwtTokenUtil.getUserIdFromToken("sometoken")).thenReturn(null);

    filter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }

  @Test
  void testDoFilterInternal_AlreadyAuthenticated() throws ServletException, IOException {
    // Put a dummy authentication in the context
    SecurityContextHolder.getContext().setAuthentication(
        new UsernamePasswordAuthenticationToken("user", null, null));

    when(request.getHeader("Authorization")).thenReturn("Bearer sometoken");
    when(jwtTokenUtil.getUserIdFromToken("sometoken")).thenReturn("42");

    filter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    // The context is unchanged
    assertEquals("user", SecurityContextHolder.getContext().getAuthentication().getPrincipal());

    // Cleanup
    SecurityContextHolder.clearContext();
  }

  @Test
  void testDoFilterInternal_TokenValid_setsAuthentication() throws ServletException, IOException {
    when(request.getHeader("Authorization")).thenReturn("Bearer sometoken");
    when(jwtTokenUtil.getUserIdFromToken("sometoken")).thenReturn("42");
    when(userDetailsService.loadUserById(42)).thenReturn(user);
    when(jwtTokenUtil.validateAccessToken("sometoken", user)).thenReturn(true);

    // The context is initially empty
    assertNull(SecurityContextHolder.getContext().getAuthentication());

    filter.doFilterInternal(request, response, filterChain);

    verify(userDetailsService).loadUserById(42);
    verify(jwtTokenUtil).validateAccessToken("sometoken", user);
    verify(filterChain).doFilter(request, response);

    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertNotNull(auth);
    assertTrue(auth instanceof UsernamePasswordAuthenticationToken);
    assertEquals(user, auth.getPrincipal());

    // Cleanup
    SecurityContextHolder.clearContext();
  }

  @Test
  void testDoFilterInternal_TokenNotValid_doesNotSetAuthentication() throws ServletException, IOException {
    when(request.getHeader("Authorization")).thenReturn("Bearer sometoken");
    when(jwtTokenUtil.getUserIdFromToken("sometoken")).thenReturn("42");
    when(userDetailsService.loadUserById(42)).thenReturn(user);
    when(jwtTokenUtil.validateAccessToken("sometoken", user)).thenReturn(false);

    filter.doFilterInternal(request, response, filterChain);

    verify(filterChain).doFilter(request, response);
    assertNull(SecurityContextHolder.getContext().getAuthentication());
  }
}