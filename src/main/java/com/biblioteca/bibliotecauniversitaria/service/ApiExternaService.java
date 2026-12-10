package com.biblioteca.bibliotecauniversitaria.service;

import com.biblioteca.bibliotecauniversitaria.dto.LibroExternoResponse;
import com.biblioteca.bibliotecauniversitaria.exception.RecursoNoEncontradoException;
import com.biblioteca.bibliotecauniversitaria.exception.ServicioExternoException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
public class ApiExternaService {

    private static final String FUENTE = "Open Library";

    private final RestClient restClient = RestClient.builder()
            .baseUrl("https://openlibrary.org")
            .defaultHeader("User-Agent", "BibliotecaUniversitaria/1.0")
            .build();

    // SÍNCRONO: el hilo espera la respuesta de Open Library antes de continuar
    public LibroExternoResponse consultarPorIsbn(String isbn) {
        String isbnLimpio = isbn.replace("-", "");
        List<LibroExternoResponse> resultados = consultar("isbn:" + isbnLimpio, 1);
        if (resultados.isEmpty()) {
            throw new RecursoNoEncontradoException("Open Library no tiene un libro con el ISBN " + isbn);
        }
        return resultados.get(0);
    }

    // ASÍNCRONO: la consulta corre en otro hilo y la respuesta llega después (CompletableFuture)
    public CompletableFuture<List<LibroExternoResponse>> buscarPorTituloAsync(String titulo) {
        return CompletableFuture.supplyAsync(() -> consultar(titulo, 5));
    }

    private List<LibroExternoResponse> consultar(String consulta, int limite) {
        try {
            RespuestaOpenLibrary respuesta = restClient.get()
                    .uri(u -> u.path("/search.json")
                            .queryParam("q", consulta)
                            .queryParam("fields", "title,author_name,first_publish_year")
                            .queryParam("limit", limite)
                            .build())
                    .retrieve()
                    .body(RespuestaOpenLibrary.class);

            if (respuesta == null || respuesta.docs() == null) {
                return List.of();
            }
            return respuesta.docs().stream()
                    .map(d -> new LibroExternoResponse(d.title(), d.autores(), d.anioPublicacion(), FUENTE))
                    .toList();
        } catch (RestClientException e) {
            throw new ServicioExternoException("No se pudo consultar Open Library en este momento");
        }
    }

    // Formas del JSON que devuelve Open Library (solo los campos que usamos)
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record RespuestaOpenLibrary(List<DocumentoOpenLibrary> docs) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record DocumentoOpenLibrary(
            String title,
            @JsonProperty("author_name") List<String> autores,
            @JsonProperty("first_publish_year") Integer anioPublicacion
    ) {
    }
}