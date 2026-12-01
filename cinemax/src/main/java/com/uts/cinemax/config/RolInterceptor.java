package com.uts.cinemax.config;

import com.uts.cinemax.model.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.List;
import java.util.Map;

/**
 * Control de acceso sin Spring Security (P-03, ADR-003).
 * EARS-01: sin sesión -> /login.  EARS-04: rol equivocado -> 403.
 */
@Component
public class RolInterceptor implements HandlerInterceptor {

    private static final Map<String, List<String>> PERMISOS = Map.of(
        "/admin",      List.of("ADMIN"),
        "/gerente",    List.of("GERENTE", "ADMIN"),
        "/taquilla",   List.of("TAQUILLERO"),
        "/confiteria", List.of("CAJERO"),
        "/acceso",     List.of("VALIDADOR"),
        "/cliente",    List.of("CLIENTE"));

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res,
                             Object handler) throws Exception {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        String ruta = req.getRequestURI().substring(req.getContextPath().length());
        String rol = usuario.getRol().getNombre();
        for (var permiso : PERMISOS.entrySet()) {
            String prefijo = permiso.getKey();
            boolean coincide = ruta.equals(prefijo) || ruta.startsWith(prefijo + "/");
            if (coincide && !permiso.getValue().contains(rol)) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN);
                return false;
            }
        }
        return true;
    }
}
