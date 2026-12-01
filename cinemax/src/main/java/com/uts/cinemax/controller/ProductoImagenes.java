package com.uts.cinemax.controller;

import com.uts.cinemax.model.Producto;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Elige la ilustración de cada producto de confitería según su nombre.
 * Las imágenes están en static/img/productos/ y no requieren cambios en la base de datos.
 * Para usar fotos reales, reemplace el archivo correspondiente o cambie la ruta aquí.
 */
final class ProductoImagenes {

    private static final String CARPETA = "/img/productos/";

    private ProductoImagenes() {
    }

    /** Mapa productoId -> ruta de la imagen, para usar en las vistas. */
    static Map<Integer, String> de(List<Producto> productos) {
        Map<Integer, String> imagenes = new LinkedHashMap<>();
        for (Producto p : productos) {
            imagenes.put(p.getId(), imagen(p.getNombre()));
        }
        return imagenes;
    }

    static String imagen(String nombre) {
        String n = sinTildes(nombre == null ? "" : nombre.toLowerCase());
        String archivo;
        if (n.contains("combo")) {
            if (n.contains("pareja")) {
                archivo = "combo-pareja";
            } else if (n.contains("familiar")) {
                archivo = "combo-familiar";
            } else if (n.contains("nino") || n.contains("infantil")) {
                archivo = "combo-ninos";
            } else {
                archivo = "combo-clasico";
            }
        } else if (n.contains("crispeta") || n.contains("palomita")) {
            archivo = "crispetas";
        } else if (n.contains("gaseosa") || n.contains("refresco") || n.contains("soda")) {
            archivo = "gaseosa";
        } else if (n.contains("agua")) {
            archivo = "agua";
        } else if (n.contains("nacho")) {
            archivo = "nachos";
        } else if (n.contains("chocolat") || n.contains("dulce")) {
            archivo = "chocolatina";
        } else {
            archivo = "generico";
        }
        return CARPETA + archivo + ".svg";
    }

    private static String sinTildes(String texto) {
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
    }
}
