package com.uts.cinemax.repository;

import com.uts.cinemax.model.Boleta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BoletaRepository extends JpaRepository<Boleta, Integer> {
    Optional<Boleta> findByCodigo(String codigo);
    boolean existsByFuncionIdAndSillaId(Integer funcionId, Integer sillaId);
    List<Boleta> findByFuncionId(Integer funcionId);
    long countByFuncionId(Integer funcionId);
    List<Boleta> findByUsuarioIdOrderByFechaCompraDesc(Integer usuarioId);
}
