package com.uts.cinemax.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "boleta",
       uniqueConstraints = @UniqueConstraint(columnNames = {"funcion_id", "silla_id"}))
public class Boleta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 20)
    private String codigo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "funcion_id")
    private Funcion funcion;

    @ManyToOne(optional = false)
    @JoinColumn(name = "silla_id")
    private Silla silla;

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;      // cliente (compra en línea)

    @ManyToOne
    @JoinColumn(name = "vendedor_id")
    private Usuario vendedor;     // taquillero (venta en punto físico)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoBoleta estado = EstadoBoleta.PAGADA;

    @Column(name = "fecha_compra", insertable = false, updatable = false)
    private LocalDateTime fechaCompra;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public Funcion getFuncion() { return funcion; }
    public void setFuncion(Funcion funcion) { this.funcion = funcion; }
    public Silla getSilla() { return silla; }
    public void setSilla(Silla silla) { this.silla = silla; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public Usuario getVendedor() { return vendedor; }
    public void setVendedor(Usuario vendedor) { this.vendedor = vendedor; }
    public EstadoBoleta getEstado() { return estado; }
    public void setEstado(EstadoBoleta estado) { this.estado = estado; }
    public LocalDateTime getFechaCompra() { return fechaCompra; }
}
