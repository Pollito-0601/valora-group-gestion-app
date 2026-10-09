package com.valoragroup.presentacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ClienteRequest (@NotBlank @Size(max = 200) String nombre, @Size(max = 20) String telefono, @NotBlank @Email @Size(max=150) String correo, @Size(max = 255) String direccion) {
    
}
