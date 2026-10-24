package com.valoragroup.infraestructura.persistencia;

import com.valoragroup.dominio.UsuarioRol;
import com.valoragroup.dominio.UsuarioRolId;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRolRepository extends JpaRepository<UsuarioRol, UsuarioRolId> {
    List<UsuarioRol> findByUsuarioId(UUID usuarioId);
    void deleteByUsuarioId(UUID usuarioId);
}
