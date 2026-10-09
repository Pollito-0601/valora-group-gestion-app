package com.valoragroup.presentacion.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UsuarioRequest (@NotBlank @Size(max = 150) String nombre, @NotBlank @Email @Size(max = 150) String correo){
    
}
