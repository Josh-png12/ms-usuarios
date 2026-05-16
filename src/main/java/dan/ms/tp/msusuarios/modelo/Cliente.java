package dan.ms.tp.msusuarios.modelo;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

/**
 * Entidad JPA que representa un cliente del sistema.
 * Usa @Getter/@Setter en lugar de @Data para evitar problemas de
 * equals/hashCode con JPA (basado solo en el ID).
 */
@Getter
@Setter
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "USR_CLIENTES")
public class Cliente {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "RAZON_SOCIAL", nullable = false, length = 250)
    private String razonSocial;

    @Column(name = "CUIT", nullable = false, unique = true, length = 12)
    private String cuit;

    @Column(name = "CORREO_ELECTRONICO", nullable = false, le