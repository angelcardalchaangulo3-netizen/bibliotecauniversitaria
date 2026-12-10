package com.biblioteca.bibliotecauniversitaria.repository;

import com.biblioteca.bibliotecauniversitaria.entity.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {

    List<Prestamo> findByUsuarioId(Long usuarioId);

    List<Prestamo> findByUsuarioCorreo(String correo);
}