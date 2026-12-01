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

import java.time.LocalDateTime;
import java.util.List;

/** TSK-19 y TSK-21: mapa de sillas, compra en línea y mis boletas (HU-10, HU-12). */
@Controller
@RequestMapping("/cliente")
public class ClienteController {

    private final FuncionRepository funcionRepo;
    private final SillaRepository sillaRepo;
    private final BoletaRepository boletaRepo;
    private final BoletaService boletaService;

    public ClienteController(FuncionRepository funcionRepo, SillaRepository sillaRepo,
                             BoletaRepository boletaRepo, BoletaService boletaService) {
        this.funcionRepo = funcionRepo;
        this.sillaRepo = sillaRepo;
        this.boletaRepo = boletaRepo;
        this.boletaService = boletaService;
    }

    @GetMapping("/cartelera")
    public String cartelera() {
        return "redirect:/cartelera";
    }

    @GetMapping("/funciones/{id}/sillas")                      // EARS-12
    public String sillas(@PathVariable Integer id, Model model, RedirectAttributes ra) {
        Funcion f = funcionRepo.findById(id).orElse(null);
        if (f == null || f.getFechaHora().isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("error", "Esa función ya no está disponible.");
            return "redirect:/cartelera";
        }
        List<Silla> sillas = sillaRepo.findBySalaIdOrderByFilaAscNumeroAsc(f.getSala().getId());
        model.addAttribute("funcion", f);
        model.addAttribute("sillas", sillas);
        model.addAttribute("columnas", MapaSillas.columnas(sillas));
        model.addAttribute("ocupadas", MapaSillas.ocupadas(boletaRepo.findByFuncionId(id)));
        return "cliente/sillas";
    }

    @PostMapping("/comprar")                                   // EARS-13 y EARS-14
    public String comprar(@RequestParam Integer funcionId,
                          @RequestParam(required = false) List<Integer> sillaIds,
                          HttpSession session, RedirectAttributes ra) {
        Usuario cliente = (Usuario) session.getAttribute("usuario");
        try {
            List<Boleta> boletas = boletaService.vender(funcionId, sillaIds, cliente, null);
            int cantidad = boletas.size();
            ra.addFlashAttribute("facturaNumero", Factura.guardar(session,
                    Factura.deBoletas(boletas, cliente, "En línea (pago simulado)", null)));
            ra.addFlashAttribute("ok", "¡Compra realizada! " + cantidad
                    + (cantidad == 1 ? " boleta lista." : " boletas listas."));
            return "redirect:/cliente/mis-boletas";
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "La silla ya no está disponible.");
        }
        return "redirect:/cliente/funciones/" + funcionId + "/sillas";
    }

    @GetMapping("/mis-boletas")                                // EARS-16
    public String misBoletas(HttpSession session, Model model) {
        Usuario cliente = (Usuario) session.getAttribute("usuario");
        model.addAttribute("boletas", boletaRepo.findByUsuarioIdOrderByFechaCompraDesc(cliente.getId()));
        model.addAttribute("ahora", LocalDateTime.now());
        return "cliente/mis-boletas";
    }
}
