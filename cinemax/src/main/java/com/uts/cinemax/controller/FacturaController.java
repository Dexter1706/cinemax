package com.uts.cinemax.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * Muestra una factura en su propia pestaña, lista para imprimir.
 * Solo se ven las facturas guardadas en la sesión de quien hizo la venta,
 * así que un usuario no puede abrir las facturas de otro.
 * La ruta /factura no está en RolInterceptor.PERMISOS: basta con tener sesión.
 */
@Controller
public class FacturaController {

    @GetMapping("/factura/{numero}")
    public String ver(@PathVariable String numero, HttpSession session, Model model) {
        Factura factura = Factura.buscar(session, numero);
        if (factura == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        model.addAttribute("factura", factura);
        return "factura/ver";
    }
}
