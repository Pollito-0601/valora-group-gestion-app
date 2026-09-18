package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.Proyecto;

public interface ProyectoRepository extends JpaRepository<Proyecto, UUID> {

}