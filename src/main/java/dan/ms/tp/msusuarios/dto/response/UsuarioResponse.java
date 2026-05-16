package dan.ms.tp.msusuarios.dto.response;

import dan.ms.tp.msusuarios.modelo.Usuario;

/**
 * DTO de respuesta para Usuario.
 * NO incluye password ni datos financieros internos del cliente.
 */
public record UsuarioResponse(
        Integer id,
        String userName,
        String correoElectronico,
        Integer clienteId,
        String razonSocial,
        String tipoUsuario
) {
    /**
     * Método de fábrica — convierte entidad a DTO de forma segura.
     */
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(
                u.getId(),
                u.getUserName(),
                u.getCorreoElectronico(),
                u.getCliente() != null ? u.getCliente().getId() : null,
                u.getCliente() != null ? u.getCliente().getRazonSocial() : null,
                u.getTipoUsuario() != null ? u.getTipoUsuario().getTipo() : null
        );
    }
}
