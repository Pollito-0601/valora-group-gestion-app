package com.valoragroup.presentacion.dto;

import java.util.UUID;

import com.valoragroup.dominio.enums.EstadoUsuario;

public record ClienteResponse (UUID id, String nombre, String correo, EstadoUsuario estadoCuenta, String telefono, String direccion){
    
}
