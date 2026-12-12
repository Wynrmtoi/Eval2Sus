package com.example.dawi.es.supo.repository;

import com.example.dawi.es.supo.entity.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Integer> {
    List<Reserva> findAll();
    Optional<Reserva> findByNumReserva(Integer numReserva);
    List<Reserva> findByFchReserva(LocalDate fecha);
    List<Reserva> findByFchReservaAndNomCliente(LocalDate fecha, String nomCliente);
    List<Reserva> findByNomClienteContaining(String nombreCliente);

    // Consultas nativas para reporte (Pregunta 03)
    // Se hace JOIN con destino para obtener nom_destino y pre_destino.
    // OJO: en SQL nativo el patron LIKE debe usar CONCAT('%', :param, '%').
    // La forma "LIKE %:nombre%" es sintaxis de JPQL y falla en MySQL/H2.
    @Query(value = """
        SELECT r.num_reserva, r.fch_reserva, r.nom_cliente,
               d.nom_destino, d.pre_destino, r.cantidad, r.estado
        FROM reserva r
        INNER JOIN destino d ON r.id_destino = d.id_destino
        WHERE r.fch_reserva = :fecha
        ORDER BY r.num_reserva
        """, nativeQuery = true)
    List<Object[]> buscarPorFecha(@Param("fecha") LocalDate fecha);

    @Query(value = """
        SELECT r.num_reserva, r.fch_reserva, r.nom_cliente,
               d.nom_destino, d.pre_destino, r.cantidad, r.estado
        FROM reserva r
        INNER JOIN destino d ON r.id_destino = d.id_destino
        WHERE r.nom_cliente LIKE CONCAT('%', :nombre, '%')
        ORDER BY r.num_reserva
        """, nativeQuery = true)
    List<Object[]> buscarPorCliente(@Param("nombre") String nombre);

    @Query(value = """
        SELECT r.num_reserva, r.fch_reserva, r.nom_cliente,
               d.nom_destino, d.pre_destino, r.cantidad, r.estado
        FROM reserva r
        INNER JOIN destino d ON r.id_destino = d.id_destino
        WHERE r.fch_reserva = :fecha AND r.nom_cliente LIKE CONCAT('%', :nombre, '%')
        ORDER BY r.num_reserva
        """, nativeQuery = true)
    List<Object[]> buscarPorFechaYCliente(@Param("fecha") LocalDate fecha, @Param("nombre") String nombre);
}
