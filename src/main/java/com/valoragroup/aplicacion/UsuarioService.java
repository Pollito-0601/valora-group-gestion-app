package com.valoragroup.aplicacion;

import java.util.UUID;
import java.util.List;
import java.util.ArrayList;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.presentacion.dto.UsuarioRequest;
import com.valoragroup.presentacion.dto.UsuarioResponse;

import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.infraestructura.persistencia.UsuarioRolRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.presentacion.dto.AsignarRolesRequest;
import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.UsuarioRol;
import com.valoragroup.dominio.Cliente;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.seguridad.PasswordService;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final RolRepository rolRepository;
    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, UsuarioRolRepository usuarioRolRepository, RolRepository rolRepository, ClienteRepository clienteRepository, EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioRolRepository = usuarioRolRepository;
        this.rolRepository = rolRepository;
        this.clienteRepository = clienteRepository;
        this.emailService = emailService;
    }

    public UsuarioResponse crear(UsuarioRequest request) {
        String correo = request.correo().trim();
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new OperacionInvalidaException("El correo " + correo + " ya se encuentra registrado.");
        }
        if (clienteRepository.existsByCorreoIgnoreCase(correo)) {
            throw new OperacionInvalidaException("Ya existe un cliente registrado con el correo " + correo + ".");
        }

        List<String> contrasenaHashAleatoria = generarContrasenaAleatoria();

        Usuario usuario = new Usuario(request.nombre(), request.correo(), contrasenaHashAleatoria.get(1));

        Usuario guardado = usuarioRepository.save(usuario);

        emailService.enviarContrasena(request.correo(), contrasenaHashAleatoria.get(0));

        return new UsuarioResponse(guardado.getId(), guardado.getNombre(), guardado.getCorreo(), guardado.getEstado(), guardado.isRequiereCambioContrasena(), guardado.getFechaExpiracionAcceso());
    }

    @Transactional
    public Usuario crearCuentaCliente(Cliente cliente) {
        String correo = cliente.getCorreo().trim();
        if (usuarioRepository.findByCorreoIgnoreCase(correo).isPresent()) {
            throw new OperacionInvalidaException("Ya existe una cuenta con el correo " + correo + ".");
        }

        List<String> credenciales = generarContrasenaAleatoria();
        Usuario usuario = usuarioRepository.save(new Usuario(cliente.getNombre(), correo, credenciales.get(1)));
        Rol rolCliente = rolRepository.findByNombre("CLIENTE")
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol 'CLIENTE' no encontrado."));
        usuarioRolRepository.save(new UsuarioRol(usuario, rolCliente));
        emailService.enviarContrasena(correo, credenciales.get(0));
        return usuario;
    }

    @Transactional
    public void agregarRolSiFalta(UUID idUsuario, String nombreRol) {
        Usuario usuario = usuarioRepository.findById(idUsuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
        Rol rol = rolRepository.findByNombre(nombreRol)
                .orElseThrow(() -> new RecursoNoEncontradoException("Rol '" + nombreRol + "' no encontrado."));
        boolean yaAsignado = usuarioRolRepository.findByUsuarioId(idUsuario).stream()
                .anyMatch(asignacion -> asignacion.getRol().getId().equals(rol.getId()));
        if (!yaAsignado) usuarioRolRepository.save(new UsuarioRol(usuario, rol));
    }

    private List<String> generarContrasenaAleatoria() {
        List<String> resultado = new ArrayList<>();

        String contrasena = PasswordService.generarConstrasena();

        resultado.add(contrasena);
        resultado.add(passwordEncoder.encode(contrasena));

        return resultado;
    }

    public List<UsuarioResponse> listarTodos(){
        return usuarioRepository.findAll()
                .stream()
                .map(usuario -> new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getEstado(), usuario.isRequiereCambioContrasena(), usuario.getFechaExpiracionAcceso()))
                .toList();
    }

    public UsuarioResponse buscarPorId(UUID id){
        Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        return new UsuarioResponse(usuario.getId(), usuario.getNombre(), usuario.getCorreo(), usuario.getEstado(), usuario.isRequiereCambioContrasena(), usuario.getFechaExpiracionAcceso());
    }

    public UsuarioResponse desactivar(UUID id){
        Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        usuario.setEstado(EstadoUsuario.INACTIVO);
        Usuario actualizado = usuarioRepository.save(usuario);

        return new UsuarioResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getCorreo(), actualizado.getEstado(), actualizado.isRequiereCambioContrasena(), actualizado.getFechaExpiracionAcceso());
    }

    public UsuarioResponse modificar(UUID id, UsuarioRequest request) {
        Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        String correo = request.correo().trim();
        if (!usuario.getCorreo().equalsIgnoreCase(correo) && usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw new OperacionInvalidaException("El correo " + correo + " ya se encuentra registrado.");
        }
        clienteRepository.findByCorreoIgnoreCase(correo).ifPresent(cliente -> {
            if (cliente.getUsuario() == null || !cliente.getUsuario().getId().equals(id)) {
                throw new OperacionInvalidaException("Ya existe un cliente registrado con el correo " + correo + ".");
            }
        });

        usuario.setNombre(request.nombre());
        usuario.setCorreo(correo);

        Usuario actualizado = usuarioRepository.save(usuario);

        return new UsuarioResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getCorreo(), actualizado.getEstado(), actualizado.isRequiereCambioContrasena(), actualizado.getFechaExpiracionAcceso());
    }

    @Transactional
    public void asignarRoles(UUID idUsuario, AsignarRolesRequest request){
        Usuario usuario = usuarioRepository.findById(idUsuario)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        usuarioRolRepository.deleteByUsuarioId(usuario.getId());
        
        for (UUID rolId : request.rolesIds()) {
            Rol rol = rolRepository.findById(rolId)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Rol no encontrado con ID: " + rolId));
            
            usuarioRolRepository.save(new UsuarioRol(usuario, rol));
        }
    }
}
