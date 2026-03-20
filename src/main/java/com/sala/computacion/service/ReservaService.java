package com.sala.computacion.service;

import com.sala.computacion.model.Bloque;
import com.sala.computacion.model.DiaEspecial;
import com.sala.computacion.model.Reserva;
import com.sala.computacion.repository.DiaEspecialRepository;
import com.sala.computacion.repository.ReservaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Service
public class ReservaService {

    private static final int MAX_BLOQUES_POR_DIA = 4;

    @Autowired
    private ReservaRepository reservaRepository;

    @Autowired
    private DiaEspecialRepository diaEspecialRepository;

    @Transactional
    public Reserva crearReserva(Reserva reserva) {
        validarReserva(reserva, null);
        return reservaRepository.save(reserva);
    }

    @Transactional
    public Reserva editarReserva(Long id, Reserva datosActualizados) {
        Reserva existente = reservaRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada"));

        validarReserva(datosActualizados, id);

        existente.setNombreProfesor(datosActualizados.getNombreProfesor());
        existente.setCurso(datosActualizados.getCurso());
        existente.setAsignatura(datosActualizados.getAsignatura());
        existente.setFecha(datosActualizados.getFecha());
        existente.setBloque(datosActualizados.getBloque());
        existente.setProgramasInsumos(datosActualizados.getProgramasInsumos());

        return reservaRepository.save(existente);
    }

    @Transactional
    public void eliminarReserva(Long id) {
        if (!reservaRepository.existsById(id)) {
            throw new IllegalArgumentException("Reserva no encontrada");
        }
        reservaRepository.deleteById(id);
    }

    public Optional<Reserva> findById(Long id) {
        return reservaRepository.findById(id);
    }

    public List<Reserva> getReservasPorMes(int anio, int mes) {
        return reservaRepository.findByAnioAndMes(anio, mes);
    }

    public List<Reserva> getReservasPorFecha(LocalDate fecha) {
        return reservaRepository.findByFechaOrderByBloqueAsc(fecha);
    }

    public List<Reserva> getProximasReservas() {
        return reservaRepository.findByFechaGreaterThanEqualOrderByFechaAscBloqueAsc(LocalDate.now());
    }

    public Map<Bloque, Reserva> getMapaBloquesPorFecha(LocalDate fecha) {
        List<Reserva> reservas = reservaRepository.findByFechaOrderByBloqueAsc(fecha);
        Map<Bloque, Reserva> mapa = new HashMap<>();
        for (Reserva r : reservas) {
            mapa.put(r.getBloque(), r);
        }
        return mapa;
    }

    public boolean isBloqueDisponible(LocalDate fecha, Bloque bloque, Long excluirId) {
        Optional<Reserva> existente = reservaRepository.findByFechaAndBloque(fecha, bloque);
        if (excluirId != null) {
            return existente.isEmpty() || existente.get().getId().equals(excluirId);
        }
        return existente.isEmpty();
    }

    public long countReservasPorFecha(LocalDate fecha) {
        return reservaRepository.countByFecha(fecha);
    }

    private void validarReserva(Reserva reserva, Long idEdicion) {
        LocalDate fecha = reserva.getFecha();

        // Validar anticipacion de 24 horas
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime limiteFecha = ahora.plusHours(24);
        // La fecha de reserva debe ser al menos mañana si ya pasó la hora de inicio del primer bloque
        if (fecha.atTime(8, 5).isBefore(limiteFecha)) {
            throw new IllegalArgumentException(
                "Las reservas deben realizarse con al menos 24 horas de anticipación. " +
                "La fecha más próxima disponible es " + ahora.plusHours(24).toLocalDate() + ".");
        }

        // Validar que no sea fin de semana
        DayOfWeek diaSemana = fecha.getDayOfWeek();
        if (diaSemana == DayOfWeek.SATURDAY || diaSemana == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("No se pueden realizar reservas los fines de semana.");
        }

        // Validar que no sea feriado o día no laboral
        if (diaEspecialRepository.existsByFecha(fecha)) {
            DiaEspecial diaEspecial = diaEspecialRepository.findByFecha(fecha).get();
            throw new IllegalArgumentException(
                "El día " + fecha + " es " + diaEspecial.getTipo().getDescripcion() +
                (diaEspecial.getMotivo() != null ? ": " + diaEspecial.getMotivo() : "") + ".");
        }

        // Validar que el bloque esté disponible
        if (!isBloqueDisponible(fecha, reserva.getBloque(), idEdicion)) {
            throw new IllegalArgumentException(
                "El " + reserva.getBloque().getDescripcion() + " del " + fecha + " ya está reservado.");
        }

        // Validar máximo de bloques por día
        long bloquesDia = reservaRepository.countByFecha(fecha);
        long limite = MAX_BLOQUES_POR_DIA;
        if (idEdicion == null) {
            // Nueva reserva
            if (bloquesDia >= limite) {
                throw new IllegalArgumentException(
                    "Ya se han reservado el máximo de " + MAX_BLOQUES_POR_DIA + " bloques para el día " + fecha + ".");
            }
        } else {
            // Edición: verificar si se cambió la fecha
            Reserva original = reservaRepository.findById(idEdicion).orElse(null);
            if (original != null && !original.getFecha().equals(fecha)) {
                if (bloquesDia >= limite) {
                    throw new IllegalArgumentException(
                        "Ya se han reservado el máximo de " + MAX_BLOQUES_POR_DIA + " bloques para el día " + fecha + ".");
                }
            }
        }
    }

    public List<Bloque> getBloquesDisponibles(LocalDate fecha, Long excluirReservaId) {
        List<Bloque> disponibles = new ArrayList<>();
        for (Bloque bloque : Bloque.values()) {
            if (isBloqueDisponible(fecha, bloque, excluirReservaId)) {
                disponibles.add(bloque);
            }
        }
        return disponibles;
    }

    public boolean isDiaDisponible(LocalDate fecha) {
        DayOfWeek dia = fecha.getDayOfWeek();
        if (dia == DayOfWeek.SATURDAY || dia == DayOfWeek.SUNDAY) return false;
        if (diaEspecialRepository.existsByFecha(fecha)) return false;
        if (reservaRepository.countByFecha(fecha) >= MAX_BLOQUES_POR_DIA) return false;
        return true;
    }
}
