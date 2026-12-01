package com.uts.cinemax.repository;

import com.uts.cinemax.model.Sala;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SalaRepository extends JpaRepository<Sala, Integer> {
    boolean existsByNombre(String nombre);
    List<Sala> findAllByOrderByIdAsc();
}
