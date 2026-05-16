package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.ClienteJpaRepository;
import dan.ms.tp.msusuarios.dao.TipoUsuarioJpaRepository;
import dan.ms.tp.msusuarios.dao.UsuarioJpaRepository;
import dan.ms.tp.msusuarios.dto.request.UsuarioRequest;
import dan.ms.tp.msusuarios.dto.response.UsuarioResponse;
import dan.ms.tp.msusuarios.modelo.Cliente;
import dan.ms.tp.msusuarios.modelo.TipoUsuario;
import dan.ms.tp.msusuarios.modelo.Usuario;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UsuarioService — Tests unitarios")
class UsuarioServiceTest {

    @Mock private UsuarioJpaRepository usuarioRepo;
    @Mock private ClienteJpaRepository clienteRepo;
    @Mock private TipoUsuarioJpaRepository tipoUsuarioRepo;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    private Usuario buildUsuario() {
        TipoUsuario tipo = new TipoUsuario();
        tipo.setId(1); tipo.setTipo("ADMIN");

        Cliente cliente = new Cliente();
        cliente.setId(1); cliente.setRazonSocial("Test SA");
        cliente.setCuit("20123456780");
        cliente.setCorreoElectronico("test@sa.com");
        cliente.setMaximoCuentaCorriente(BigDecimal.valueOf(10000));
        cliente.setSaldoCuentaCorriente(BigDecimal.ZERO);
        cliente.setHabilitadoOnline(true);

        Usuario u = new Usuario();
        u.setId(1);
        u.setUserName("jnavarro");
        u.setPassword("$2a$12$hashedpassword");
        u.setCorreoElectronico("jnavarro@test.com");
        u.setCliente(cliente);
        u.setTipoUsuario(tipo);
        return u;
    }

    @Test
    @DisplayName("findById() retorna UsuarioResponse cuando el usuario existe")
    void findById_returnsResponse_whenExists() {
        when(usuarioRepo.findById(1)).thenReturn(Optional.of(buildUsuario()));

        UsuarioResponse response = usuarioService.findById(1);

        assertThat(response.id()).isEqualTo(1);
        assertThat(response.userName()).isEqualTo("jnavarro");
        assertThat(response.tipoUsuario()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("findById() lanza EntityNotFoundException cuando no existe")
    void findById_throwsException_whenNotFound() {
        when(usuarioRepo.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.findById(99))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("create() hashea la contraseña antes de guardar")
    void create_hashesPassword() {
        UsuarioRequest request = new UsuarioRequest(
                "nuevo", "password123", "nuevo@test.com", 1, 1
        );
        Usuario saved = buildUsuario();
        TipoUsuario tipo = new TipoUsuario(); tipo.setId(1); tipo.setTipo("ADMIN");
        Cliente cliente = new Cliente(); cliente.setId(1);
        cliente.setRazonSocial("Test"); cliente.setCuit("20123456780");
        cliente.setCorreoElectronico("t@t.com");
        cliente.setMaximoCuentaCorriente(BigDecimal.TEN);
        cliente.setSaldoCuentaCorriente(BigDecimal.ZERO);
        cliente.setHabilitadoOnline(false);

        when(usuarioRepo.existsByUserName("nuevo")).thenReturn(false);
        when(usuarioRepo.existsByCorreoElectronico("nuevo@test.com")).thenReturn(false);
        when(clienteRepo.findById(1)).thenReturn(Optional.of(cliente));
        when(tipoUsuarioRepo.findById(1)).thenReturn(Optional.of(tipo));
        when(passwordEncoder.encode("password123")).thenReturn("$2a$12$hashed");
        when(usuarioRepo.save(any(Usuario.class))).thenReturn(saved);

        usuarioService.create(request);

        // Verificar que la contraseña fue hasheada — NUNCA guardar texto plano
        verify(passwordEncoder).encode("password123");
        verify(usuarioRepo).save(argThat(u -> "$2a$12$hashed".equals(u.getPassword())));
    }

    @Test
    @DisplayName("create() lanza IllegalArgumentException si userName ya existe")
    void create_throwsException_whenUserNameTaken() {
        UsuarioRequest request = new UsuarioRequest(
                "jnavarro", "password123", "otro@test.com", 1, 1
        );
        when(usuarioRepo.existsByUserName("jnavarro")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jnavarro");

        verify(usuarioRepo, never()).save(any());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    @DisplayName("delete() elimina el usuario cuando existe")
    void delete_deletesUser_whenExists() {
        when(usuarioRepo.existsById(1)).thenReturn(true);

        usuarioService.delete(1);

        verify(usuarioRepo).deleteById(1);
    }
}
