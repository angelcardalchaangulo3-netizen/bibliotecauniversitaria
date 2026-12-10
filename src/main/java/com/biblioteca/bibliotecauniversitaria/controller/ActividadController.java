package com.biblioteca.bibliotecauniversitaria.controller;

import com.biblioteca.bibliotecauniversitaria.dto.ActividadResponse;
import com.biblioteca.bibliotecauniversitaria.service.ActividadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/actividad")
@Tag(name = "Actividad (MongoDB)", description = "Historial de préstamos y devoluciones guardado en MongoDB")
public class ActividadController {

    private final ActividadService actividadService;

    public ActividadController(ActividadService actividadService) {
        this.actividadService = actividadService;
    }

    @Operation(summary = "Ver el historial de actividad (solo ADMIN)")
    @GetMapping
    public List<ActividadResponse> listar() {
        return actividadService.listar();
    }
}