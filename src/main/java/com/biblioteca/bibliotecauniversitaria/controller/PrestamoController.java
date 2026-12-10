package com.biblioteca.bibliotecauniversitaria.controller;

import com.biblioteca.bibliotecauniversitaria.dto.PrestamoRequest;
import com.biblioteca.bibliotecauniversitaria.dto.PrestamoResponse;
import com.biblioteca.bibliotecauniversitaria.service.PrestamoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
@Tag(name = "Préstamos", description = "Registro de préstamos y devoluciones de libros")
public class PrestamoController {

    private final PrestamoService prestamoService;

    public PrestamoController(PrestamoService prestamoService) {
        this.prestamoService = prestamoService;
    }

    @Operation(summary = "Registrar un préstamo (solo ADMIN)",
            description = "Transacción: crea el préstamo y baja el stock del libro en 1. Si algo falla, no se guarda ningún cambio.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Préstamo registrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos en la petición"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo el rol ADMIN puede registrar préstamos"),
            @ApiResponse(responseCode = "404", description = "El usuario o el libro no existen"),
            @ApiResponse(responseCode = "409", description = "El libro no tiene stock disponible")
    })
    @PostMapping
    public ResponseEntity<PrestamoResponse> registrar(@Valid @RequestBody PrestamoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(prestamoService.registrar(request));
    }

    @Operation(summary = "Registrar la devolución de un préstamo (solo ADMIN)",
            description = "Marca el préstamo como DEVUELTO y sube el stock del libro en 1.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Devolución registrada"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo el rol ADMIN puede registrar devoluciones"),
            @ApiResponse(responseCode = "404", description = "El préstamo no existe"),
            @ApiResponse(responseCode = "409", description = "El préstamo ya fue devuelto")
    })
    @PutMapping("/{id}/devolucion")
    public PrestamoResponse devolver(@PathVariable Long id) {
        return prestamoService.devolver(id);
    }

    @Operation(summary = "Listar todos los préstamos (solo ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de préstamos"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo el rol ADMIN puede ver todos los préstamos")
    })
    @GetMapping
    public List<PrestamoResponse> listar() {
        return prestamoService.listar();
    }

    @Operation(summary = "Listar los préstamos de un usuario (solo ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Préstamos del usuario"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido"),
            @ApiResponse(responseCode = "403", description = "Solo el rol ADMIN puede consultar préstamos de otros")
    })
    @GetMapping("/usuario/{usuarioId}")
    public List<PrestamoResponse> listarPorUsuario(@PathVariable Long usuarioId) {
        return prestamoService.listarPorUsuario(usuarioId);
    }

    @Operation(summary = "Ver mi historial de préstamos (usuario autenticado)",
            description = "Devuelve solo los préstamos de quien tiene la sesión iniciada.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historial del usuario autenticado"),
            @ApiResponse(responseCode = "401", description = "Falta el token o no es válido")
    })
    @GetMapping("/mis-prestamos")
    public List<PrestamoResponse> misPrestamos(Authentication authentication) {
        return prestamoService.listarPorCorreo(authentication.getName());
    }
}