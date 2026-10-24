package com.valoragroup.presentacion.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record AsignarPermisosRequest(@NotNull @NotEmpty List<UUID> permisosIds) {
    
}
