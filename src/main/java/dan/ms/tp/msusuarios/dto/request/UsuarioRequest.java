package dan.ms.tp.msusuarios.dto.request;

import jakarta.validation.constraints.*;

/**
 * DTO para crear o actualizar un usuario.
 * La contraseña se recibe en texto plano y se hashea en la capa de servicio.
 */
public record UsuarioRequest(

        @NotBlank(message = "El nombre de usuario es requerido")
        @Size(min = 3, max = 80, message = "El nombre de usuario debe tener entre 3 y 80 caracteres")
        String userName,

        @NotBlank(message = "La contraseña es requerida")
        @Size(min = 8, message = "La contraseña debe tener al menos 8 caracteres")
        String password,

        @NotBlank(message = "El correo electrónico es requerido")
        @Email(message = "El correo electrónico no tiene un formato válido")
        @Size(max = 255)
        String correoElectronico,

        @NotNull(message = "El ID de cliente es requerido")
        @Positive(message = "El ID de cliente debe ser un número positivo")
        Integer clienteId,

        @NotNull(message = "El ID de tipo de usuario es requerido")
        @Positive(message = "El ID de tipo de usuario debe ser un número positivo")
        Integer tipoUsuarioId
) {}
