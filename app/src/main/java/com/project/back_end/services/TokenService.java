package com.project.back_end.services;

import com.project.back_end.repo.AdminRepository;
import com.project.back_end.repo.DoctorRepository;
import com.project.back_end.repo.PatientRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Generates, parses and validates JWT tokens.
 * The token subject is the user's identifier: username for Admin,
 * email for Doctor and Patient.
 */
@Component
public class TokenService {

    private static final long EXPIRATION_MILLIS = 7L * 24 * 60 * 60 * 1000; // 7 days

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    @Value("${jwt.secret}")
    private String jwtSecret;

    public TokenService(AdminRepository adminRepository,
                        DoctorRepository doctorRepository,
                        PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    /**
     * Returns the HMAC-SHA key built from the configured jwt.secret.
     * The secret must be at least 32 bytes (256 bits) long.
     */
    public SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Generates a signed JWT whose subject is the given identifier,
     * valid for 7 days from now.
     */
    public String generateToken(String identifier) {
        Date now = new Date();
        return Jwts.builder()
                .subject(identifier)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + EXPIRATION_MILLIS))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Verifies the token's signature and expiration and returns its subject.
     *
     * @throws io.jsonwebtoken.JwtException if the token is invalid or expired
     */
    public String extractIdentifier(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Alias of {@link #extractIdentifier(String)}, used where the identifier
     * is known to be an email (Doctor and Patient tokens).
     */
    public String extractEmail(String token) {
        return extractIdentifier(token);
    }

    /**
     * Checks that the token is valid and that its subject belongs to an
     * existing user of the given type ("admin", "doctor" or "patient").
     *
     * @return true if valid; false if the token is invalid, expired, or the user does not exist
     */
    public boolean validateToken(String token, String user) {
        try {
            String identifier = extractIdentifier(token);
            if (identifier == null || user == null) {
                return false;
            }
            return switch (user.toLowerCase()) {
                case "admin" -> adminRepository.findByUsername(identifier) != null;
                case "doctor" -> doctorRepository.findByEmail(identifier) != null;
                case "patient" -> patientRepository.findByEmail(identifier) != null;
                default -> false;
            };
        } catch (Exception e) {
            return false;
        }
    }
}
