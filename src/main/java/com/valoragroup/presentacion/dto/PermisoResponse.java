package com.valoragroup.presentacion.dto;

import java.util.UUID;

import com.valoragroup.dominio.enums.EstadoPermiso;

public record PermisoResponse (UUID id, String nombre, String descripcion, String modulo, EstadoPermiso estado) {
    
}
