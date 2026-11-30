package com.agendix.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "empleados",
        uniqueConstraints = @UniqueConstraint(name = "uq_empleados_usuario", columnNames = "usuario_id"),
        indexes = @Index(name = "idx_empleados_negocio_activo", columnList = "negocio_id, activo"))
public class Empleado extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_empleados_negocio"))
    private Negocio negocio;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "usuario_id", unique = true,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_empleados_usuario"))
    private Usuario usuario;

    @Column(name = "nombre", nullable = false, length = 120)
    private String nombre;

    @Column(name = "telefono", length = 25)
    private String telefono;

    @Column(name = "cargo", length = 100)
    private String cargo;

    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    protected Empleado() {
    }

    public Empleado(Negocio negocio, Usuario usuario, String nombre) {
        this.negocio = negocio;
        this.usuario = usuario;
        this.nombre = nombre;
        this.activo = true;
    }

    public Long getId() { return id; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }
    public Boolean getActivo() { return activo; }
    public void setActivo(Boolean activo) { this.activo = activo; }
}
