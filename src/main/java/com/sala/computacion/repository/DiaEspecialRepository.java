package com.sala.computacion.repository;

import com.sala.computacion.model.DiaEspecial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DiaEspecialRepository extends JpaRepository<DiaEspecial, Long> {

    Optional<DiaEspecial> findByFecha(LocalDate fecha);

    boolean existsByFecha(LocalDate fecha);

    List<DiaEspecial> findByFechaBetweenOrderByFechaAsc(LocalDate desde, LocalDate hasta);

    List<DiaEspecial> findByFechaGreaterThanEqualOrderByFechaAsc(LocalDate fecha);
}
