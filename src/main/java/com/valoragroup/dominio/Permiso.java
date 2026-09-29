package com.valoragroup.dominio;

import com.valoragroup.dominio.enums.EstadoPermiso;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

@Entity
@Table (name = "permiso")
public class Permiso {
    @Id
    @JdbcTypeCode (SqlTypes.CHAR)
    @Column (name = "id_permiso", columnDefinition = "CHAR(36)")
    private UUID id;

    @Column (name = "nombre", length = 100, nullable = false, unique = true)
    private String nombre;

    @Column (name = "descripcion")
    private String descripcion;

    @Column (name = "modulo", length = 50, nullable = false)
    private String modulo;

    @Enumerated (EnumType.STRING)
    @Column (name = "estado", length = 20, nullable = false)
    private EstadoPermiso estado;

    protected Permiso() {
        // Constructor protegido para JPA
    }

    public Permiso(String nombre, String modulo) {
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.modulo = modulo;
        this.estado = EstadoPermiso.ACTIVO;
    }

    public UUID getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getModulo() {
        return modulo;
    }

    public void setModulo(String modulo) {
        this.modulo = modulo;
    }

    public EstadoPermiso getEstado() {
        return estado;
    }

    public void setEstado(EstadoPermiso estado) {
        this.estado = estado;
    }
}
