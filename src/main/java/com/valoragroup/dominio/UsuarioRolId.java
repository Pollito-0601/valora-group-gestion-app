package com.valoragroup.dominio;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;


import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Embeddable;
import jakarta.persistence.Column;

@Embeddable
public class UsuarioRolId implements Serializable {
    
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_usuario", columnDefinition = "CHAR(36)")
    private UUID idUsuario;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "id_rol", columnDefinition = "CHAR(36)")
    private UUID idRol;

    protected UsuarioRolId() {
        // Constructor protegido para JPA
    }

    public UsuarioRolId(UUID idUsuario, UUID idRol) {
        this.idUsuario = idUsuario;
        this.idRol = idRol;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsuarioRolId)) return false;
        UsuarioRolId that = (UsuarioRolId) o;
        return Objects.equals(idUsuario, that.idUsuario) && Objects.equals(idRol, that.idRol);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, idRol);
    }
}
