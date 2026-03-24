package com.ecommerce.performance;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DisplayName("Tests de Rendimiento")
class PerformanceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;

    private String obtainAccessToken() {
        baseUrl = "http://localhost:" + port;
        String loginRequest = """
            {
                "username": "admin",
                "password": "admin123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new HttpEntity<>(loginRequest, headers),
                String.class
        );

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            String body = response.getBody();
            int tokenIndex = body.indexOf("\"accessToken\":\"") + 15;
            int tokenEnd = body.indexOf("\"", tokenIndex);
            return body.substring(tokenIndex, tokenEnd);
        }
        return null;
    }

    @Test
    @DisplayName("Tiempo de respuesta - Login")
    @RepeatedTest(5)
    void testLoginPerformance() {
        if (baseUrl == null) {
            baseUrl = "http://localhost:" + port;
        }
        
        long startTime = System.nanoTime();
        
        String loginRequest = """
            {
                "username": "admin",
                "password": "admin123"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        restTemplate.postForEntity(
                baseUrl + "/api/auth/login",
                new HttpEntity<>(loginRequest, headers),
                String.class
        );
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Login response time: " + durationMs + "ms");
        assertTrue(durationMs < 5000, "Login should respond within 5 seconds (first request may be slow)");
    }

    @Test
    @DisplayName("Tiempo de respuesta - GET Mangas (autenticado)")
    @RepeatedTest(5)
    void testGetMangasPerformance() {
        String token = obtainAccessToken();
        if (token == null) {
            return;
        }
        
        long startTime = System.nanoTime();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        restTemplate.exchange(
                baseUrl + "/api/mangas",
                org.springframework.http.HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("GET Mangas response time: " + durationMs + "ms");
        assertTrue(durationMs < 2000, "GET Mangas should respond within 2 seconds");
    }

    @Test
    @DisplayName("Tiempo de respuesta - GET Clientes (autenticado)")
    @RepeatedTest(5)
    void testGetClientesPerformance() {
        String token = obtainAccessToken();
        if (token == null) {
            return;
        }
        
        long startTime = System.nanoTime();
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        restTemplate.exchange(
                baseUrl + "/api/clientes",
                org.springframework.http.HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("GET Clientes response time: " + durationMs + "ms");
        assertTrue(durationMs < 2000, "GET Clientes should respond within 2 seconds");
    }

    @Test
    @DisplayName("Rendimiento - Alta concurrencia de requests")
    void testConcurrentRequests() throws InterruptedException {
        String token = obtainAccessToken();
        if (token == null) {
            return;
        }
        
        int numberOfRequests = 10;
        List<Thread> threads = new ArrayList<>();
        List<Long> responseTimes = new ArrayList<>();
        
        for (int i = 0; i < numberOfRequests; i++) {
            Thread thread = new Thread(() -> {
                long startTime = System.nanoTime();
                
                HttpHeaders headers = new HttpHeaders();
                headers.setBearerAuth(token);

                restTemplate.exchange(
                        baseUrl + "/api/mangas",
                        org.springframework.http.HttpMethod.GET,
                        new HttpEntity<>(headers),
                        String.class
                );
                
                long endTime = System.nanoTime();
                responseTimes.add(TimeUnit.NANOSECONDS.toMillis(endTime - startTime));
            });
            threads.add(thread);
            thread.start();
        }
        
        for (Thread thread : threads) {
            thread.join();
        }
        
        double averageResponseTime = responseTimes.stream()
                .mapToLong(Long::longValue)
                .average()
                .orElse(0);
        
        System.out.println("Average response time for " + numberOfRequests + " concurrent requests: " + averageResponseTime + "ms");
        
        assertTrue(averageResponseTime < 3000, "Average response time should be under 3 seconds under concurrent load");
    }
}
