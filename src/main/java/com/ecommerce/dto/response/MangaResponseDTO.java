package com.ecommerce.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta para Manga")
public class MangaResponseDTO {

	@Schema(description = "ID del Manga", example = "1")
	private Long id;
	
	@Schema(description = "Nombre del Manga", example = "One Piece")
	private String nombre;
	
	@Schema(description = "Precio del Manga", example = "1000")
	private Long precio;
	
	@Schema(description = "Stock disponible", example = "800")
	private Long stock;
	
	@Schema(description = "Nombre de la Categoría", example = "Shonen")
	private String categoriaNombre;
	
	@Schema(description = "Cantidad de clientes que lo han comprado", example = "10")
	private int cantidadClientes;
}
