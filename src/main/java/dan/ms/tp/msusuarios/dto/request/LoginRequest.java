package dan.ms.tp.msusuarios.dto.request;

import jakarta.validation.constraints.NotBlank;

/**
 * DTO de request para el endpoint de autenticación.
 */
public record LoginRequest(
        @NotBlank(message = "El nombre de usuario es requerido")
        String userName,

        @NotBlank(message = "La contraseña es requerida")
        String password
) {}
