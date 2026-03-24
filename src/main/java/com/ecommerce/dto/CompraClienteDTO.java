package com.ecommerce.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@Schema(description = "DTO de compra del Cliente sobre uno o varios Mangas")
public class CompraClienteDTO {

	@NotNull(message = "El ID del cliente no puede ser nulo")
	@Schema(description = "ID del Cliente", example = "1")
	private Long clienteId;
	
	@NotEmpty(message = "La lista de mangas no puede estar vacía")
	@Schema(description = "IDs de los Mangas a adquirir", example = "{1, 2, ...}")
	private List<Long> mangaIds;  
}
