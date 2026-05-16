package dan.ms.tp.msusuarios.service;

import dan.ms.tp.msusuarios.dao.ClienteJpaRepository;
import dan.ms.tp.msusuarios.dto.request.ClienteRequest;
import dan.ms.tp.msusuarios.dto.response.ClienteResponse;
import dan.ms.tp.msusuarios.modelo.Cliente;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteJpaRepository clienteRepo;

    public Page<ClienteResponse> findAll(Pageable pageable) {
        return clienteRepo.findAll(pageable).map(ClienteResponse::from);
    }

    public ClienteResponse findById(Integer id) {
        return clienteRepo.findById(id)
                .map(ClienteResponse::from)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + id));
    }

    @Transactional
    public ClienteResponse create(ClienteRequest request) {
        if (clienteRepo.existsByCuit(request.cuit())) {
            throw new IllegalArgumentException("Ya existe un cliente con el CUIT: " + request.cuit());
        }
        Cliente cliente = toEntity(request, new Cliente());
        return ClienteResponse.from(clienteRepo.save(cliente));
    }

    @Transactional
    public ClienteResponse update(Integer id, ClienteRequest request) {
        Cliente cliente = clienteRepo.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + id));

        // Verificar CUIT único solo si cambió
        if (!cliente.getCuit().equals(request.cuit()) && clienteRepo.existsByCuit(request.cuit())) {
            throw new IllegalArgumentException("Ya existe un cliente con el CUIT: " + request.cuit());
        }

        toEntity(request, cliente);
        return ClienteResponse.from(clienteRepo.save(cliente));
    }

    @Transactional
    public void delete(Integer id) {
        if (!clienteRepo.existsById(id)) {
            throw new EntityNotFoundException("Cliente no encontrado con id: " + id);
        }
        clienteRepo.deleteById(id);
    }

    private Cliente toEntity(ClienteRequest request, Cliente cliente) {
        cliente.setRazonSocial(request.razonSocial());
        cliente.setCuit(request.cuit());
        cliente.setCorreoElectronico(request.correoElectronico());
        cliente.setMaximoCuentaCorriente(request.maximoCuentaCorriente());
        cliente.setHabilitadoOnline(request.habilitadoOnline());
        return cliente;
    }
}
