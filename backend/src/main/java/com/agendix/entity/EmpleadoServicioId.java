package com.agendix.entity;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class EmpleadoServicioId implements Serializable {

    private Long empleadoId;
    private Long servicioId;

    public EmpleadoServicioId() {
    }

    public EmpleadoServicioId(Long empleadoId, Long servicioId) {
        this.empleadoId = empleadoId;
        this.servicioId = servicioId;
    }

    public Long getEmpleadoId() {
        return empleadoId;
    }

    public void setEmpleadoId(Long empleadoId) {
        this.empleadoId = empleadoId;
    }

    public Long getServicioId() {
        return servicioId;
    }

    public void setServicioId(Long servicioId) {
        this.servicioId = servicioId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }
        if (!(object instanceof EmpleadoServicioId other)) {
            return false;
        }
        return Objects.equals(empleadoId, other.empleadoId)
                && Objects.equals(servicioId, other.servicioId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(empleadoId, servicioId);
    }
}
