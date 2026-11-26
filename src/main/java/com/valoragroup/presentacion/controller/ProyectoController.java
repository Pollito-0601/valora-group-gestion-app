package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.valoragroup.aplicacion.ProyectoService;
import com.valoragroup.presentacion.dto.ActualizarAvanceRequest;
import com.valoragroup.presentacion.dto.ProyectoRequest;
import com.valoragroup.presentacion.dto.ProyectoResponse;
import com.valoragroup.presentacion.dto.HistorialResponse;
import com.valoragroup.presentacion.dto.ProyectoClienteResponse;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/proyectos")
public class ProyectoController {
    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @PostMapping ()
    @PreAuthorize ("hasAuthority('PROYECTOS_CREAR')")
    public ProyectoResponse crear(@RequestBody @Valid ProyectoRequest request){
        return proyectoService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize ("hasAuthority('PROYECTOS_VER')")
    public List<ProyectoResponse> listarTodos(){
        return proyectoService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize ("hasAuthority('PROYECTOS_VER_DETALLE')")
    public ProyectoResponse buscarPorId(@PathVariable UUID id){
        return proyectoService.buscarPorId(id);
    }

    @PatchMapping ("/{id}/avance")
    @PreAuthorize ("hasAuthority('PROYECTOS_ACTUALIZAR_AVANCE')")
    public ProyectoResponse actualizarAvance(@PathVariable UUID id, @RequestBody @Valid ActualizarAvanceRequest request){
        return proyectoService.actualizarAvance(id, request);
    }

    @GetMapping("/{id}/historial")
    @PreAuthorize("hasAuthority('PROYECTOS_VER_HISTORIAL')")
    public List<HistorialResponse> listarHistorial(@PathVariable UUID id) {
        return proyectoService.listarHistorial(id);
    }

    @GetMapping ("/mis-proyectos")
    @PreAuthorize ("hasAuthority('PROYECTOS_VER_MIS_PROYECTOS')")
    public List<ProyectoClienteResponse> listarMisProyectos() {
        return proyectoService.listarMisProyectos();
    }

    @GetMapping ("/mis-proyectos/{id}")
    @PreAuthorize ("hasAuthority('PROYECTOS_VER_MI_PROYECTO_DETALLE') and @proyectoService.esClienteDelProyecto(#id, authentication.principal.usuario.id)")
    public ProyectoClienteResponse buscarMiProyectoPorId(@PathVariable UUID id) {
        return proyectoService.buscarMiProyectoPorId(id);
    };

    @PutMapping ("/{id}")
    @PreAuthorize ("hasAuthority('PROYECTOS_EDITAR')")
    public ProyectoResponse actualizar(@PathVariable UUID id, @RequestBody @Valid ProyectoRequest request) {
        return proyectoService.actualizar(request, id);
    }
}
