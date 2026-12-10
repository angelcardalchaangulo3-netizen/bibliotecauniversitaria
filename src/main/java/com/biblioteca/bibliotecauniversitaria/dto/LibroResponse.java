package com.biblioteca.bibliotecauniversitaria.dto;

public record LibroResponse(Long id, String titulo, String autor, String isbn, Integer stock) {
}