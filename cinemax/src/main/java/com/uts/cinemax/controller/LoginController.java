package com.uts.cinemax.controller;

import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.repository.RolRepository;
import com.uts.cinemax.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/** TSK-09 y TSK-12: inicio de sesión, panel por rol, cierre y registro de clientes. */
@Controller
public class LoginController {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;

    public LoginController(UsuarioRepository usuarioRepo, RolRepository rolRepo) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
    }

    @GetMapping("/login")
    public String login(HttpSession session) {
        if (session.getAttribute("usuario") != null) {
            return "redirect:/panel";
        }
        return "login";
    }

    @PostMapping("/login")                                     // EARS-02 y EARS-07
    public String iniciarSesion(@RequestParam String email, @RequestParam String password,
                                HttpSession session, Model model) {
        Optional<Usuario> usuario = usuarioRepo.findByEmailAndActivoTrue(email.trim().toLowerCase());
        if (usuario.isEmpty() || !BCrypt.checkpw(password, usuario.get().getPassword())) {
            model.addAttribute("error", "Correo o contraseña incorrectos.");
            model.addAttribute("email", email);
            return "login";
        }
        session.setAttribute("usuario", usuario.get());
        return "redirect:/panel";
    }

    @GetMapping("/panel")
    public String panel(HttpSession session) {
        Usuario u = (Usuario) session.getAttribute("usuario");
        return switch (u.getRol().getNombre()) {
            case "ADMIN"      -> "redirect:/admin/usuarios";
            case "GERENTE"    -> "redirect:/gerente/funciones";
            case "TAQUILLERO" -> "redirect:/taquilla";
            case "CAJERO"     -> "redirect:/confiteria";
            case "VALIDADOR"  -> "redirect:/acceso";
            default           -> "redirect:/cartelera";
        };
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }

    @GetMapping("/registro")
    public String registro() {
        return "registro";
    }

    @PostMapping("/registro")                                  // EARS-05
    public String registrar(@RequestParam String nombre, @RequestParam String email,
                            @RequestParam String password, Model model) {
        String correo = email.trim().toLowerCase();
        model.addAttribute("nombre", nombre);
        model.addAttribute("email", email);
        if (nombre.isBlank() || correo.isBlank()) {
            model.addAttribute("error", "El nombre y el correo son obligatorios.");
            return "registro";
        }
        if (password.length() < 6) {
            model.addAttribute("error", "La contraseña debe tener al menos 6 caracteres.");
            return "registro";
        }
        if (usuarioRepo.existsByEmail(correo)) {
            model.addAttribute("error", "El correo electrónico ya se encuentra registrado.");
            return "registro";
        }
        Usuario u = new Usuario();
        u.setNombre(nombre.trim());
        u.setEmail(correo);
        u.setPassword(BCrypt.hashpw(password, BCrypt.gensalt()));
        u.setRol(rolRepo.findByNombre("CLIENTE").orElseThrow());
        usuarioRepo.save(u);
        return "redirect:/login?registrado";
    }
}
