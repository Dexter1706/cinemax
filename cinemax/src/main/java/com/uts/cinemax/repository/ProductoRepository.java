package com.uts.cinemax.repository;

import com.uts.cinemax.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {
    List<Producto> findAllByOrderByNombreAsc();
}
