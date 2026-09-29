package com.valoragroup.presentacion.dto;

import java.util.UUID;
import java.time.LocalDate;

public record EmpleadoResponse (UUID id, String nombre, String correo, String estadoUsuario, String puesto, String telefono, LocalDate fechaContratacion) {
    
}
