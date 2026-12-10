package com.biblioteca.bibliotecauniversitaria.mapper;

import com.biblioteca.bibliotecauniversitaria.dto.PrestamoResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Prestamo;
import org.springframework.stereotype.Component;

@Component
public class PrestamoMapper {

    public PrestamoResponse aRespuesta(Prestamo prestamo) {
        return new PrestamoResponse(
                prestamo.getId(),
                prestamo.getFechaPrestamo(),
                prestamo.getFechaDevolucion(),
                prestamo.getEstado(),
                prestamo.getUsuario().getId(),
                prestamo.getUsuario().getNombre(),
                prestamo.getLibro().getId(),
                prestamo.getLibro().getTitulo()
        );
    }
}