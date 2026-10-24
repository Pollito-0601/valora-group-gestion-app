package com.valoragroup.presentacion.dto;

import java.time.LocalDateTime;
import java.util.UUID;

import com.valoragroup.dominio.enums.EstadoProyecto;

public record HistorialResponse (UUID id, EstadoProyecto estado, Short porcentajeProgreso, String comentario, LocalDateTime fechaCambio, String nombreResponsableCambio) {
    
}
