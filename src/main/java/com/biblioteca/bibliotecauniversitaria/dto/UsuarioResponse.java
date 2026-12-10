package com.biblioteca.bibliotecauniversitaria.dto;

import java.util.Set;

public record UsuarioResponse(Long id, String nombre, String correo, Set<String> roles) {
}