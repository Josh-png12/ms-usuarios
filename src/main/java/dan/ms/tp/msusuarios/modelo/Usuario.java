package dan.ms.tp.msusuarios.modelo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Entidad JPA que representa un usuario del sistema.
 *
 * NOTA: Se usa @Getter/@Setter en lugar de @Data para evitar que Lombok
 * genere equals/hashCode basados en todos los campos (problemático con
 * relaciones JPA y lazy loading).
 */
@Getter
@Setter
@ToString(exclude = {"cliente", "tipoUsuario"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "USR_USUARIOS")
public class Usuario {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "USER_NAME", nullable = false, unique = true, length = 80)
    private String use