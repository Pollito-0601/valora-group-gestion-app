package com.valoragroup.aplicacion;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.presentacion.dto.ClienteRequest;
import com.valoragroup.presentacion.dto.ClienteResponse;
import com.valoragroup.infraestructura.persistencia.EmpleadoRepository;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.seguridad.PasswordService;;

@Service 
public class ClienteService {
    private final ClienteRepository clienteRepository;
    private final UsuarioRepository usuarioRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final EmpleadoRepository empleadoRepository;

    public ClienteService(ClienteRepository clienteRepository, UsuarioRepository usuarioRepository, UsuarioService usuarioService, PasswordEncoder passwordEncoder, EmailService emailService, EmpleadoRepository empleadoRepository) {
        this.clienteRepository = clienteRepository;
        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.empleadoRepository = empleadoRepository;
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

    @Transactional
    public void garantizarCuentaActiva(Cliente cliente, boolean confirmarVinculacionCuentaExistente) {
        if (cliente.getUsuario() == null) {
            var usuarioExistente = usuarioRepository.findByCorreoIgnoreCase(cliente.getCorreo().trim());
            if (usuarioExistente.isPresent()) {
                var usuario = usuarioExistente.get();
                if (clienteRepository.existsByUsuarioId(usuario.getId()) || empleadoRepository.existsByUsuarioId(usuario.getId())) {
                    throw new OperacionInvalidaException("El correo ya pertenece a una cuenta asociada. Corrija el correo del cliente antes de crear el proyecto.");
                }
                if (!confirmarVinculacionCuentaExistente) {
                    throw new ConfirmacionVinculacionRequeridaException("Ya existe una cuenta con el correo de este cliente. Confirme si desea vincularla.");
                }
                cliente.setUsuario(usuario);
                usuarioService.agregarRolSiFalta(usuario.getId(), "CLIENTE");
            } else {
                cliente.setUsuario(usuarioService.crearCuentaCliente(cliente));
            }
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

    @Transactional
    public void garantizarCuentaActiva(Cliente cliente) {
        garantizarCuentaActiva(cliente, false);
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
