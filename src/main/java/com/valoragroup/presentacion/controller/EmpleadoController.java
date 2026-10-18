package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;

import jakarta.validation.Valid;

import com.valoragroup.aplicacion.EmpleadoService;
import com.valoragroup.presentacion.dto.EmpleadoRequest;
import com.valoragroup.presentacion.dto.EmpleadoResponse;

@RestController 
@RequestMapping ("/api/v1/empleados")
public class EmpleadoController {
    private final EmpleadoService empleadoService;

    public EmpleadoController(EmpleadoService empleadoService) {
        this.empleadoService = empleadoService;
    }

    @PostMapping ()
    @PreAuthorize ("hasRole('JEFE')")
    public EmpleadoResponse crear(@RequestBody @Valid EmpleadoRequest request){
        return empleadoService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize("hasRole('JEFE')")
    public List<EmpleadoResponse> listarTodos(){
        return empleadoService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasRole('JEFE')")
    public EmpleadoResponse buscarPorId(@PathVariable UUID id){
        return empleadoService.buscarPorId(id);
    }

    @PatchMapping ("/{id}/desactivar")
    @PreAuthorize("hasRole('JEFE')")
    public EmpleadoResponse desactivar(@PathVariable UUID id){
        return empleadoService.desactivar(id);
    }

    @PutMapping ("/{id}")
    @PreAuthorize ("hasRole('JEFE')")
    public EmpleadoResponse actualizar(@PathVariable UUID id, @RequestBody @Valid EmpleadoRequest request){
        return empleadoService.actualizar(request, id);
    }
}
