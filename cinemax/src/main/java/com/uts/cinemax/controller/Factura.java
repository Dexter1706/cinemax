package com.uts.cinemax.controller;

import com.uts.cinemax.model.Boleta;
import com.uts.cinemax.model.Funcion;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.model.VentaConfiteria;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import jakarta.servlet.http.HttpSession;

/**
 * Datos de la factura que se muestra en forma de tiquete (fragments/factura.html).
 * Se arma en el controlador después de cada venta, se guarda en la sesión
 * y se abre en otra pestaña en /factura/{numero} (FacturaController).
 */
public record Factura(String tipo, String numero, String fecha, String atendio, String pago,
                      List<Linea> lineas, List<String> detalles, List<String> codigos,
                      BigDecimal total, BigDecimal recibido, BigDecimal cambio) implements Serializable {

    /** Una línea de la factura: cantidad, descripción, valor unitario y subtotal. */
    public record Linea(int cantidad, String descripcion, BigDecimal unitario, BigDecimal subtotal)
            implements Serializable {}

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Factura de una venta de confitería (cajero). */
    static Factura deConfiteria(VentaConfiteria venta, Usuario cajero, BigDecimal recibido) {
        List<Linea> lineas = venta.getDetalles().stream()
                .map(d -> new Linea(d.getCantidad(), d.getProducto().getNombre(),
                        d.getProducto().getPrecio(), d.getSubtotal()))
                .toList();
        return new Factura("CONFITERÍA", "C-" + relleno(venta.getId()), ahora(), cajero.getNombre(), "Efectivo",
                lineas, List.of(), List.of(), venta.getTotal(), recibido, recibido.subtract(venta.getTotal()));
    }

    /** Factura de una venta de boletas en taquilla o en línea. */
    static Factura deBoletas(List<Boleta> boletas, Usuario atendio, String pago, BigDecimal recibido) {
        Funcion f = boletas.get(0).getFuncion();
        BigDecimal total = f.getPrecio().multiply(BigDecimal.valueOf(boletas.size()));
        String sillas = String.join(", ", boletas.stream()
                .map(b -> b.getSilla().getFila() + b.getSilla().getNumero()).toList());
        List<Linea> lineas = List.of(new Linea(boletas.size(), "Boleta · " + f.getPelicula().getTitulo(),
                f.getPrecio(), total));
        List<String> detalles = List.of(
                "Sala: " + f.getSala().getNombre(),
                "Función: " + f.getFechaHora().format(FECHA),
                "Sillas: " + sillas);
        List<String> codigos = boletas.stream()
                .map(b -> b.getSilla().getFila() + b.getSilla().getNumero() + " · " + b.getCodigo())
                .toList();
        BigDecimal pagado = (recibido != null) ? recibido : total;
        return new Factura("BOLETERÍA", "B-" + relleno(boletas.get(0).getId()), ahora(), atendio.getNombre(), pago,
                lineas, detalles, codigos, total, pagado, pagado.subtract(total));
    }

    private static String ahora() {
        return LocalDateTime.now().format(FECHA);
    }

    private static String relleno(Integer id) {
        return String.format("%06d", id == null ? 0 : id);
    }

    /** Nombre del atributo de sesión con las últimas facturas del usuario. */
    static final String SESION = "facturas";
    private static final int MAXIMO = 20;

    /** Guarda la factura en la sesión (solo las últimas 20) y devuelve su número. */
    @SuppressWarnings("unchecked")
    static String guardar(HttpSession session, Factura factura) {
        Map<String, Factura> facturas = (Map<String, Factura>) session.getAttribute(SESION);
        if (facturas == null) {
            facturas = new LinkedHashMap<>();
        }
        facturas.put(factura.numero(), factura);
        while (facturas.size() > MAXIMO) {
            facturas.remove(facturas.keySet().iterator().next());
        }
        session.setAttribute(SESION, facturas);
        return factura.numero();
    }

    /** Busca una factura de esta sesión; null si no existe. */
    @SuppressWarnings("unchecked")
    static Factura buscar(HttpSession session, String numero) {
        Map<String, Factura> facturas = (Map<String, Factura>) session.getAttribute(SESION);
        return facturas == null ? null : facturas.get(numero);
    }
}
