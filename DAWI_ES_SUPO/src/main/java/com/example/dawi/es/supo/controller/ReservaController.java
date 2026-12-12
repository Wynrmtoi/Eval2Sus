package com.example.dawi.es.supo.controller;

import com.example.dawi.es.supo.entity.Reserva;
import com.example.dawi.es.supo.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/reservas")
@CrossOrigin(origins = "*")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @GetMapping
    public ResponseEntity<?> listarReservas() {
        try {
            List<Reserva> reservas = reservaService.listarReservas();

            Map<String, Object> response = new HashMap<>();
            response.put("message", reservas.isEmpty()
                    ? "No hay reservas registradas"
                    : "Listado de reservas obtenido correctamente");
            response.put("status", HttpStatus.OK.value());
            response.put("data", reservas);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error al listar reservas: " + e.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{numReserva}")
    public ResponseEntity<?> obtenerReservaPorId(@PathVariable Integer numReserva) {
        try {
            Optional<Reserva> reserva = reservaService.obtenerReservaPorId(numReserva);

            if (reserva.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Reserva no encontrada con id: " + numReserva);
                response.put("status", HttpStatus.NOT_FOUND.value());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Reserva obtenida correctamente");
            response.put("status", HttpStatus.OK.value());
            response.put("data", reserva.get());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error al obtener reserva: " + e.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping
    public ResponseEntity<?> registrarReserva(@RequestBody Reserva reserva) {
        try {
            if (reserva.getNomCliente() == null || reserva.getNomCliente().isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "El nombre del cliente es obligatorio");
                response.put("status", HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            if (reserva.getFchReserva() == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "La fecha de reserva es obligatoria");
                response.put("status", HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            if (reserva.getIdDestino() == null || reserva.getIdDestino() <= 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "El id del destino es obligatorio y debe ser mayor a 0");
                response.put("status", HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
            
            if (reserva.getCantidad() == null || reserva.getCantidad() <= 0) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "La cantidad es obligatoria y debe ser mayor a 0");
                response.put("status", HttpStatus.BAD_REQUEST.value());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            Reserva reservaGuardada = reservaService.registrarReserva(reserva);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Reserva registrada correctamente");
            response.put("status", HttpStatus.CREATED.value());
            response.put("data", reservaGuardada);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RuntimeException e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", e.getMessage());
            response.put("status", HttpStatus.NOT_FOUND.value());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error al registrar reserva: " + e.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}