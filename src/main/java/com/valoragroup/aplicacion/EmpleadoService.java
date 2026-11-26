package com.valoragroup.aplicacion;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;

import com.valoragroup.presentacion.dto.EmpleadoRequest;
import com.valoragroup.presentacion.dto.EmpleadoResponse;
import com.valoragroup.infraestructura.persistencia.EmpleadoRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.dominio.Empleado;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.presentacion.dto.AsignarRolesRequest;

@Service 
public class EmpleadoService {
    private final EmpleadoRepository empleadoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final UsuarioService usuarioService;
    private final RolRepository rolRepository;

    public EmpleadoService(EmpleadoRepository empleadoRepository, UsuarioRepository usuarioRepository, ClienteRepository clienteRepository, UsuarioService usuarioService, RolRepository rolRepository) {
        this.empleadoRepository = empleadoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.usuarioService = usuarioService;
        this.rolRepository = rolRepository;
    }

    @Transactional
    public EmpleadoResponse crear(EmpleadoRequest request){
        if (clienteRepository.existsByUsuarioId(request.idUsuario())) {
            throw new OperacionInvalidaException("El usuario con ID " + request.idUsuario() + " ya esta relacionado a un cliente.");
        }

        Usuario usuario = usuarioRepository.findById(request.idUsuario())
                            .orElseThrow(() -> new RecursoNoEncontradoException("Es imposible crear un empleado sin un usuario asociado. El usuario con ID " + request.idUsuario() + " no existe."));

        Empleado empleado = new Empleado(usuario, request.puesto(), request.fechaContratacion());
        empleado.setTelefono(request.telefono());
        usuarioService.asignarRoles(usuario.getId(), new AsignarRolesRequest(new ArrayList<UUID>(List.of(rolRepository.findByNombre("EMPLEADO").orElseThrow(() -> new RecursoNoEncontradoException("Es imposible asignar el rol EMPLEADO ya que no existe.")).getId()))));

        Empleado guardado = empleadoRepository.save(empleado);

        return new EmpleadoResponse(guardado.getId(), guardado.getUsuario().getNombre(), guardado.getUsuario().getCorreo(),guardado.getUsuario().getEstado().toString(), guardado.getPuesto(), guardado.getTelefono(), guardado.getFechaContratacion());
    }

    public List<EmpleadoResponse> listarTodos() {
        return empleadoRepository.findAll()
                .stream()
                .map(empleado -> new EmpleadoResponse(empleado.getId(), empleado.getUsuario().getNombre(), empleado.getUsuario().getCorreo(), empleado.getUsuario().getEstado().toString(), empleado.getPuesto(), empleado.getTelefono(), empleado.getFechaContratacion()))
                .toList();
    }

    public EmpleadoResponse buscarPorId(UUID id){
        Empleado empleado = empleadoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con ID: " + id));

        return new EmpleadoResponse(empleado.getId(), empleado.getUsuario().getNombre(), empleado.getUsuario().getCorreo(), empleado.getUsuario().getEstado().toString(), empleado.getPuesto(), empleado.getTelefono(), empleado.getFechaContratacion());
    }

    public EmpleadoResponse desactivar(UUID id){
        Empleado empleado = empleadoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con ID: " + id));

        empleado.getUsuario().setEstado(EstadoUsuario.INACTIVO);
        usuarioRepository.save(empleado.getUsuario());

        return new EmpleadoResponse(empleado.getId(), empleado.getUsuario().getNombre(), empleado.getUsuario().getCorreo(), empleado.getUsuario().getEstado().toString(), empleado.getPuesto(), empleado.getTelefono(), empleado.getFechaContratacion());
    }

    public EmpleadoResponse actualizar(EmpleadoRequest request, UUID id){
        Empleado empleado = empleadoRepository.findById(id)
                            .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado con ID: " + id));

        empleado.setPuesto(request.puesto());
        empleado.setTelefono(request.telefono());
        empleado.setFechaContratacion(request.fechaContratacion());

        Empleado guardado = empleadoRepository.save(empleado);

        return new EmpleadoResponse(guardado.getId(), guardado.getUsuario().getNombre(), guardado.getUsuario().getCorreo(), guardado.getUsuario().getEstado().toString(), guardado.getPuesto(), guardado.getTelefono(), guardado.getFechaContratacion());
    }
}
