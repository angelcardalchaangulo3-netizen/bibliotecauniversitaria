package com.biblioteca.bibliotecauniversitaria.controller;

import com.biblioteca.bibliotecauniversitaria.dto.LibroRequest;
import com.biblioteca.bibliotecauniversitaria.dto.LibroResponse;
import com.biblioteca.bibliotecauniversitaria.service.LibroService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/libros")
@Tag(name = "Libros", description = "Operaciones para gestionar el catálogo de libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }

    @Operation(summary = "Listar todos los libros")
    @GetMapping
    public List<LibroResponse> listar() {
        return libroService.listar();
    }

    @Operation(summary = "Buscar un libro por ID")
    @GetMapping("/{id}")
    public LibroResponse buscarPorId(@PathVariable Long id) {
        return libroService.buscarPorId(id);
    }

    @Operation(summary = "Filtrar libros por título")
    @GetMapping("/filtrar")
    public List<LibroResponse> filtrar(@RequestParam String titulo) {
        return libroService.filtrarPorTitulo(titulo);
    }

    @Operation(summary = "Listar libros con stock disponible")
    @GetMapping("/disponibles")
    public List<LibroResponse> disponibles() {
        return libroService.listarDisponibles();
    }

    @Operation(summary = "Registrar un libro")
    @PostMapping
    public ResponseEntity<LibroResponse> guardar(@Valid @RequestBody LibroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(libroService.guardar(request));
    }

    @Operation(summary = "Actualizar un libro")
    @PutMapping("/{id}")
    public LibroResponse actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return libroService.actualizar(id, request);
    }

    @Operation(summary = "Eliminar un libro")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}