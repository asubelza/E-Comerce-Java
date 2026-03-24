package com.ecommerce.dto.response;

import java.time.LocalDateTime;
import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO de respuesta para Pedido")
public class PedidoResponseDTO {

	@Schema(description = "ID del Pedido", example = "1")
	private Long id;
	
	@Schema(description = "Nombre del Cliente", example = "Alfonso")
	private String clienteNombre;
	
	@Schema(description = "ID del Cliente", example = "1")
	private Long clienteId;
	
	@Schema(description = "Fecha de creación del Pedido")
	private LocalDateTime fechaCreacion;
	
	@Schema(description = "Estado del Pedido", example = "pendiente")
	private String estado;
	
	@Schema(description = "Cantidad total de items")
	private int totalItems;
	
	@Schema(description = "Monto total del pedido")
	private Long montoTotal;
	
	@Schema(description = "Lista de ítems del pedido")
	private List<ItemPedidoResponseDTO> items;
	
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	@Schema(description = "DTO de respuesta para ItemPedido")
	public static class ItemPedidoResponseDTO {
		@Schema(description = "ID del ítem", example = "1")
		private Long id;
		
		@Schema(description = "Nombre del Manga", example = "One Piece")
		private String mangaNombre;
		
		@Schema(description = "Cantidad solicitada", example = "2")
		private int cantidad;
		
		@Schema(description = "Precio unitario", example = "1500")
		private Long precioUnitario;
		
		@Schema(description = "Subtotal del ítem", example = "3000")
		private Long subtotal;
	}
}
