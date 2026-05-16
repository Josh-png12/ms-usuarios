package dan.ms.tp.msusuarios.dto.response;

import dan.ms.tp.msusuarios.modelo.Cliente;

import java.math.BigDecimal;

/**
 * DTO de respuesta para Cliente.
 */
public record ClienteResponse(
        Integer id,
        String razonSocial,
        String cuit,
        String correoElectronico,
        BigDecimal maximoCuentaCorriente,
        BigDecimal saldoCuentaCorriente,
        Boolean habilitadoOnline
) {
    public static ClienteResponse from(Cliente c) {
        return new ClienteResponse(
                c.getId(),
                c.getRazonSocial(),
                c.getCuit(),
                c.getCorreoElectronico(),
                c.getMaximoCuentaCorriente(),
                c.getSaldoCuentaCorriente(),
                c.getHabilitadoOnline()
        );
    }
}
