package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.valoragroup.aplicacion.PermisoService;
import com.valoragroup.presentacion.dto.PermisoRequest;
import com.valoragroup.presentacion.dto.PermisoResponse;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/permisos")
public class PermisoController {
    private final PermisoService permisoService;

    public PermisoController(PermisoService permisoService) {
        this.permisoService = permisoService;
    }

    @PostMapping ()
    @PreAuthorize ("hasRole('JEFE')")
    public PermisoResponse crear(@RequestBody @Valid PermisoRequest request){
        return permisoService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize("hasRole('JEFE')")
    public List<PermisoResponse> listarTodos(){
        return permisoService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasRole('JEFE')")
    public PermisoResponse buscarPorId(@PathVariable UUID id){
        return permisoService.buscarPorId(id);
    }

    @PatchMapping ("/{id}")
    @PreAuthorize("hasRole('JEFE')")
    public PermisoResponse desactivar(@PathVariable UUID id){
        return permisoService.desactivar(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('JEFE')")
    public PermisoResponse actualizar(@PathVariable UUID id, @RequestBody @Valid PermisoRequest request){
        return permisoService.actualizar(request, id);
    }
}