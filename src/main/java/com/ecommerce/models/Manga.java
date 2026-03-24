package com.ecommerce.models;

import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import jakarta.persistence.JoinColumn;
import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
@Schema(description = "Modelo de Mangas")
@Table(name = "Mangas")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Manga {

	@Schema(description = "ID del Manga", requiredMode = Schema.RequiredMode.REQUIRED, example ="1")
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "El nombre es requerido")
	@Size(min = 2, max = 200, message = "El nombre debe tener entre 2 y 200 caracteres")
	@Schema(description = "Nombre del Manga", requiredMode = Schema.RequiredMode.REQUIRED, example ="One Piece")
	@Column(name = "Nombre", nullable = false, unique = true)
	private String nombre;
	
	@NotNull(message = "El precio es requerido")
	@DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
	@Schema(description = "Precio del Manga", requiredMode = Schema.RequiredMode.REQUIRED, example ="1000")
	@Column(name = "Precio", nullable = false)
	private Long precio;
	
	@NotNull(message = "El stock es requerido")
	@Min(value = 0, message = "El stock no puede ser negativo")
	@Schema(description = "Stock del Manga", requiredMode = Schema.RequiredMode.REQUIRED, example ="800")
	@Column(name = "Stock", nullable = false)
	private Long stock;
	
	@ManyToMany(fetch = FetchType.LAZY)
	@JoinTable(
				name = "manga_cliente",
				joinColumns = @JoinColumn(name = "manga_id"),
				inverseJoinColumns = @JoinColumn(name = "cliente_id")
			)
	
	@JsonIgnore
	@Builder.Default
	private List<Cliente> clientes = new ArrayList<>();
	
	@ManyToOne(fetch = FetchType.LAZY)	
	private Categoria categoria;
	
		
}
