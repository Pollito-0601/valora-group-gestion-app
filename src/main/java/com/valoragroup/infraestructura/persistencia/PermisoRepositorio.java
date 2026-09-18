package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.Permiso;

public interface PermisoRepositorio extends JpaRepository<Permiso, UUID> {

}