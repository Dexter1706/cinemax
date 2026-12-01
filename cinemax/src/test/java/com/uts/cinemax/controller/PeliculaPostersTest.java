package com.uts.cinemax.controller;

import com.uts.cinemax.model.Pelicula;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PeliculaPostersTest {

    private Pelicula pelicula(String titulo, String genero, String posterUrl) {
        Pelicula p = new Pelicula();
        p.setTitulo(titulo);
        p.setGenero(genero);
        p.setPosterUrl(posterUrl);
        return p;
    }

    @Test
    void usaElPosterPropioDeLasPeliculasDeLaCartelera() {
        assertEquals("/img/peliculas/el-ultimo-vuelo.svg",
                PeliculaPosters.poster(pelicula("El último vuelo", "Acción", "/img/vuelo.jpg")));
        assertEquals("/img/peliculas/codigo-rojo.svg",
                PeliculaPosters.poster(pelicula("Código rojo", "Suspenso", null)));
    }

    @Test
    void usaElPosterDelGeneroParaPeliculasNuevas() {
        assertEquals("/img/peliculas/genero-terror.svg",
                PeliculaPosters.poster(pelicula("Noche eterna", "Terror", null)));
        assertEquals("/img/peliculas/genero-ciencia-ficcion.svg",
                PeliculaPosters.poster(pelicula("Más allá", "Ciencia ficción", null)));
        assertEquals("/img/peliculas/genero-generico.svg",
                PeliculaPosters.poster(pelicula("Documental X", "Documental", null)));
    }

    @Test
    void respetaUnaUrlRealDePoster() {
        assertEquals("https://ejemplo.com/poster.jpg",
                PeliculaPosters.poster(pelicula("Otra", "Drama", "https://ejemplo.com/poster.jpg")));
    }
}
