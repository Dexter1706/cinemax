package com.uts.cinemax.controller;

import com.uts.cinemax.model.Funcion;
import com.uts.cinemax.model.Pelicula;
import com.uts.cinemax.repository.FuncionRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** TSK-17: cartelera pública (HU-09, EARS-11). No requiere sesión. */
@Controller
public class CarteleraController {

    private static final Locale ES = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter DIA_SEMANA = DateTimeFormatter.ofPattern("EEE", ES);
    private static final DateTimeFormatter DIA_MES = DateTimeFormatter.ofPattern("d MMM", ES);
    private static final DateTimeFormatter FECHA_LARGA = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", ES);

    /** Un día del selector de fechas. */
    public record DiaCartelera(LocalDate fecha, String nombre, String numero, boolean activo) {}

    /** Una película con sus funciones del día elegido. */
    public record PeliculaEnCartelera(Pelicula pelicula, List<Funcion> funciones) {}

    private final FuncionRepository funcionRepo;

    public CarteleraController(FuncionRepository funcionRepo) {
        this.funcionRepo = funcionRepo;
    }

    @GetMapping({"/", "/cartelera"})
    public String cartelera(@RequestParam(required = false)
                            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                            Model model) {
        LocalDate hoy = LocalDate.now();
        LocalDate dia = (fecha != null && !fecha.isBefore(hoy)) ? fecha : hoy;

        List<Funcion> funciones = funcionRepo.findByFechaHoraBetweenOrderByFechaHora(
                dia.atStartOfDay(), dia.plusDays(1).atStartOfDay());

        Map<Integer, PeliculaEnCartelera> porPelicula = new LinkedHashMap<>();
        for (Funcion f : funciones) {
            porPelicula.computeIfAbsent(f.getPelicula().getId(),
                    id -> new PeliculaEnCartelera(f.getPelicula(), new ArrayList<>()))
                    .funciones().add(f);
        }

        List<DiaCartelera> dias = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate d = hoy.plusDays(i);
            String nombre = (i == 0) ? "Hoy" : (i == 1) ? "Mañana" : limpiar(d.format(DIA_SEMANA));
            dias.add(new DiaCartelera(d, nombre, limpiar(d.format(DIA_MES)), d.equals(dia)));
        }

        model.addAttribute("dias", dias);
        model.addAttribute("peliculas", new ArrayList<>(porPelicula.values()));
        model.addAttribute("posters", PeliculaPosters.de(
                porPelicula.values().stream().map(PeliculaEnCartelera::pelicula).toList()));
        model.addAttribute("fechaTexto", limpiar(dia.format(FECHA_LARGA)));
        model.addAttribute("ahora", LocalDateTime.now());
        return "cartelera";
    }

    private static String limpiar(String texto) {
        String t = texto.replace(".", "");
        return t.substring(0, 1).toUpperCase(ES) + t.substring(1);
    }
}
