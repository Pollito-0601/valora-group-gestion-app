package com.valoragroup.presentacion.dto;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AsignarRolesRequest(@NotNull @NotEmpty @Size(min = 1, max = 1, message = "Solo se puede asignar un rol por usuario.") List<UUID> rolesIds) {
    
}
