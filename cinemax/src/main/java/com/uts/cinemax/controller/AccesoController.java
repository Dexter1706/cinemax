package com.uts.cinemax.controller;

import com.uts.cinemax.model.Boleta;
import com.uts.cinemax.repository.BoletaRepository;
import com.uts.cinemax.service.BoletaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.Optional;

/** TSK-24: validación de ingreso a las salas (HU-15, EARS-20, EARS-21). */
@Controller
@RequestMapping("/acceso")
public class AccesoController {

    private final BoletaRepository boletaRepo;
    private final BoletaService boletaService;

    public AccesoController(BoletaRepository boletaRepo, BoletaService boletaService) {
        this.boletaRepo = boletaRepo;
        this.boletaService = boletaService;
    }

    @GetMapping
    public String pantalla() {
        return "acceso/validar";
    }

    @PostMapping("/consultar")                                 // EARS-20 (paso 1 del SSD 11)
    public String consultar(@RequestParam String codigo, Model model) {
        String limpio = normalizar(codigo);
        Optional<Boleta> boleta = boletaRepo.findByCodigo(limpio);
        model.addAttribute("codigo", limpio);
        if (boleta.isEmpty()) {
            model.addAttribute("error", "La boleta " + limpio + " no existe.");
        } else {
            Boleta b = boleta.get();
            model.addAttribute("boleta", b);
            model.addAttribute("esDeHoy", b.getFuncion().getFechaHora().toLocalDate().equals(LocalDate.now()));
        }
        return "acceso/validar";
    }

    @PostMapping("/validar")                                   // EARS-21 (paso 2 del SSD 11)
    public String validar(@RequestParam String codigo, RedirectAttributes ra) {
        try {
            Boleta b = boletaService.validar(normalizar(codigo));
            ra.addFlashAttribute("ingreso", "Ingreso permitido: " + b.getFuncion().getPelicula().getTitulo()
                    + " · " + b.getFuncion().getSala().getNombre()
                    + " · silla " + b.getSilla().getFila() + b.getSilla().getNumero());
        } catch (IllegalArgumentException | IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage() + " No se permite el ingreso.");
        }
        return "redirect:/acceso";
    }

    private static String normalizar(String codigo) {
        return codigo == null ? "" : codigo.trim().toUpperCase();
    }
}
