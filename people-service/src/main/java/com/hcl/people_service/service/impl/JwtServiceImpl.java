package com.hcl.people_service.service.impl;

import com.hcl.people_service.model.User;
import com.hcl.people_service.service.*;
import org.springframework.stereotype.Service;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.*;

@Service
public class JwtServiceImpl implements JwtService {
    private final JwtEncoder encoder;
    private final String issuer;
    private final long expiration;

    public JwtServiceImpl(
            JwtEncoder encoder,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.expiration}") long expiration) {
        this.encoder = encoder;
        this.issuer = issuer;
        this.expiration = expiration;
    }

    @Override
    public String generateToken(User user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(issuer)
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expiration))
                .claim("email", user.getEmail())
                .claim("role", user.getRole().getName().name())
                .claim("session_version", user.getSessionVersion())
                .build();
        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }
}
