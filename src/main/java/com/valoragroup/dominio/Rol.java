package com.valoragroup.dominio;

import com.valoragroup.dominio.enums.EstadoRol;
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
@Table (name = "rol")
public class Rol {
    @Id
    @JdbcTypeCode (SqlTypes.CHAR)
    @Column (name = "id_rol", columnDefinition = "CHAR(36)")
    private UUID id;

    @Column (name = "nombre", length = 100, nullable = false)
    private String nombre;

    @Column (name = "descripcion")
    private String descripcion;

    @Enumerated (EnumType.STRING)
    @Column (name = "estado", length = 20, nullable = false)
    private EstadoRol estado;

    protected Rol() {
        // Constructor protegido para JPA
    }

    public Rol(String nombre) {
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.estado = EstadoRol.ACTIVO;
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

    public EstadoRol getEstado() {
        return estado;
    }

    public void setEstado(EstadoRol estado) {
        this.estado = estado;
    }
}
