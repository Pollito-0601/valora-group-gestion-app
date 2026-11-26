package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;

import com.valoragroup.aplicacion.RolService;
import com.valoragroup.presentacion.dto.RolRequest;
import com.valoragroup.presentacion.dto.RolResponse;
import com.valoragroup.presentacion.dto.AsignarPermisosRequest;

import jakarta.validation.Valid;

@RestController 
@RequestMapping ("/api/v1/roles")
public class RolController {
    private final RolService rolService;

    public RolController(RolService rolService) {
        this.rolService = rolService;
    }

    @PostMapping ()
    @PreAuthorize ("hasAuthority('ROLES_CREAR')")
    public RolResponse crear(@RequestBody @Valid RolRequest request){
        return rolService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize("hasAuthority('ROLES_VER')")
    public List<RolResponse> listarTodos(){
        return rolService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasAuthority('ROLES_VER_DETALLE')")
    public RolResponse buscarPorId(@PathVariable UUID id){
        return rolService.buscarPorId(id);
    }

    @PatchMapping ("/{id}")
    @PreAuthorize("hasAuthority('ROLES_DESACTIVAR')")
    public RolResponse desactivar(@PathVariable UUID id){
        return rolService.desactivar(id);
    }

    @PostMapping("/{id}/permisos")
    @PreAuthorize("hasAuthority('ROLES_ASIGNAR_PERMISOS')")
    public ResponseEntity<Void> asignarPermisos(@PathVariable UUID id, @RequestBody @Valid AsignarPermisosRequest request){
        rolService.asignarPermisos(id, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLES_EDITAR')")
    public RolResponse actualizar(@PathVariable UUID id, @RequestBody @Valid RolRequest request){
        return rolService.actualizar(request, id);
    }
}
