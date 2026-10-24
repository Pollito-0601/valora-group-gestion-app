package com.valoragroup.presentacion.dto;

import com.valoragroup.dominio.enums.EstadoRol;

import java.util.UUID;

public record RolResponse(UUID id, String nombre, String descripcion, EstadoRol estado) {
    
}
