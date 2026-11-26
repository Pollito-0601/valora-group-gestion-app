package com.valoragroup.presentacion.dto;

import java.util.UUID;
import java.time.LocalDate;
import com.valoragroup.dominio.enums.EstadoProyecto;

public record ProyectoClienteResponse (UUID id, String nombre, String descripcion, String direccion, EstadoProyecto estado, short porcentajeProgreso, LocalDate fechaInicio, LocalDate fechaFinEstimada, LocalDate fechaFinReal) {
    
}
