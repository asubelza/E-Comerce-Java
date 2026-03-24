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

import com.ecommerce.dto.AsignacionCategoriaMangaDTO;
import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.models.Manga;
import com.ecommerce.services.MangaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/mangas")
@Tag(name = "Mangas", description = "Operaciones CRUD sobre mangas y asignación de categorías")
public class MangaController {

	@Autowired
	private MangaService mangaService;
	
	@Operation(summary = "Listar todos los mangas con paginación")
	@GetMapping
	public ResponseEntity<ApiResponse<PageResponse<Manga>>> getAllManga(
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "10") int size){
		Pageable pageable = PageRequest.of(page, size);
		Page<Manga> mangasPage = mangaService.findAllPaged(pageable);
		
		PageResponse<Manga> response = new PageResponse<>(
				mangasPage.getContent(),
				mangasPage.getNumber(),
				mangasPage.getSize(),
				mangasPage.getTotalElements(),
				mangasPage.getTotalPages(),
				mangasPage.isFirst(),
				mangasPage.isLast()
		);
		
		return ResponseEntity.ok(ApiResponse.<PageResponse<Manga>>builder()
				.success(true)
				.message("Mangas obtenidos exitosamente")
				.data(response)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Obtener manga por ID")
	@GetMapping("/{mangaId}")
	public ResponseEntity<ApiResponse<Manga>> getMangaById(@PathVariable Long mangaId){
		Manga manga = mangaService.findById(mangaId);
		return ResponseEntity.ok(ApiResponse.<Manga>builder()
				.success(true)
				.message("Manga obtenido exitosamente")
				.data(manga)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Crear un nuevo manga")
	@PostMapping
	public ResponseEntity<ApiResponse<Manga>> createManga(@Valid @RequestBody Manga manga) {
		Manga mangaCreado = mangaService.save(manga);
		return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.<Manga>builder()
				.success(true)
				.message("Manga creado exitosamente")
				.data(mangaCreado)
				.status(HttpStatus.CREATED.value())
				.build());
	}
	
	@Operation(summary = "Actualizar un manga existente por ID")
	@PutMapping("/{mangaId}")
	public ResponseEntity<ApiResponse<Manga>> updateMangaById(@PathVariable Long mangaId, @Valid @RequestBody Manga mangaActualizado){
		Manga manga = mangaService.update(mangaId, mangaActualizado);
		return ResponseEntity.ok(ApiResponse.<Manga>builder()
				.success(true)
				.message("Manga actualizado exitosamente")
				.data(manga)
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Eliminar un manga por ID")
	@DeleteMapping("/{mangaId}")
	public ResponseEntity<ApiResponse<Void>> deleteMangaById(@PathVariable Long mangaId){
		mangaService.deleteById(mangaId);
		return ResponseEntity.ok(ApiResponse.<Void>builder()
				.success(true)
				.message("Manga eliminado exitosamente")
				.status(HttpStatus.OK.value())
				.build());
	}
	
	@Operation(summary = "Asignar una categoría a un manga")
	@PostMapping("/asignar-categoria")
	public ResponseEntity<ApiResponse<Manga>> asignarCategoriaAManga(@Valid @RequestBody AsignacionCategoriaMangaDTO dto){
		Manga mangaActualizado = mangaService.asignarCategoriaAManga(
				dto.getMangaId(),
				dto.getCategoriaId()
		);
		return ResponseEntity.ok(ApiResponse.<Manga>builder()
				.success(true)
				.message("Categoría asignada exitosamente")
				.data(mangaActualizado)
				.status(HttpStatus.OK.value())
				.build());
	}
}
