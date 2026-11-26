package com.valoragroup.aplicacion;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.valoragroup.dominio.Usuario;
import com.valoragroup.dominio.enums.EstadoUsuario;
import com.valoragroup.infraestructura.email.EmailService;
import com.valoragroup.infraestructura.persistencia.UsuarioRepository;
import com.valoragroup.infraestructura.seguridad.JwtService;
import com.valoragroup.infraestructura.seguridad.PasswordService;
import com.valoragroup.infraestructura.seguridad.UsuarioPrincipal;
import com.valoragroup.presentacion.dto.CambiarContrasenaRequest;
import com.valoragroup.presentacion.dto.LoginRequest;
import com.valoragroup.presentacion.dto.LoginResponse;
import com.valoragroup.presentacion.dto.RestablecerContrasenaRequest;
import com.valoragroup.infraestructura.seguridad.TokenBlacklistService;

@Service 
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioRepository usuarioRepository;
    private final TokenBlacklistService tokenBlacklistService;
    private final EmailService emailService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService, PasswordEncoder passwordEncoder, UsuarioRepository usuarioRepository, TokenBlacklistService tokenBlacklistService, EmailService emailService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.passwordEncoder = passwordEncoder;
        this.usuarioRepository = usuarioRepository;
        this.tokenBlacklistService = tokenBlacklistService;
        this.emailService = emailService;
    }

    public LoginResponse login (LoginRequest request){
        Authentication resultado = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));
        UsuarioPrincipal principal = (UsuarioPrincipal) resultado.getPrincipal();
        Boolean cambioContrasena = principal.getUsuario().isRequiereCambioContrasena();
        String token = jwtService.generarToken(principal.getUsuario());

        return new LoginResponse(token, cambioContrasena);
    }

    public void cambiarContrasena(CambiarContrasenaRequest request) {
        UsuarioPrincipal principal = (UsuarioPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        Usuario usuario = principal.getUsuario();

        if (!passwordEncoder.matches(request.contrasenaActual(), usuario.getContrasenaHash())) {
            throw new OperacionInvalidaException("La contraseña actual es incorrecta.");
        }

        if (passwordEncoder.matches(request.nuevaContrasena(), usuario.getContrasenaHash())) {
            throw new OperacionInvalidaException("La nueva contraseña no puede ser igual a la contraseña anterior.");
        }

        usuario.setContrasenaHash(passwordEncoder.encode(request.nuevaContrasena()));
        usuario.setRequiereCambioContrasena(false);

        usuarioRepository.save(usuario);
    }

    public void logout(String bearerHeader) {
        if (bearerHeader != null && bearerHeader.startsWith("Bearer ")) {
            tokenBlacklistService.addTokenToBlacklist(bearerHeader.substring(7));
        }
    }

    public void restablecerContrasena(RestablecerContrasenaRequest request) {
        usuarioRepository.findByCorreo(request.correo().trim())
                .filter(usuario -> usuario.getEstado() == EstadoUsuario.ACTIVO)
                .ifPresent(usuario -> {
                    String contrasenaTemporal = PasswordService.generarConstrasena();
                    usuario.setContrasenaHash(passwordEncoder.encode(contrasenaTemporal));
                    usuario.setRequiereCambioContrasena(true);
                    usuarioRepository.save(usuario);
                    emailService.enviarRestablecimientoContrasena(usuario.getCorreo(), contrasenaTemporal);
                });
    }
}
