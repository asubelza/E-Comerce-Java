package com.ecommerce.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import com.ecommerce.validation.StrongPassword;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO para solicitud de registro de usuario")
public class RegisterRequestDTO {

    @NotBlank(message = "El nombre de usuario es requerido")
    @Size(min = 3, max = 50, message = "El nombre de usuario debe tener entre 3 y 50 caracteres")
    @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "El nombre de usuario solo puede contener letras, números y guiones bajos")
    @Schema(description = "Nombre de usuario único", example = "usuario123")
    private String username;

    @NotBlank(message = "El email es requerido")
    @Email(message = "El formato del email es inválido")
    @Size(max = 100, message = "El email no puede superar los 100 caracteres")
    @Schema(description = "Correo electrónico", example = "usuario@email.com")
    private String email;

    @NotBlank(message = "La contraseña es requerida")
    @StrongPassword(message = "La contraseña debe tener al menos 8 caracteres, una mayúscula, una minúscula y un número")
    @Schema(description = "Contraseña segura (mín 8 chars, 1 mayúscula, 1 minúscula, 1 número)", example = "Password123")
    private String password;
}
