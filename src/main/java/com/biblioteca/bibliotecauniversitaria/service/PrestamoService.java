package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.dto.PrestamoRequest;
import com.biblioteca.bibliotecauniversitaria.dto.PrestamoResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Libro;
import com.biblioteca.bibliotecauniversitaria.entity.Prestamo;
import com.biblioteca.bibliotecauniversitaria.entity.Usuario;
import com.biblioteca.bibliotecauniversitaria.exception.OperacionInvalidaException;
import com.biblioteca.bibliotecauniversitaria.exception.RecursoNoEncontradoException;
import com.biblioteca.bibliotecauniversitaria.mapper.PrestamoMapper;
import com.biblioteca.bibliotecauniversitaria.repository.LibroRepository;
import com.biblioteca.bibliotecauniversitaria.repository.PrestamoRepository;
import com.biblioteca.bibliotecauniversitaria.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class PrestamoService {

    private final PrestamoRepository prestamoRepository;
    private final UsuarioRepository usuarioRepository;
    private final LibroRepository libroRepository;
    private final PrestamoMapper prestamoMapper;
    private final ActividadService actividadService;

    public PrestamoService(PrestamoRepository prestamoRepository, UsuarioRepository usuarioRepository,
                           LibroRepository libroRepository, PrestamoMapper prestamoMapper,
                           ActividadService actividadService) {
        this.prestamoRepository = prestamoRepository;
        this.usuarioRepository = usuarioRepository;
        this.libroRepository = libroRepository;
        this.prestamoMapper = prestamoMapper;
        this.actividadService = actividadService;
    }

    // TRANSACCIÓN: crear el préstamo y bajar el stock van juntos.
    // Si algo falla, ninguno de los dos cambios se guarda.
    @Transactional
    public PrestamoResponse registrar(PrestamoRequest request) {
        Usuario usuario = usuarioRepository.findById(request.usuarioId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el usuario con id " + request.usuarioId()));

        Libro libro = libroRepository.findById(request.libroId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe el libro con id " + request.libroId()));

        if (libro.getStock() <= 0) {
            throw new OperacionInvalidaException("No hay stock disponible del libro: " + libro.getTitulo());
        }

        libro.setStock(libro.getStock() - 1);
        libroRepository.save(libro);

        Prestamo prestamo = new Prestamo();
        prestamo.setUsuario(usuario);
        prestamo.setLibro(libro);
        prestamo.setFechaPrestamo(LocalDate.now());
        prestamo.setEstado("ACTIVO");

        Prestamo guardado = prestamoRepository.save(prestamo);
        actividadService.registrar("PRESTAMO", guardado);
        return prestamoMapper.aRespuesta(guardado);
    }

    @Transactional
    public PrestamoResponse devolver(Long id) {
        Prestamo prestamo = prestamoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el préstamo con id " + id));

        if ("DEVUELTO".equals(prestamo.getEstado())) {
            throw new OperacionInvalidaException("Este préstamo ya fue devuelto");
        }

        Libro libro = prestamo.getLibro();
        libro.setStock(libro.getStock() + 1);
        libroRepository.save(libro);

        prestamo.setFechaDevolucion(LocalDate.now());
        prestamo.setEstado("DEVUELTO");

        Prestamo guardado = prestamoRepository.save(prestamo);
        actividadService.registrar("DEVOLUCION", guardado);
        return prestamoMapper.aRespuesta(guardado);
    }

    public List<PrestamoResponse> listar() {
        return prestamoRepository.findAll().stream().map(prestamoMapper::aRespuesta).toList();
    }

    public List<PrestamoResponse> listarPorUsuario(Long usuarioId) {
        return prestamoRepository.findByUsuarioId(usuarioId)
                .stream().map(prestamoMapper::aRespuesta).toList();
    }

    public List<PrestamoResponse> listarPorCorreo(String correo) {
        return prestamoRepository.findByUsuarioCorreo(correo)
                .stream().map(prestamoMapper::aRespuesta).toList();
    }
}