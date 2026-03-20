package com.sala.computacion.repository;

import com.sala.computacion.model.Bloque;
import com.sala.computacion.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByFechaBetweenOrderByFechaAscBloqueAsc(LocalDate desde, LocalDate hasta);

    List<Reserva> findByFechaOrderByBloqueAsc(LocalDate fecha);

    Optional<Reserva> findByFechaAndBloque(LocalDate fecha, Bloque bloque);

    boolean existsByFechaAndBloque(LocalDate fecha, Bloque bloque);

    @Query("SELECT COUNT(r) FROM Reserva r WHERE r.fecha = :fecha")
    long countByFecha(@Param("fecha") LocalDate fecha);

    List<Reserva> findByFechaGreaterThanEqualOrderByFechaAscBloqueAsc(LocalDate fecha);

    @Query("SELECT r FROM Reserva r WHERE YEAR(r.fecha) = :anio AND MONTH(r.fecha) = :mes ORDER BY r.fecha ASC, r.bloque ASC")
    List<Reserva> findByAnioAndMes(@Param("anio") int anio, @Param("mes") int mes);
}
