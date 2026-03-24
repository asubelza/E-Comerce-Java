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
import com.ecommerce.models.Categoria;
import com.ecommerce.services.CategoriaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categorias")
@Tag(name = "Categorías", description = "Endpoints para gestionar Categorías")
public class CategoriaController {

	@Autowired
	private CategoriaService categoriaService;
	
	@Operation(summary = "Obtener la lista de todas las Categorías con paginación")
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<Categoria>>> getAllCategoria(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		Pageable pageable = PageRequest.of(page, size);
		Page<Categoria> categoriaPage = categoriaService.findAllPaged(pageable);
		
		PageResponse<Categoria> response = new PageResponse<>(
				categoriaPage.getContent(),
				categoriaPage.getNumber(),
				categoriaPage.getSize(),
				categoriaPage.getTotalElements(),
				categoriaPage.getTotalPages(),
				categoriaPage.isFirst(),
				categoriaPage.isLast()
		);
		
		return ResponseEntity.ok(ApiResponse.<PageResponse<Categoria>>builder()
				.success(true)
				.message("Categorías obtenidas exitosamente")
				.data(response)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Obtener Categoría por ID")
	@GetMapping("/{categoriaId}")
	public ResponseEntity<ApiResponse<Categoria>> getCategoriaById(@PathVariable Long categoriaId){
		Categoria categoria = categoriaService.findById(categoriaId);
		return ResponseEntity.ok(ApiResponse.<Categoria>builder()
				.success(true)
				.message("Categoría obtenida exitosamente")
				.data(categoria)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Crear una nueva Categoría")
	@PostMapping
	public ResponseEntity<ApiResponse<Categoria>> createCategoria(@Valid @RequestBody Categoria categoria) {
		Categoria categoriaCreada = categoriaService.save(categoria);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Categoria>builder()
				.success(true)
				.message("Categoría creada exitosamente")
				.data(categoriaCreada)
				.status(HttpStatus.CREATED.value())
				.build());
	}
	
	@Operation(summary = "Actualiza una Categoría")
	@PutMapping("/{categoriaId}")
	public ResponseEntity<ApiResponse<Categoria>> updateCategoriaById(@PathVariable Long categoriaId, @Valid @RequestBody Categoria categoriaActualizada){
		Categoria categoria = categoriaService.update(categoriaId, categoriaActualizada);
		return ResponseEntity.ok(ApiResponse.<Categoria>builder()
				.success(true)
				.message("Categoría actualizada exitosamente")
				.data(categoria)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Eliminar una Categoría")
	@DeleteMapping("/{categoriaId}")
	public ResponseEntity<ApiResponse<Void>> deleteCategoriaById(@PathVariable Long categoriaId){
		categoriaService.deleteById(categoriaId);
		return ResponseEntity.ok(ApiResponse.<Void>builder()
				.success(true)
				.message("Categoría eliminada exitosamente")
				.status(HttpStatus.OK.value())
				.build());
	}
}
