package com.quest.etna.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import io.jsonwebtoken.JwtException;
import com.quest.etna.model.User;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.List;

import javax.crypto.SecretKey;

@Component
public class JwtTokenUtil implements Serializable {

	private final long accessTokenExpiration = 1000L * 60 * 60 * 24; // 1 jour
	private final long refreshTokenExpiration = 1000L * 60 * 60 * 24 * 7; // 7 jours
	private final String secretKey = "IyNldG5hX3F1ZXN0XzIwMjMjI2V0bmFfcXVlc3RfMjAyMyMjZXRuYV9xdWVzdF8yMDIzIyM=";

	// Récupérer l'ID utilisateur du token
	public String getUserIdFromToken(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		final Claims claims = extractAllClaims(token);
		return claimsResolver.apply(claims);
	}

	// Générer un access token
	public String generateAccessToken(int userId, List<String> roles) {
		return buildToken(String.valueOf(userId), roles, "access", accessTokenExpiration);
	}

	// Générer un refresh token
	public String generateRefreshToken(int userId) {
		return buildToken(String.valueOf(userId), null, "refresh", refreshTokenExpiration);
	}

	private String buildToken(String subject, List<String> roles, String tokenType, long expiration) {
		Map<String, Object> claims = new HashMap<>();

		// Ajout des claims standards
		claims.put("type", tokenType);
		if (roles != null) {
			claims.put("scope", String.join(",", roles));
		}
		claims.put("jti", UUID.randomUUID().toString());

		return Jwts.builder()
				.claims(claims)
				.subject(subject)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis() + expiration))
				.signWith(getSignInKey(), Jwts.SIG.HS256)
				.compact();
	}

	// Valider le token
	public boolean validateAccessToken(String token, UserDetails userDetails) {
		try {
			final Claims claims = extractAllClaims(token);
			final String userId = claims.getSubject(); // éviter double parsing
			final String tokenType = claims.get("type", String.class);

			boolean isCorrectType = "access".equals(tokenType);
			boolean isNotExpired = claims.getExpiration().after(new Date());
			boolean isValidUser = String.valueOf(((User) userDetails).getId()).equals(userId);

			return isValidUser && isNotExpired && isCorrectType;
		} catch (JwtException e) {
			return false;
		}
	}

	public boolean isRefreshTokenValid(String token) {
		try {
			Claims claims = extractAllClaims(token);
			boolean notExpired = claims.getExpiration().after(new Date());
			boolean isRefreshToken = "refresh".equals(claims.get("type", String.class));
			return notExpired && isRefreshToken;
		} catch (JwtException e) {
			return false;
		}
	}

	private Claims extractAllClaims(String token) {
		return Jwts.parser()
				.verifyWith(getSignInKey())
				.build()
				.parseSignedClaims(token)
				.getPayload();
	}

	private SecretKey getSignInKey() {
		byte[] keyBytes = Decoders.BASE64.decode(secretKey);
		return Keys.hmacShaKeyFor(keyBytes);
	}
}