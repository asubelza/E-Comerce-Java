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
import io.swagger.v3.oas.models.tags.Tag;

@Configuration
public class OpenApiConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    OpenAPI customOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("E-commerce Manga Store API")
                .version("1.0.0")
                .description("API REST profesional para gestión de tienda de mangas. " +
                    "Incluye: Autenticación JWT, CRUD de Clientes, Catálogo de Mangas, " +
                    "Categorización, Sistema de Pedidos y Validación Robusta.")
                .contact(new Contact()
                    .name("Desarrollo")
                    .email("desarrollo@tienda.com")
                    .url("https://github.com/asubelza"))
                .license(new License()
                    .name("MIT License")
                    .url("https://opensource.org/licenses/MIT")))
            .tags(List.of(
                new Tag().name("Autenticación").description("Endpoints para registro, login y refresh de tokens"),
                new Tag().name("Clientes").description("Gestión de clientes de la tienda"),
                new Tag().name("Mangas").description("Catálogo de productos manga"),
                new Tag().name("Categorías").description("Categorización de productos"),
                new Tag().name("Pedidos").description("Sistema de pedidos y compras")
            ))
            .servers(List.of(
                new Server().url("http://localhost:8080").description("Desarrollo"),
                new Server().url("${APP_URL:https://api.tienda.com}").description("Producción")
            ))
            .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
            .components(new Components()
                .addSecuritySchemes(SECURITY_SCHEME_NAME,
                    new SecurityScheme()
                        .name(SECURITY_SCHEME_NAME)
                        .type(SecurityScheme.Type.HTTP)
                        .scheme("bearer")
                        .bearerFormat("JWT")
                        .description("Token JWT. Obtener mediante POST /api/auth/login"))
                .addResponses("UnauthorizedError",
                    new ApiResponse()
                        .description("No autorizado - Token inválido o expirado")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"success\":false,\"message\":\"Token no válido o expirado\",\"status\":401}")))))
                .addResponses("BadRequestError",
                    new ApiResponse()
                        .description("Solicitud inválida - Error de validación")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"success\":false,\"message\":\"Error de validación\",\"status\":400}")))))
                .addResponses("NotFoundError",
                    new ApiResponse()
                        .description("No encontrado - Recurso no existe")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"success\":false,\"message\":\"Recurso no encontrado\",\"status\":404}")))))
                .addResponses("ForbiddenError",
                    new ApiResponse()
                        .description("Prohibido - Credenciales incorrectas")
                        .content(new Content().addMediaType("application/json",
                            new MediaType().schema(new Schema().example(
                                "{\"success\":false,\"message\":\"Credenciales inválidas\",\"status\":403}")))))
            );
    }
}
