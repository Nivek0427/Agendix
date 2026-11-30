package com.agendix.entity;

import com.agendix.enums.EstadoCita;
import com.agendix.enums.TipoEventoCita;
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

import java.time.LocalDateTime;

@Entity
@Table(name = "historial_citas",
        indexes = @Index(name = "idx_historial_cita_fecha", columnList = "cita_id, created_at"))
public class HistorialCita extends CreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cita_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_historial_cita"))
    private Cita cita;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_historial_usuario"))
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "tipo_evento", nullable = false, length = 20)
    private TipoEventoCita tipoEvento;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "estado_anterior", length = 20)
    private EstadoCita estadoAnterior;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "estado_nuevo", length = 20)
    private EstadoCita estadoNuevo;

    @Column(name = "inicio_anterior")
    private LocalDateTime inicioAnterior;

    @Column(name = "fin_anterior")
    private LocalDateTime finAnterior;

    @Column(name = "inicio_nuevo")
    private LocalDateTime inicioNuevo;

    @Column(name = "fin_nuevo")
    private LocalDateTime finNuevo;

    @Column(name = "motivo", length = 255)
    private String motivo;

    protected HistorialCita() {
    }

    public HistorialCita(Cita cita, Usuario usuario, TipoEventoCita tipoEvento,
                         EstadoCita estadoAnterior, EstadoCita estadoNuevo,
                         LocalDateTime inicioAnterior, LocalDateTime finAnterior,
                         LocalDateTime inicioNuevo, LocalDateTime finNuevo,
                         String motivo) {
        this.cita = cita;
        this.usuario = usuario;
        this.tipoEvento = tipoEvento;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.inicioAnterior = inicioAnterior;
        this.finAnterior = finAnterior;
        this.inicioNuevo = inicioNuevo;
        this.finNuevo = finNuevo;
        this.motivo = motivo;
    }

    public Long getId() { return id; }
    public Cita getCita() { return cita; }
    public void setCita(Cita cita) { this.cita = cita; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public TipoEventoCita getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(TipoEventoCita tipoEvento) { this.tipoEvento = tipoEvento; }
    public EstadoCita getEstadoAnterior() { return estadoAnterior; }
    public void setEstadoAnterior(EstadoCita estadoAnterior) { this.estadoAnterior = estadoAnterior; }
    public EstadoCita getEstadoNuevo() { return estadoNuevo; }
    public void setEstadoNuevo(EstadoCita estadoNuevo) { this.estadoNuevo = estadoNuevo; }
    public LocalDateTime getInicioAnterior() { return inicioAnterior; }
    public void setInicioAnterior(LocalDateTime inicioAnterior) { this.inicioAnterior = inicioAnterior; }
    public LocalDateTime getFinAnterior() { return finAnterior; }
    public void setFinAnterior(LocalDateTime finAnterior) { this.finAnterior = finAnterior; }
    public LocalDateTime getInicioNuevo() { return inicioNuevo; }
    public void setInicioNuevo(LocalDateTime inicioNuevo) { this.inicioNuevo = inicioNuevo; }
    public LocalDateTime getFinNuevo() { return finNuevo; }
    public void setFinNuevo(LocalDateTime finNuevo) { this.finNuevo = finNuevo; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
}
