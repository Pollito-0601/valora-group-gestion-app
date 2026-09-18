package com.valoragroup.dominio;

import com.valoragroup.dominio.enums.EstadoProyecto;
import java.time.LocalDateTime;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Table;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import jakarta.persistence.Entity;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Enumerated;
import jakarta.persistence.EnumType;

@Entity
@Table (name = "historial_proyecto")
public class HistorialProyecto {
    @Id
    @JdbcTypeCode (SqlTypes.CHAR)
    @Column (name = "id_historial", columnDefinition = "CHAR(36)")
    private UUID id;

    @ManyToOne
    @JoinColumn (name = "id_proyecto", nullable = false)
    private Proyecto proyecto;

    @ManyToOne 
    @JoinColumn (name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated (EnumType.STRING)
    @Column (name = "estado", length = 20, nullable = false)
    private EstadoProyecto estado;

    @Column (name = "porcentaje_progreso", nullable = false)
    private short porcentajeProgreso;

    @Column (name = "comentario")
    private String comentario;

    @Column (name = "fecha_cambio", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaCambio;

    protected HistorialProyecto() {
        // Constructor protegido para JPA
    }

    public HistorialProyecto(Proyecto proyecto, Usuario usuario, EstadoProyecto estado, short porcentajeProgreso) {
        this.id = UUID.randomUUID();
        this.proyecto = proyecto;
        this.usuario = usuario;
        this.estado = estado;
        this.porcentajeProgreso = porcentajeProgreso;
    }

    public UUID getId() {
        return id;
    }

    public Proyecto getProyecto() {
        return proyecto;
    }

    public void setProyecto(Proyecto proyecto) {
        this.proyecto = proyecto;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public EstadoProyecto getEstado() {
        return estado;
    }
    
    public void setEstado(EstadoProyecto estado) {
        this.estado = estado;
    }

    public short getPorcentajeProgreso() {
        return porcentajeProgreso;
    }

    public void setPorcentajeProgreso(short porcentajeProgreso) {
        this.porcentajeProgreso = porcentajeProgreso;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }
}