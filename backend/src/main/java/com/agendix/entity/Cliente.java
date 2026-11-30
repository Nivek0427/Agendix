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
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "clientes",
        uniqueConstraints = @UniqueConstraint(name = "uq_clientes_negocio_telefono", columnNames = {"negocio_id", "telefono"}),
        indexes = @Index(name = "idx_clientes_negocio_nombre", columnList = "negocio_id, nombre"))
public class Cliente extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "negocio_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_clientes_negocio"))
    private Negocio negocio;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "telefono", nullable = false, length = 25)
    private String telefono;

    @Column(name = "email", length = 150)
    private String email;

    protected Cliente() {
    }

    public Cliente(Negocio negocio, String nombre, String telefono, String email) {
        this.negocio = negocio;
        this.nombre = nombre;
        this.telefono = telefono;
        this.email = email;
    }

    public Long getId() { return id; }
    public Negocio getNegocio() { return negocio; }
    public void setNegocio(Negocio negocio) { this.negocio = negocio; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
