package com.example.dawi.es.supo.controller;

import com.example.dawi.es.supo.dto.ReporteReservaDTO;
import com.example.dawi.es.supo.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/reportes")
@CrossOrigin(origins = "*")
public class ReporteController {

    @Autowired
    private ReservaService reservaService;

    /**
     * Pregunta 03: Reporte por fecha de reserva y/o nombre del cliente.
     * GET /reportes?fch_reserva=2024-01-15
     * GET /reportes?nom_cliente=Juan
     * GET /reportes?fch_reserva=2024-01-15&nom_cliente=Juan
     *
     * 200 = hay resultados | 400 = sin criterios o fecha invalida | 404 = sin coincidencias
     * 500 = error inesperado.
     */
    @GetMapping
    public ResponseEntity<?> generarReportePorFecha(@RequestParam(value = "fch_reserva", required = false) String fchReserva,
                                                     @RequestParam(value = "nom_cliente", required = false) String nomCliente) {
        try {
            boolean hayFechaTexto = fchReserva != null && !fchReserva.isBlank();
            boolean hayCliente = nomCliente != null && !nomCliente.isBlank();

            if (!hayFechaTexto && !hayCliente) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "Debe indicar al menos un criterio: fch_reserva (yyyy-MM-dd) o nom_cliente");
                response.put("status", HttpStatus.BAD_REQUEST.value());
                response.put("data", List.of());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }

            LocalDate fecha = null;
            if (hayFechaTexto) {
                try {
                    fecha = LocalDate.parse(fchReserva.trim());
                } catch (Exception ex) {
                    Map<String, Object> response = new HashMap<>();
                    response.put("message", "Formato de fch_reserva invalido, use yyyy-MM-dd. Valor recibido: " + fchReserva);
                    response.put("status", HttpStatus.BAD_REQUEST.value());
                    response.put("data", List.of());
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                }
            }

            List<ReporteReservaDTO> reporte = reservaService.generarReporte(
                    fecha, hayCliente ? nomCliente.trim() : null);

            // OJO: Map.of(...) NO admite valores null -> siempre HashMap
            Map<String, Object> criterios = new HashMap<>();
            criterios.put("fch_reserva", hayFechaTexto ? fchReserva.trim() : null);
            criterios.put("nom_cliente", hayCliente ? nomCliente.trim() : null);

            if (reporte.isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("message", "No hay reservas para los criterios especificados");
                response.put("status", HttpStatus.NOT_FOUND.value());
                response.put("data", reporte);
                response.put("criterios", criterios);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Reporte generado exitosamente");
            response.put("status", HttpStatus.OK.value());
            response.put("data", reporte);
            response.put("criterios", criterios);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Error al generar reporte: " + e.getMessage());
            response.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}