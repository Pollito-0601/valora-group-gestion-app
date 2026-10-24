package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.HistorialProyecto;

public interface HistorialProyectoRepository extends JpaRepository<HistorialProyecto, UUID> {
    List<HistorialProyecto> findByProyectoIdOrderByFechaCambioDesc(UUID proyectoId);
}