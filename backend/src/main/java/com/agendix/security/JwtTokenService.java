package com.agendix.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Profile("!dev-password-reset")
public class JwtTokenService {

    private final JwtEncoder encoder;
    private final JwtDecoder decoder;
    private final String issuer;
    private final long expirationSeconds;

    public JwtTokenService(JwtEncoder encoder,
                           JwtDecoder decoder,
                           @Value("${security.jwt.issuer}") String issuer,
                           @Value("${security.jwt.expiration-seconds}") long expirationSeconds) {
        if (expirationSeconds <= 0) {
            throw new IllegalArgumentException("La expiración JWT debe ser positiva.");
        }
        this.encoder = encoder;
        this.decoder = decoder;
        this.issuer = issuer;
        this.expirationSeconds = expirationSeconds;
    }

    public String generate(AuthenticatedUser user) {
        Instant issuedAt = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getUsuarioId().toString())
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plus(expirationSeconds, ChronoUnit.SECONDS))
                .id(UUID.randomUUID().toString())
                .claim("negocioId", user.getNegocioId())
                .claim("rol", user.getRol().name());
        if (user.getEmpleadoId() != null) {
            claims.claim("empleadoId", user.getEmpleadoId());
        }
        return encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }

    public long getExpirationSeconds() {
        return expirationSeconds;
    }

    public Jwt decodeAndValidate(String token) {
        return decoder.decode(token);
    }
}
