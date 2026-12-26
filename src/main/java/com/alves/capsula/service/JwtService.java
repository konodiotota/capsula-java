package com.alves.capsula.service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final long expirationInSeconds;

    public JwtService(JwtEncoder jwtEncoder,@Value("${jwt.expiration}") long expirationInSeconds) {
        this.jwtEncoder = jwtEncoder;
        this.expirationInSeconds = expirationInSeconds;
    }

    public String gerarToken(UserDetails userDetails) {
        Instant agora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder().issuer("capsula").subject(userDetails.getUsername()).issuedAt(agora).expiresAt(agora.plus(expirationInSeconds, ChronoUnit.SECONDS)).claim("roles", userDetails.getAuthorities().stream().map(authority -> authority.getAuthority()).toList()).build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();

        return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long getExpirationInSeconds() {
        return expirationInSeconds;
    }
}
