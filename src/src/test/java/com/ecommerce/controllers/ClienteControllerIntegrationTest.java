package com.ecommerce.controllers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
class ClienteControllerIntegrationTest {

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
    @DisplayName("Debe obtener lista de clientes con paginación")
    void testGetAllClientes() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/clientes",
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
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Debe crear un cliente exitosamente")
    void testCreateCliente() {
        String requestBody = """
            {
                "nombre": "Test",
                "apellido": "Cliente",
                "dni": 99999999,
                "membresia": "Oro",
                "edad": 25
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/clientes",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());

        try {
            JsonNode json = objectMapper.readTree(response.getBody());
            assertTrue(json.get("data").has("id"));
            assertEquals("Test", json.get("data").get("nombre").asText());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    @DisplayName("Debe fallar al crear cliente con datos inválidos")
    void testCreateClienteInvalid() {
        String requestBody = """
            {
                "nombre": "A",
                "apellido": "",
                "dni": 123,
                "membresia": "",
                "edad": 10
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/clientes",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe denegar acceso sin token")
    void testGetClientesWithoutToken() {
        HttpHeaders headers = new HttpHeaders();

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/clientes",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe obtener cliente por ID")
    void testGetClienteById() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/clientes/1",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe retornar 404 para cliente inexistente")
    void testGetClienteNotFound() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/api/clientes/999999",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
    }
}
