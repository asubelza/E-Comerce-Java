package com.ecommerce.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.PedidoRequestDTO;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.models.Pedido;
import com.ecommerce.services.PedidoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Operaciones relacionadas con los pedidos de los clientes")
public class PedidoController {

	@Autowired
	private PedidoService pedidoService;

	@Operation(summary = "Crear un nuevo pedido")
	@PostMapping
	public ResponseEntity<ApiResponse<Pedido>> crearPedido(@Valid @RequestBody PedidoRequestDTO pedidoDto) {
		Pedido pedido = pedidoService.crearPedido(pedidoDto);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Pedido>builder()
				.success(true)
				.message("Pedido creado exitosamente")
				.data(pedido)
				.status(HttpStatus.CREATED.value())
				.build());
	}

	@Operation(summary = "Listar todos los pedidos con paginación")
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<Pedido>>> listarTodos(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		Pageable pageable = PageRequest.of(page, size);
		Page<Pedido> pedidosPage = pedidoService.findAllPaged(pageable);
		
		PageResponse<Pedido> response = new PageResponse<>(
				pedidosPage.getContent(),
				pedidosPage.getNumber(),
				pedidosPage.getSize(),
				pedidosPage.getTotalElements(),
				pedidosPage.getTotalPages(),
				pedidosPage.isFirst(),
				pedidosPage.isLast()
		);
		
		return ResponseEntity.ok(ApiResponse.<PageResponse<Pedido>>builder()
				.success(true)
				.message("Pedidos obtenidos exitosamente")
				.data(response)
				.status(HttpStatus.OK.value())
				.build());
	}

	@Operation(summary = "Obtener un pedido por su ID")
	@GetMapping("/{id}")
	public ResponseEntity<ApiResponse<Pedido>> obtenerPorId(
		@Parameter(description = "ID del pedido", example = "1")
		@PathVariable Long id
	) {
		Pedido pedido = pedidoService.obtenerPedidoPorId(id);
		return ResponseEntity.ok(ApiResponse.<Pedido>builder()
				.success(true)
				.message("Pedido obtenido exitosamente")
				.data(pedido)
				.status(HttpStatus.OK.value())
				.build());
	}

	@Operation(summary = "Listar pedidos por ID de cliente")
	@GetMapping("/cliente/{clienteId}")
	public ResponseEntity<ApiResponse<List<Pedido>>> listarPorCliente(
		@Parameter(description = "ID del cliente", example = "1")
		@PathVariable Long clienteId
	) {
		List<Pedido> pedidos = pedidoService.obtenerPedidosPorCliente(clienteId);
		return ResponseEntity.ok(ApiResponse.<List<Pedido>>builder()
				.success(true)
				.message("Pedidos del cliente obtenidos exitosamente")
				.data(pedidos)
				.status(HttpStatus.OK.value())
				.build());
	}
}
