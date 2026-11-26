package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, UUID> {
    boolean existsByUsuarioId(UUID usuarioId);
    Optional<Cliente> findByUsuarioId(UUID usuarioId);
    boolean existsByCorreoIgnoreCase(String correo);
    Optional<Cliente> findByCorreoIgnoreCase(String correo);
}