package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.ClienteJpaRepository;
import dan.ms.tp.msusuarios.dao.TipoUsuarioJpaRepository;
import dan.ms.tp.msusuarios.dao.UsuarioJpaRepository;
import dan.ms.tp.msusuarios.dto.request.UsuarioRequest;
import dan.ms.tp.msusuarios.dto.response.UsuarioResponse;
import dan.ms.tp.msusuarios.modelo.Usuario;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioJpaRepository usuarioRepo;
    private final ClienteJpaRepository clienteRepo;
    private final TipoUsuarioJpaRepository tipoUsuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public Page<UsuarioResponse> findAll(Pageable pageable) {
        return usuarioRepo.findAll(pageable).map(UsuarioResponse::from);
    }

    public UsuarioResponse findById(Integer id) {
        return usuarioRepo.findById(id)
                .map(UsuarioResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con id: " + id));
    }

    @Transactional
    public UsuarioResponse create(UsuarioRequest request) {
        if (usuarioRepo.existsByUserName(request.userName())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso: " + request.userName());
        }
        if (usuarioRepo.existsByCorreoElectronico(request.correoElectronico())) {
            throw new IllegalArgumentException("El correo electrónico ya está registrado: " + request.correoElectronico());
        }

        Usuario usuario = new Usuario();
        usuario.setUserName(request.userName());
        // Hash BCrypt — NUNCA almacenar en texto plano
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setCorreoElectronico(request.correoElectronico());
        usuario.setCliente(clienteRepo.findById(request.clienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + request.clienteId())));
        usuario.setTipoUsuario(tipoUsuarioRepo.findById(request.tipoUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("TipoUsuario no encontrado con id: " + request.tipoUsuarioId())));

        return UsuarioResponse.from(usuarioRepo.save(usuario));
    }

    @Transactional
    public UsuarioResponse update(Integer id, UsuarioRequest request) {
        Usuario usuario = usuarioRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con id: " + id));

        // Verificar unicidad solo si cambió el valor
        if (!usuario.getUserName().equals(request.userName()) &&
                usuarioRepo.existsByUserName(request.userName())) {
            throw new IllegalArgumentException("El nombre de usuario ya está en uso: " + request.userName());
        }

        usuario.setUserName(request.userName());
        // Solo actualizar password si viene uno nuevo (no vacío)
        if (request.password() != null && !request.password().isBlank()) {
            usuario.setPassword(passwordEncoder.encode(request.password()));
        }
        usuario.setCorreoElectronico(request.correoElectronico());
        usuario.setCliente(clienteRepo.findById(request.clienteId())
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + request.clienteId())));
        usuario.setTipoUsuario(tipoUsuarioRepo.findById(request.tipoUsuarioId())
                .orElseThrow(() -> new EntityNotFoundException("TipoUsuario no encontrado con id: " + request.tipoUsuarioId())));

        return UsuarioResponse.from(usuarioRepo.save(usuario));
    }

    @Transactional
    public void delete(Integer id) {
        if (!usuarioRepo.existsById(id)) {
            throw new EntityNotFoundException("Usuario no encontrado con id: " + id);
        }
        usuarioRepo.deleteById(id);
    }
}
