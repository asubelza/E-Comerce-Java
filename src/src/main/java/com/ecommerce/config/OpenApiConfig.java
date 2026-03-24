package com.ecommerce.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("E-commerce API - Sistema de Gestión de Tienda")
                .version("1.0.0")
                .description("Plantilla profesional de API REST para proyectos de e-commerce en Java con Spring Boot. " +
                    "Características: Autenticación JWT, Gestión de Clientes, Catálogo de Mangas, Sistema de Pedidos, Validación Robusta.")
                .contact(new Contact()
                    .name("Tu Nombre")
                    .email("tu@email.com")
                    .url("https://github.com/tu-usuario"))  
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .servers(List.of(
                new Server()
                    .url("http://localhost:8080")
                    .description("Servidor Local de Desarrollo")
            ))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                    new SecurityScheme()
                        .name(SECURITY_SCHEME_NAME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Token JWT de autenticación. Obtén el token mediante /api/auth/login"))
                .addResponses("UnauthorizedError",
                    new ApiResponse()
                        .description("Token no proporcionado o inválido")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"timestamp\":\"2026-03-24T12:00:00\",\"status\":401,\"error\":\"Unauthorized\",\"message\":\"Token no válido o expirado\",\"path\":\"/api/clientes\"}")))))
                .addResponses("BadRequestError",
                    new ApiResponse()
                        .description("Datos de solicitud inválidos")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"timestamp\":\"2026-03-24T12:00:00\",\"status\":400,\"error\":\"Bad Request\",\"message\":\"Error de validación\",\"path\":\"/api/clientes\"}")))))
                .addResponses("NotFoundError",
                    new ApiResponse()
                        .description("Recurso no encontrado")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"timestamp\":\"2026-03-24T12:00:00\",\"status\":404,\"error\":\"Not Found\",\"message\":\"Cliente no encontrado\",\"path\":\"/api/clientes/999\"}")))))
            );
    }
}
