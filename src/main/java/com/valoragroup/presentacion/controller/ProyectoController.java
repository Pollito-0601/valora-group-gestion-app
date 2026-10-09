package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.valoragroup.aplicacion.ProyectoService;
import com.valoragroup.presentacion.dto.ActualizarAvanceRequest;
import com.valoragroup.presentacion.dto.ProyectoRequest;
import com.valoragroup.presentacion.dto.ProyectoResponse;
import com.valoragroup.presentacion.dto.HistorialResponse;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/proyectos")
public class ProyectoController {
    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @PostMapping ()
    @PreAuthorize ("hasAnyRole('JEFE', 'EMPLEADO')")
    public ProyectoResponse crear(@RequestBody @Valid ProyectoRequest request){
        return proyectoService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize ("isAuthenticated()")
    public List<ProyectoResponse> listarTodos(){
        return proyectoService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize ("isAuthenticated()")
    public ProyectoResponse buscarPorId(@PathVariable UUID id){
        return proyectoService.buscarPorId(id);
    }

    @PatchMapping ("/{id}/avance")
    @PreAuthorize ("hasAnyRole('JEFE', 'EMPLEADO')")
    public ProyectoResponse actualizarAvance(@PathVariable UUID id, @RequestBody @Valid ActualizarAvanceRequest request){
        return proyectoService.actualizarAvance(id, request);
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("isAuthenticated()")
    public List<HistorialResponse> listarHistorial(@PathVariable UUID id) {
        return proyectoService.listarHistorial(id);
    }
}
