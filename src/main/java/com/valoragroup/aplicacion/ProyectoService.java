package com.valoragroup.aplicacion;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.valoragroup.dominio.Proyecto;
import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.Empleado;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.HistorialProyecto;
import com.valoragroup.infraestructura.persistencia.ProyectoRepository;
import com.valoragroup.infraestructura.seguridad.UsuarioPrincipal;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.EmpleadoRepository;
import com.valoragroup.infraestructura.persistencia.HistorialProyectoRepository;
import com.valoragroup.presentacion.dto.ActualizarAvanceRequest;
import com.valoragroup.presentacion.dto.HistorialResponse;
import com.valoragroup.presentacion.dto.ProyectoClienteResponse;
import com.valoragroup.presentacion.dto.ProyectoRequest;
import com.valoragroup.presentacion.dto.ProyectoResponse;
import com.valoragroup.dominio.enums.EstadoProyecto;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;

@Service
public class ProyectoService {
    private final ProyectoRepository proyectoRepository;
    private final ClienteRepository clienteRepository;
    private final EmpleadoRepository empleadoRepository;
    private final HistorialProyectoRepository historialProyectoRepository;
    private final ClienteService clienteService;
    private final UsuarioRepository usuarioRepository;

    public ProyectoService(ProyectoRepository proyectoRepository, ClienteRepository clienteRepository, EmpleadoRepository empleadoRepository, HistorialProyectoRepository historialProyectoRepository, ClienteService clienteService, UsuarioRepository usuarioRepository) {
        this.proyectoRepository = proyectoRepository;
        this.clienteRepository = clienteRepository;
        this.empleadoRepository = empleadoRepository;
        this.historialProyectoRepository = historialProyectoRepository;
        this.clienteService = clienteService;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional 
    public ProyectoResponse crear(ProyectoRequest request) {
        if (!clienteRepository.existsById(request.idCliente())) {
            throw new RecursoNoEncontradoException("El cliente con ID " + request.idCliente() + " no existe.");
        }

        if (!empleadoRepository.existsById(request.idEmpleadoResponsable())) {
            throw new RecursoNoEncontradoException("El empleado con ID " + request.idEmpleadoResponsable() + " no existe.");
        }

        Cliente cliente = clienteRepository.getReferenceById(request.idCliente());
        clienteService.garantizarCuentaActiva(cliente); 
        Empleado empleadoResponsable = empleadoRepository.getReferenceById(request.idEmpleadoResponsable());

        Proyecto proyecto = new Proyecto(cliente, empleadoResponsable, request.nombre(), request.fechaInicio());
        proyecto.setDescripcion(request.descripcion());
        proyecto.setFechaFinEstimada(request.fechaFinEstimada());
        proyecto.setFechaFinReal(request.fechaFinReal());

        Proyecto guardado = proyectoRepository.save(proyecto);

        return new ProyectoResponse(guardado.getId(), guardado.getNombre(), guardado.getDescripcion(), guardado.getCliente().getId(), guardado.getCliente().getNombre(), guardado.getEmpleadoResponsable().getId(), guardado.getEmpleadoResponsable().getUsuario().getNombre(), guardado.getEstado(), guardado.getPorcentajeProgreso(), guardado.getFechaInicio(), guardado.getFechaFinEstimada(), guardado.getFechaFinReal(), guardado.getFechaCreacion(), guardado.getFechaActualizacion());
    }

    public List<ProyectoResponse> listarTodos() {
        return proyectoRepository.findAll()
                .stream()
                .map(proyecto -> new ProyectoResponse(proyecto.getId(), proyecto.getNombre(), proyecto.getDescripcion(), proyecto.getCliente().getId(), proyecto.getCliente().getNombre(), proyecto.getEmpleadoResponsable().getId(), proyecto.getEmpleadoResponsable().getUsuario().getNombre(), proyecto.getEstado(), proyecto.getPorcentajeProgreso(), proyecto.getFechaInicio(), proyecto.getFechaFinEstimada(), proyecto.getFechaFinReal(), proyecto.getFechaCreacion(), proyecto.getFechaActualizacion()))
                .toList();
    }

    public ProyectoResponse buscarPorId(UUID id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado con ID: " + id));

        return new ProyectoResponse(proyecto.getId(), proyecto.getNombre(), proyecto.getDescripcion(), proyecto.getCliente().getId(), proyecto.getCliente().getNombre(), proyecto.getEmpleadoResponsable().getId(), proyecto.getEmpleadoResponsable().getUsuario().getNombre(), proyecto.getEstado(), proyecto.getPorcentajeProgreso(), proyecto.getFechaInicio(), proyecto.getFechaFinEstimada(), proyecto.getFechaFinReal(), proyecto.getFechaCreacion(), proyecto.getFechaActualizacion());
    }

    public ProyectoClienteResponse buscarMiProyectoPorId(UUID id) {
        ProyectoResponse general = buscarPorId(id);
        return new ProyectoClienteResponse(general.id(), general.nombre(), general.descripcion(), general.estado(), general.porcentajeProgreso(), general.fechaInicio(), general.fechaFinEstimada(), general.fechaFinReal());
    }

    @Transactional
    public ProyectoResponse actualizarAvance(UUID id, ActualizarAvanceRequest request) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado con ID: " + id));

        validarTransicion(proyecto.getEstado(), request);

        proyecto.setEstado(request.estado());
        proyecto.setPorcentajeProgreso(request.porcentajeProgreso());
        if (request.estado() == EstadoProyecto.FINALIZADO) {
            proyecto.setFechaFinReal(LocalDate.now());
        }

        Proyecto actualizado = proyectoRepository.save(proyecto);

        Usuario usuarioActual = obtenerUsuarioAutenticado();
        HistorialProyecto historial = new HistorialProyecto(actualizado, usuarioActual, request.estado(), request.porcentajeProgreso());
        historial.setComentario(request.comentario());
        historialProyectoRepository.save(historial);

        if ((actualizado.getEstado() == EstadoProyecto.FINALIZADO || actualizado.getEstado() == EstadoProyecto.CANCELADO) && actualizado.getCliente().getUsuario() != null && !tieneMasProyectosActivos(actualizado.getCliente()) && actualizado.getCliente().getUsuario().getFechaExpiracionAcceso() == null) {
            actualizado.getCliente().getUsuario().setFechaExpiracionAcceso(LocalDateTime.now().plusDays(10));
            usuarioRepository.save(actualizado.getCliente().getUsuario());
        }

        return new ProyectoResponse(actualizado.getId(), actualizado.getNombre(), actualizado.getDescripcion(), actualizado.getCliente().getId(), actualizado.getCliente().getNombre(), actualizado.getEmpleadoResponsable().getId(), actualizado.getEmpleadoResponsable().getUsuario().getNombre(), actualizado.getEstado(), actualizado.getPorcentajeProgreso(), actualizado.getFechaInicio(), actualizado.getFechaFinEstimada(), actualizado.getFechaFinReal(), actualizado.getFechaCreacion(), actualizado.getFechaActualizacion());
    }

