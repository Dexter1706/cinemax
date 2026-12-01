package com.uts.cinemax.service;

import com.uts.cinemax.model.DetalleVenta;
import com.uts.cinemax.model.Producto;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.model.VentaConfiteria;
import com.uts.cinemax.repository.ProductoRepository;
import com.uts.cinemax.repository.VentaConfiteriaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/** TSK-22: venta de confitería con control de inventario (HU-13, EARS-17, EARS-18). */
@Service
public class ConfiteriaService {

    private final ProductoRepository productoRepo;
    private final VentaConfiteriaRepository ventaRepo;

    public ConfiteriaService(ProductoRepository productoRepo, VentaConfiteriaRepository ventaRepo) {
        this.productoRepo = productoRepo;
        this.ventaRepo = ventaRepo;
    }

    /** Total del carrito (productoId -> cantidad) con los precios actuales. */
    @Transactional(readOnly = true)
    public BigDecimal calcularTotal(Map<Integer, Integer> carrito) {
        BigDecimal total = BigDecimal.ZERO;
        for (var item : carrito.entrySet()) {
            Producto p = productoRepo.findById(item.getKey()).orElseThrow();
            total = total.add(p.getPrecio().multiply(BigDecimal.valueOf(item.getValue())));
        }
        return total;
    }

    /**
     * Guarda la venta y sus detalles y descuenta el stock en una sola transacción.
     * Si un producto no alcanza, se rechaza la venta completa (EARS-18).
     */
    @Transactional
    public VentaConfiteria finalizarVenta(Map<Integer, Integer> carrito, Usuario cajero) {
        if (carrito == null || carrito.isEmpty()) {
            throw new IllegalStateException("La venta no tiene productos.");
        }
        VentaConfiteria venta = new VentaConfiteria();
        venta.setCajero(cajero);
        BigDecimal total = BigDecimal.ZERO;

        for (var item : carrito.entrySet()) {
            Producto p = productoRepo.findById(item.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
            int cantidad = item.getValue();
            if (cantidad <= 0) {
                throw new IllegalStateException("La cantidad de " + p.getNombre() + " debe ser mayor que 0.");
            }
            if (p.getStock() < cantidad) {
                throw new IllegalStateException("No hay stock suficiente de " + p.getNombre()
                        + " (quedan " + p.getStock() + ").");
            }
            p.setStock(p.getStock() - cantidad);            // RN-08: nunca negativo

            BigDecimal subtotal = p.getPrecio().multiply(BigDecimal.valueOf(cantidad));
            DetalleVenta d = new DetalleVenta();
            d.setVenta(venta);
            d.setProducto(p);
            d.setCantidad(cantidad);
            d.setSubtotal(subtotal);
            venta.getDetalles().add(d);
            total = total.add(subtotal);
        }
        venta.setTotal(total);
        return ventaRepo.save(venta);   // cascade = ALL guarda también los detalles
    }

    /** Suma unidades al inventario de un producto (reposición). */
    @Transactional
    public Producto agregarStock(Integer productoId, int unidades) {
        if (unidades <= 0) {
            throw new IllegalStateException("Las unidades deben ser mayores que 0.");
        }
        Producto p = productoRepo.findById(productoId)
                .orElseThrow(() -> new IllegalArgumentException("El producto no existe."));
        p.setStock(p.getStock() + unidades);
        return p;
    }
}
