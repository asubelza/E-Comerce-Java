package com.ecommerce.models;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.fasterxml.jackson.annotation.JsonIgnore;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Schema(description = "Modelo de Usuario para autenticación")
@Table(name = "users")
public class User implements UserDetails {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Schema(description = "ID del Usuario", example = "1")
	private Long id;
	
	@Column(nullable = false, unique = true)
	@Schema(description = "Nombre de usuario único", example = "usuario123")
	private String username;
	
	@Column(nullable = false)
	@Schema(description = "Correo electrónico único", example = "usuario@email.com")
	private String email;
	
	@Column(nullable = false)
	@JsonIgnore
	@Schema(description = "Contraseña encriptada")
	private String password;
	
	@Column(nullable = false)
	@Enumerated(EnumType.STRING)
	@Schema(description = "Rol del usuario", example = "ADMIN")
	private Role role;
	
	@Column(nullable = false)
	@Builder.Default
	@Schema(description = "Indica si la cuenta está habilitada")
	private boolean enabled = true;
	
	@Column(nullable = false)
	@Builder.Default
	@Schema(description = "Indica si la cuenta no está bloqueada")
	private boolean accountNonLocked = true;
	
	@Column(nullable = false)
	@Builder.Default
	@Schema(description = "Indica si las credenciales no han expirado")
	private boolean credentialsNonExpired = true;
	
	@Column(nullable = false)
	@Builder.Default
	@Schema(description = "Indica si la cuenta no ha expirado")
	private boolean accountNonExpired = true;
	
	@Column(name = "created_at", nullable = false, updatable = false)
	@Schema(description = "Fecha de creación del usuario")
	private LocalDateTime createdAt;
	
	@Column(name = "updated_at")
	@Schema(description = "Fecha de última actualización")
	private LocalDateTime updatedAt;
	
	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
	}
	
	public enum Role {
		ROLE_USER,
		ROLE_ADMIN,
		ROLE_MODERATOR
	}
	
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority(role.name()));
	}
	
	@Override
	public boolean isAccountNonExpired() {
		return accountNonExpired;
	}
	
	@Override
	public boolean isAccountNonLocked() {
		return accountNonLocked;
	}
	
	@Override
	public boolean isCredentialsNonExpired() {
		return credentialsNonExpired;
	}
	
	@Override
	public boolean isEnabled() {
		return enabled;
	}
}
