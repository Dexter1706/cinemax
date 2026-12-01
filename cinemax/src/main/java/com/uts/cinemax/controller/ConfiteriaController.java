package com.uts.cinemax.controller;

import com.uts.cinemax.model.Producto;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.model.VentaConfiteria;
import com.uts.cinemax.repository.ProductoRepository;
import com.uts.cinemax.service.ConfiteriaService;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** TSK-22 y TSK-23: venta de confitería e inventario (HU-13, HU-14, EARS-17 a EARS-19). */
@Controller
@RequestMapping("/confiteria")
public class ConfiteriaController {

    private static final String CARRITO = "carrito";

    /** Una línea del carrito para mostrar en la vista. */
    public record LineaCarrito(Producto producto, int cantidad, BigDecimal subtotal) {}

    private final ProductoRepository productoRepo;
    private final ConfiteriaService confiteriaService;

    public ConfiteriaController(ProductoRepository productoRepo, ConfiteriaService confiteriaService) {
        this.productoRepo = productoRepo;
        this.confiteriaService = confiteriaService;
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, Integer> carrito(HttpSession session) {
        Map<Integer, Integer> c = (Map<Integer, Integer>) session.getAttribute(CARRITO);
        if (c == null) {
            c = new LinkedHashMap<>();
            session.setAttribute(CARRITO, c);
        }
        return c;
    }

    @GetMapping
    public String venta(HttpSession session, Model model) {
        Map<Integer, Integer> carrito = carrito(session);
        List<LineaCarrito> lineas = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (var item : carrito.entrySet()) {
            Producto p = productoRepo.findById(item.getKey()).orElse(null);
            if (p == null) {
                continue;
            }
            BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(item.getValue()));
            lineas.add(new LineaCarrito(p, item.getValue(), subtotal));
            total = total.add(subtotal);
        }
        List<Producto> productos = productoRepo.findAllByOrderByNombreAsc();
        model.addAttribute("productos", productos);
        model.addAttribute("imagenes", ProductoImagenes.de(productos));
        model.addAttribute("lineas", lineas);
        model.addAttribute("totalCarrito", total);
        return "confiteria/venta";
    }

    @PostMapping("/agregar")                                   // paso 2 del SSD 10
    public String agregar(@RequestParam Integer productoId,
                          @RequestParam(defaultValue = "1") int cantidad,
                          HttpSession session, RedirectAttributes ra) {
        Producto p = productoRepo.findById(productoId).orElse(null);
        if (p == null || cantidad <= 0) {
            ra.addFlashAttribute("error", "Producto o cantidad no válidos.");
            return "redirect:/confiteria";
        }
        Map<Integer, Integer> carrito = carrito(session);
        int nueva = carrito.getOrDefault(productoId, 0) + cantidad;
        if (nueva > p.getStock()) {
            ra.addFlashAttribute("error", "No hay stock suficiente de " + p.getNombre()
                    + " (quedan " + p.getStock() + ").");
            return "redirect:/confiteria";
        }
        carrito.put(productoId, nueva);
        session.setAttribute(CARRITO, carrito);
        return "redirect:/confiteria";
    }

    @PostMapping("/quitar")
    public String quitar(@RequestParam Integer productoId, HttpSession session) {
        Map<Integer, Integer> carrito = carrito(session);
        carrito.remove(productoId);
        session.setAttribute(CARRITO, carrito);
        return "redirect:/confiteria";
    }

    @PostMapping("/vaciar")
    public String vaciar(HttpSession session) {
        session.removeAttribute(CARRITO);
        return "redirect:/confiteria";
    }

    @PostMapping("/finalizar")                                 // EARS-17 y EARS-18
    public String finalizar(@RequestParam(required = false) BigDecimal valorRecibido,
                            HttpSession session, RedirectAttributes ra) {
        Map<Integer, Integer> carrito = carrito(session);
        if (carrito.isEmpty()) {
            ra.addFlashAttribute("error", "La venta no tiene productos.");
            return "redirect:/confiteria";
        }
        BigDecimal total = confiteriaService.calcularTotal(carrito);
        if (valorRecibido == null || valorRecibido.compareTo(total) < 0) {
            ra.addFlashAttribute("error", "El valor recibido no cubre el total.");
            return "redirect:/confiteria";
        }
        Usuario cajero = (Usuario) session.getAttribute("usuario");
        try {
            VentaConfiteria venta = confiteriaService.finalizarVenta(carrito, cajero);
            List<String> recibo = venta.getDetalles().stream()
                    .map(d -> d.getCantidad() + " × " + d.getProducto().getNombre())
                    .toList();
            session.removeAttribute(CARRITO);
            ra.addFlashAttribute("recibo", recibo);
            ra.addFlashAttribute("reciboTotal", venta.getTotal());
            ra.addFlashAttribute("reciboCambio", valorRecibido.subtract(venta.getTotal()));
            ra.addFlashAttribute("ok", "Venta #" + venta.getId() + " registrada.");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage() + " La venta no se registró.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error", "El inventario cambió mientras se vendía. Intente de nuevo.");
        }
        return "redirect:/confiteria";
    }

    @GetMapping("/productos")                                  // EARS-19
    public String inventario(Model model) {
        List<Producto> productos = productoRepo.findAllByOrderByNombreAsc();
        model.addAttribute("productos", productos);
        model.addAttribute("imagenes", ProductoImagenes.de(productos));
        return "confiteria/productos";
    }

    @PostMapping("/productos/{id}/stock")
    public String agregarStock(@PathVariable Integer id, @RequestParam int unidades, RedirectAttributes ra) {
        try {
            Producto p = confiteriaService.agregarStock(id, unidades);
            ra.addFlashAttribute("ok", "Se agregaron " + unidades + " unidades de " + p.getNombre() + ".");
        } catch (IllegalStateException | IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/confiteria/productos";
    }
}
