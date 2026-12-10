package com.biblioteca.bibliotecauniversitaria.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        String nombreEsquema = "bearerAuth";
        return new OpenAPI()
                .info(new Info()
                        .title("API de Biblioteca Universitaria")
                        .version("1.0")
                        .description("Gestión de libros, usuarios y préstamos con autenticación JWT y roles"))
                .addSecurityItem(new SecurityRequirement().addList(nombreEsquema))
                .components(new Components().addSecuritySchemes(nombreEsquema,
                        new SecurityScheme()
                                .name(nombreEsquema)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}