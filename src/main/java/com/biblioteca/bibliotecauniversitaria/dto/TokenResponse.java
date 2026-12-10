package com.biblioteca.bibliotecauniversitaria.dto;

public record TokenResponse(String accessToken, String refreshToken, String tipo) {
}