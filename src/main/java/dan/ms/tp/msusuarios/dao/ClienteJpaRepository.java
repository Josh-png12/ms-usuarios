package dan.ms.tp.msusuarios.dao;

import dan.ms.tp.msusuarios.modelo.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteJpaRepository extends JpaRepository<Cliente, Integer> {

    Optional<Cliente> findByCuit(String cuit);

    Optional<Cliente> findByCorreoElectronico(String correoElectronico);

    boolean existsByCuit(String cuit);
}
