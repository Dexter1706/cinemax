package com.uts.cinemax.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/** TSK-25: reportes del gerente (HU-16, EARS-22). Fechas: desde 00:00 hasta el final del día "hasta". */
@Service
public class ReporteService {

    private final JdbcTemplate jdbc;

    public ReporteService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Boletas vendidas e ingresos de las funciones del periodo. */
    public Map<String, Object> resumenBoletas(LocalDate desde, LocalDate hasta) {
        return jdbc.queryForMap("""
            SELECT COUNT(b.id) AS boletas, COALESCE(SUM(f.precio), 0) AS ingresos
            FROM boleta b
            JOIN funcion f ON f.id = b.funcion_id
            WHERE f.fecha_hora >= ? AND f.fecha_hora < ?
            """, inicio(desde), fin(hasta));
    }

    /** Por función: boletas, ingresos y porcentaje de ocupación de la sala. */
    public List<Map<String, Object>> funciones(LocalDate desde, LocalDate hasta) {
        List<Map<String, Object>> filas = jdbc.queryForList("""
            SELECT p.titulo, s.nombre AS sala, f.fecha_hora, f.precio,
                   COUNT(b.id) AS vendidas,
                   COUNT(b.id) * f.precio AS ingresos,
                   (SELECT COUNT(*) FROM silla si WHERE si.sala_id = s.id) AS sillas,
                   COALESCE(ROUND(COUNT(b.id) * 100
                        / NULLIF((SELECT COUNT(*) FROM silla si WHERE si.sala_id = s.id), 0), 1), 0) AS ocupacion
            FROM funcion f
            JOIN pelicula p ON p.id = f.pelicula_id
            JOIN sala s ON s.id = f.sala_id
            LEFT JOIN boleta b ON b.funcion_id = f.id
            WHERE f.fecha_hora >= ? AND f.fecha_hora < ?
            GROUP BY f.id, p.titulo, s.id, s.nombre, f.fecha_hora, f.precio
            ORDER BY f.fecha_hora
            """, inicio(desde), fin(hasta));
        // Algunos drivers devuelven Timestamp: se convierte para #temporals en la vista.
        filas.forEach(fila -> {
            if (fila.get("fecha_hora") instanceof Timestamp t) {
                fila.put("fecha_hora", t.toLocalDateTime());
            }
        });
        return filas;
    }

    /** Número de ventas y total de confitería del periodo. */
    public Map<String, Object> resumenConfiteria(LocalDate desde, LocalDate hasta) {
        return jdbc.queryForMap("""
            SELECT COUNT(*) AS ventas, COALESCE(SUM(total), 0) AS total
            FROM venta_confiteria
            WHERE fecha >= ? AND fecha < ?
            """, inicio(desde), fin(hasta));
    }

    /** Los 5 productos más vendidos del periodo. */
    public List<Map<String, Object>> productosMasVendidos(LocalDate desde, LocalDate hasta) {
        return jdbc.queryForList("""
            SELECT p.nombre, SUM(d.cantidad) AS unidades, SUM(d.subtotal) AS total
            FROM detalle_venta d
            JOIN producto p ON p.id = d.producto_id
            JOIN venta_confiteria v ON v.id = d.venta_id
            WHERE v.fecha >= ? AND v.fecha < ?
            GROUP BY p.id, p.nombre
            ORDER BY unidades DESC
            LIMIT 5
            """, inicio(desde), fin(hasta));
    }

    private static LocalDateTime inicio(LocalDate d) {
        return d.atStartOfDay();
    }

    private static LocalDateTime fin(LocalDate d) {
        return d.plusDays(1).atStartOfDay();
    }
}
