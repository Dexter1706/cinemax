package com.uts.cinemax.controller;

import com.uts.cinemax.model.Boleta;
import com.uts.cinemax.model.Silla;

import java.util.List;

/** Utilidades para dibujar el mapa de sillas (cliente, taquilla y administrador). */
final class MapaSillas {

    private MapaSillas() {
    }

    /** Número de columnas del mapa: la silla con el número más alto de la sala. */
    static int columnas(List<Silla> sillas) {
        return sillas.stream().mapToInt(Silla::getNumero).max().orElse(1);
    }

    /** Ids de las sillas ya vendidas en una función. */
    static List<Integer> ocupadas(List<Boleta> boletasDeLaFuncion) {
        return boletasDeLaFuncion.stream().map(b -> b.getSilla().getId()).toList();
    }
}
