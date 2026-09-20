package com.valoragroup.dominio;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable 
public class RolPermisoId implements Serializable {

    @JdbcTypeCode (SqlTypes.CHAR)
    @Column(name = "id_rol", columnDefinition = "CHAR(36)")
    private UUID idRol;

    @JdbcTypeCode (SqlTypes.CHAR)
    @Column(name = "id_permiso", columnDefinition = "CHAR(36)")
    private UUID idPermiso;

    protected RolPermisoId() {
        // Constructor protegido para JPA
    }

    public RolPermisoId(UUID idRol, UUID idPermiso) {
        this.idRol = idRol;
        this.idPermiso = idPermiso;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RolPermisoId)) return false;
        RolPermisoId that = (RolPermisoId) o;
        return Objects.equals(idRol, that.idRol) && Objects.equals(idPermiso, that.idPermiso);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idRol, idPermiso);
    }
}
