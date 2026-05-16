package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.ClienteJpaRepository;
import dan.ms.tp.msusuarios.dto.request.ClienteRequest;
import dan.ms.tp.msusuarios.dto.response.ClienteResponse;
import dan.ms.tp.msusuarios.modelo.Cliente;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ClienteService — Tests unitarios")
class ClienteServiceTest {

    @Mock
    private ClienteJpaRepository clienteRepo;

    @InjectMocks
    private ClienteService clienteService;

    private Cliente buildCliente(int id, String cuit) {
        Cliente c = new Cliente();
        c.setId(id);
        c.setRazonSocial("Empresa SA");
        c.setCuit(cuit);
        c.setCorreoElectronico("empresa@test.com");
        c.setMaximoCuentaCorriente(BigDecimal.valueOf(10000));
        c.setSaldoCuentaCorriente(BigDecimal.ZERO);
        c.setHabilitadoOnline(true);
        return c;
    }

    @Test
    @DisplayName("findAll() retorna página de clientes")
    void findAll_returnsPage() {
        PageRequest pageable = PageRequest.of(0, 20);
        Page<Cliente> page = new PageImpl<>(List.of(buildCliente(1, "20123456780")));
        when(clienteRepo.findAll(pageable)).thenReturn(page);

        Page<ClienteResponse> result = clienteService.findAll(pageable);

        assertThat(result.getTotalElements()).isEqualTo(1);
        assertThat(result.getContent().get(0).cuit()).isEqualTo("20123456780");
    }

    @Test
    @DisplayName("findById() retorna cliente cuando existe")
    void findById_returnsCliente_whenExists() {
        when(clienteRepo.findById(1)).thenReturn(Optional.of(buildCliente(1, "20123456780")));

        ClienteResponse response = clienteService.findById(1);

        assertThat(response.id()).isEqualTo(1);
        assertThat(response.cuit()).isEqualTo("20123456780");
    }

    @Test
    @DisplayName("findById() lanza EntityNotFoundException cuando no existe")
    void findById_throwsException_whenNotFound() {
        when(clienteRepo.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clienteService.findById(99))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("create() persiste cliente y retorna DTO")
    void create_persistsAndReturnsDto() {
        ClienteRequest request = new ClienteRequest(
                "Nueva Empresa SRL", "20999999990", "nueva@empresa.com",
                BigDecimal.valueOf(5000), true
        );
        Cliente saved = buildCliente(1, "20999999990");
        when(clienteRepo.existsByCuit("20999999990")).thenReturn(false);
        when(clienteRepo.save(any(Cliente.class))).thenReturn(saved);

        ClienteResponse response = clienteService.create(request);

        assertThat(response.id()).isEqualTo(1);
        verify(clienteRepo).save(any(Cliente.class));
    }

    @Test
    @DisplayName("create() lanza IllegalArgumentException si el CUIT ya existe")
    void create_throwsException_whenCuitDuplicated() {
        ClienteRequest request = new ClienteRequest(
                "Empresa Duplicada", "20123456780", "dup@test.com",
                BigDecimal.valueOf(1000), false
        );
        when(clienteRepo.existsByCuit("20123456780")).thenReturn(true);

        assertThatThrownBy(() -> clienteService.create(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("20123456780");

        verify(clienteRepo, never()).save(any());
    }

    @Test
    @DisplayName("delete() elimina cliente cuando existe")
    void delete_deletesCliente_whenExists() {
        when(clienteRepo.existsById(1)).thenReturn(true);

        clienteService.delete(1);

        verify(clienteRepo).deleteById(1);
    }

    @Test
    @DisplayName("delete() lanza EntityNotFoundException cuando no existe")
    void delete_throwsException_whenNotFound() {
        when(clienteRepo.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> clienteService.delete(99))
                .isInstanceOf(EntityNotFoundException.class);

        verify(clienteRepo, never()).deleteById(any());
    }
}
