package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.dto.UsuarioRequest;
import com.biblioteca.bibliotecauniversitaria.dto.UsuarioResponse;
import com.biblioteca.bibliotecauniversitaria.entity.Rol;
import com.biblioteca.bibliotecauniversitaria.entity.Usuario;
import com.biblioteca.bibliotecauniversitaria.exception.RecursoNoEncontradoException;
import com.biblioteca.bibliotecauniversitaria.mapper.UsuarioMapper;
import com.biblioteca.bibliotecauniversitaria.repository.RolRepository;
import com.biblioteca.bibliotecauniversitaria.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, RolRepository rolRepository,
                          UsuarioMapper usuarioMapper, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.usuarioMapper = usuarioMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public UsuarioResponse registrar(UsuarioRequest request) {
        Usuario usuario = usuarioMapper.aEntidad(request);
        usuario.setContrasena(passwordEncoder.encode(request.contrasena()));

        Rol rolUsuario = rolRepository.findByNombre("USUARIO")
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el rol USUARIO"));
        usuario.getRoles().add(rolUsuario);

        return usuarioMapper.aRespuesta(usuarioRepository.save(usuario));
    }

    public List<UsuarioResponse> listar() {
        return usuarioRepository.findAll().stream().map(usuarioMapper::aRespuesta).toList();
    }

    public UsuarioResponse buscarPorId(Long id) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario con id " + id));
        return usuarioMapper.aRespuesta(usuario);
    }
}