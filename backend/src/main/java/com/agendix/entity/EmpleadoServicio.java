package com.agendix.entity;

import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "empleado_servicio",
        indexes = @Index(name = "idx_empleado_servicio_servicio", columnList = "servicio_id, empleado_id"))
public class EmpleadoServicio {

    @EmbeddedId
    private EmpleadoServicioId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("empleadoId")
    @JoinColumn(name = "empleado_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_empleado_servicio_empleado"))
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("servicioId")
    @JoinColumn(name = "servicio_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_empleado_servicio_servicio"))
    private Servicio servicio;

    protected EmpleadoServicio() {
    }

    public EmpleadoServicio(Empleado empleado, Servicio servicio) {
        this.empleado = empleado;
        this.servicio = servicio;
        this.id = new EmpleadoServicioId(empleado.getId(), servicio.getId());
    }

    public EmpleadoServicioId getId() { return id; }
    public void setId(EmpleadoServicioId id) { this.id = id; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
}
