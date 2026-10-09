package com.valoragroup.presentacion.controller;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import jakarta.validation.Valid;

import com.valoragroup.aplicacion.AuthService;
import com.valoragroup.presentacion.dto.LoginRequest;
import com.valoragroup.presentacion.dto.LoginResponse;
import com.valoragroup.presentacion.dto.CambiarContrasenaRequest;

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
    public void cambiarContrasena(@RequestBody @Valid CambiarContrasenaRequest request){
        authService.cambiarContrasena(request);
    }
}
