package com.agendix.security;

import com.agendix.enums.NombreRol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtTokenServiceTest {

    private JwtTokenService tokenService;
    private JwtEncoder encoder;

    @BeforeEach
    void setUp() {
        SecretKey secretKey = new SecretKeySpec(new byte[32], "HmacSHA256");
        encoder = NimbusJwtEncoder.withSecretKey(secretKey).build();
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("https://agendix.local"));
        tokenService = new JwtTokenService(encoder, decoder, "https://agendix.local", 900);
    }

    @Test
    void generaYValidaTokenConClaimsMinimos() {
        AuthenticatedUser user = new AuthenticatedUser(10L, 20L, 30L, "Admin Demo",
                "admin@example.com", "hash-no-se-incluye", NombreRol.ADMINISTRADOR);

        Jwt jwt = tokenService.decodeAndValidate(tokenService.generate(user));

        assertEquals("10", jwt.getSubject());
        assertEquals(20L, ((Number) jwt.getClaim("negocioId")).longValue());
        assertEquals("ADMINISTRADOR", jwt.getClaimAsString("rol"));
        assertEquals("https://agendix.local", jwt.getIssuer().toString());
        assertNotNull(jwt.getId());
        assertNotNull(jwt.getExpiresAt());
    }

    @Test
    void rechazaTokenManipulado() {
        AuthenticatedUser user = new AuthenticatedUser(10L, 20L, null, "Admin Demo",
                "admin@example.com", "hash-no-se-incluye", NombreRol.ADMINISTRADOR);
        String token = tokenService.generate(user);
        int signatureStart = token.lastIndexOf('.') + 1;
        char originalSignatureCharacter = token.charAt(signatureStart);
        char manipulatedSignatureCharacter = originalSignatureCharacter == 'a' ? 'b' : 'a';
        String manipulated = token.substring(0, signatureStart)
                + manipulatedSignatureCharacter
                + token.substring(signatureStart + 1);

        assertThrows(JwtException.class, () -> tokenService.decodeAndValidate(manipulated));
    }

    @Test
    void rechazaTokenExpirado() {
        Instant now = Instant.now();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().issuer("https://agendix.local").subject("10").issuedAt(now.minusSeconds(120))
                        .expiresAt(now.minusSeconds(60)).claim("negocioId", 20L).claim("rol", "ADMINISTRADOR")
                        .build())).getTokenValue();

        assertThrows(JwtException.class, () -> tokenService.decodeAndValidate(token));
    }
}
