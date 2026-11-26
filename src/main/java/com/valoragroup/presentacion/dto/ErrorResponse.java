package com.valoragroup.presentacion.dto;

import java.time.LocalDateTime;

public record ErrorResponse(String mensaje, LocalDateTime fechaHora, String ruta, int codigoEstado, String codigo) {
    public ErrorResponse(String mensaje, LocalDateTime fechaHora, String ruta, int codigoEstado) {
        this(mensaje, fechaHora, ruta, codigoEstado, null);
    }
}
