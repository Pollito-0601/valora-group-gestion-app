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
@Table (name = "usuario_rol")
public class UsuarioRol {
    @EmbeddedId
    private UsuarioRolId id;

    @ManyToOne
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @MapsId("idRol")
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;

    @Column (name = "fecha_asignacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion;

    protected UsuarioRol() {
        // Constructor protegido para JPA
    }

    public UsuarioRol(Usuario usuario, Rol rol) {
        this.id = new UsuarioRolId(usuario.getId(), rol.getId());
        this.usuario = usuario;
        this.rol = rol;
    }

    public UsuarioRolId getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public Rol getRol() {
        return rol;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }
}
