package com.tcnocenter.tcnocenter_backend.config.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class JwtService {
    private final SecretKey clave;

    public JwtService(@Value("${JWT_SECRET}") String secreto) {
        clave = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secreto));
    }

    public String emitir(String correo) {
        Instant ahora = Instant.now();
        return Jwts.builder()
                .subject(correo)
                .issuedAt(Date.from(ahora))
                .expiration(Date.from(ahora.plus(1, ChronoUnit.HOURS)))
                .signWith(clave)
                .compact();
    }

    public String leerCorreo(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload().getSubject();
    }
}

