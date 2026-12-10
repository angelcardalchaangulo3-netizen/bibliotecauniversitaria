package com.biblioteca.bibliotecauniversitaria.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LibroRequest(
        @Schema(description = "Título del libro", example = "Cien años de soledad")
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede pasar de 150 caracteres")
        String titulo,

        @Schema(description = "Autor del libro", example = "Gabriel García Márquez")
        @NotBlank(message = "El autor es obligatorio")
        String autor,

        @Schema(description = "Código ISBN, único por libro", example = "978-0307474728")
        @NotBlank(message = "El ISBN es obligatorio")
        String isbn,

        @Schema(description = "Ejemplares disponibles para préstamo", example = "5")
        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock
) {
}