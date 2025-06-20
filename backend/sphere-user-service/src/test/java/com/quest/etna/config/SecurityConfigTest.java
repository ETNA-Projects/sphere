package com.quest.etna.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.DefaultSecurityFilterChain;
import org.springframework.security.web.SecurityFilterChain;
import jakarta.servlet.http.HttpServletRequest;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SecurityConfigTest {

  @Mock
  private JwtAuthenticationFilter jwtAuthFilter;

  @Mock
  private JwtAuthenticationEntryPoint jwtAuthEntryPoint;

  @Mock
  private AuthenticationProvider authenticationProvider;

  @Mock
  private HttpServletRequest request;

  private SecurityConfig securityConfig;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    securityConfig = new SecurityConfig(jwtAuthFilter, jwtAuthEntryPoint, authenticationProvider);
  }

  @Test
  void testSecurityFilterChainConfiguresHttpSecurity() throws Exception {
    // Utilisation de mock pour HttpSecurity
    HttpSecurity http = mock(HttpSecurity.class, RETURNS_DEEP_STUBS);

    // Stubs pour les méthodes de configuration en chaîne
    when(http.cors(any())).thenReturn(http);
    when(http.csrf(any())).thenReturn(http);
    when(http.authorizeHttpRequests(any())).thenReturn(http);
    when(http.exceptionHandling(any())).thenReturn(http);
    when(http.sessionManagement(any())).thenReturn(http);
    when(http.authenticationProvider(any())).thenReturn(http);
    when(http.addFilterBefore(any(), any())).thenReturn(http);
    when(http.build()).thenReturn(mock(DefaultSecurityFilterChain.class));

    SecurityFilterChain filterChain = securityConfig.prodSecurityFilterChain(http);

    assertNotNull(filterChain);

    // Vérifie que chaque méthode a été appelée au moins une fois (sans valider
    // l'ordre)
    verify(http).cors(any());
    verify(http).csrf(any());
    verify(http).authorizeHttpRequests(any());
    verify(http).exceptionHandling(any());
    verify(http).sessionManagement(any());
    verify(http).authenticationProvider(authenticationProvider);
    verify(http).addFilterBefore(jwtAuthFilter,
        org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class);
    verify(http).build();
  }
}