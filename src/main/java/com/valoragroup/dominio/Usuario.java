package com.valoragroup.dominio;

import java.time.LocalDateTime;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.valoragroup.dominio.enums.EstadoUsuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table (name = "usuario")
public class Usuario {
    
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column (name = "id_usuario", columnDefinition = "CHAR(36)")
    private UUID id;

    @Column (name = "nombre", length = 150, nullable = false)
    private String nombre;

    @Column (name = "correo", length = 150, nullable = false, unique = true)
    private String correo;

    @Column (name = "contrasena_hash", length = 255, nullable = false)
    private String contrasenaHash;

    @Enumerated(EnumType.STRING)
    @Column (name = "estado", length = 20, nullable = false)
    private EstadoUsuario estado;

    @Column (name = "requiere_cambio_contrasena", nullable = false)
    private boolean requiereCambioContrasena;

    @Column (name = "fecha_expiracion_acceso")
    private LocalDateTime fechaExpiracionAcceso;

    @Column (name = "fecha_creacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column (name = "fecha_actualizacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

    protected Usuario() {
        // Constructor protegido para JPA
    }

    public Usuario(String nombre, String correo, String contrasenaHash) {
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.correo = correo;
        this.contrasenaHash = contrasenaHash;
        this.estado = EstadoUsuario.ACTIVO;
        this.requiereCambioContrasena = true;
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

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public void setContrasenaHash(String contrasenaHash) {
        this.contrasenaHash = contrasenaHash;
    }

    public EstadoUsuario getEstado() {
        return estado;
    }

    public void setEstado(EstadoUsuario estado) {
        this.estado = estado;
    }

    public boolean isRequiereCambioContrasena() {
        return requiereCambioContrasena;
    }

    public void setRequiereCambioContrasena(boolean requiereCambioContrasena) {
        this.requiereCambioContrasena = requiereCambioContrasena;
    }

    public LocalDateTime getFechaExpiracionAcceso() {
        return fechaExpiracionAcceso;
    }

    public void setFechaExpiracionAcceso(LocalDateTime fechaExpiracionAcceso) {
        this.fechaExpiracionAcceso = fechaExpiracionAcceso;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}
