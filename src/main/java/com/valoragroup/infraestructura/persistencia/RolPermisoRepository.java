package com.valoragroup.infraestructura.persistencia;

import java.util.UUID;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valoragroup.dominio.RolPermiso;
import com.valoragroup.dominio.RolPermisoId;

public interface RolPermisoRepository extends JpaRepository<RolPermiso, RolPermisoId> {
    List<RolPermiso> findByRolId(UUID rolId);
    void deleteByRolId(UUID rolId);
}
