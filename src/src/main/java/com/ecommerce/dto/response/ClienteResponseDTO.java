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
@Schema(description = "DTO de respuesta para Cliente")
public class ClienteResponseDTO {

	@Schema(description = "ID del Cliente", example = "1")
	private Long id;
	
	@Schema(description = "Nombre del Cliente", example = "Alfonso")
	private String nombre;
	
	@Schema(description = "Apellido del Cliente", example = "Subelza")
	private String apellido;
	
	@Schema(description = "DNI del Cliente", example = "11222333")
	private int dni;
	
	@Schema(description = "Tipo de Membresía del Cliente", example = "Bronce")
	private String membresia;
	
	@Schema(description = "Edad del Cliente", example = "50")
	private int edad;
	
	@Schema(description = "Cantidad de mangas adquiridos", example = "5")
	private int cantidadMangas;
}
