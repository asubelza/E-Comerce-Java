package com.ecommerce.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class MangaControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;
    private String token;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
        token = obtainAccessToken("admin", "admin123");
    }

    private String obtainAccessToken(String username, String password) {
        String loginRequest = """
            {
                "username": "%s",
                "password": "%s"
            }
            """.formatted(username, password);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new HttpEntity<>(loginRequest, headers),
                String.class
        );

        try {
            JsonNode json = objectMapper.readTree(response.getBody());
            return json.get("data").get("accessToken").asText();
        } catch (Exception e) {
            return null;
        }
    }

    @Test
    @DisplayName("Debe obtener lista de mangas con paginación")
    void testGetAllMangas() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/mangas",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());

        try {
            JsonNode json = objectMapper.readTree(response.getBody());
            assertTrue(json.has("success"));
            assertTrue(json.get("success").asBoolean());
            assertTrue(json.get("data").has("content"));
            assertTrue(json.get("data").get("content").isArray());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Debe crear un manga exitosamente")
    void testCreateManga() {
        String requestBody = """
            {
                "nombre": "Test Manga",
                "precio": 999,
                "stock": 100
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/mangas",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());

        try {
            JsonNode json = objectMapper.readTree(response.getBody());
            assertTrue(json.get("data").has("id"));
            assertEquals("Test Manga", json.get("data").get("nombre").asText());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Debe fallar al crear manga con precio negativo")
    void testCreateMangaInvalidPrice() {
        String requestBody = """
            {
                "nombre": "Test Manga 2",
                "precio": -100,
                "stock": 100
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/mangas",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe fallar al crear manga sin nombre")
    void testCreateMangaWithoutName() {
        String requestBody = """
            {
                "nombre": "",
                "precio": 999,
                "stock": 100
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/mangas",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe obtener manga por ID")
    void testGetMangaById() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/mangas/1",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe asignar categoría a manga")
    void testAsignarCategoria() {
        String requestBody = """
            {
                "mangaId": 1,
                "categoriaId": 1
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/mangas/asignar-categoria",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
    }
}
