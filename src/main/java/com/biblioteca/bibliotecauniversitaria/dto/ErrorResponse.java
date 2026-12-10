package com.biblioteca.bibliotecauniversitaria.dto;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponse(LocalDateTime fecha, int estado, String mensaje, Map<String, String> detalles) {
}