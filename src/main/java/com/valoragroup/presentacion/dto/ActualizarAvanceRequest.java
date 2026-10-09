package com.valoragroup.presentacion.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import com.valoragroup.dominio.enums.EstadoProyecto;

public record ActualizarAvanceRequest (@NotNull EstadoProyecto estado, @NotNull @Min(0) @Max(100) Short porcentajeProgreso, String comentario) {
    
}
