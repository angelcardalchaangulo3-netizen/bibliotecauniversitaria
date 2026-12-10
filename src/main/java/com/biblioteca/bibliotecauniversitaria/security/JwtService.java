package com.biblioteca.bibliotecauniversitaria.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtService {

    private final SecretKey clave;
    private final long expiracionAcceso;
    private final long expiracionRefresco;

    public JwtService(@Value("${jwt.secret}") String secreto,
                      @Value("${jwt.access-expiration-ms}") long expiracionAcceso,
                      @Value("${jwt.refresh-expiration-ms}") long expiracionRefresco) {
        this.clave = Keys.hmacShaKeyFor(secreto.getBytes(StandardCharsets.UTF_8));
        this.expiracionAcceso = expiracionAcceso;
        this.expiracionRefresco = expiracionRefresco;
    }

    public String generarTokenAcceso(String correo) {
        return construir(correo, "ACCESO", expiracionAcceso);
    }

    public String generarTokenRefresco(String correo) {
        return construir(correo, "REFRESCO", expiracionRefresco);
    }

    private String construir(String correo, String tipo, long duracion) {
        Date ahora = new Date();
        return Jwts.builder()
                .subject(correo)
                .claim("tipo", tipo)
                .issuedAt(ahora)
                .expiration(new Date(ahora.getTime() + duracion))
                .signWith(clave)
                .compact();
    }

    private Claims leer(String token) {
        return Jwts.parser().verifyWith(clave).build().parseSignedClaims(token).getPayload();
    }

    // Revisa que el token tenga firma correcta, no haya expirado y sea del tipo esperado
    public boolean esValido(String token, String tipoEsperado) {
        try {
            return tipoEsperado.equals(leer(token).get("tipo", String.class));
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    public String obtenerCorreo(String token) {
        return leer(token).getSubject();
    }
}