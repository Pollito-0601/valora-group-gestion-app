package com.valoragroup.presentacion.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record ProyectoRequest (@NotNull UUID idCliente, @NotNull UUID idEmpleadoResponsable, @Size(max = 200) @NotBlank String nombre, String descripcion, @Size(max = 255) String direccion, @NotNull LocalDate fechaInicio, LocalDate fechaFinEstimada, LocalDate fechaFinReal) {
    
}
