package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.document.RegistroActividad;
import com.biblioteca.bibliotecauniversitaria.dto.ActividadResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Prestamo;
import com.biblioteca.bibliotecauniversitaria.mongo.RegistroActividadRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ActividadService {

    private static final Logger log = LoggerFactory.getLogger(ActividadService.class);

    private final RegistroActividadRepository actividadRepository;

    public ActividadService(RegistroActividadRepository actividadRepository) {
        this.actividadRepository = actividadRepository;
    }

    // Guarda el movimiento en MongoDB. Si Mongo falla, el préstamo no se pierde.
    public void registrar(String accion, Prestamo prestamo) {
        try {
            RegistroActividad registro = new RegistroActividad();
            registro.setAccion(accion);
            registro.setUsuarioId(prestamo.getUsuario().getId());
            registro.setUsuarioNombre(prestamo.getUsuario().getNombre());
            registro.setLibroId(prestamo.getLibro().getId());
            registro.setLibroTitulo(prestamo.getLibro().getTitulo());
            registro.setFecha(LocalDateTime.now());
            actividadRepository.save(registro);
        } catch (Exception e) {
            log.warn("No se pudo guardar la actividad en MongoDB: {}", e.getMessage());
        }
    }

    public List<ActividadResponse> listar() {
        return actividadRepository.findAllByOrderByFechaDesc().stream()
                .map(r -> new ActividadResponse(r.getId(), r.getAccion(), r.getUsuarioId(),
                        r.getUsuarioNombre(), r.getLibroId(), r.getLibroTitulo(), r.getFecha()))
                .toList();
    }
}