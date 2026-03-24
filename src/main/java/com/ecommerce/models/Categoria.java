package com.ecommerce.models;


import java.util.ArrayList;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
@Schema(description = "Modelo de las Categorias")
@Table(name = "Categorias")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Categoria {
	
	@Schema(description = "ID del Categoria", requiredMode = Schema.RequiredMode.REQUIRED, example ="1")
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "El nombre es requerido")
	@Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
	@Schema(description = "Nombre de la Categoria", requiredMode = Schema.RequiredMode.REQUIRED, example ="Shonen")
	@Column(name = "Nombre", nullable = false, unique = true)
	private String nombre;
	
	@Schema(description = "Listado de los Mangas pertenecientes a cada Categoria", example ="One Piece, Naruto, etc...")
	@OneToMany(mappedBy = "categoria", fetch = FetchType.LAZY)
	@JsonIgnore
	@Builder.Default
	private List<Manga> mangas = new ArrayList<>();
	
	
}
