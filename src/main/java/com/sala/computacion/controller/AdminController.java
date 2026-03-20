package com.sala.computacion.controller;

import com.sala.computacion.model.Bloque;
import com.sala.computacion.model.DiaEspecial;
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
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private ReservaService reservaService;

    @Autowired
    private DiaEspecialService diaEspecialService;

    @Value("${app.nombre:Sala de Computacion}")
    private String appNombre;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "Usuario o contraseña incorrectos.");
        }
        model.addAttribute("appNombre", appNombre);
        return "admin/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Reserva> proximasReservas = reservaService.getProximasReservas();
        List<DiaEspecial> diasEspeciales = diaEspecialService.getProximosDiasEspeciales();

        model.addAttribute("appNombre", appNombre);
        model.addAttribute("proximasReservas", proximasReservas);
        model.addAttribute("diasEspeciales", diasEspeciales);
        model.addAttribute("totalReservas", proximasReservas.size());
        model.addAttribute("hoy", LocalDate.now());
        return "admin/dashboard";
    }

    // ===== GESTIÓN DE RESERVAS =====

    @GetMapping("/reservas")
    public String listarReservas(Model model) {
        List<Reserva> reservas = reservaService.getProximasReservas();
        model.addAttribute("appNombre", appNombre);
        model.addAttribute("reservas", reservas);
        model.addAttribute("hoy", LocalDate.now());
        return "admin/reservas-lista";
    }

    @GetMapping("/reservas/editar/{id}")
    public String editarReservaForm(@PathVariable Long id, Model model) {
        Reserva reserva = reservaService.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Reserva no encontrada: " + id));

        LocalDate fechaMinima = LocalDateTime.now().plusHours(24).toLocalDate();

        model.addAttribute("appNombre", appNombre);
        model.addAttribute("reserva", reserva);
        model.addAttribute("bloques", Bloque.values());
        model.addAttribute("fechaMinima", fechaMinima);
        model.addAttribute("esAdmin", true);
        return "admin/reserva-editar";
    }

    @PostMapping("/reservas/editar/{id}")
    public String editarReserva(
            @PathVariable Long id,
            @Valid @ModelAttribute("reserva") Reserva reservaActualizada,
            BindingResult result,
            RedirectAttributes redirectAttrs,
            Model model) {

        LocalDate fechaMinima = LocalDateTime.now().plusHours(24).toLocalDate();

        if (result.hasErrors()) {
            model.addAttribute("appNombre", appNombre);
            model.addAttribute("bloques", Bloque.values());
            model.addAttribute("fechaMinima", fechaMinima);
            model.addAttribute("esAdmin", true);
            return "admin/reserva-editar";
        }

        try {
            reservaService.editarReserva(id, reservaActualizada);
            redirectAttrs.addFlashAttribute("exito", "Reserva actualizada correctamente.");
            return "redirect:/admin/reservas";
        } catch (IllegalArgumentException e) {
            model.addAttribute("appNombre", appNombre);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("bloques", Bloque.values());
            model.addAttribute("fechaMinima", fechaMinima);
            model.addAttribute("esAdmin", true);
            return "admin/reserva-editar";
        }
    }

    @PostMapping("/reservas/eliminar/{id}")
    public String eliminarReserva(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            reservaService.eliminarReserva(id);
            redirectAttrs.addFlashAttribute("exito", "Reserva eliminada correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al eliminar la reserva: " + e.getMessage());
        }
        return "redirect:/admin/reservas";
    }

    // ===== GESTIÓN DE DÍAS ESPECIALES =====

    @GetMapping("/dias-especiales")
    public String listarDiasEspeciales(Model model) {
        List<DiaEspecial> dias = diaEspecialService.getProximosDiasEspeciales();
        model.addAttribute("appNombre", appNombre);
        model.addAttribute("diasEspeciales", dias);
        model.addAttribute("nuevoDia", new DiaEspecial());
        model.addAttribute("tiposDia", DiaEspecial.TipoDia.values());
        model.addAttribute("hoy", LocalDate.now());
        return "admin/dias-especiales";
    }

    @PostMapping("/dias-especiales/guardar")
    public String guardarDiaEspecial(
            @Valid @ModelAttribute("nuevoDia") DiaEspecial diaEspecial,
            BindingResult result,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            redirectAttrs.addFlashAttribute("error", "Datos inválidos. Verifique el formulario.");
            return "redirect:/admin/dias-especiales";
        }

        try {
            diaEspecialService.marcarDiaEspecial(diaEspecial);
            redirectAttrs.addFlashAttribute("exito",
                "Día especial marcado: " + diaEspecial.getFecha());
        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/dias-especiales";
    }

    @PostMapping("/dias-especiales/eliminar/{id}")
    public String eliminarDiaEspecial(@PathVariable Long id, RedirectAttributes redirectAttrs) {
        try {
            diaEspecialService.eliminarDiaEspecial(id);
            redirectAttrs.addFlashAttribute("exito", "Día especial eliminado correctamente.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Error al eliminar: " + e.getMessage());
        }
        return "redirect:/admin/dias-especiales";
    }
}
