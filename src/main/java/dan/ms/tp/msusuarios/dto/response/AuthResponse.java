package dan.ms.tp.msusuarios.dto.response;

/**
 * DTO de respuesta del endpoint de autenticación.
 */
public record AuthResponse(
        String token,
        String userName,
        String tipoUsuario,
        long expiresIn
) {}
