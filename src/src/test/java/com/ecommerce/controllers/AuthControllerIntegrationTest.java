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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port;
    }

    @Test
    @DisplayName("Debe registrar un usuario exitosamente")
    void testRegisterSuccess() throws Exception {
        String requestBody = """
            {
                "username": "testuser",
                "email": "test@example.com",
                "password": "password123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
        assertNotNull(response.getBody());

        JsonNode json = objectMapper.readTree(response.getBody());
        assertTrue(json.has("success"));
        assertTrue(json.get("success").asBoolean());
        assertTrue(json.get("data").has("accessToken"));
        assertTrue(json.get("data").has("refreshToken"));
    }

    @Test
    @DisplayName("Debe iniciar sesión exitosamente")
    void testLoginSuccess() {
        String requestBody = """
            {
                "username": "admin",
                "password": "admin123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
        assertNotNull(response.getBody());
    }

    @Test
    @DisplayName("Debe fallar login con credenciales inválidas")
    void testLoginInvalidCredentials() {
        String requestBody = """
            {
                "username": "admin",
                "password": "wrongpassword"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe validar email inválido en registro")
    void testRegisterInvalidEmail() {
        String requestBody = """
            {
                "username": "testuser2",
                "email": "invalid-email",
                "password": "password123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
    }

    @Test
    @DisplayName("Debe validar contraseña muy corta")
    void testRegisterPasswordTooShort() {
        String requestBody = """
            {
                "username": "testuser3",
                "email": "test3@example.com",
                "password": "123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/register",
                new HttpEntity<>(requestBody, headers),
                String.class
        );

        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
    }
}
