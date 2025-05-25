package com.quest.etna.config;

import org.junit.jupiter.api.Test;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.config.annotation.CorsRegistration;
import static org.junit.jupiter.api.Assertions.*;

class WebConfigTest {

  @Test
  void testCorsConfigurerConfiguresCorsRegistry() {
    WebConfig config = new WebConfig();
    WebMvcConfigurer webMvcConfigurer = config.corsConfigurer();
    assertNotNull(webMvcConfigurer);

    // Utilise un CorsRegistry mock pour capturer les appels
    CorsRegistryMock registry = new CorsRegistryMock();
    webMvcConfigurer.addCorsMappings(registry);

    assertEquals("/**", registry.pattern);
    assertArrayEquals(new String[] { "http://localhost:3000" }, registry.allowedOrigins);
    assertArrayEquals(new String[] { "GET", "POST", "PUT", "DELETE", "OPTIONS" }, registry.allowedMethods);
    assertArrayEquals(new String[] { "*" }, registry.allowedHeaders);
    assertTrue(registry.allowCredentials);
  }

  // Mock minimal pour capturer les paramètres passés à CorsRegistry
  static class CorsRegistryMock extends CorsRegistry {
    String pattern;
    String[] allowedOrigins;
    String[] allowedMethods;
    String[] allowedHeaders;
    boolean allowCredentials = false;

    @Override
    @NonNull
    public CorsRegistration addMapping(@NonNull String pattern) {
      this.pattern = pattern;
      return new CorsRegistrationMock(this);
    }

    class CorsRegistrationMock extends CorsRegistration {
      CorsRegistryMock parent;

      CorsRegistrationMock(CorsRegistryMock parent) {
        super("");
        this.parent = parent;
      }

      @Override
      @NonNull
      public CorsRegistration allowedOrigins(@NonNull String... origins) {
        parent.allowedOrigins = origins;
        return this;
      }

      @Override
      @NonNull
      public CorsRegistration allowedMethods(@NonNull String... methods) {
        parent.allowedMethods = methods;
        return this;
      }

      @Override
      @NonNull
      public CorsRegistration allowedHeaders(@NonNull String... headers) {
        parent.allowedHeaders = headers;
        return this;
      }

      @Override
      @NonNull
      public CorsRegistration allowCredentials(boolean allowCredentials) {
        parent.allowCredentials = allowCredentials;
        return this;
      }
    }
  }
}