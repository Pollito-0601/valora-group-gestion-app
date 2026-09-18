package com.valoragroup.aplicacion;

import org.springframework.stereotype.Service;
import org.springframework.security.authentication.AuthenticationManager;

import com.valoragroup.infraestructura.seguridad.JwtService;
import com.valoragroup.infraestructura.seguridad.UsuarioPrincipal;
import com.valoragroup.presentacion.dto.LoginRequest;
import com.valoragroup.presentacion.dto.LoginResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

@Service 
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public LoginResponse login (LoginRequest request){
        Authentication resultado = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.correo(), request.contrasena()));
        UsuarioPrincipal principal = (UsuarioPrincipal) resultado.getPrincipal();
        Boolean cambioContrasena = principal.getUsuario().isRequiereCambioContrasena();
        String token = jwtService.generarToken(principal.getUsuario());

        return new LoginResponse(token, cambioContrasena);
    }
}
