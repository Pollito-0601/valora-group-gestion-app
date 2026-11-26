package com.valoragroup.aplicacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.valoragroup.dominio.Cliente;
import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.Rol;
import com.valoragroup.dominio.UsuarioRol;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.persistencia.ClienteRepository;
import com.valoragroup.infraestructura.persistencia.RolRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.persistencia.UsuarioRolRepository;
import com.valoragroup.presentacion.dto.UsuarioRequest;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioRolRepository usuarioRolRepository;
    @Mock
    private RolRepository rolRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    @DisplayName("Debe lanzar OperacionInvalidaException al crear usuario con correo de cliente existente")
    void crearUsuarioConCorreoDeClienteExistente() {
        when(usuarioRepository.existsByCorreoIgnoreCase("cliente@empresa.com")).thenReturn(false);
        when(clienteRepository.existsByCorreoIgnoreCase("cliente@empresa.com")).thenReturn(true);

        UsuarioRequest request = new UsuarioRequest("Nuevo Usuario", "cliente@empresa.com");

        assertThrows(OperacionInvalidaException.class, () -> usuarioService.crear(request));
        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }

    @Test
    @DisplayName("Debe crear cuenta cliente con rol CLIENTE aunque el correo ya figure en el perfil de cliente")
    void crearCuentaClienteConCorreoDeCliente() {
        Cliente cliente = new Cliente("Empresa", " cliente@empresa.com ");
        Rol rolCliente = new Rol("CLIENTE");
        when(usuarioRepository.findByCorreoIgnoreCase("cliente@empresa.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode(any())).thenReturn("hash");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(rolRepository.findByNombre("CLIENTE")).thenReturn(Optional.of(rolCliente));

        Usuario usuario = usuarioService.crearCuentaCliente(cliente);

        assertEquals("cliente@empresa.com", usuario.getCorreo());
        verify(usuarioRolRepository).save(any(UsuarioRol.class));
        verify(emailService).enviarContrasena(eq("cliente@empresa.com"), any());
    }

    @Test
    @DisplayName("Debe agregar CLIENTE sin borrar las asignaciones de rol existentes")
    void agregarRolClienteSinReemplazarRoles() {
        UUID id = UUID.randomUUID();
        Usuario usuario = new Usuario("Usuario", "u@empresa.com", "hash");
        Rol rolCliente = new Rol("CLIENTE");
        Rol rolJefe = new Rol("JEFE");
        when(usuarioRepository.findById(id)).thenReturn(Optional.of(usuario));
        when(rolRepository.findByNombre("CLIENTE")).thenReturn(Optional.of(rolCliente));
        when(usuarioRolRepository.findByUsuarioId(id)).thenReturn(java.util.List.of(new UsuarioRol(usuario, rolJefe)));

        usuarioService.agregarRolSiFalta(id, "CLIENTE");

        verify(usuarioRolRepository).save(any(UsuarioRol.class));
        verify(usuarioRolRepository, never()).deleteByUsuarioId(id);
    }

    @Test
    @DisplayName("Debe lanzar OperacionInvalidaException al modificar usuario con correo de cliente ajeno")
    void modificarUsuarioConCorreoDeClienteAjeno() {
        UUID usuarioId = UUID.randomUUID();
        Usuario usuario = new Usuario("Usuario Original", "original@valora.com", "hash");
        Cliente clienteAjeno = new Cliente("Empresa SA", "cliente@empresa.com");

        when(usuarioRepository.findById(usuarioId)).thenReturn(Optional.of(usuario));
        when(usuarioRepository.existsByCorreoIgnoreCase("cliente@empresa.com")).thenReturn(false);
        when(clienteRepository.findByCorreoIgnoreCase("cliente@empresa.com")).thenReturn(Optional.of(clienteAjeno));

        UsuarioRequest request = new UsuarioRequest("Usuario Original", "cliente@empresa.com");

        assertThrows(OperacionInvalidaException.class, () -> usuarioService.modificar(usuarioId, request));
        verify(usuarioRepository, never()).save(any());
    }
}
