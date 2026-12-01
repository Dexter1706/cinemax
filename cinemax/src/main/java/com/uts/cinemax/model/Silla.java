package com.uts.cinemax.model;

import jakarta.persistence.*;

@Entity
@Table(name = "silla",
       uniqueConstraints = @UniqueConstraint(columnNames = {"sala_id", "fila", "numero"}))
public class Silla {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 1)
    private String fila;

    @Column(nullable = false)
    private Integer numero;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id")
    private Sala sala;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFila() { return fila; }
    public void setFila(String fila) { this.fila = fila; }
    public Integer getNumero() { return numero; }
    public void setNumero(Integer numero) { this.numero = numero; }
    public Sala getSala() { return sala; }
    public void setSala(Sala sala) { this.sala = sala; }
}
