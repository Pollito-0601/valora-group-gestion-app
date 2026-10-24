package com.valoragroup.aplicacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.security.SecureRandom;

import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.presentacion.dto.ClienteRequest;
import com.valoragroup.presentacion.dto.ClienteResponse;
import com.valoragroup.presentacion.dto.UsuarioRequest;
import com.valoragroup.presentacion.dto.AsignarRolesRequest;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.dominio.Rol;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.seguridad.PasswordService;;

@Service 
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public ClienteService(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository, RolRepository rolRepository, UsuarioService usuarioService, PasswordEncoder passwordEncoder, EmailService emailService) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public ClienteResponse crear(ClienteRequest request){
        Cliente cliente = new Cliente(request.nombre(), request.correo());
        cliente.setTelefono(request.telefono());
        cliente.setDireccion(request.direccion());

        Cliente guardado = clienteRepository.save(cliente);

        EstadoUsuario estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado() : null;

        return new ClienteResponse(guardado.getId(), guardado.getNombre(), guardado.getCorreo(), estadoUsuario, guardado.getTelefono(), guardado.getDireccion());
    }

    public List<ClienteResponse> listarTodos(){
        return clienteRepository.findAll()
                .stream()
                .map(cliente -> new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getCorreo(), cliente.getUsuario() != null ? cliente.getUsuario().getEstado() : null, cliente.getTelefono(), cliente.getDireccion()))
                .toList();
    }

    public ClienteResponse buscarPorId(UUID id){
        Cliente cliente = clienteRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        EstadoUsuario estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado() : null;

        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getCorreo(), estadoUsuario, cliente.getTelefono(), cliente.getDireccion());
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

                EstadoUsuario estadoUsuario = cliente.getUsuario() != null ? cliente.getUsuario().getEstado() : null;

        return new ClienteResponse(cliente.getId(), cliente.getNombre(), cliente.getCorreo(), estadoUsuario, cliente.getTelefono(), cliente.getDireccion());
    }

    public void garantizarCuentaActiva(Cliente cliente) {
        if (cliente.getUsuario() == null) {
            UsuarioRequest usuarioRequest = new UsuarioRequest(cliente.getNombre(), cliente.getCorreo());
            UUID idUsuario = usuarioService.crear(usuarioRequest).id();
            Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                                .orElseThrow(() -> new RecursoNoEncontradoException("Rol 'CLIENTE' no encontrado."));
            AsignarRolesRequest asignarRolesRequest = new AsignarRolesRequest(List.of(rolCliente.getId()));
            usuarioService.asignarRoles(idUsuario, asignarRolesRequest);
            cliente.setUsuario(usuarioRepository.getReferenceById(idUsuario));
            clienteRepository.save(cliente);
        }

        cliente.getUsuario().setFechaExpiracionAcceso(null);

        if (cliente.getUsuario().getEstado() == EstadoUsuario.INACTIVO) {
            cliente.getUsuario().setEstado(EstadoUsuario.ACTIVO);
            List<String> resultado = new ArrayList<>();

            String contrasena = PasswordService.generarConstrasena();

            resultado.add(contrasena);
            resultado.add(passwordEncoder.encode(contrasena));

            cliente.getUsuario().setContrasenaHash(resultado.get(1));
            cliente.getUsuario().setRequiereCambioContrasena(true);

            usuarioRepository.save(cliente.getUsuario());

            emailService.enviarContrasena(cliente.getCorreo(), resultado.get(0));
        }
    }

    public ClienteResponse actualizar(ClienteRequest request, UUID id) {
        Cliente cliente = clienteRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));

        cliente.setNombre(request.nombre());
        cliente.setTelefono(request.telefono());
        cliente.setCorreo(request.correo());
        if (cliente.getUsuario() != null) {
            cliente.getUsuario().setCorreo(request.correo());
            usuarioRepository.save(cliente.getUsuario());
        }
        cliente.setDireccion(request.direccion());

        Cliente guardado = clienteRepository.save(cliente);

        return new ClienteResponse(guardado.getId(), guardado.getNombre(), guardado.getCorreo(), guardado.getUsuario() != null ? guardado.getUsuario().getEstado() : null, guardado.getTelefono(), guardado.getDireccion());
    }

    @Scheduled (cron = "0 0 0 * * *")
    public void desactivarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();

        for (Cliente cliente : clientes) {
            if (cliente.getUsuario() != null && cliente.getUsuario().getEstado() == EstadoUsuario.ACTIVO && cliente.getUsuario().getFechaExpiracionAcceso() != null && !cliente.getUsuario().getFechaExpiracionAcceso().toLocalDate().isAfter(LocalDate.now())) {
                cliente.getUsuario().setEstado(EstadoUsuario.INACTIVO);
                usuarioRepository.save(cliente.getUsuario());
            }
        }
    }
}
