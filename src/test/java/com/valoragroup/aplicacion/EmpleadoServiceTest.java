package com.valoragroup.aplicacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.valoragroup.dominio.Empleado;
import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.EmpleadoRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.presentacion.dto.AsignarRolesRequest;
import com.valoragroup.presentacion.dto.EmpleadoRequest;
import com.valoragroup.presentacion.dto.EmpleadoResponse;

@ExtendWith(MockitoExtension.class)
class EmpleadoServiceTest {
    @Mock private EmpleadoRepository empleadoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private UsuarioService usuarioService;
    @Mock private RolRepository rolRepository;

    @InjectMocks private EmpleadoService empleadoService;

    @Test
    void crearEmpleadoAsignaSoloElRolEmpleadoAlUsuario() {
        Usuario usuario = new Usuario("Empleado", "empleado@empresa.com", "hash");
        UUID usuarioId = usuario.getId();
        Rol rolEmpleado = new Rol("EMPLEADO");
        EmpleadoRequest request = new EmpleadoRequest(usuarioId, "Analista", "3001234567", LocalDate.now());

        when(clienteRepository.existsByUsuarioId(usuarioId)).thenReturn(false);
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(rolRepository.findByNombre("EMPLEADO")).thenReturn(Optional.of(rolEmpleado));
        when(empleadoRepository.save(any(Empleado.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmpleadoResponse response = empleadoService.crear(request);

        ArgumentCaptor<AsignarRolesRequest> rolesCaptor = ArgumentCaptor.forClass(AsignarRolesRequest.class);
        verify(usuarioService).asignarRoles(eq(usuarioId), rolesCaptor.capture());
        assertEquals(List.of(rolEmpleado.getId()), rolesCaptor.getValue().rolesIds());
        verify(empleadoRepository).save(any(Empleado.class));
        assertEquals("ACTIVO", response.estadoUsuario());
    }

    @Test
    void noCreaEmpleadoSiElUsuarioNoExiste() {
        UUID usuarioId = UUID.randomUUID();
        EmpleadoRequest request = new EmpleadoRequest(usuarioId, "Analista", null, LocalDate.now());
        when(clienteRepository.existsByUsuarioId(usuarioId)).thenReturn(false);
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> empleadoService.crear(request));

        verify(rolRepository, never()).findByNombre("EMPLEADO");
        verify(usuarioService, never()).asignarRoles(any(), any());
        verify(empleadoRepository, never()).save(any(Empleado.class));
    }

    @Test
    void noCreaEmpleadoSiNoExisteElRolEmpleado() {
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario("Empleado", "empleado@empresa.com", "hash");
        EmpleadoRequest request = new EmpleadoRequest(usuarioId, "Analista", null, LocalDate.now());
        when(clienteRepository.existsByUsuarioId(usuarioId)).thenReturn(false);
        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(rolRepository.findByNombre("EMPLEADO")).thenReturn(Optional.empty());

        assertThrows(RecursoNoEncontradoException.class, () -> empleadoService.crear(request));

        verify(usuarioService, never()).asignarRoles(any(), any());
        verify(empleadoRepository, never()).save(any(Empleado.class));
    }

    @Test
    void noAsignaRolSiElUsuarioYaPerteneceAUnCliente() {
        UUID usuarioId = UUID.randomUUID();
        EmpleadoRequest request = new EmpleadoRequest(usuarioId, "Analista", null, LocalDate.now());
        when(clienteRepository.existsByUsuarioId(usuarioId)).thenReturn(true);

        assertThrows(OperacionInvalidaException.class, () -> empleadoService.crear(request));

        verify(usuarioRepository, never()).findById(usuarioId);
        verify(usuarioService, never()).asignarRoles(any(), any());
        verify(empleadoRepository, never()).save(any(Empleado.class));
    }
}
