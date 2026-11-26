package com.valoragroup.presentacion.dto;

import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.valoragroup.dominio.enums.EstadoProyecto;

public record ProyectoResponse (UUID id, String nombre, String descripcion, String direccion, UUID idCliente, String nombreCliente, UUID idEmpleadoResponsable, String nombreEmpleadoResponsable, EstadoProyecto estado, short porcentajeProgreso, LocalDate fechaInicio, LocalDate fechaFinEstimada, LocalDate fechaFinReal, LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion) {
    
}
