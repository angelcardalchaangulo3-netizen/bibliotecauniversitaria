package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.dto.LibroRequest;
import com.biblioteca.bibliotecauniversitaria.dto.LibroResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Libro;
import com.biblioteca.bibliotecauniversitaria.exception.RecursoNoEncontradoException;
import com.biblioteca.bibliotecauniversitaria.mapper.LibroMapper;
import com.biblioteca.bibliotecauniversitaria.repository.LibroRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final LibroMapper libroMapper;

    public LibroService(LibroRepository libroRepository, LibroMapper libroMapper) {
        this.libroRepository = libroRepository;
        this.libroMapper = libroMapper;
    }

    public List<LibroResponse> listar() {
        return libroRepository.findAll().stream().map(libroMapper::aRespuesta).toList();
    }

    public LibroResponse buscarPorId(Long id) {
        return libroMapper.aRespuesta(obtenerLibro(id));
    }

    public List<LibroResponse> filtrarPorTitulo(String titulo) {
        return libroRepository.findByTituloContainingIgnoreCase(titulo)
                .stream().map(libroMapper::aRespuesta).toList();
    }

    public List<LibroResponse> listarDisponibles() {
        return libroRepository.buscarDisponibles()
                .stream().map(libroMapper::aRespuesta).toList();
    }

    public LibroResponse guardar(LibroRequest request) {
        Libro libro = libroMapper.aEntidad(request);
        return libroMapper.aRespuesta(libroRepository.save(libro));
    }

    public LibroResponse actualizar(Long id, LibroRequest request) {
        Libro libro = obtenerLibro(id);
        libro.setTitulo(request.titulo());
        libro.setAutor(request.autor());
        libro.setIsbn(request.isbn());
        libro.setStock(request.stock());
        return libroMapper.aRespuesta(libroRepository.save(libro));
    }

    public void eliminar(Long id) {
        libroRepository.delete(obtenerLibro(id));
    }

    private Libro obtenerLibro(Long id) {
        return libroRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el libro con id " + id));
    }
}