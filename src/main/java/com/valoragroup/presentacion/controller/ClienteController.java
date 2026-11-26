package com.valoragroup.presentacion.controller;

import java.util.List;
import java.util.UUID;

import com.valoragroup.aplicacion.ClienteService;
import com.valoragroup.presentacion.dto.ClienteRequest;
import com.valoragroup.presentacion.dto.ClienteResponse;


import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequestMapping("/api/v1/clientes")
public class ClienteController {
    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping ()
    @PreAuthorize ("hasAuthority('CLIENTES_CREAR')")
    public ClienteResponse crear(@RequestBody @Valid ClienteRequest request){
        return clienteService.crear(request);
    }

    @GetMapping ()
    @PreAuthorize ("hasAuthority('CLIENTES_VER')")
    public List<ClienteResponse> listarTodos(){
        return clienteService.listarTodos();
    }

    @GetMapping ("/{id}")
    @PreAuthorize ("hasAuthority('CLIENTES_VER_DETALLE')")
    public ClienteResponse buscarPorId(@PathVariable UUID id){
        return clienteService.buscarPorId(id);
    }

    @PatchMapping ("/{id}/desactivar")
    @PreAuthorize ("hasAuthority('CLIENTES_DESACTIVAR')")
    public ClienteResponse desactivar(@PathVariable UUID id){
        return clienteService.desactivar(id);
    }

    @PutMapping ("/{id}")
    @PreAuthorize ("hasAuthority('CLIENTES_EDITAR')")
    public ClienteResponse actualizar(@PathVariable UUID id, @RequestBody @Valid ClienteRequest request){
        return clienteService.actualizar(request, id);
    }
}
