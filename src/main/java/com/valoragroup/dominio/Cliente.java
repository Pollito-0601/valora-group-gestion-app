package com.valoragroup.dominio;

import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;

@Entity
@Table (name = "cliente")
public class Cliente {
    @Id
    @JdbcTypeCode (SqlTypes.CHAR)
    @Column (name = "id_cliente", columnDefinition = "CHAR(36)")
    private UUID id;

    @OneToOne
    @JoinColumn (name = "id_usuario", unique = true)
    private Usuario usuario;

    @Column (name = "nombre_razon_social", length = 200, nullable = false)
    private String nombre;

    @Column (name = "telefono", length = 20)
    private String telefono;

    @Column (name = "correo", length = 150, nullable = false)
    private String correo;

    @Column (name = "direccion", length = 255)
    private String direccion;

    protected Cliente() {
        // Constructor protegido para JPA
    }

    public Cliente(String nombre, String correo) {
        this.id = UUID.randomUUID();
        this.nombre = nombre;
        this.correo = correo;
    }

    public UUID getId() {
        return id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }
}
