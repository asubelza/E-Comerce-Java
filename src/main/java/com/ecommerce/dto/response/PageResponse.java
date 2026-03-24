package com.ecommerce.dto.response;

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
@Schema(description = "DTO de respuesta paginada")
public class PageResponse<T> {

	@Schema(description = "Contenido de la página")
	private List<T> content;
	
	@Schema(description = "Número de página actual", example = "0")
	private int pageNumber;
	
	@Schema(description = "Tamaño de la página", example = "10")
	private int pageSize;
	
	@Schema(description = "Total de elementos", example = "100")
	private long totalElements;
	
	@Schema(description = "Total de páginas", example = "10")
	private int totalPages;
	
	@Schema(description = "Indica si es la primera página", example = "true")
	private boolean first;
	
	@Schema(description = "Indica si es la última página", example = "false")
	private boolean last;
}
