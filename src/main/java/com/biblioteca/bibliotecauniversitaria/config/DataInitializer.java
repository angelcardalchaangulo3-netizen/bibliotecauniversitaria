package com.biblioteca.bibliotecauniversitaria.config;

import com.biblioteca.bibliotecauniversitaria.entity.Rol;
import com.biblioteca.bibliotecauniversitaria.entity.Usuario;
import com.biblioteca.bibliotecauniversitaria.repository.RolRepository;
import com.biblioteca.bibliotecauniversitaria.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RolRepository rolRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RolRepository rolRepository, UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder) {
        this.rolRepository = rolRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        Rol rolAdmin = crearRolSiNoExiste("ADMIN");
        crearRolSiNoExiste("USUARIO");

        if (!usuarioRepository.existsByCorreo("admin@biblioteca.com")) {
            Usuario admin = new Usuario();
            admin.setNombre("Administrador");
            admin.setCorreo("admin@biblioteca.com");
            admin.setContrasena(passwordEncoder.encode("admin123"));
            admin.getRoles().add(rolAdmin);
            usuarioRepository.save(admin);
        }
    }

    private Rol crearRolSiNoExiste(String nombre) {
        return rolRepository.findByNombre(nombre).orElseGet(() -> {
            Rol rol = new Rol();
            rol.setNombre(nombre);
            return rolRepository.save(rol);
        });
    }
}