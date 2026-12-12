package com.example.dawi.es.supo.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "num_reserva")
    private Integer numReserva;

    @Column(name = "fch_reserva", nullable = false)
    private LocalDate fchReserva;

    @Column(name = "nom_cliente", nullable = false, length = 100)
    private String nomCliente;

    @Column(name = "id_destino", nullable = false)
    private Integer idDestino;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad;

    // Campo adicional requerido para reportes (Pregunta 03) y control de la reserva
    @Column(name = "estado", length = 20, nullable = false)
    private String estado = "PENDIENTE";

    public Reserva() {
    }

    public Reserva(Integer numReserva, LocalDate fchReserva, String nomCliente,
                   Integer idDestino, Integer cantidad, String estado) {
        this.numReserva = numReserva;
        this.fchReserva = fchReserva;
        this.nomCliente = nomCliente;
        this.idDestino = idDestino;
        this.cantidad = cantidad;
        this.estado = estado;
    }

    public Integer getNumReserva() {
        return numReserva;
    }

    public void setNumReserva(Integer numReserva) {
        this.numReserva = numReserva;
    }

    public LocalDate getFchReserva() {
        return fchReserva;
    }

    public void setFchReserva(LocalDate fchReserva) {
        this.fchReserva = fchReserva;
    }

    public String getNomCliente() {
        return nomCliente;
    }

    public void setNomCliente(String nomCliente) {
        this.nomCliente = nomCliente;
    }

    public Integer getIdDestino() {
        return idDestino;
    }

    public void setIdDestino(Integer idDestino) {
        this.idDestino = idDestino;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Reserva reserva)) {
            return false;
        }
        return Objects.equals(numReserva, reserva.numReserva);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(numReserva);
    }

    @Override
    public String toString() {
        return "Reserva{numReserva=" + numReserva + ", fchReserva=" + fchReserva
                + ", nomCliente='" + nomCliente + '\'' + ", idDestino=" + idDestino
                + ", cantidad=" + cantidad + ", estado='" + estado + '\'' + '}';
    }
}