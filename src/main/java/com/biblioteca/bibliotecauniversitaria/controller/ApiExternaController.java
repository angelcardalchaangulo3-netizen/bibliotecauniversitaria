package com.biblioteca.bibliotecauniversitaria.controller;

import com.biblioteca.bibliotecauniversitaria.dto.LibroExternoResponse;
import com.biblioteca.bibliotecauniversitaria.service.ApiExternaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/externo")
@Tag(name = "API externa (Open Library)", description = "Consulta de datos de libros en un servicio externo")
public class ApiExternaController {

    private final ApiExternaService apiExternaService;

    public ApiExternaController(ApiExternaService apiExternaService) {
        this.apiExternaService = apiExternaService;
    }

    @Operation(summary = "Consulta SÍNCRONA: datos de un libro por ISBN")
    @GetMapping("/libros/isbn/{isbn}")
    public LibroExternoResponse porIsbn(@PathVariable String isbn) {
        return apiExternaService.consultarPorIsbn(isbn);
    }

    @Operation(summary = "Consulta ASÍNCRONA: buscar libros por título")
    @GetMapping("/libros/buscar")
    public CompletableFuture<List<LibroExternoResponse>> buscarPorTitulo(@RequestParam String titulo) {
        return apiExternaService.buscarPorTituloAsync(titulo);
    }
}