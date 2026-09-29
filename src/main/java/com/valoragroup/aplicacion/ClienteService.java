package com.valoragroup.aplicacion;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.presentacion.dto.ClienteResponse;
import com.valoragroup.presentacion.dto.ClienteRequest;
import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.enums.EstadoUsuario;

@Service 
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;

    public ClienteService(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
    }

    public ClienteResponse crear(ClienteRequest request){
        Cliente cliente = new Cliente(request.nombre());
        cliente.setTelefono(request.telefono());
        cliente.setDireccion(request.direccion());

        Cliente guardado = clienteRepository.save(cliente);

        String correoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getCorreo() : null;
        String estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado().name() : "El cliente no tiene una cuenta asociada";

        return new ClienteResponse(guardado.getId(), guardado.getNombre(), correoUsuario, estadoUsuario, guardado.getTelefono(), guardado.getDireccion());
    }

    public List<ClienteResponse> listarTodos(){
        return clienteRepository.findAll()
                .stream()
                .map(cliente -> new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getUsuario() != null ? cliente.getUsuario().getCorreo() : null, cliente.getUsuario() != null ? cliente.getUsuario().getEstado().name() : "El cliente no tiene una cuenta asociada", cliente.getTelefono(), cliente.getDireccion()))
                .toList();
    }

    public ClienteResponse buscarPorId(UUID id){
        Cliente cliente = clienteRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        String correoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getCorreo() : null;

        String estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado().name() : "El cliente no tiene una cuenta asociada";

        return new ClienteResponse(cliente.getId(), cliente.getNombre(), correoUsuario, estadoUsuario, cliente.getTelefono(), cliente.getDireccion());
    }

    public ClienteResponse desactivar(UUID id){
        Cliente cliente = clienteRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        if (cliente.getUsuario() == null) {
            throw new OperacionInvalidaException("Este cliente no tiene una cuenta asociada para desactivar.");
        } else {
            cliente.getUsuario().setEstado(EstadoUsuario.INACTIVO);
        }

        usuarioRepository.save(cliente.getUsuario());

                String estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado().name() : "El cliente no tiene una cuenta asociada";

        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getUsuario() != null ? cliente.getUsuario().getCorreo() : null, estadoUsuario, cliente.getTelefono(), cliente.getDireccion());
    }
}
