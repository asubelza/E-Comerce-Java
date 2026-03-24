package com.ecommerce.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.models.Cliente;
import com.ecommerce.services.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clientes")
@Tag(name = "Clientes", description = "Operaciones para gestionar Clientes")
public class ClienteController {

	@Autowired
	private ClienteService clienteService;
	
	@Operation(summary = "Obtener todos los clientes con paginación")
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<Cliente>>> getAllClientes(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		Pageable pageable = PageRequest.of(page, size);
		Page<Cliente> clientesPage = clienteService.findAllPaged(pageable);
		
		PageResponse<Cliente> response = new PageResponse<>(
				clientesPage.getContent(),
				clientesPage.getNumber(),
				clientesPage.getSize(),
				clientesPage.getTotalElements(),
				clientesPage.getTotalPages(),
				clientesPage.isFirst(),
				clientesPage.isLast()
		);
		
		return ResponseEntity.ok(ApiResponse.<PageResponse<Cliente>>builder()
				.success(true)
				.message("Clientes obtenidos exitosamente")
				.data(response)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Obtener cliente por ID")
	@GetMapping("/{clienteId}")
	public ResponseEntity<ApiResponse<Cliente>> getClienteById(@PathVariable Long clienteId){
		Cliente cliente = clienteService.findById(clienteId);
		return ResponseEntity.ok(ApiResponse.<Cliente>builder()
				.success(true)
				.message("Cliente obtenido exitosamente")
				.data(cliente)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Crear un nuevo cliente")
	@PostMapping
	public ResponseEntity<ApiResponse<Cliente>> createCliente(@Valid @RequestBody Cliente cliente) {
		Cliente clienteCreado = clienteService.save(cliente);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Cliente>builder()
				.success(true)
				.message("Cliente creado exitosamente")
				.data(clienteCreado)
				.status(HttpStatus.CREATED.value())
				.build());
	}
	
	@Operation(summary = "Actualizar un cliente por ID")
	@PutMapping("/{clienteId}")
	public ResponseEntity<ApiResponse<Cliente>> updateClienteById(@PathVariable Long clienteId, @Valid @RequestBody Cliente clienteActualizado){
		Cliente cliente = clienteService.update(clienteId, clienteActualizado);
		return ResponseEntity.ok(ApiResponse.<Cliente>builder()
				.success(true)
				.message("Cliente actualizado exitosamente")
				.data(cliente)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Eliminar un cliente por ID")
	@DeleteMapping("/{clienteId}")
	public ResponseEntity<ApiResponse<Void>> deleteClienteById(@PathVariable Long clienteId){
		clienteService.deleteById(clienteId);
		return ResponseEntity.ok(ApiResponse.<Void>builder()
				.success(true)
				.message("Cliente eliminado exitosamente")
				.status(HttpStatus.OK.value())
				.build());
	}
}
