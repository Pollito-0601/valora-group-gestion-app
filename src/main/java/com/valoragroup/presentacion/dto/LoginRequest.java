package com.valoragroup.presentacion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record LoginRequest (@NotBlank @Email String correo, @NotBlank String contrasena) {

}
