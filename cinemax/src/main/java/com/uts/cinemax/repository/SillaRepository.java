package com.uts.cinemax.repository;

import com.uts.cinemax.model.Silla;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SillaRepository extends JpaRepository<Silla, Integer> {
    List<Silla> findBySalaIdOrderByFilaAscNumeroAsc(Integer salaId);
    long countBySalaId(Integer salaId);
}
