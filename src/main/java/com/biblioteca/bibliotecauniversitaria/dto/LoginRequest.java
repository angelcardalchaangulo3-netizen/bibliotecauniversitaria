package com.biblioteca.bibliotecauniversitaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(description = "Correo del usuario", example = "admin@biblioteca.com")
        @NotBlank(message = "El correo es obligatorio")
        String correo,

        @Schema(description = "Contraseña del usuario", example = "admin123")
        @NotBlank(message = "La contraseña es obligatoria")
        String contrasena
) {
}