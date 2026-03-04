package com.example.doctor_patient_service.service;

import java.util.Date;
import java.util.function.Function;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.example.doctor_patient_service.model.User;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

	private static final String SECRET = "ZmFrZXNlY3JldGtleWZvcmp3dHZhbGlkYXRpb25leGFtcGxlMTIz"; // 256-bit Base64

	private static final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(SECRET.getBytes());

	// ---------------- Generate Token ----------------
	public String generateToken(User user) {
		Date now = new Date();
		Date expiry = new Date(now.getTime() + 1000L * 60 * 60 * 10); // 10 hours

		return Jwts.builder().subject(user.getEmail()).issuedAt(now).expiration(expiry).signWith(SECRET_KEY) // Non-deprecated
																												// in
																												// 0.12.5
				.compact();
	}

	// ---------------- Extract Claims ----------------
	private Claims extractAllClaims(String token) {
		return Jwts.parser().verifyWith(SECRET_KEY).build().parseSignedClaims(token).getPayload();
	}

	public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
		return claimsResolver.apply(extractAllClaims(token));
	}

	// ---------------- Extract UserName/email ----------------
	public String extractUsername(String token) {
		return extractClaim(token, Claims::getSubject);
	}

	public String extractEmail(String token) {
		return extractUsername(token);
	}

	// ---------------- Token expiration check ----------------
	private Date extractExpiration(String token) {
		return extractClaim(token, Claims::getExpiration);
	}

	private boolean isTokenExpired(String token) {
		return extractExpiration(token).before(new Date());
	}

	// ---------------- Validate token ----------------
	public boolean isTokenValid(String token, UserDetails userDetails) {
		String username = extractUsername(token);
		return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
	}
}