package com.uts.cinemax.controller;

import com.uts.cinemax.model.Sala;
import com.uts.cinemax.model.Silla;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.repository.RolRepository;
import com.uts.cinemax.repository.SalaRepository;
import com.uts.cinemax.repository.SillaRepository;
import com.uts.cinemax.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** TSK-13 y TSK-14: usuarios, roles, salas y sillas (HU-04, HU-05, HU-06). */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final String CLAVE_TEMPORAL = "cine123";

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;
    private final SalaRepository salaRepo;
    private final SillaRepository sillaRepo;

    public AdminController(UsuarioRepository usuarioRepo, RolRepository rolRepo,
                           SalaRepository salaRepo, SillaRepository sillaRepo) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
        this.salaRepo = salaRepo;
        this.sillaRepo = sillaRepo;
    }

    // ---------------- Usuarios ----------------

    @GetMapping("/usuarios")                                   // EARS-04
    public String usuarios(Model model) {
        model.addAttribute("usuarios", usuarioRepo.findAllByOrderByNombreAsc());
        model.addAttribute("roles", rolRepo.findAllByOrderByIdAsc());
        return "admin/usuarios";
    }

    @PostMapping("/usuarios")                                  // EARS-06
    public String crearUsuario(@RequestParam String nombre, @RequestParam String email,
                               @RequestParam Integer rolId, RedirectAttributes ra) {
        String correo = email.trim().toLowerCase();
        if (nombre.isBlank() || correo.isBlank()) {
            ra.addFlashAttribute("error", "El nombre y el correo son obligatorios.");
            return "redirect:/admin/usuarios";
        }
        if (usuarioRepo.existsByEmail(correo)) {
            ra.addFlashAttribute("error", "El correo electrónico ya se encuentra registrado.");
            return "redirect:/admin/usuarios";
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setEmail(correo);
        u.setPassword(BCrypt.hashpw(CLAVE_TEMPORAL, BCrypt.gensalt()));
        u.setRol(rolRepo.findById(rolId).orElseThrow());
        usuarioRepo.save(u);
        ra.addFlashAttribute("ok", "Usuario creado con la contraseña temporal " + CLAVE_TEMPORAL + ".");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/rol")
    public String cambiarRol(@PathVariable Integer id, @RequestParam Integer rolId,
                             HttpSession session, RedirectAttributes ra) {
        if (esElMismo(id, session)) {
            ra.addFlashAttribute("error", "No puede cambiar su propio rol.");
            return "redirect:/admin/usuarios";
        }
        Usuario u = usuarioRepo.findById(id).orElseThrow();
        u.setRol(rolRepo.findById(rolId).orElseThrow());
        usuarioRepo.save(u);
        ra.addFlashAttribute("ok", "Rol de " + u.getNombre() + " actualizado.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/desactivar")                  // EARS-07
    public String desactivar(@PathVariable Integer id, HttpSession session, RedirectAttributes ra) {
        if (esElMismo(id, session)) {
            ra.addFlashAttribute("error", "No puede desactivar su propia cuenta.");
            return "redirect:/admin/usuarios";
        }
        cambiarEstado(id, false);
        ra.addFlashAttribute("ok", "Usuario desactivado: ya no puede iniciar sesión.");
        return "redirect:/admin/usuarios";
    }

    @PostMapping("/usuarios/{id}/activar")
    public String activar(@PathVariable Integer id, RedirectAttributes ra) {
        cambiarEstado(id, true);
        ra.addFlashAttribute("ok", "Usuario activado.");
        return "redirect:/admin/usuarios";
    }

    private void cambiarEstado(Integer id, boolean activo) {
        Usuario u = usuarioRepo.findById(id).orElseThrow();
        u.setActivo(activo);
        usuarioRepo.save(u);
    }

    private boolean esElMismo(Integer id, HttpSession session) {
        Usuario actual = (Usuario) session.getAttribute("usuario");
        return actual != null && actual.getId().equals(id);
    }

    // ---------------- Salas y sillas ----------------

    @GetMapping("/salas")
    public String salas(Model model) {
        List<Sala> salas = salaRepo.findAllByOrderByIdAsc();
        Map<Integer, Long> sillasPorSala = new HashMap<>();
        for (Sala s : salas) {
            sillasPorSala.put(s.getId(), sillaRepo.countBySalaId(s.getId()));
        }
        model.addAttribute("salas", salas);
        model.addAttribute("sillasPorSala", sillasPorSala);
        return "admin/salas";
    }

    @PostMapping("/salas")
    public String crearSala(@RequestParam String nombre, @RequestParam Integer capacidad,
                            RedirectAttributes ra) {
        if (nombre.isBlank() || capacidad == null || capacidad <= 0) {
            ra.addFlashAttribute("error", "El nombre es obligatorio y la capacidad debe ser mayor que 0.");
            return "redirect:/admin/salas";
        }
        if (salaRepo.existsByNombre(nombre.trim())) {
            ra.addFlashAttribute("error", "Ya existe una sala con ese nombre.");
            return "redirect:/admin/salas";
        }
        Sala sala = new Sala();
        sala.setNombre(nombre.trim());
        sala.setCapacidad(capacidad);
        salaRepo.save(sala);
        ra.addFlashAttribute("ok", "Sala creada. Ahora genere sus sillas.");
        return "redirect:/admin/salas";
    }

    @PostMapping("/salas/{id}/sillas")                         // EARS-08
    public String generarSillas(@PathVariable Integer id, @RequestParam int filas,
                                @RequestParam int sillasPorFila, RedirectAttributes ra) {
        Sala sala = salaRepo.findById(id).orElseThrow();
        if (sillaRepo.countBySalaId(id) > 0) {
            ra.addFlashAttribute("error", "La sala " + sala.getNombre() + " ya tiene sillas generadas.");
            return "redirect:/admin/salas";
        }
        if (filas < 1 || filas > 26 || sillasPorFila < 1) {
            ra.addFlashAttribute("error", "Use entre 1 y 26 filas y al menos 1 silla por fila.");
            return "redirect:/admin/salas";
        }
        if (filas * sillasPorFila > sala.getCapacidad()) {
            ra.addFlashAttribute("error", "Son " + (filas * sillasPorFila)
                    + " sillas y la capacidad de la sala es " + sala.getCapacidad() + ".");
            return "redirect:/admin/salas";
        }
        List<Silla> sillas = new ArrayList<>();
        for (int f = 0; f < filas; f++) {
            for (int n = 1; n <= sillasPorFila; n++) {
                Silla s = new Silla();
                s.setSala(sala);
                s.setFila(String.valueOf((char) ('A' + f)));
                s.setNumero(n);
                sillas.add(s);
            }
        }
        sillaRepo.saveAll(sillas);
        ra.addFlashAttribute("ok", "Se generaron " + sillas.size() + " sillas en " + sala.getNombre() + ".");
        return "redirect:/admin/salas/" + id + "/sillas";
    }

    @GetMapping("/salas/{id}/sillas")
    public String verSillas(@PathVariable Integer id, Model model) {
        Sala sala = salaRepo.findById(id).orElseThrow();
        List<Silla> sillas = sillaRepo.findBySalaIdOrderByFilaAscNumeroAsc(id);
        int columnas = sillas.stream().mapToInt(Silla::getNumero).max().orElse(1);
        model.addAttribute("sala", sala);
        model.addAttribute("sillas", sillas);
        model.addAttribute("columnas", columnas);
        return "admin/sillas";
    }
}
