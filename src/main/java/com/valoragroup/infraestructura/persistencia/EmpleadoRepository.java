package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.Empleado;

public interface EmpleadoRepository extends JpaRepository<Empleado, UUID> {
    boolean existsByUsuarioId(UUID usuarioId);
}
