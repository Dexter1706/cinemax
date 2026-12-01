package com.uts.cinemax.repository;

import com.uts.cinemax.model.Pelicula;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PeliculaRepository extends JpaRepository<Pelicula, Integer> {
    List<Pelicula> findAllByOrderByTituloAsc();
}
