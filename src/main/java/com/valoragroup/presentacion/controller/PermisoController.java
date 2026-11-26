package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.valoragroup.aplicacion.PermisoService;
import com.valoragroup.presentacion.dto.PermisoResponse;

@RestController 
@RequestMapping ("/api/v1/permisos")
public class PermisoController {
    private final PermisoService permisoService;

    public PermisoController(PermisoService permisoService) {
        this.permisoService = permisoService;
    }

    @GetMapping ()
    @PreAuthorize("hasAuthority('PERMISOS_VER')")
    public List<PermisoResponse> listarTodos(){
        return permisoService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasAuthority('PERMISOS_VER_DETALLE')")
    public PermisoResponse buscarPorId(@PathVariable UUID id){
        return permisoService.buscarPorId(id);
    }
}