package com.valoragroup.dominio;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import jakarta.persistence.ManyToOne;

@Entity
@Table (name = "rol_permiso")
public class RolPermiso {
    @EmbeddedId
    private RolPermisoId id;

    @ManyToOne
    @MapsId("idRol")
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @ManyToOne
    @MapsId("idPermiso")
    @JoinColumn(name = "id_permiso", nullable = false)
    private Permiso permiso;

    @Column (name = "fecha_asignacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    protected RolPermiso() {
        // Constructor protegido para JPA
    }

    public RolPermiso(Rol rol, Permiso permiso) {
        this.id = new RolPermisoId(rol.getId(), permiso.getId());
        this.rol = rol;
        this.permiso = permiso;
    }

    public RolPermisoId getId() {
        return id;
    }

    public Rol getRol() {
        return rol;
    }

    public Permiso getPermiso() {
        return permiso;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }
}
