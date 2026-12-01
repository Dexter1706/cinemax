package com.uts.cinemax.service;

import com.uts.cinemax.model.*;
import com.uts.cinemax.repository.BoletaRepository;
import com.uts.cinemax.repository.FuncionRepository;
import com.uts.cinemax.repository.SillaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Pruebas de EARS-13 y EARS-14 sin base de datos. */
@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock BoletaRepository boletaRepo;
    @Mock FuncionRepository funcionRepo;
    @Mock SillaRepository sillaRepo;
    @InjectMocks BoletaService service;

    private Funcion funcion;
    private Silla silla;

    @BeforeEach
    void preparar() {
        Sala sala = new Sala();
        sala.setId(1);
        funcion = new Funcion();
        funcion.setId(2);
        funcion.setSala(sala);
        funcion.setPrecio(new BigDecimal("16000"));
        funcion.setFechaHora(LocalDateTime.now().plusDays(1));
        silla = new Silla();
        silla.setId(5);
        silla.setFila("E");
        silla.setNumero(5);
        silla.setSala(sala);
    }

    @Test
    void creaUnaBoletaPagadaConCodigoUnico() {                        // EARS-13
        when(funcionRepo.findById(2)).thenReturn(Optional.of(funcion));
        when(sillaRepo.findById(5)).thenReturn(Optional.of(silla));
        when(boletaRepo.existsByFuncionIdAndSillaId(2, 5)).thenReturn(false);
        when(boletaRepo.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Boleta> boletas = service.vender(2, List.of(5), new Usuario(), null);

        assertEquals(1, boletas.size());
        assertEquals(EstadoBoleta.PAGADA, boletas.get(0).getEstado());
        assertTrue(boletas.get(0).getCodigo().matches("CMX-[0-9A-F]{8}"));
    }

    @Test
    void noVendeUnaSillaYaVendida() {                                  // EARS-14
        when(funcionRepo.findById(2)).thenReturn(Optional.of(funcion));
        when(sillaRepo.findById(5)).thenReturn(Optional.of(silla));
        when(boletaRepo.existsByFuncionIdAndSillaId(2, 5)).thenReturn(true);

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> service.vender(2, List.of(5), new Usuario(), null));
        assertTrue(e.getMessage().contains("E5"));
        verify(boletaRepo, never()).save(any());
    }

    @Test
    void noVendeSinSillas() {
        assertThrows(IllegalStateException.class, () -> service.vender(2, List.of(), new Usuario(), null));
    }

    @Test
    void validarMarcaLaBoletaComoUsada() {                             // EARS-21
        Boleta b = new Boleta();
        b.setEstado(EstadoBoleta.PAGADA);
        when(boletaRepo.findByCodigo("CMX-1A2B3C4D")).thenReturn(Optional.of(b));

        service.validar("CMX-1A2B3C4D");

        assertEquals(EstadoBoleta.USADA, b.getEstado());
    }

    @Test
    void noValidaDosVecesLaMismaBoleta() {                             // EARS-21
        Boleta b = new Boleta();
        b.setEstado(EstadoBoleta.USADA);
        when(boletaRepo.findByCodigo("CMX-1A2B3C4D")).thenReturn(Optional.of(b));

        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> service.validar("CMX-1A2B3C4D"));
        assertEquals("La boleta ya fue utilizada.", e.getMessage());
    }

    @Test
    void rechazaUnCodigoInexistente() {                                // EARS-21
        when(boletaRepo.findByCodigo("CMX-NOEXISTE")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.validar("CMX-NOEXISTE"));
    }

    @Test
    void noVendeUnaFuncionQueYaEmpezo() {
        funcion.setFechaHora(LocalDateTime.now().minusMinutes(5));
        when(funcionRepo.findById(2)).thenReturn(Optional.of(funcion));

        assertThrows(IllegalStateException.class, () -> service.vender(2, List.of(5), new Usuario(), null));
    }
}
