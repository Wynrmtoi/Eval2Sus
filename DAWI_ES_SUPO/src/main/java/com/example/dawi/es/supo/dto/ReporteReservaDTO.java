package com.example.dawi.es.supo.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Pregunta 03: fila del reporte de atenciones/reservas.
 * Muestra numero, fecha, cliente, destino (= tipo de atencion),
 * precio unitario, cantidad, monto total (= precio x cantidad) y estado.
 */
public class ReporteReservaDTO {

    private Integer numReserva;
    private LocalDate fchReserva;
    private String nomCliente;
    private String nomDestino;
    private Integer cantidad;
    private BigDecimal preDestino;
    private BigDecimal montoTotal;
    private String estado;

    public ReporteReservaDTO() {
    }

    public ReporteReservaDTO(Integer numReserva, LocalDate fchReserva, String nomCliente,
                             String nomDestino, Integer cantidad, BigDecimal preDestino,
                             BigDecimal montoTotal, String estado) {
        this.numReserva = numReserva;
        this.fchReserva = fchReserva;
        this.nomCliente = nomCliente;
        this.nomDestino = nomDestino;
        this.cantidad = cantidad;
        this.preDestino = preDestino;
        this.montoTotal = montoTotal;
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

    public String getNomDestino() {
        return nomDestino;
    }

    public void setNomDestino(String nomDestino) {
        this.nomDestino = nomDestino;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getPreDestino() {
        return preDestino;
    }

    public void setPreDestino(BigDecimal preDestino) {
        this.preDestino = preDestino;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}