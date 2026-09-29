package com.valoragroup.presentacion.dto;

import java.util.UUID;

public record ClienteResponse (UUID id, String nombre, String correoUsuario, String estadoCuenta, String telefono, String direccion){
    
}
