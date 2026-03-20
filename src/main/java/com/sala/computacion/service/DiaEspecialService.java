package com.sala.computacion.service;

import com.sala.computacion.model.DiaEspecial;
import com.sala.computacion.repository.DiaEspecialRepository;
import com.sala.computacion.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class DiaEspecialService {

    @Autowired
    private DiaEspecialRepository diaEspecialRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    @Transactional
    public DiaEspecial marcarDiaEspecial(DiaEspecial diaEspecial) {
        if (diaEspecialRepository.existsByFecha(diaEspecial.getFecha())) {
            throw new IllegalArgumentException("Ya existe un día especial marcado para esa fecha.");
        }
        // Verificar si hay reservas ese día
        long reservas = reservaRepository.countByFecha(diaEspecial.getFecha());
        if (reservas > 0) {
            throw new IllegalArgumentException(
                "No se puede marcar ese día como especial porque tiene " + reservas + " reserva(s) activa(s). " +
                "Elimine primero las reservas.");
        }
        return diaEspecialRepository.save(diaEspecial);
    }

    @Transactional
    public void eliminarDiaEspecial(Long id) {
        diaEspecialRepository.deleteById(id);
    }

    public List<DiaEspecial> getProximosDiasEspeciales() {
        return diaEspecialRepository.findByFechaGreaterThanEqualOrderByFechaAsc(LocalDate.now());
    }

    public List<DiaEspecial> getDiasEspecialesPorMes(int anio, int mes) {
        LocalDate inicio = LocalDate.of(anio, mes, 1);
        LocalDate fin = inicio.withDayOfMonth(inicio.lengthOfMonth());
        return diaEspecialRepository.findByFechaBetweenOrderByFechaAsc(inicio, fin);
    }

    public Optional<DiaEspecial> findByFecha(LocalDate fecha) {
        return diaEspecialRepository.findByFecha(fecha);
    }

    public boolean existsByFecha(LocalDate fecha) {
        return diaEspecialRepository.existsByFecha(fecha);
    }
}
