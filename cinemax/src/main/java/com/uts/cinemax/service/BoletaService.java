package com.uts.cinemax.service;

import com.uts.cinemax.model.*;
import com.uts.cinemax.repository.BoletaRepository;
import com.uts.cinemax.repository.FuncionRepository;
import com.uts.cinemax.repository.SillaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** TSK-18: venta de boletas (EARS-13, EARS-14) y validación (Fase 3, EARS-21). */
@Service
public class BoletaService {

    private final BoletaRepository boletaRepo;
    private final FuncionRepository funcionRepo;
    private final SillaRepository sillaRepo;

    public BoletaService(BoletaRepository boletaRepo, FuncionRepository funcionRepo,
                         SillaRepository sillaRepo) {
        this.boletaRepo = boletaRepo;
        this.funcionRepo = funcionRepo;
        this.sillaRepo = sillaRepo;
    }

    /**
     * Vende una boleta por silla en una sola transacción: si una silla falla,
     * no se guarda ninguna boleta de la compra (EARS-14).
     *
     * @param comprador cliente que compra en línea (null si vende la taquilla)
     * @param vendedor  taquillero que vende (null si compra el cliente)
     */
    @Transactional
    public List<Boleta> vender(Integer funcionId, List<Integer> sillaIds,
                               Usuario comprador, Usuario vendedor) {
        if (sillaIds == null || sillaIds.isEmpty()) {
            throw new IllegalStateException("Seleccione al menos una silla.");
        }
        Funcion funcion = funcionRepo.findById(funcionId)
                .orElseThrow(() -> new IllegalArgumentException("La función no existe."));
        if (funcion.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new IllegalStateException("La función ya empezó; elija otro horario.");
        }

        List<Boleta> boletas = new ArrayList<>();
        for (Integer sillaId : sillaIds) {
            Silla silla = sillaRepo.findById(sillaId)
                    .orElseThrow(() -> new IllegalArgumentException("La silla no existe."));
            if (!silla.getSala().getId().equals(funcion.getSala().getId())) {
                throw new IllegalStateException("La silla no pertenece a la sala de la función.");
            }
            if (boletaRepo.existsByFuncionIdAndSillaId(funcionId, sillaId)) {
                throw new IllegalStateException("La silla " + silla.getFila() + silla.getNumero()
                        + " ya no está disponible.");
            }
            Boleta b = new Boleta();
            b.setCodigo(generarCodigo());
            b.setFuncion(funcion);
            b.setSilla(silla);
            b.setUsuario(comprador);
            b.setVendedor(vendedor);
            b.setEstado(EstadoBoleta.PAGADA);
            boletas.add(boletaRepo.save(b));
        }
        return boletas;
    }

    /** Fase 3 (EARS-21): marca la boleta como usada si estaba PAGADA. */
    @Transactional
    public Boleta validar(String codigo) {
        Boleta b = boletaRepo.findByCodigo(codigo)
                .orElseThrow(() -> new IllegalArgumentException("La boleta no existe."));
        if (b.getEstado() == EstadoBoleta.USADA) {
            throw new IllegalStateException("La boleta ya fue utilizada.");
        }
        b.setEstado(EstadoBoleta.USADA);
        return b;
    }

    private String generarCodigo() {
        return "CMX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }
}
