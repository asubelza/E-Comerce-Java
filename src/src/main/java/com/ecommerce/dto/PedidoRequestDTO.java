package com.ecommerce.dto;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "DTO para crear un nuevo pedido")
public class PedidoRequestDTO {

	@NotNull(message = "El ID del cliente no puede ser nulo")
	@Schema(
		description = "ID del cliente que realiza el pedido",
		example = "1",
		requiredMode = Schema.RequiredMode.REQUIRED
	)
	private Long clienteId;

	@NotEmpty(message = "La lista de ítems no puede estar vacía")
	@Valid
	@Schema(
		description = "Lista de ítems incluidos en el pedido",
		requiredMode = Schema.RequiredMode.REQUIRED
	)
	private List<ItemPedidoDTO> items;
}
