package com.valoragroup.infraestructura.seguridad;

import com.valoragroup.dominio.Usuario;

import java.util.Date;
import java.util.UUID;
import java.time.Instant;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;

@Component 
public class JwtService {
    private final SecretKey codigoSecreto;
    private final long duracionToken;

    public JwtService(@Value("${app.jwt.secret}") String codigoSecreto, @Value("${app.jwt.expiracion-minutos}") long duracionToken) {
        this.codigoSecreto = Keys.hmacShaKeyFor(codigoSecreto.getBytes());
        this.duracionToken = duracionToken;
    }

    public String generarToken(Usuario usuario) {
        Date ahora = new Date();
        Date expiracion = new Date(ahora.getTime() + duracionToken * 60 * 1000);


        return Jwts.builder()
                .subject(usuario.getCorreo())
                .claim("id", usuario.getId().toString())
                .issuedAt(ahora)
                .expiration(expiracion)
                .signWith(codigoSecreto)
                .compact();
    }

    private Claims extraerClaims(String token) {
        return Jwts.parser()
                .verifyWith(codigoSecreto)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extraerCorreo(String token) {
        return extraerClaims(token).getSubject();
    }

    public UUID extraerId(String token) {
        return UUID.fromString(extraerClaims(token).get("id", String.class));
    }

    public boolean esTokenValido(String token, String correoEsperado) {
        return extraerCorreo(token).equals(correoEsperado) && !estaExpirado(token);
    }

    private boolean estaExpirado(String token) {
        return extraerClaims(token).getExpiration().before(new Date());
    }

    public Instant extraerFechaExpiracion(String token) {
        return extraerClaims(token).getExpiration().toInstant();
    }
}