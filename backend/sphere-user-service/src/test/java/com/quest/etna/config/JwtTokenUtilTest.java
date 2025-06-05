package com.quest.etna.config;

import com.quest.etna.model.User;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenUtilTest {

  private JwtTokenUtil jwtTokenUtil;
  private User user;

  @BeforeEach
  void setUp() {
    jwtTokenUtil = new JwtTokenUtil();
    user = new User();
    user.setId(123);
    user.setUsername("testuser");
    // Ajoute toujours le rôle si getAuthorities() dépend de user.getRole()
    user.setRole(com.quest.etna.model.UserRole.ROLE_STUDENT);
  }

  @Test
  void testGenerateAndParseAccessToken() {
    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().name()));
    assertNotNull(accessToken);

    // Peut-on extraire le userId ?
    String userId = jwtTokenUtil.getUserIdFromToken(accessToken);
    assertEquals(String.valueOf(user.getId()), userId);

    // Le token doit contenir "access" comme type
    Claims claims = extractClaims(accessToken);
    assertEquals("access", claims.get("type", String.class));
    assertEquals(String.valueOf(user.getId()), claims.getSubject());
    assertTrue(claims.get("scope", String.class).contains(user.getRole().name()));
    assertNotNull(claims.get("jti"));
  }

  @Test
  void testGenerateAndParseRefreshToken() {
    String refreshToken = jwtTokenUtil.generateRefreshToken(user.getId());
    assertNotNull(refreshToken);

    Claims claims = extractClaims(refreshToken);
    assertEquals("refresh", claims.get("type", String.class));
    assertEquals(String.valueOf(user.getId()), claims.getSubject());
    assertNull(claims.get("scope"));
    assertNotNull(claims.get("jti"));
  }

  @Test
  void testValidateAccessToken_valid() {
    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().name()));
    boolean valid = jwtTokenUtil.validateAccessToken(accessToken, user);
    assertTrue(valid);
  }

  @Test
  void testValidateAccessToken_wrongUser() {
    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().name()));

    User fakeUser = new User();
    fakeUser.setId(999);
    fakeUser.setUsername("fake");
    fakeUser.setRole(com.quest.etna.model.UserRole.ROLE_STUDENT);

    assertFalse(jwtTokenUtil.validateAccessToken(accessToken, fakeUser));
  }

  @Test
  void testValidateAccessToken_wrongType() {
    String refreshToken = jwtTokenUtil.generateRefreshToken(user.getId());
    assertFalse(jwtTokenUtil.validateAccessToken(refreshToken, user));
  }

  @Test
  void testValidateAccessToken_expired() {
    // Génère un token avec expiration passée (hack: méthode privée via reflection)
    String expiredToken = TestUtils.generateExpiredToken(jwtTokenUtil, user.getId(), List.of(user.getRole().name()));
    assertFalse(jwtTokenUtil.validateAccessToken(expiredToken, user));
  }

  @Test
  void testIsRefreshTokenValid_valid() {
    String refreshToken = jwtTokenUtil.generateRefreshToken(user.getId());
    assertTrue(jwtTokenUtil.isRefreshTokenValid(refreshToken));
  }

  @Test
  void testIsRefreshTokenValid_wrongType() {
    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().name()));
    assertFalse(jwtTokenUtil.isRefreshTokenValid(accessToken));
  }

  @Test
  void testIsRefreshTokenValid_expired() {
    String expiredRefreshToken = TestUtils.generateExpiredRefreshToken(jwtTokenUtil, user.getId());
    assertFalse(jwtTokenUtil.isRefreshTokenValid(expiredRefreshToken));
  }

  @Test
  void testExtractClaim_customClaim() {
    String accessToken = jwtTokenUtil.generateAccessToken(user.getId(), List.of(user.getRole().name()));
    String type = jwtTokenUtil.extractClaim(accessToken, c -> c.get("type", String.class));
    assertEquals("access", type);
  }

  @Test
  void testValidateAccessToken_invalidToken() {
    assertFalse(jwtTokenUtil.validateAccessToken("invalid.token.here", user));
  }

  @Test
  void testIsRefreshTokenValid_invalidToken() {
    assertFalse(jwtTokenUtil.isRefreshTokenValid("invalid.token.here"));
  }

  private Claims extractClaims(String token) {
    return jwtTokenUtil.extractClaim(token, c -> c);
  }

  // --- Utilitaire pour tokens expirés ---
  static class TestUtils {
    static String generateExpiredToken(JwtTokenUtil jwtTokenUtil, int userId, List<String> roles) {
      // Copie la logique de buildToken mais avec expiration passée
      try {
        java.lang.reflect.Method buildToken = JwtTokenUtil.class.getDeclaredMethod(
            "buildToken", String.class, List.class, String.class, long.class);
        buildToken.setAccessible(true);
        // -1 pour expiration passée
        return (String) buildToken.invoke(jwtTokenUtil, String.valueOf(userId), roles, "access", -1000L);
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }

    static String generateExpiredRefreshToken(JwtTokenUtil jwtTokenUtil, int userId) {
      try {
        java.lang.reflect.Method buildToken = JwtTokenUtil.class.getDeclaredMethod(
            "buildToken", String.class, List.class, String.class, long.class);
        buildToken.setAccessible(true);
        return (String) buildToken.invoke(jwtTokenUtil, String.valueOf(userId), null, "refresh", -1000L);
      } catch (Exception e) {
        throw new RuntimeException(e);
      }
    }
  }
}