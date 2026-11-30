package com.agendix.entity;

import com.agendix.enums.EstadoCita;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "citas", indexes = {
        @Index(name = "idx_citas_negocio_inicio", columnList = "negocio_id, inicio"),
        @Index(name = "idx_citas_empleado_intervalo", columnList = "empleado_id, estado, inicio, fin"),
        @Index(name = "idx_citas_cliente_inicio", columnList = "cliente_id, inicio"),
        @Index(name = "idx_citas_negocio_estado_inicio", columnList = "negocio_id, estado, inicio")
})
public class Cita extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_citas_negocio"))
    private Negocio negocio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_citas_cliente"))
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empleado_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_citas_empleado"))
    private Empleado empleado;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "servicio_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_citas_servicio"))
    private Servicio servicio;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "creado_por", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_citas_creado_por"))
    private Usuario creadoPor;

    @Column(name = "inicio", nullable = false)
    private LocalDateTime inicio;

    @Column(name = "fin", nullable = false)
    private LocalDateTime fin;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCita estado = EstadoCita.PENDIENTE;

    @Column(name = "observaciones", columnDefinition = "TEXT")
    private String observaciones;

    @Column(name = "precio_servicio", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioServicio;

    @Column(name = "duracion_minutos", nullable = false)
    private Integer duracionMinutos;

    protected Cita() {
    }

    public Cita(Negocio negocio, Cliente cliente, Empleado empleado, Servicio servicio,
                Usuario creadoPor, LocalDateTime inicio, LocalDateTime fin,
                BigDecimal precioServicio, Integer duracionMinutos) {
        this.negocio = negocio;
        this.cliente = cliente;
        this.empleado = empleado;
        this.servicio = servicio;
        this.creadoPor = creadoPor;
        this.inicio = inicio;
        this.fin = fin;
        this.precioServicio = precioServicio;
        this.duracionMinutos = duracionMinutos;
        this.estado = EstadoCita.PENDIENTE;
    }

    public Long getId() { return id; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Empleado getEmpleado() { return empleado; }
    public void setEmpleado(Empleado empleado) { this.empleado = empleado; }
    public Servicio getServicio() { return servicio; }
    public void setServicio(Servicio servicio) { this.servicio = servicio; }
    public Usuario getCreadoPor() { return creadoPor; }
    public void setCreadoPor(Usuario creadoPor) { this.creadoPor = creadoPor; }
    public LocalDateTime getInicio() { return inicio; }
    public void setInicio(LocalDateTime inicio) { this.inicio = inicio; }
    public LocalDateTime getFin() { return fin; }
    public void setFin(LocalDateTime fin) { this.fin = fin; }
    public EstadoCita getEstado() { return estado; }
    public void setEstado(EstadoCita estado) { this.estado = estado; }
    public String getObservaciones() { return observaciones; }
    public void setObservaciones(String observaciones) { this.observaciones = observaciones; }
    public BigDecimal getPrecioServicio() { return precioServicio; }
    public void setPrecioServicio(BigDecimal precioServicio) { this.precioServicio = precioServicio; }
    public Integer getDuracionMinutos() { return duracionMinutos; }
    public void setDuracionMinutos(Integer duracionMinutos) { this.duracionMinutos = duracionMinutos; }
}
