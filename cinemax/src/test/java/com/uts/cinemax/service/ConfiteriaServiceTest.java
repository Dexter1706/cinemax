package com.uts.cinemax.service;

import com.uts.cinemax.model.Producto;
import com.uts.cinemax.model.Usuario;
import com.uts.cinemax.model.VentaConfiteria;
import com.uts.cinemax.repository.ProductoRepository;
import com.uts.cinemax.repository.VentaConfiteriaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de EARS-17 y EARS-18 sin base de datos. */
@ExtendWith(MockitoExtension.class)
class ConfiteriaServiceTest {

    @Mock ProductoRepository productoRepo;
    @Mock VentaConfiteriaRepository ventaRepo;
    @InjectMocks ConfiteriaService service;

    private Producto producto(int id, String nombre, String precio, int stock) {
        Producto p = new Producto();
        p.setId(id);
        p.setNombre(nombre);
        p.setPrecio(new BigDecimal(precio));
        p.setStock(stock);
        return p;
    }

    @Test
    void finalizarVentaCalculaTotalYDescuentaStock() {                 // EARS-17
        Producto combo = producto(6, "Combo pareja", "30000", 50);
        when(productoRepo.findById(6)).thenReturn(Optional.of(combo));
        when(ventaRepo.save(any(VentaConfiteria.class))).thenAnswer(inv -> inv.getArgument(0));

        VentaConfiteria venta = service.finalizarVenta(Map.of(6, 2), new Usuario());

        assertEquals(0, new BigDecimal("60000").compareTo(venta.getTotal()));
        assertEquals(48, combo.getStock());
        assertEquals(1, venta.getDetalles().size());
    }

    @Test
    void rechazaLaVentaCompletaSiUnProductoNoAlcanza() {                // EARS-18
        Producto combo = producto(6, "Combo pareja", "30000", 50);
        Producto choco = producto(10, "Chocolatina", "5000", 1);
        when(productoRepo.findById(6)).thenReturn(Optional.of(combo));
        when(productoRepo.findById(10)).thenReturn(Optional.of(choco));
        Map<Integer, Integer> carrito = new LinkedHashMap<>();
        carrito.put(6, 2);
        carrito.put(10, 3);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> service.finalizarVenta(carrito, new Usuario()));
        assertTrue(e.getMessage().contains("Chocolatina"));
        verify(ventaRepo, never()).save(any());
    }

    @Test
    void noFinalizaUnaVentaVacia() {
        assertThrows(IllegalStateException.class, () -> service.finalizarVenta(Map.of(), new Usuario()));
    }

    @Test
    void agregarStockSumaUnidades() {
        Producto p = producto(1, "Crispetas pequeñas", "9000", 5);
        when(productoRepo.findById(1)).thenReturn(Optional.of(p));

        service.agregarStock(1, 20);

        assertEquals(25, p.getStock());
    }
}
