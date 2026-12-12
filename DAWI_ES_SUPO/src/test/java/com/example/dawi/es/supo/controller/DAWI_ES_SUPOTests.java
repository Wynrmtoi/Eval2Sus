package com.example.dawi.es.supo.controller;

import com.example.dawi.es.supo.entity.Destino;
import com.example.dawi.es.supo.entity.Reserva;
import com.example.dawi.es.supo.repository.DestinoRepository;
import com.example.dawi.es.supo.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Pruebas de integracion (Preguntas 02, 03 y 04) con H2 en memoria.
 * NO requieren MySQL. Ejecutar con:  mvn test
 */
@SpringBootTest
@AutoConfigureMockMvc
class DAWI_ES_SUPOTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DestinoRepository destinoRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    private Integer idDestino1;
    private Integer idReserva1;

    @BeforeEach
    void setUp() {
        reservaRepository.deleteAll();
        destinoRepository.deleteAll();

        Destino machuPicchu = new Destino();
        machuPicchu.setNomDestino("Machu Picchu");
        machuPicchu.setPreDestino(new BigDecimal("450.00"));
        machuPicchu = destinoRepository.save(machuPicchu);
        idDestino1 = machuPicchu.getIdDestino();

        Destino cusco = new Destino();
        cusco.setNomDestino("Cusco");
        cusco.setPreDestino(new BigDecimal("350.00"));
        destinoRepository.save(cusco);

        Reserva r = new Reserva();
        r.setFchReserva(LocalDate.of(2024, 1, 15));
        r.setNomCliente("Juan Perez");
        r.setIdDestino(idDestino1);
        r.setCantidad(2);
        r.setEstado("CONFIRMADO");
        r = reservaRepository.save(r);
        idReserva1 = r.getNumReserva();
    }

    // ---------- Pregunta 02 ----------

    @Test
    void listarReservas_retorna200_conMensaje() throws Exception {
        mockMvc.perform(get("/reservas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.data[0].nomCliente").value("Juan Perez"));
    }

    @Test
    void obtenerPorId_existente_retorna200() throws Exception {
        mockMvc.perform(get("/reservas/{id}", idReserva1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.numReserva").value(idReserva1))
                .andExpect(jsonPath("$.data.estado").value("CONFIRMADO"));
    }

    @Test
    void obtenerPorId_inexistente_retorna404() throws Exception {
        mockMvc.perform(get("/reservas/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void registrar_sinAuth_retorna401_pregunta04() throws Exception {
        mockMvc.perform(post("/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fchReserva\":\"2024-05-15\",\"nomCliente\":\"Ana Torres\","
                                + "\"idDestino\":" + idDestino1 + ",\"cantidad\":2,\"estado\":\"PENDIENTE\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registrar_conAuth_retorna201() throws Exception {
        mockMvc.perform(post("/reservas")
                        .with(httpBasic("dawi_user", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fchReserva\":\"2024-05-15\",\"nomCliente\":\"Ana Torres\","
                                + "\"idDestino\":" + idDestino1 + ",\"cantidad\":2,\"estado\":\"PENDIENTE\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.data.nomCliente").value("Ana Torres"));
    }

    @Test
    void registrar_destinoInexistente_retorna404() throws Exception {
        mockMvc.perform(post("/reservas")
                        .with(httpBasic("dawi_user", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fchReserva\":\"2024-05-15\",\"nomCliente\":\"Ana Torres\","
                                + "\"idDestino\":9999,\"cantidad\":2}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void registrar_sinCliente_retorna400() throws Exception {
        mockMvc.perform(post("/reservas")
                        .with(httpBasic("dawi_user", "secret123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fchReserva\":\"2024-05-15\",\"idDestino\":" + idDestino1 + ",\"cantidad\":2}"))
                .andExpect(status().isBadRequest());
    }
    // ---------- Pregunta 03 ----------

    @Test
    void reporte_porFecha_retorna200_conMontoTotal() throws Exception {
        mockMvc.perform(get("/reportes").param("fch_reserva", "2024-01-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nomCliente").value("Juan Perez"))
                .andExpect(jsonPath("$.data[0].nomDestino").value("Machu Picchu"))
                .andExpect(jsonPath("$.data[0].cantidad").value(2))
                .andExpect(jsonPath("$.data[0].montoTotal").value(900.0));
    }

    @Test
    void reporte_porCliente_retorna200() throws Exception {
        mockMvc.perform(get("/reportes").param("nom_cliente", "Juan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].nomCliente").value("Juan Perez"));
    }

    @Test
    void reporte_sinCriterios_retorna400() throws Exception {
        mockMvc.perform(get("/reportes"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reporte_fechaInvalida_retorna400() throws Exception {
        mockMvc.perform(get("/reportes").param("fch_reserva", "15/01/2024"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void reporte_sinResultados_retorna404() throws Exception {
        mockMvc.perform(get("/reportes").param("fch_reserva", "2020-01-01"))
                .andExpect(status().isNotFound());
    }

    // ---------- Pregunta 04: GET publicos sin autenticacion ----------

    @Test
    void getSinAuth_retorna200_noRequiereLogin() throws Exception {
        mockMvc.perform(get("/reservas"))
                .andExpect(status().isOk());
        mockMvc.perform(get("/reservas/{id}", idReserva1))
                .andExpect(status().isOk());
        mockMvc.perform(get("/reportes").param("nom_cliente", "Juan"))
                .andExpect(status().isOk());
    }
}