    private Usuario obtenerUsuarioAutenticado() {
        UsuarioPrincipal principal = (UsuarioPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return principal.getUsuario();
    }

    public List<HistorialResponse> listarHistorial(UUID idProyecto) {
        if (!proyectoRepository.existsById(idProyecto)) {
            throw new RecursoNoEncontradoException("Proyecto no encontrado con ID: " + idProyecto);
        }
        List<HistorialProyecto> historial = historialProyectoRepository.findByProyectoIdOrderByFechaCambioDesc(idProyecto);

        List<HistorialResponse> historialResponses = new ArrayList<>();
        
        for (HistorialProyecto h : historial) {
            historialResponses.add(new HistorialResponse(h.getId(), h.getEstado(), h.getPorcentajeProgreso(), h.getComentario(), h.getFechaCambio(), h.getUsuario().getNombre()));
        }

        return historialResponses;
    }

    private void validarTransicion(EstadoProyecto estadoActual, ActualizarAvanceRequest request) {
        if (estadoActual == EstadoProyecto.FINALIZADO && request.estado() != EstadoProyecto.FINALIZADO) {
            throw new OperacionInvalidaException("No se puede cambiar el estado de un proyecto FINALIZADO.");
        }
        if ((estadoActual == EstadoProyecto.PENDIENTE || estadoActual == EstadoProyecto.EN_PROGRESO) && request.estado() == EstadoProyecto.CANCELADO && (request.comentario() == null || request.comentario().isBlank())) {
            throw new OperacionInvalidaException("Se requiere un comentario al cambiar el estado a CANCELADO.");
        }
        if (estadoActual == EstadoProyecto.PENDIENTE && request.estado() == EstadoProyecto.FINALIZADO) {
            throw new OperacionInvalidaException("No se puede cambiar el estado de un proyecto PENDIENTE directamente a FINALIZADO.");
        }
        if (estadoActual == EstadoProyecto.EN_PROGRESO && request.estado() == EstadoProyecto.FINALIZADO && request.porcentajeProgreso() != 100) {
            throw new OperacionInvalidaException("El porcentaje de progreso debe ser 100 al cambiar el estado a FINALIZADO.");
        }
        if (estadoActual == EstadoProyecto.CANCELADO && request.estado() == EstadoProyecto.PENDIENTE && (request.comentario() == null || request.comentario().isBlank())) {
            throw new OperacionInvalidaException("Se requiere un comentario al cambiar el estado a PENDIENTE.");
        }
        if (estadoActual == EstadoProyecto.CANCELADO && request.estado() != EstadoProyecto.PENDIENTE && request.estado() != EstadoProyecto.CANCELADO) {
            throw new OperacionInvalidaException("No se puede cambiar el estado de un proyecto CANCELADO a otro estado que no sea PENDIENTE.");
        }
    }

    public boolean esClienteDelProyecto(UUID idProyecto, UUID idUsuario) {
        Proyecto proyecto = proyectoRepository.findById(idProyecto)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado con ID: " + idProyecto));
        if (proyecto.getCliente().getUsuario() == null) {
            return false;
        }
        UUID idUsuarioDelProyecto = proyecto.getCliente().getUsuario().getId();
        return idUsuarioDelProyecto.equals(idUsuario);
    }

    @Transactional (readOnly = true)
    public List<ProyectoClienteResponse> listarMisProyectos() {
        Usuario usuarioActual = obtenerUsuarioAutenticado();

        Cliente cliente = clienteRepository.findByUsuarioId(usuarioActual.getId())
                    .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró in perfil de cliente asociado a esta cuenta."));

        return proyectoRepository.findByClienteId(cliente.getId())
                .stream()
                .map(p -> new ProyectoClienteResponse(p.getId(), p.getNombre(), p.getDescripcion(), p.getEstado(), p.getPorcentajeProgreso(), p.getFechaInicio(), p.getFechaFinEstimada(), p.getFechaFinReal()))
                .toList();
    }


    private boolean tieneMasProyectosActivos(Cliente cliente) {
        List<Proyecto> proyectosActivos = proyectoRepository.findByClienteId(cliente.getId());

        for (Proyecto proyecto : proyectosActivos) {
            if (proyecto.getEstado() != EstadoProyecto.FINALIZADO && proyecto.getEstado() != EstadoProyecto.CANCELADO) {
                return true;
            }
        }
        return false;
    }

    public ProyectoResponse actualizar(ProyectoRequest request, UUID id) {
        Proyecto proyecto = proyectoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Proyecto no encontrado con ID: " + id));

        if (!empleadoRepository.existsById(request.idEmpleadoResponsable())) {
            throw new RecursoNoEncontradoException("El empleado con ID " + request.idEmpleadoResponsable() + " no existe.");
        }

        Empleado empleadoResponsable = empleadoRepository.getReferenceById(request.idEmpleadoResponsable());

        proyecto.setNombre(request.nombre());
        proyecto.setDescripcion(request.descripcion());
        proyecto.setEmpleadoResponsable(empleadoResponsable);
        proyecto.setFechaInicio(request.fechaInicio());
        proyecto.setFechaFinEstimada(request.fechaFinEstimada());

        Proyecto guardar = proyectoRepository.save(proyecto);

        return new ProyectoResponse(guardar.getId(), guardar.getNombre(), guardar.getDescripcion(), guardar.getCliente().getId(), guardar.getCliente().getNombre(), guardar.getEmpleadoResponsable().getId(), guardar.getEmpleadoResponsable().getUsuario().getNombre(), guardar.getEstado(), guardar.getPorcentajeProgreso(), guardar.getFechaInicio(), guardar.getFechaFinEstimada(), guardar.getFechaFinReal(), guardar.getFechaCreacion(), guardar.getFechaActualizacion());
    }
}
