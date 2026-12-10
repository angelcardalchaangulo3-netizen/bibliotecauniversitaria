package com.biblioteca.bibliotecauniversitaria.mapper;

import com.biblioteca.bibliotecauniversitaria.dto.UsuarioRequest;
import com.biblioteca.bibliotecauniversitaria.dto.UsuarioResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Rol;
import com.biblioteca.bibliotecauniversitaria.entity.Usuario;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class UsuarioMapper {

    public Usuario aEntidad(UsuarioRequest request) {
        Usuario usuario = new Usuario();
        usuario.setNombre(request.nombre());
        usuario.setCorreo(request.correo());
        return usuario;
    }

    public UsuarioResponse aRespuesta(Usuario usuario) {
        return new UsuarioResponse(
                usuario.getId(),
                usuario.getNombre(),
                usuario.getCorreo(),
                usuario.getRoles().stream().map(Rol::getNombre).collect(Collectors.toSet())
        );
    }
}