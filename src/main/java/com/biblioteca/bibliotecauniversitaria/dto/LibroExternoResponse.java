package com.biblioteca.bibliotecauniversitaria.dto;

import java.util.List;

public record LibroExternoResponse(
        String titulo,
        List<String> autores,
        Integer anioPrimeraPublicacion,
        String fuente
) {
}