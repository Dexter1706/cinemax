package com.uts.cinemax.config;

import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.repository.RolRepository;
import com.uts.cinemax.repository.UsuarioRepository;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * TSK-08: crea un usuario de prueba por rol (contraseña cine123 cifrada con BCrypt)
 * la primera vez que arranca la aplicación.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepo;
    private final RolRepository rolRepo;

    public DataInitializer(UsuarioRepository usuarioRepo, RolRepository rolRepo) {
        this.usuarioRepo = usuarioRepo;
        this.rolRepo = rolRepo;
    }

    @Override
    public void run(String... args) {
        if (usuarioRepo.count() > 0) {
            return;
        }
        crear("Ana Admin",        "admin@cinemax.com",     "ADMIN");
        crear("Germán Gerente",   "gerente@cinemax.com",   "GERENTE");
        crear("Tatiana Taquilla", "taquilla@cinemax.com",  "TAQUILLERO");
        crear("Carlos Cajero",    "cajero@cinemax.com",    "CAJERO");
        crear("Valeria Acceso",   "validador@cinemax.com", "VALIDADOR");
        crear("Camilo Cliente",   "cliente@cinemax.com",   "CLIENTE");
    }

    private void crear(String nombre, String email, String rol) {
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setEmail(email);
        u.setPassword(BCrypt.hashpw("cine123", BCrypt.gensalt()));
        u.setRol(rolRepo.findByNombre(rol)
                .orElseThrow(() -> new IllegalStateException(
                        "Falta el rol " + rol + ": ejecute primero sql/02_DML_cinemax.sql")));
        usuarioRepo.save(u);
    }
}
