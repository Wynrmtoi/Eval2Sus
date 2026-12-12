package com.example.dawi.es.supo.service;

import com.example.dawi.es.supo.dto.ReporteReservaDTO;
import com.example.dawi.es.supo.entity.Reserva;
import com.example.dawi.es.supo.entity.Destino;
import com.example.dawi.es.supo.repository.ReservaRepository;
import com.example.dawi.es.supo.repository.DestinoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private DestinoRepository destinoRepository;

    public List<Reserva> listarReservas() {
        return reservaRepository.findAll();
    }

    public java.util.Optional<Reserva> obtenerReservaPorId(Integer id) {
        return reservaRepository.findById(id);
    }

    public Reserva registrarReserva(Reserva reserva) {
        Destino destino = destinoRepository.findById(reserva.getIdDestino())
                .orElseThrow(() -> new RuntimeException("Destino no encontrado con id: " + reserva.getIdDestino()));

        if (reserva.getEstado() == null || reserva.getEstado().isBlank()) {
            reserva.setEstado("PENDIENTE");
        }

        return reservaRepository.save(reserva);
    }

    public List<ReporteReservaDTO> generarReporte(LocalDate fecha, String nombreCliente) {
        boolean hayFecha = fecha != null;
        boolean hayCliente = nombreCliente != null && !nombreCliente.isBlank();

        if (!hayFecha && !hayCliente) {
            return List.of();
        }

        List<Object[]> resultados;
        if (hayFecha && hayCliente) {
            resultados = reservaRepository.buscarPorFechaYCliente(fecha, nombreCliente.trim());
        } else if (hayFecha) {
            resultados = reservaRepository.buscarPorFecha(fecha);
        } else {
            resultados = reservaRepository.buscarPorCliente(nombreCliente.trim());
        }

        return resultados.stream().map(obj -> {
            ReporteReservaDTO dto = new ReporteReservaDTO();
            dto.setNumReserva(toInteger(obj[0]));
            dto.setFchReserva(toLocalDate(obj[1]));
            dto.setNomCliente(toString(obj[2]));
            dto.setNomDestino(toString(obj[3]));
            dto.setPreDestino(toBigDecimal(obj[4]));

            Integer cantidad = toInteger(obj[5]);
            dto.setCantidad(cantidad);

            BigDecimal precio = toBigDecimal(obj[4]);
            BigDecimal cant = (cantidad != null) ? BigDecimal.valueOf(cantidad.longValue()) : BigDecimal.ZERO;
            dto.setMontoTotal(precio.multiply(cant));

            dto.setEstado(toString(obj[6]));
            return dto;
        }).collect(Collectors.toList());
    }

    private static LocalDate toLocalDate(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    private static Integer toInteger(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.valueOf(value.toString());
    }

    private static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        return new BigDecimal(value.toString());
    }

    private static String toString(Object value) {
        return (value == null) ? null : value.toString();
    }
}