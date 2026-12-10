package com.biblioteca.bibliotecauniversitaria.repository;

import com.biblioteca.bibliotecauniversitaria.entity.Libro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    // Query 1: Spring arma la consulta solo por el nombre del método
    List<Libro> findByTituloContainingIgnoreCase(String titulo);

    // Query 2: consulta escrita por nosotros (solo libros con stock)
    @Query("SELECT l FROM Libro l WHERE l.stock > 0 ORDER BY l.titulo")
    List<Libro> buscarDisponibles();
}