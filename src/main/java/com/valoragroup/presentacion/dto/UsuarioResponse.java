package com.valoragroup.presentacion.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.valoragroup.dominio.enums.EstadoUsuario;
public record UsuarioResponse (UUID id, String nombre, String correo, EstadoUsuario estado, boolean requiereCambioContrasena, LocalDateTime fechaExpiracionAcceso) {
    
}
