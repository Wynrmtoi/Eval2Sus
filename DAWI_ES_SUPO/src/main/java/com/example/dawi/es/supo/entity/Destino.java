package com.example.dawi.es.supo.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "destino")
public class Destino {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_destino")
    private Integer idDestino;

    @Column(name = "nom_destino", nullable = false, length = 100)
    private String nomDestino;

    @Column(name = "pre_destino", nullable = false, precision = 10, scale = 2)
    private BigDecimal preDestino;

    public Destino() {
    }

    public Destino(Integer idDestino, String nomDestino, BigDecimal preDestino) {
        this.idDestino = idDestino;
        this.nomDestino = nomDestino;
        this.preDestino = preDestino;
    }

    public Integer getIdDestino() {
        return idDestino;
    }

    public void setIdDestino(Integer idDestino) {
        this.idDestino = idDestino;
    }

    public String getNomDestino() {
        return nomDestino;
    }

    public void setNomDestino(String nomDestino) {
        this.nomDestino = nomDestino;
    }

    public BigDecimal getPreDestino() {
        return preDestino;
    }

    public void setPreDestino(BigDecimal preDestino) {
        this.preDestino = preDestino;
    }
}