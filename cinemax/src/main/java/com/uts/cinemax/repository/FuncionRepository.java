package com.uts.cinemax.repository;

import com.uts.cinemax.model.Funcion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface FuncionRepository extends JpaRepository<Funcion, Integer> {
    boolean existsBySalaIdAndFechaHora(Integer salaId, LocalDateTime fechaHora);
    List<Funcion> findByFechaHoraBetweenOrderByFechaHora(LocalDateTime desde, LocalDateTime hasta);
    List<Funcion> findByFechaHoraGreaterThanEqualOrderByFechaHora(LocalDateTime desde);
}
