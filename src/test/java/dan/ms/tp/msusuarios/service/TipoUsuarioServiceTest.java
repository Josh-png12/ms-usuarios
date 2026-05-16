package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.TipoUsuarioJpaRepository;
import dan.ms.tp.msusuarios.modelo.TipoUsuario;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TipoUsuarioService — Tests unitarios")
class TipoUsuarioServiceTest {

    @Mock
    private TipoUsuarioJpaRepository tipoUsuarioRepo;

    @InjectMocks
    private TipoUsuarioService tipoUsuarioService;

    private TipoUsuario buildTipo(int id, String tipo) {
        TipoUsuario t = new TipoUsuario();
        t.setId(id);
        t.setTipo(tipo);
        return t;
    }

    @Test
    @DisplayName("findAll() retorna todos los tipos de usuario")
    void findAll_returnsAllTypes() {
        List<TipoUsuario> tipos = List.of(
                buildTipo(1, "ADMIN"),
                buildTipo(2, "EMPLEADO")
        );
        when(tipoUsuarioRepo.findAll()).thenReturn(tipos);

        List<TipoUsuario> result = tipoUsuarioService.findAll();

        assertThat(result).hasSize(2);
        assertThat(result).extracting(TipoUsuario::getTipo)
                .containsExactly("ADMIN", "EMPLEADO");
        verify(tipoUsuarioRepo, times(1)).findAll();
    }

    @Test
    @DisplayName("findAll() retorna lista vacía cuando no hay tipos")
    void findAll_returnsEmptyList() {
        when(tipoUsuarioRepo.findAll()).thenReturn(List.of());

        assertThat(tipoUsuarioService.findAll()).isEmpty();
    }

    @Test
    @DisplayName("findById() retorna el tipo cuando existe")
    void findById_returnsType_whenExists() {
        TipoUsuario admin = buildTipo(1, "ADMIN");
        when(tipoUsuarioRepo.findById(1)).thenReturn(Optional.of(admin));

        TipoUsuario result = tipoUsuarioService.findById(1);

        assertThat(result.getId()).isEqualTo(1);
        assertThat(result.getTipo()).isEqualTo("ADMIN");
    }

    @Test
    @DisplayName("findById() lanza EntityNotFoundException cuando no existe")
    void findById_throwsEntityNotFoundException_whenNotFound() {
        when(tipoUsuarioRepo.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> tipoUsuarioService.findById(99))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("99");
    }
}
