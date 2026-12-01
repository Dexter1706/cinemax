package com.uts.cinemax.controller;

import com.uts.cinemax.model.Pelicula;

import java.text.Normalizer;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Elige el póster de cada película:
 * 1. la URL real (http/https) si el gerente la registró;
 * 2. el póster ilustrado propio si existe para ese título (static/img/peliculas/<titulo>.svg);
 * 3. si no, un póster según el género (static/img/peliculas/genero-<genero>.svg).
 */
final class PeliculaPosters {

    private static final String CARPETA = "/img/peliculas/";

    /** Títulos que tienen póster ilustrado propio. */
    private static final Set<String> PROPIOS = Set.of(
            "el-ultimo-vuelo", "risas-en-familia", "la-casa-del-silencio", "mundo-animal", "codigo-rojo");

    private PeliculaPosters() {
    }

    /** Mapa peliculaId -> ruta del póster, para usar en las vistas. */
    static Map<Integer, String> de(List<Pelicula> peliculas) {
        Map<Integer, String> posters = new LinkedHashMap<>();
        for (Pelicula p : peliculas) {
            posters.put(p.getId(), poster(p));
        }
        return posters;
    }

    static String poster(Pelicula p) {
        if (esUrlReal(p.getPosterUrl())) {
            return p.getPosterUrl();
        }
        String slug = slug(p.getTitulo());
        if (PROPIOS.contains(slug)) {
            return CARPETA + slug + ".svg";
        }
        return CARPETA + "genero-" + genero(p.getGenero()) + ".svg";
    }

    static boolean esUrlReal(String url) {
        return url != null && (url.startsWith("http://") || url.startsWith("https://"));
    }

    private static String genero(String genero) {
        String g = slug(genero);
        if (g.contains("accion") || g.contains("aventura")) return "accion";
        if (g.contains("comedia")) return "comedia";
        if (g.contains("terror") || g.contains("horror")) return "terror";
        if (g.contains("anima") || g.contains("infantil") || g.contains("familiar")) return "animacion";
        if (g.contains("suspenso") || g.contains("thriller") || g.contains("misterio") || g.contains("policia")) return "suspenso";
        if (g.contains("drama")) return "drama";
        if (g.contains("ciencia") || g.contains("ficcion") || g.contains("fantasia")) return "ciencia-ficcion";
        if (g.contains("romance") || g.contains("romant")) return "romance";
        return "generico";
    }

    /** "El último vuelo" -> "el-ultimo-vuelo". */
    static String slug(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinTildes.replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
