package com.valoragroup.aplicacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.EmpleadoRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {
    @Mock private ClienteRepository clienteRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private RolRepository rolRepository;
    @Mock private UsuarioService usuarioService;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private EmailService emailService;
    @Mock private EmpleadoRepository empleadoRepository;

    @InjectMocks private ClienteService clienteService;

    @Test
    void solicitaConfirmacionParaCuentaExistenteSinAsociacion() {
        Cliente cliente = new Cliente("Empresa", "empresa@correo.com");
        Usuario existente = new Usuario("Empresa", "empresa@correo.com", "hash");
        when(usuarioRepository.findByCorreoIgnoreCase("empresa@correo.com")).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByUsuarioId(existente.getId())).thenReturn(false);
        when(empleadoRepository.existsByUsuarioId(existente.getId())).thenReturn(false);

        assertThrows(ConfirmacionVinculacionRequeridaException.class,
                () -> clienteService.garantizarCuentaActiva(cliente, false));
        verify(clienteRepository, never()).save(cliente);
    }

    @Test
    void vinculaCuentaExistenteAlConfirmar() {
        Cliente cliente = new Cliente("Empresa", "empresa@correo.com");
        Usuario existente = new Usuario("Empresa", "empresa@correo.com", "hash");
        when(usuarioRepository.findByCorreoIgnoreCase("empresa@correo.com")).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByUsuarioId(existente.getId())).thenReturn(false);
        when(empleadoRepository.existsByUsuarioId(existente.getId())).thenReturn(false);

        clienteService.garantizarCuentaActiva(cliente, true);

        assertEquals(existente, cliente.getUsuario());
        verify(usuarioService).agregarRolSiFalta(existente.getId(), "CLIENTE");
        verify(clienteRepository).save(cliente);
    }

    @Test
    void rechazaVincularCuentaAsociadaAEmpleado() {
        Cliente cliente = new Cliente("Empresa", "empleado@correo.com");
        Usuario existente = new Usuario("Empleado", "empleado@correo.com", "hash");
        when(usuarioRepository.findByCorreoIgnoreCase("empleado@correo.com")).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByUsuarioId(existente.getId())).thenReturn(false);
        when(empleadoRepository.existsByUsuarioId(existente.getId())).thenReturn(true);

        assertThrows(OperacionInvalidaException.class,
                () -> clienteService.garantizarCuentaActiva(cliente, true));
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(usuarioService, never()).agregarRolSiFalta(any(UUID.class), anyString());
    }

    @Test
    void rechazaVincularCuentaAsociadaAOtroCliente() {
        Cliente cliente = new Cliente("Empresa nueva", "compartido@correo.com");
        Usuario existente = new Usuario("Otra empresa", "compartido@correo.com", "hash");
        when(usuarioRepository.findByCorreoIgnoreCase("compartido@correo.com")).thenReturn(Optional.of(existente));
        when(clienteRepository.existsByUsuarioId(existente.getId())).thenReturn(true);

        assertThrows(OperacionInvalidaException.class,
                () -> clienteService.garantizarCuentaActiva(cliente, true));
        verify(clienteRepository, never()).save(any(Cliente.class));
        verify(usuarioService, never()).agregarRolSiFalta(any(UUID.class), anyString());
    }

    @Test
    void creaCuentaClienteCuandoCorreoNoExisteComoUsuario() {
        Cliente cliente = new Cliente("Empresa", "nueva@correo.com");
        Usuario nueva = new Usuario("Empresa", "nueva@correo.com", "hash");
        when(usuarioRepository.findByCorreoIgnoreCase("nueva@correo.com")).thenReturn(Optional.empty());
        when(usuarioService.crearCuentaCliente(cliente)).thenReturn(nueva);

        clienteService.garantizarCuentaActiva(cliente, false);

        assertEquals(nueva, cliente.getUsuario());
        verify(clienteRepository).save(cliente);
    }
}
