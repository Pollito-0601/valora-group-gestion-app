package com.valoragroup.dominio;

import com.valoragroup.dominio.enums.EstadoProyecto;
import java.time.LocalDate;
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
@Table (name = "proyecto")
public class Proyecto {
    @Id
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column (name = "id_proyecto", columnDefinition = "CHAR(36)")
    private UUID id;

    @ManyToOne
    @JoinColumn (name = "id_cliente", nullable = false)
    private Cliente cliente;

    @ManyToOne 
    @JoinColumn (name = "id_empleado_responsable", nullable = false)
    private Empleado empleadoResponsable;

    @Column (name = "nombre", length = 200, nullable = false)
    private String nombre;

    @Column (name = "descripcion")
    private String descripcion;

    @Column (name = "direccion", length = 255)
    private String direccion;

    @Enumerated (EnumType.STRING)
    @Column (name = "estado", length = 20, nullable = false)
    private EstadoProyecto estado;

    @Column (name = "porcentaje_progreso", nullable = false)
    private short porcentajeProgreso;

    @Column (name = "fecha_inicio", nullable = false)
    private LocalDate fechaInicio;

    @Column (name = "fecha_fin_estimada")
    private LocalDate fechaFinEstimada;

    @Column (name = "fecha_fin_real")
    private LocalDate fechaFinReal;

    @Column (name = "fecha_creacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column (name = "fecha_actualizacion", nullable = false, insertable = false, updatable = false)
    private LocalDateTime fechaActualizacion;

    protected Proyecto() {
        // Constructor protegido para JPA
    }

    public Proyecto(Cliente cliente, Empleado empleado, String nombre, LocalDate fechaInicio) {
        this.id = UUID.randomUUID();
        this.cliente = cliente;
        this.empleadoResponsable = empleado;
        this.nombre = nombre;
        this.estado = EstadoProyecto.PENDIENTE;
        this.porcentajeProgreso = 0;
        this.fechaInicio = fechaInicio;
    }

    public UUID getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Empleado getEmpleadoResponsable() {
        return empleadoResponsable;
    }

    public void setEmpleadoResponsable(Empleado empleadoResponsable) {
        this.empleadoResponsable = empleadoResponsable;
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

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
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

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFinEstimada() {
        return fechaFinEstimada;
    }

    public void setFechaFinEstimada(LocalDate fechaFinEstimada) {
        this.fechaFinEstimada = fechaFinEstimada;
    }

    public LocalDate getFechaFinReal() {
        return fechaFinReal;
    }

    public void setFechaFinReal(LocalDate fechaFinReal) {
        this.fechaFinReal = fechaFinReal;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }
}
