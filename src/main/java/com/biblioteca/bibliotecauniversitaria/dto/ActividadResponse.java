package com.biblioteca.bibliotecauniversitaria.dto;

import java.time.LocalDateTime;

public record ActividadResponse(
        String id,
        String accion,
        Long usuarioId,
        String usuarioNombre,
        Long libroId,
        String libroTitulo,
        LocalDateTime fecha
) {
}