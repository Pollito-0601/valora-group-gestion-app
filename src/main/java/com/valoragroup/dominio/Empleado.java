package com.valoragroup.dominio;

import java.util.UUID;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.JoinColumn;

@Entity
@Table (name = "empleado")
public class Empleado {
    @Id
    @JdbcTypeCode (SqlTypes.CHAR)
    @Column (name = "id_empleado", columnDefinition = "CHAR(36)")
    private UUID id;

    @OneToOne
    @JoinColumn (name = "id_usuario", nullable = false, unique = true)
    private Usuario usuario;

    @Column (name = "puesto", length = 100, nullable = false)
    private String puesto;

    @Column (name = "telefono", length = 20)
    private String telefono;

    @Column (name = "fecha_contratacion", nullable = false)
    private LocalDate fechaContratacion;

    protected Empleado() {
        // Constructor protegido para JPA
    }

    public Empleado(Usuario usuario, String puesto, LocalDate fechaContratacion){
        this.id = UUID.randomUUID();
        this.usuario = usuario;
        this.puesto = puesto;
        this.fechaContratacion = fechaContratacion;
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

    public String getPuesto() {
        return puesto;
    }

    public void setPuesto(String puesto) {
        this.puesto = puesto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public LocalDate getFechaContratacion() {
        return fechaContratacion;
    }

    public void setFechaContratacion(LocalDate fechaContratacion) {
        this.fechaContratacion = fechaContratacion;
    }
}
