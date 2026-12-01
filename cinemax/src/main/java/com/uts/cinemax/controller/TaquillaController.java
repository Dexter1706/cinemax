package com.uts.cinemax.controller;

import com.uts.cinemax.model.Boleta;
import com.uts.cinemax.model.Funcion;
import com.uts.cinemax.model.Silla;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.repository.BoletaRepository;
import com.uts.cinemax.repository.FuncionRepository;
import com.uts.cinemax.repository.SillaRepository;
import com.uts.cinemax.service.BoletaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** TSK-20: venta en taquilla con valor recibido y cambio (HU-11, EARS-12, EARS-14, EARS-15). */
@Controller
@RequestMapping("/taquilla")
public class TaquillaController {

    private final FuncionRepository funcionRepo;
    private final SillaRepository sillaRepo;
    private final BoletaRepository boletaRepo;
    private final BoletaService boletaService;

    public TaquillaController(FuncionRepository funcionRepo, SillaRepository sillaRepo,
                              BoletaRepository boletaRepo, BoletaService boletaService) {
        this.funcionRepo = funcionRepo;
        this.sillaRepo = sillaRepo;
        this.boletaRepo = boletaRepo;
        this.boletaService = boletaService;
    }

    @GetMapping
    public String taquilla(@RequestParam(required = false) Integer funcionId, Model model) {
        LocalDate hoy = LocalDate.now();
        model.addAttribute("funcionesHoy", funcionRepo.findByFechaHoraBetweenOrderByFechaHora(
                hoy.atStartOfDay(), hoy.plusDays(1).atStartOfDay()));
        model.addAttribute("ahora", LocalDateTime.now());

        if (funcionId != null) {
            funcionRepo.findById(funcionId).ifPresent(f -> {
                List<Silla> sillas = sillaRepo.findBySalaIdOrderByFilaAscNumeroAsc(f.getSala().getId());
                model.addAttribute("funcion", f);
                model.addAttribute("sillas", sillas);
                model.addAttribute("columnas", MapaSillas.columnas(sillas));
                model.addAttribute("ocupadas", MapaSillas.ocupadas(boletaRepo.findByFuncionId(f.getId())));
            });
        }
        return "taquilla/venta";
    }

    @PostMapping("/vender")                                    // EARS-15
    public String vender(@RequestParam Integer funcionId,
                         @RequestParam(required = false) List<Integer> sillaIds,
                         @RequestParam(required = false) BigDecimal valorRecibido,
                         HttpSession session, RedirectAttributes ra) {
        String volver = "redirect:/taquilla?funcionId=" + funcionId;
        if (sillaIds == null || sillaIds.isEmpty()) {
            ra.addFlashAttribute("error", "Seleccione al menos una silla.");
            return volver;
        }
        Funcion f = funcionRepo.findById(funcionId).orElseThrow();
        BigDecimal total = f.getPrecio().multiply(BigDecimal.valueOf(sillaIds.size()));
        if (valorRecibido == null || valorRecibido.compareTo(total) < 0) {
            ra.addFlashAttribute("error", "El valor recibido no cubre el total.");
            return volver;
        }
        Usuario taquillero = (Usuario) session.getAttribute("usuario");
        try {
            List<Boleta> boletas = boletaService.vender(funcionId, sillaIds, null, taquillero);
            ra.addFlashAttribute("vendidas", boletas);
            ra.addFlashAttribute("total", total);
            ra.addFlashAttribute("cambio", valorRecibido.subtract(total));
            ra.addFlashAttribute("ok", "Venta registrada.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "La silla ya no está disponible.");
        }
        return volver;
    }
}
