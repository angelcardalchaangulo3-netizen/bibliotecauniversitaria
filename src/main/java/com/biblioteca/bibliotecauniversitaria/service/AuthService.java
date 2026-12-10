package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.dto.LoginRequest;
import com.biblioteca.bibliotecauniversitaria.dto.RefreshRequest;
import com.biblioteca.bibliotecauniversitaria.dto.TokenResponse;
import com.biblioteca.bibliotecauniversitaria.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public TokenResponse login(LoginRequest request) {
        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));

        String correo = autenticacion.getName();
        return new TokenResponse(jwtService.generarTokenAcceso(correo),
                jwtService.generarTokenRefresco(correo), "Bearer");
    }

    public TokenResponse refrescar(RefreshRequest request) {
        if (!jwtService.esValido(request.refreshToken(), "REFRESCO")) {
            throw new BadCredentialsException("El token de refresco no es válido o ya expiró");
        }
        String correo = jwtService.obtenerCorreo(request.refreshToken());
        return new TokenResponse(jwtService.generarTokenAcceso(correo), request.refreshToken(), "Bearer");
    }
}