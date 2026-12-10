package com.biblioteca.bibliotecauniversitaria.config;

import com.biblioteca.bibliotecauniversitaria.security.JwtAuthenticationFilter;
import com.biblioteca.bibliotecauniversitaria.security.ManejadorAccesoDenegado;
import com.biblioteca.bibliotecauniversitaria.security.ManejadorNoAutenticado;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final ManejadorNoAutenticado noAutenticado;
    private final ManejadorAccesoDenegado accesoDenegado;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter, ManejadorNoAutenticado noAutenticado,
                          ManejadorAccesoDenegado accesoDenegado) {
        this.jwtFilter = jwtFilter;
        this.noAutenticado = noAutenticado;
        this.accesoDenegado = accesoDenegado;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(noAutenticado)
                        .accessDeniedHandler(accesoDenegado))
                .authorizeHttpRequests(auth -> auth
                        // Rutas públicas
                        .requestMatchers("/api/auth/**", "/api/usuarios/registro").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        // Libros: cualquiera con sesión consulta; solo ADMIN modifica
                        .requestMatchers(HttpMethod.GET, "/api/libros/**").authenticated()
                        .requestMatchers("/api/libros/**").hasRole("ADMIN")
                        // Préstamos: el usuario ve solo su historial; el resto es de ADMIN
                        .requestMatchers("/api/prestamos/mis-prestamos").authenticated()
                        .requestMatchers("/api/prestamos/**").hasRole("ADMIN")
                        // Historial de actividad (MongoDB): solo ADMIN
                        .requestMatchers("/api/actividad/**").hasRole("ADMIN")
                        // Usuarios: solo ADMIN
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuracion) throws Exception {
        return configuracion.getAuthenticationManager();
    }
}