package com.valoragroup.presentacion.dto;

import java.util.UUID;
import java.time.LocalDate;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

public record EmpleadoRequest (@NotNull UUID idUsuario, @NotBlank @Size(max = 100) String puesto, @Size(max = 20) String telefono, @NotNull @PastOrPresent(message = "La fecha de contratación no puede ser despues de la fecha actual.") LocalDate fechaContratacion){
    
}
