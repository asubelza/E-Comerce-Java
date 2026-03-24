package com.ecommerce.models;


import java.time.LocalDateTime;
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
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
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
import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
@Entity
@Schema(description = "Modelo de Clientes")
@Table(name = "Clientes")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Cliente {
	
	@Schema(description = "ID del Cliente", requiredMode = Schema.RequiredMode.REQUIRED, example ="1")
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "El nombre es requerido")
	@Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
	@Schema(description = "Nombre del Cliente", requiredMode = Schema.RequiredMode.REQUIRED, example ="Alfonso")
	@Column(name = "Nombre", nullable = false)
	private String nombre;
	
	@NotBlank(message = "El apellido es requerido")
	@Size(min = 2, max = 100, message = "El apellido debe tener entre 2 y 100 caracteres")
	@Schema(description = "Apellido del Cliente", requiredMode = Schema.RequiredMode.REQUIRED, example ="Subelza")
	@Column(name = "Apellido", nullable = false)
	private String apellido;
	
	@NotNull(message = "El DNI es requerido")
	@Min(value = 10000000, message = "El DNI debe tener al menos 8 dígitos")
	@Max(value = 99999999, message = "El DNI no puede tener más de 8 dígitos")
	@Schema(description = "Documento de Identidad del Cliente", requiredMode = Schema.RequiredMode.REQUIRED, example ="11222333")
	@Column(name = "DNI", nullable = false, unique = true)
	private int dni;
	
	@NotBlank(message = "La membresía es requerida")
	@Schema(description = "Tipo de Membresía del Cliente", example ="Bronce")
	@Column(name = "Membresia", nullable = false)
	private String membresia;
	
	@NotNull(message = "La edad es requerida")
	@Min(value = 18, message = "El cliente debe tener al menos 18 años")
	@Max(value = 120, message = "La edad no puede superar los 120 años")
	@Schema(description = "Edad del Cliente", example ="50")
	@Column(name = "Edad", nullable = false)
	private int edad;
	
	@Schema(description = "Mangas adquiridos por el Cliente", example ="One Piece, Naruto, etc...")
	@ManyToMany(mappedBy = "clientes", fetch = FetchType.LAZY)
	@JsonIgnore
	@Builder.Default
	private List<Manga> mangas = new ArrayList<>();
	
	@Column(name = "created_at")
	private LocalDateTime createdAt;
	

}
