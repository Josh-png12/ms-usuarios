package dan.ms.tp.msusuarios.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * DTO para crear o actualizar un cliente.
 */
public record ClienteRequest(

        @NotBlank(message = "La razón social es requerida")
        @Size(max = 250, message = "La razón social no puede exceder 250 caracteres")
        String razonSocial,

        @NotBlank(message = "El CUIT es requerido")
        @Pattern(regexp = "\\d{11}", message = "El CUIT debe tener exactamente 11 dígitos sin guiones")
        String cuit,

        @NotBlank(message = "El correo electrónico es requerido")
        @Email(message = "El correo electrónico no tiene un formato válido")
        String correoElectronico,

        @NotNull(message = "El máximo de cuenta corriente es requerido")
        @DecimalMin(value = "0.0", inclusive = true, message = "El máximo de cuenta corriente no puede ser negativo")
        BigDecimal maximoCuentaCorriente,

        @NotNull(message = "El campo habilitadoOnline es requerido")
        Boolean habilitadoOnline
) {}
