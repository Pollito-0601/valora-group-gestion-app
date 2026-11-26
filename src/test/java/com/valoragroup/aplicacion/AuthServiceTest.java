package com.valoragroup.aplicacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.seguridad.JwtService;
import com.valoragroup.infraestructura.seguridad.TokenBlacklistService;
import com.valoragroup.presentacion.dto.RestablecerContrasenaRequest;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private TokenBlacklistService tokenBlacklistService;
    @Mock
    private EmailService emailService;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Debe generar contraseña temporal, marcar requiereCambioContrasena y enviar correo para usuario activo")
    void restablecerContrasenaUsuarioActivo() {
        Usuario usuario = new Usuario("Juan Perez", "juan@valora.com", "hashAnterior");
        usuario.setEstado(EstadoUsuario.ACTIVO);
        usuario.setRequiereCambioContrasena(false);

        when(usuarioRepository.findByCorreo("juan@valora.com")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.encode(any(String.class))).thenReturn("nuevoHash");

        authService.restablecerContrasena(new RestablecerContrasenaRequest("juan@valora.com"));

        assertTrue(usuario.isRequiereCambioContrasena());
        assertEquals("nuevoHash", usuario.getContrasenaHash());
        verify(usuarioRepository).save(usuario);
        verify(emailService).enviarRestablecimientoContrasena(eq("juan@valora.com"), any(String.class));
    }

    @Test
    @DisplayName("No debe fallar ni enviar correo si el correo no existe")
    void restablecerContrasenaCorreoInexistente() {
        when(usuarioRepository.findByCorreo("noexiste@valora.com")).thenReturn(Optional.empty());

        assertDoesNotThrow(() -> authService.restablecerContrasena(new RestablecerContrasenaRequest("noexiste@valora.com")));

        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }

    @Test
    @DisplayName("No debe enviar correo ni actualizar si el usuario está inactivo")
    void restablecerContrasenaUsuarioInactivo() {
        Usuario usuario = new Usuario("Inactivo", "inactivo@valora.com", "hash");
        usuario.setEstado(EstadoUsuario.INACTIVO);

        when(usuarioRepository.findByCorreo("inactivo@valora.com")).thenReturn(Optional.of(usuario));

        authService.restablecerContrasena(new RestablecerContrasenaRequest("inactivo@valora.com"));

        verify(usuarioRepository, never()).save(any());
        verifyNoInteractions(emailService);
    }
}
