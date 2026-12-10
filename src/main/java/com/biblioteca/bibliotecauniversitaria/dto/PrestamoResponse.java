package com.biblioteca.bibliotecauniversitaria.dto;

import java.time.LocalDate;

public record PrestamoResponse(
        Long id,
        LocalDate fechaPrestamo,
        LocalDate fechaDevolucion,
        String estado,
        Long usuarioId,
        String usuarioNombre,
        Long libroId,
        String libroTitulo
) {
}