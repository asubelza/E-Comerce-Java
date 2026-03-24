package com.ecommerce.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta para Categoría")
public class CategoriaResponseDTO {

    @Schema(description = "ID de la Categoría", example = "1")
    private Long id;

    @Schema(description = "Nombre de la Categoría", example = "Shonen")
    private String nombre;

    @Schema(description = "Cantidad de mangas en esta categoría", example = "15")
    private int cantidadMangas;
}
