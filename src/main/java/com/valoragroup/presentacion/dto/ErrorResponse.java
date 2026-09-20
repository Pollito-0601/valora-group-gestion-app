package com.valoragroup.presentacion.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String mensaje, LocalDateTime fechaHora, String ruta, int codigoEstado) {
    
}
