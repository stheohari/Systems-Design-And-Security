package com.team26.project.service;

import com.team26.project.dto.TokenDTO;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.stream.Collectors;

@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtDecoder jwtDecoder;
    public TokenService(JwtEncoder jwtEncoder, JwtDecoder decoder) {
        this.jwtEncoder = jwtEncoder;
        this.jwtDecoder = decoder;
    }
    public String extractEmail(String token) throws JwtException {
        Jwt jwt = jwtDecoder.decode(token);
        return jwt.getSubject();
    }

    public TokenDTO generateToken(Collection<? extends GrantedAuthority> authorities, String email) {
        Instant now = Instant.now();
        String scope = authorities.stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(" "));
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("self")
                .issuedAt(now)
                .expiresAt(now.plus(2, ChronoUnit.HOURS))
                .subject(email)
                .claim("scope", scope)
                .build();
        return new TokenDTO(this.jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue());
    }
}