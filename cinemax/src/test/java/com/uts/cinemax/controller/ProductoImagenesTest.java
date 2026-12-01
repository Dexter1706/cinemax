package com.uts.cinemax.controller;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProductoImagenesTest {

    @Test
    void eligeLaImagenSegunElNombre() {
        assertEquals("/img/productos/combo-pareja.svg", ProductoImagenes.imagen("Combo pareja"));
        assertEquals("/img/productos/combo-familiar.svg", ProductoImagenes.imagen("Combo familiar"));
        assertEquals("/img/productos/combo-ninos.svg", ProductoImagenes.imagen("Combo niños"));
        assertEquals("/img/productos/combo-clasico.svg", ProductoImagenes.imagen("Combo clásico"));
        assertEquals("/img/productos/crispetas.svg", ProductoImagenes.imagen("Crispetas grandes"));
        assertEquals("/img/productos/gaseosa.svg", ProductoImagenes.imagen("Gaseosa mediana"));
        assertEquals("/img/productos/agua.svg", ProductoImagenes.imagen("Agua en botella"));
        assertEquals("/img/productos/nachos.svg", ProductoImagenes.imagen("Nachos con queso"));
        assertEquals("/img/productos/chocolatina.svg", ProductoImagenes.imagen("Chocolatina"));
        assertEquals("/img/productos/generico.svg", ProductoImagenes.imagen("Perro caliente"));
    }
}
