package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.security.access.prepost.PreAuthorize;

import jakarta.validation.Valid;

import com.valoragroup.aplicacion.UsuarioService;
import com.valoragroup.presentacion.dto.UsuarioRequest;
import com.valoragroup.presentacion.dto.UsuarioResponse;
import com.valoragroup.presentacion.dto.AsignarRolesRequest;

@RestController 
@RequestMapping ("/api/v1/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @PostMapping 
    @PreAuthorize("hasAuthority('USUARIOS_CREAR')")
    public UsuarioResponse crear(@RequestBody @Valid UsuarioRequest request){
        return usuarioService.crear(request);
    }

    @GetMapping
    @PreAuthorize("hasAuthority('USUARIOS_VER')")
    public List<UsuarioResponse> listarTodos(){
        return usuarioService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize("hasAuthority('USUARIOS_VER_DETALLE')")
    public UsuarioResponse buscarPorId(@PathVariable UUID id){
        return usuarioService.buscarPorId(id);
    }

    @PatchMapping ("/{id}/desactivar")
    @PreAuthorize("hasAuthority('USUARIOS_DESACTIVAR')")
    public UsuarioResponse desactivar(@PathVariable UUID id){
        return usuarioService.desactivar(id);
    }

    @PutMapping ("/{id}")
    @PreAuthorize("hasAuthority('USUARIOS_EDITAR')")
    public UsuarioResponse modificar(@PathVariable UUID id, @RequestBody @Valid UsuarioRequest request){
        return usuarioService.modificar(id, request);
    }

    @PostMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('USUARIOS_ASIGNAR_ROLES')")
    public ResponseEntity<Void> asignarRoles(@PathVariable UUID id, @RequestBody @Valid AsignarRolesRequest request){
        usuarioService.asignarRoles(id, request);
        return ResponseEntity.noContent().build();
    }
}
