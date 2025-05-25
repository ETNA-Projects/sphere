package com.quest.etna.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.AuthenticationException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthenticationEntryPointTest {

  private JwtAuthenticationEntryPoint entryPoint;

  @Mock
  private HttpServletRequest request;

  @Mock
  private HttpServletResponse response;

  @Mock
  private AuthenticationException authException;

  private StringWriter stringWriter;
  private PrintWriter printWriter;

  @BeforeEach
  void setUp() throws Exception {
    MockitoAnnotations.openMocks(this);
    entryPoint = new JwtAuthenticationEntryPoint();

    stringWriter = new StringWriter();
    printWriter = new PrintWriter(stringWriter);

    when(response.getWriter()).thenReturn(printWriter);
  }

  @Test
  void testCommence_setsUnauthorizedAndWritesJsonBody() throws Exception {
    when(authException.getMessage()).thenReturn("Test unauthorized");

    entryPoint.commence(request, response, authException);

    verify(response).setContentType("application/json");
    verify(response).setStatus(HttpServletResponse.SC_UNAUTHORIZED);

    printWriter.flush();
    String jsonResponse = stringWriter.toString();

    // Vérifie que la réponse JSON contient le message d'erreur
    Map<?, ?> errorBody = new ObjectMapper().readValue(jsonResponse, Map.class);
    assertTrue(errorBody.containsKey("error"));
    assertEquals("Unauthorized: Test unauthorized", errorBody.get("error"));
  }

  @Test
  void testCommence_handlesNullMessage() throws Exception {
    when(authException.getMessage()).thenReturn(null);

    entryPoint.commence(request, response, authException);

    printWriter.flush();
    String jsonResponse = stringWriter.toString();

    Map<?, ?> errorBody = new ObjectMapper().readValue(jsonResponse, Map.class);
    assertEquals("Unauthorized: null", errorBody.get("error"));
  }
}