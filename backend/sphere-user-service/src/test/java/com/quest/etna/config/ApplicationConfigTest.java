package com.quest.etna.config;

import com.quest.etna.service.JwtUserDetailsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApplicationConfigTest {

  @InjectMocks
  private ApplicationConfig applicationConfig;

  @Mock
  private JwtUserDetailsService userDetailsService;

  @Mock
  private AuthenticationConfiguration authenticationConfiguration;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
  }

  @Test
  void testPasswordEncoder() {
    PasswordEncoder encoder = applicationConfig.passwordEncoder();
    assertNotNull(encoder);
    assertTrue(encoder instanceof BCryptPasswordEncoder);
    // Optionally check encoding works
    String rawPassword = "test";
    String encoded = encoder.encode(rawPassword);
    assertTrue(encoder.matches(rawPassword, encoded));
  }

  @Test
  void testAuthenticationManager() throws Exception {
    AuthenticationManager mockManager = mock(AuthenticationManager.class);
    when(authenticationConfiguration.getAuthenticationManager()).thenReturn(mockManager);

    AuthenticationManager result = applicationConfig.authenticationManager(authenticationConfiguration);
    assertNotNull(result);
    assertEquals(mockManager, result);
    verify(authenticationConfiguration).getAuthenticationManager();
  }

  @Test
  void testAuthenticationProvider() {
    DaoAuthenticationProvider provider = applicationConfig.authenticationProvider();
    assertNotNull(provider);

    Object uds = ReflectionTestUtils.getField(provider, "userDetailsService");
    Object pe = ReflectionTestUtils.getField(provider, "passwordEncoder");
    assertEquals(userDetailsService, uds);
    assertTrue(pe instanceof BCryptPasswordEncoder);
  }
}