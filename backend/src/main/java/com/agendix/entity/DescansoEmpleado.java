package com.agendix.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalTime;

@Entity
@Table(name = "descansos_empleado")
public class DescansoEmpleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "horario_empleado_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_descansos_horario_empleado"))
    private HorarioEmpleado horarioEmpleado;

    @Column(name = "hora_inicio", nullable = false)
    private LocalTime horaInicio;

    @Column(name = "hora_fin", nullable = false)
    private LocalTime horaFin;

    protected DescansoEmpleado() {
    }

    public DescansoEmpleado(HorarioEmpleado horarioEmpleado, LocalTime horaInicio, LocalTime horaFin) {
        this.horarioEmpleado = horarioEmpleado;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    public Long getId() { return id; }
    public HorarioEmpleado getHorarioEmpleado() { return horarioEmpleado; }
    public void setHorarioEmpleado(HorarioEmpleado horarioEmpleado) { this.horarioEmpleado = horarioEmpleado; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
}
