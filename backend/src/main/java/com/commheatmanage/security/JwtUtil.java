package com.commheatmanage.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.security.Key;
import java.util.Date;

@Component
public class JwtUtil {
	@Value("${commheat.jwt.secret}")
	private String secret;

	@Value("${commheat.jwt.expiration:3600}")
	private long expirationSeconds;

	private Key key;

	@PostConstruct
	public void init() {
		// Ensure the secret is at least 32 bytes for HS256
		byte[] keyBytes = secret.getBytes();
		if (keyBytes.length < 32) {
			throw new IllegalArgumentException("JWT secret must be at least 32 bytes for HS256 algorithm, current length: " + keyBytes.length);
		}
		this.key = Keys.hmacShaKeyFor(keyBytes);
	}

	public String generateToken(String username) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + expirationSeconds * 1000);
		return Jwts.builder()
				.setSubject(username)
				.setIssuedAt(now)
				.setExpiration(exp)
				// role can be added by overloaded method
				.signWith(key, SignatureAlgorithm.HS256)
				.compact();
	}

	/**
	 * 生成包含角色的 token（简易实现）
	 */
	public String generateToken(String username, String role) {
		Date now = new Date();
		Date exp = new Date(now.getTime() + expirationSeconds * 1000);
		return Jwts.builder()
				.setSubject(username)
				.claim("role", role)
				.setIssuedAt(now)
				.setExpiration(exp)
				.signWith(key, SignatureAlgorithm.HS256)
				.compact();
	}

	public String getRoleFromToken(String token) {
		Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
		Object r = claims.get("role");
		return r != null ? String.valueOf(r) : null;
	}

	public boolean validateToken(String token) {
		try {
			Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public String getUsernameFromToken(String token) {
		Claims claims = Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
		return claims.getSubject();
	}
}
