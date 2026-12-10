package com.biblioteca.bibliotecauniversitaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PrestamoRequest(
        @Schema(description = "Id del usuario que recibe el libro", example = "2")
        @NotNull(message = "El id del usuario es obligatorio")
        Long usuarioId,

        @Schema(description = "Id del libro prestado", example = "1")
        @NotNull(message = "El id del libro es obligatorio")
        Long libroId
) {
}