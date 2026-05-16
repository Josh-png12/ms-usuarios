package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.TipoUsuarioJpaRepository;
import dan.ms.tp.msusuarios.modelo.TipoUsuario;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TipoUsuarioService {

    private final TipoUsuarioJpaRepository tipoUsuarioRepo;

    public List<TipoUsuario> findAll() {
        return tipoUsuarioRepo.findAll();
    }

    public TipoUsuario findById(Integer id) {
        return tipoUsuarioRepo.findById(id)
                .orElseThrow(() -> new jakarta.persistence.EntityNotFoundException(
                        "TipoUsuario no encontrado con id: " + id));
    }
}
