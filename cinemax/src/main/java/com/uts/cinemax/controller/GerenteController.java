package com.uts.cinemax.controller;

import com.uts.cinemax.model.Funcion;
import com.uts.cinemax.model.Pelicula;
import com.uts.cinemax.repository.*;
import com.uts.cinemax.service.ReporteService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** TSK-15, TSK-16 y TSK-25: películas, funciones y reportes (HU-07, HU-08, HU-16). */
@Controller
@RequestMapping("/gerente")
public class GerenteController {

    private static final List<String> CLASIFICACIONES = List.of("TP", "7+", "12+", "15+", "18+");

    private final PeliculaRepository peliculaRepo;
    private final FuncionRepository funcionRepo;
    private final SalaRepository salaRepo;
    private final SillaRepository sillaRepo;
    private final BoletaRepository boletaRepo;
    private final ReporteService reporteService;

    public GerenteController(PeliculaRepository peliculaRepo, FuncionRepository funcionRepo,
                             SalaRepository salaRepo, SillaRepository sillaRepo,
                             BoletaRepository boletaRepo, ReporteService reporteService) {
        this.peliculaRepo = peliculaRepo;
        this.funcionRepo = funcionRepo;
        this.salaRepo = salaRepo;
        this.sillaRepo = sillaRepo;
        this.boletaRepo = boletaRepo;
        this.reporteService = reporteService;
    }

    // ---------------- Películas ----------------

    @GetMapping("/peliculas")
    public String peliculas(Model model) {
        List<Pelicula> peliculas = peliculaRepo.findAllByOrderByTituloAsc();
        model.addAttribute("peliculas", peliculas);
        model.addAttribute("posters", PeliculaPosters.de(peliculas));
        model.addAttribute("clasificaciones", CLASIFICACIONES);
        return "gerente/peliculas";
    }

    @PostMapping("/peliculas")                                 // EARS-09
    public String registrarPelicula(@RequestParam String titulo,
                                    @RequestParam(required = false) String genero,
                                    @RequestParam(required = false) Integer duracionMin,
                                    @RequestParam(required = false) String clasificacion,
                                    @RequestParam(required = false) String posterUrl,
                                    RedirectAttributes ra) {
        if (titulo.isBlank()) {
            ra.addFlashAttribute("error", "El título es obligatorio.");
            return "redirect:/gerente/peliculas";
        }
        if (duracionMin == null || duracionMin <= 0) {
            ra.addFlashAttribute("error", "La duración debe ser mayor que 0 minutos.");
            return "redirect:/gerente/peliculas";
        }
        Pelicula p = new Pelicula();
        p.setTitulo(titulo.trim());
        p.setGenero(genero == null || genero.isBlank() ? null : genero.trim());
        p.setDuracionMin(duracionMin);
        p.setClasificacion(CLASIFICACIONES.contains(clasificacion) ? clasificacion : "TP");
        p.setPosterUrl(posterUrl == null || posterUrl.isBlank() ? null : posterUrl.trim());
        peliculaRepo.save(p);
        ra.addFlashAttribute("ok", "Película «" + p.getTitulo() + "» registrada.");
        return "redirect:/gerente/peliculas";
    }

    // ---------------- Funciones ----------------

    @GetMapping("/funciones")
    public String funciones(Model model) {
        List<Funcion> proximas = funcionRepo.findByFechaHoraGreaterThanEqualOrderByFechaHora(
                LocalDate.now().atStartOfDay());
        Map<Integer, Long> vendidas = new HashMap<>();
        for (Funcion f : proximas) {
            vendidas.put(f.getId(), boletaRepo.countByFuncionId(f.getId()));
        }
        Map<Integer, Long> sillasPorSala = new HashMap<>();
        salaRepo.findAll().forEach(s -> sillasPorSala.put(s.getId(), sillaRepo.countBySalaId(s.getId())));

        model.addAttribute("funciones", proximas);
        model.addAttribute("vendidas", vendidas);
        model.addAttribute("sillasPorSala", sillasPorSala);
        model.addAttribute("peliculas", peliculaRepo.findAllByOrderByTituloAsc());
        model.addAttribute("salas", salaRepo.findAllByOrderByIdAsc());
        model.addAttribute("ahora", LocalDateTime.now());
        return "gerente/funciones";
    }

    @PostMapping("/funciones")                                 // EARS-10
    public String programarFuncion(@RequestParam Integer peliculaId, @RequestParam Integer salaId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm") LocalDateTime fechaHora,
            @RequestParam BigDecimal precio, RedirectAttributes ra) {
        if (fechaHora.isBefore(LocalDateTime.now())) {
            ra.addFlashAttribute("error", "La función debe programarse en una fecha y hora futuras.");
            return "redirect:/gerente/funciones";
        }
        if (precio.signum() < 0) {
            ra.addFlashAttribute("error", "El precio no puede ser negativo.");
            return "redirect:/gerente/funciones";
        }
        if (funcionRepo.existsBySalaIdAndFechaHora(salaId, fechaHora)) {
            ra.addFlashAttribute("error", "La sala ya tiene una función a esa hora.");
            return "redirect:/gerente/funciones";
        }
        Funcion f = new Funcion();
        f.setPelicula(peliculaRepo.findById(peliculaId).orElseThrow());
        f.setSala(salaRepo.findById(salaId).orElseThrow());
        f.setFechaHora(fechaHora);
        f.setPrecio(precio);
        funcionRepo.save(f);
        ra.addFlashAttribute("ok", "Función programada: " + f.getPelicula().getTitulo()
                + " en " + f.getSala().getNombre() + ".");
        return "redirect:/gerente/funciones";
    }

    // ---------------- Reportes ----------------

    @GetMapping("/reportes")                                   // EARS-22
    public String reportes(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
                           Model model) {
        LocalDate d = (desde != null) ? desde : LocalDate.now();
        LocalDate h = (hasta != null) ? hasta : d;
        if (h.isBefore(d)) {
            LocalDate t = d;
            d = h;
            h = t;
        }
        Map<String, Object> boletas = reporteService.resumenBoletas(d, h);
        Map<String, Object> confiteria = reporteService.resumenConfiteria(d, h);
        BigDecimal ingresosBoletas = aDecimal(boletas.get("ingresos"));
        BigDecimal ingresosConfiteria = aDecimal(confiteria.get("total"));

        model.addAttribute("desde", d);
        model.addAttribute("hasta", h);
        model.addAttribute("boletasVendidas", boletas.get("boletas"));
        model.addAttribute("ingresosBoletas", ingresosBoletas);
        model.addAttribute("ventasConfiteria", confiteria.get("ventas"));
        model.addAttribute("ingresosConfiteria", ingresosConfiteria);
        model.addAttribute("totalGeneral", ingresosBoletas.add(ingresosConfiteria));
        model.addAttribute("funciones", reporteService.funciones(d, h));
        model.addAttribute("productos", reporteService.productosMasVendidos(d, h));
        return "gerente/reportes";
    }

    private static BigDecimal aDecimal(Object valor) {
        if (valor instanceof BigDecimal b) {
            return b;
        }
        return (valor instanceof Number n) ? new BigDecimal(n.toString()) : BigDecimal.ZERO;
    }
}
