package com.biblioteca.bibliotecauniversitaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest(
        @Schema(description = "Nombre completo", example = "Miguel")
        @NotBlank(message = "El nombre es obligatorio")
        String nombre,

        @Schema(description = "Correo, único por usuario", example = "miguel@correo.com")
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no tiene un formato válido")
        String correo,

        @Schema(description = "Contraseña (mínimo 6 caracteres)", example = "123456")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String contrasena
) {
}