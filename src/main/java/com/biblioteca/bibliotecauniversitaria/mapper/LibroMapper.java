package com.biblioteca.bibliotecauniversitaria.mapper;

import com.biblioteca.bibliotecauniversitaria.dto.LibroRequest;
import com.biblioteca.bibliotecauniversitaria.dto.LibroResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Libro;
import org.springframework.stereotype.Component;

@Component
public class LibroMapper {

    public Libro aEntidad(LibroRequest request) {
        Libro libro = new Libro();
        libro.setTitulo(request.titulo());
        libro.setAutor(request.autor());
        libro.setIsbn(request.isbn());
        libro.setStock(request.stock());
        return libro;
    }

    public LibroResponse aRespuesta(Libro libro) {
        return new LibroResponse(libro.getId(), libro.getTitulo(), libro.getAutor(),
                libro.getIsbn(), libro.getStock());
    }
}