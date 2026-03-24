package com.ecommerce.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "DTO para representar un ítem en un pedido")
public class ItemPedidoDTO {

	@NotNull(message = "El ID del manga no puede ser nulo")
	@Schema(description = "ID del manga que se quiere comprar", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
	private Long mangaId;

	@NotNull(message = "La cantidad no puede ser nula")
	@Min(value = 1, message = "La cantidad debe ser al menos 1")
	@Schema(description = "Cantidad solicitada del manga", example = "3", requiredMode = Schema.RequiredMode.REQUIRED)
	private int cantidad;
}
