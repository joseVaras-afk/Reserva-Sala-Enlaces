package com.sala.computacion.controller;

import com.sala.computacion.model.Bloque;
import com.sala.computacion.model.Reserva;
import com.sala.computacion.service.DiaEspecialService;
import com.sala.computacion.service.ReservaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/reservas")
public class ReservaController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private DiaEspecialService diaEspecialService;

    @Value("${app.nombre:Sala de Computacion}")
    private String appNombre;

    @GetMapping("/nueva")
    public String nuevaReserva(
            @RequestParam(required = false) String fecha,
            @RequestParam(required = false) String bloque,
            Model model) {

        Reserva reserva = new Reserva();
        LocalDate localDate = null;

        if (fecha != null) {
            try {
                localDate = LocalDate.parse(fecha);
                reserva.setFecha(localDate);
            } catch (Exception ignored) {}
        }

        if (bloque != null) {
            try {
                reserva.setBloque(Bloque.valueOf(bloque));
            } catch (Exception ignored) {}
        }

        // Si no viene fecha o bloque desde el calendario, redirigir
        if (reserva.getFecha() == null || reserva.getBloque() == null) {
            return "redirect:/calendario";
        }

        // Formatear fecha para mostrar en el resumen
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM yyyy", new Locale("es", "CL"));
        String fechaFormateada = localDate.format(fmt);
        fechaFormateada = fechaFormateada.substring(0, 1).toUpperCase() + fechaFormateada.substring(1);

        model.addAttribute("appNombre", appNombre);
        model.addAttribute("reserva", reserva);
        model.addAttribute("fechaFormateada", fechaFormateada);

        return "reserva-form";
    }

    @PostMapping("/guardar")
    public String guardarReserva(
            @Valid @ModelAttribute("reserva") Reserva reserva,
            BindingResult result,
            RedirectAttributes redirectAttrs,
            Model model) {

        if (result.hasErrors()) {
            // Reconstruir fechaFormateada para mostrar el resumen en caso de error
            String fechaFormateada = "";
            if (reserva.getFecha() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM yyyy", new Locale("es", "CL"));
                fechaFormateada = reserva.getFecha().format(fmt);
                fechaFormateada = fechaFormateada.substring(0, 1).toUpperCase() + fechaFormateada.substring(1);
            }
            model.addAttribute("appNombre", appNombre);
            model.addAttribute("fechaFormateada", fechaFormateada);
            return "reserva-form";
        }

        try {
            reservaService.crearReserva(reserva);
            redirectAttrs.addFlashAttribute("exito",
                "Reserva registrada: " +
                reserva.getBloque().getDescripcion() + " del " + reserva.getFecha());
            return "redirect:/calendario";
        } catch (IllegalArgumentException e) {
            String fechaFormateada = "";
            if (reserva.getFecha() != null) {
                DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM yyyy", new Locale("es", "CL"));
                fechaFormateada = reserva.getFecha().format(fmt);
                fechaFormateada = fechaFormateada.substring(0, 1).toUpperCase() + fechaFormateada.substring(1);
            }
            model.addAttribute("appNombre", appNombre);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("fechaFormateada", fechaFormateada);
            return "reserva-form";
        }
    }

    @GetMapping("/api/bloques-disponibles")
    @ResponseBody
    public List<Bloque> getBloquesDisponibles(
            @RequestParam String fecha,
            @RequestParam(required = false) Long excluirId) {
        try {
            LocalDate localDate = LocalDate.parse(fecha);
            return reservaService.getBloquesDisponibles(localDate, excluirId);
        } catch (Exception e) {
            return List.of();
        }
    }
}
