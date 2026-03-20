package com.sala.computacion.controller;

import com.sala.computacion.model.Bloque;
import com.sala.computacion.model.DiaEspecial;
import com.sala.computacion.model.Reserva;
import com.sala.computacion.service.DiaEspecialService;
import com.sala.computacion.service.ReservaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Controller
public class CalendarioController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private DiaEspecialService diaEspecialService;

    @Value("${app.nombre:Sala de Computacion}")
    private String appNombre;

    @Value("${app.colegio:Colegio}")
    private String appColegio;

    @GetMapping("/")
    public String index() {
        return "redirect:/calendario";
    }

    @GetMapping("/calendario")
    public String calendario(
            @RequestParam(required = false) Integer anio,
            @RequestParam(required = false) Integer mes,
            Model model) {

        LocalDate hoy = LocalDate.now();
        int anioActual = (anio != null) ? anio : hoy.getYear();
        int mesActual = (mes != null) ? mes : hoy.getMonthValue();

        YearMonth yearMonth = YearMonth.of(anioActual, mesActual);
        LocalDate primerDia = yearMonth.atDay(1);
        LocalDate ultimoDia = yearMonth.atEndOfMonth();

        // Reservas del mes: Map<LocalDate, Map<Bloque, Reserva>> para acceso simple en Thymeleaf
        List<Reserva> reservasMes = reservaService.getReservasPorMes(anioActual, mesActual);
        Map<LocalDate, Map<Bloque, Reserva>> reservasPorDia = new HashMap<>();
        for (Reserva r : reservasMes) {
            reservasPorDia.computeIfAbsent(r.getFecha(), k -> new HashMap<>()).put(r.getBloque(), r);
        }

        // Días especiales del mes
        List<DiaEspecial> diasEspeciales = diaEspecialService.getDiasEspecialesPorMes(anioActual, mesActual);
        Set<LocalDate> fechasEspeciales = new HashSet<>();
        Map<LocalDate, DiaEspecial> mapaDiasEspeciales = new HashMap<>();
        for (DiaEspecial de : diasEspeciales) {
            fechasEspeciales.add(de.getFecha());
            mapaDiasEspeciales.put(de.getFecha(), de);
        }

        // Calcular dias del calendario (incluir días del mes anterior/siguiente para completar semanas)
        List<List<LocalDate>> semanas = calcularSemanas(primerDia, ultimoDia);

        model.addAttribute("appNombre", appNombre);
        model.addAttribute("appColegio", appColegio);
        model.addAttribute("hoy", hoy);
        model.addAttribute("anioActual", anioActual);
        model.addAttribute("mesActual", mesActual);
        model.addAttribute("yearMonth", yearMonth);
        model.addAttribute("primerDia", primerDia);
        model.addAttribute("ultimoDia", ultimoDia);
        model.addAttribute("semanas", semanas);
        model.addAttribute("reservasPorDia", reservasPorDia);
        model.addAttribute("fechasEspeciales", fechasEspeciales);
        model.addAttribute("mapaDiasEspeciales", mapaDiasEspeciales);
        model.addAttribute("bloques", Bloque.values());
        model.addAttribute("mesAnterior", yearMonth.minusMonths(1));
        model.addAttribute("mesSiguiente", yearMonth.plusMonths(1));

        return "calendario";
    }

    @GetMapping("/calendario/dia/{fecha}")
    public String verDia(@PathVariable String fecha, Model model) {
        LocalDate localDate;
        try {
            localDate = LocalDate.parse(fecha);
        } catch (Exception e) {
            return "redirect:/calendario";
        }

        List<Reserva> reservas = reservaService.getReservasPorFecha(localDate);
        Map<Bloque, Reserva> mapaBloques = reservaService.getMapaBloquesPorFecha(localDate);
        Optional<DiaEspecial> diaEspecial = diaEspecialService.findByFecha(localDate);

        // Formatear fecha en Java para evitar problemas con caracteres especiales en SpEL
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter
            .ofPattern("EEEE, d 'de' MMMM yyyy", new java.util.Locale("es", "CL"));
        String fechaFormateada = localDate.format(fmt);
        fechaFormateada = fechaFormateada.substring(0, 1).toUpperCase() + fechaFormateada.substring(1);

        model.addAttribute("appNombre", appNombre);
        model.addAttribute("appColegio", appColegio);
        model.addAttribute("fecha", localDate);
        model.addAttribute("fechaFormateada", fechaFormateada);
        model.addAttribute("reservas", reservas);
        model.addAttribute("mapaBloques", mapaBloques);
        model.addAttribute("bloques", Bloque.values());
        model.addAttribute("diaEspecial", diaEspecial.orElse(null));
        model.addAttribute("hoy", LocalDate.now());

        return "dia-detalle";
    }

    private List<List<LocalDate>> calcularSemanas(LocalDate primerDia, LocalDate ultimoDia) {
        List<List<LocalDate>> semanas = new ArrayList<>();

        // Encontrar el lunes de la semana del primer día
        LocalDate inicio = primerDia;
        while (inicio.getDayOfWeek().getValue() != 1) {
            inicio = inicio.minusDays(1);
        }

        // Encontrar el domingo de la semana del último día
        LocalDate fin = ultimoDia;
        while (fin.getDayOfWeek().getValue() != 7) {
            fin = fin.plusDays(1);
        }

        LocalDate dia = inicio;
        while (!dia.isAfter(fin)) {
            List<LocalDate> semana = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                semana.add(dia);
                dia = dia.plusDays(1);
            }
            semanas.add(semana);
        }

        return semanas;
    }
}
