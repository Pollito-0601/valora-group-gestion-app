package com.valoragroup.presentacion.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import jakarta.validation.Valid;

import com.valoragroup.aplicacion.AuthService;
import com.valoragroup.presentacion.dto.LoginRequest;
import com.valoragroup.presentacion.dto.LoginResponse;
import com.valoragroup.presentacion.dto.CambiarContrasenaRequest;
import com.valoragroup.presentacion.dto.RestablecerContrasenaRequest;

@RestController
@RequestMapping ("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request){
        LoginResponse response = authService.login(request);
        return response;
    }

    @PostMapping ("/cambiar-contrasena")
    @PreAuthorize ("isAuthenticated()")
    public void cambiarContrasena(@RequestBody @Valid CambiarContrasenaRequest request){
        authService.cambiarContrasena(request);
    }

    @PostMapping("/logout")
    @PreAuthorize ("isAuthenticated()")
    public void logout(@RequestHeader("Authorization") String authHeader) {
        authService.logout(authHeader);
    }

    @PostMapping("/restablecer-contrasena")
    public ResponseEntity<Map<String, String>> restablecerContrasena(@RequestBody @Valid RestablecerContrasenaRequest request) {
        authService.restablecerContrasena(request);
        return ResponseEntity.ok(Map.of("mensaje", "Si el correo está registrado y activo, recibirás una contraseña temporal."));
    }
}
