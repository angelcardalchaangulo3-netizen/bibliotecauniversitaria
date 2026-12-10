package com.biblioteca.bibliotecauniversitaria.mongo;

import com.biblioteca.bibliotecauniversitaria.document.RegistroActividad;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface RegistroActividadRepository extends MongoRepository<RegistroActividad, String> {

    List<RegistroActividad> findAllByOrderByFechaDesc();
}