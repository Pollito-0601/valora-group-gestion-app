package com.valoragroup.presentacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PermisoRequest (@NotBlank @Size(max = 100) String nombre, String descripcion, @NotBlank @Size(max = 50) String modulo) {
    
}
