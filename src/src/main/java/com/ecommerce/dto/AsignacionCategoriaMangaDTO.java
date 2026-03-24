package com.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "DTO de Asignacion de Categoria a los Mangas")
public class AsignacionCategoriaMangaDTO {

	@NotNull(message = "El ID de la categoría no puede ser nulo")
	@Schema(description = "ID de la Categoria", example = "1")
	private Long categoriaId;
	
	@NotNull(message = "El ID del manga no puede ser nulo")
	@Schema(description = "ID del Manga", example = "1")
	private Long mangaId;
}
