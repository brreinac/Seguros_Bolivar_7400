package com.segurosbolivar.polizas.service;

import com.segurosbolivar.polizas.dto.CrearRiesgoRequest;
import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.EstadoRiesgo;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.Riesgo;
import com.segurosbolivar.polizas.entity.TipoPoliza;
import com.segurosbolivar.polizas.entity.TipoRiesgo;
import com.segurosbolivar.polizas.exception.BusinessException;
import com.segurosbolivar.polizas.mapper.PolizaMapper;
import com.segurosbolivar.polizas.repository.PolizaRepository;
import com.segurosbolivar.polizas.repository.RiesgoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;

    @Mock
    private RiesgoRepository riesgoRepository;

    @Mock
    private CoreMockService coreMockService;

    private PolizaService polizaService;

    @BeforeEach
    void setUp() {
        polizaService = new PolizaService(
                polizaRepository,
                riesgoRepository,
                new PolizaMapper(),
                new PrimaCalculator(),
                coreMockService
        );
        ReflectionTestUtils.setField(polizaService, "ipcRate", new BigDecimal("0.0562"));
    }

    @Test
    void renovarDebeRechazarPolizaCancelada() {
        Poliza cancelada = poliza(TipoPoliza.COLECTIVA, EstadoPoliza.CANCELADA);
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(cancelada));

        assertThatThrownBy(() -> polizaService.renovar(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("No se puede renovar una poliza cancelada");
    }

    @Test
    void cancelarPolizaDebeCancelarTodosLosRiesgos() {
        Poliza poliza = poliza(TipoPoliza.COLECTIVA, EstadoPoliza.ACTIVA);
        poliza.agregarRiesgo(riesgo(TipoRiesgo.VIDA));
        poliza.agregarRiesgo(riesgo(TipoRiesgo.SALUD));

        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any(Poliza.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = polizaService.cancelar(1L);

        assertThat(response.estado()).isEqualTo(EstadoPoliza.CANCELADA);
        assertThat(poliza.getRiesgos()).allMatch(riesgo -> EstadoRiesgo.CANCELADO == riesgo.getEstado());
        verify(coreMockService).enviarEvento(any());
    }

    @Test
    void agregarRiesgoDebeRechazarPolizasIndividuales() {
        Poliza individual = poliza(TipoPoliza.INDIVIDUAL, EstadoPoliza.ACTIVA);
        individual.agregarRiesgo(riesgo(TipoRiesgo.AUTO));
        when(polizaRepository.findById(1L)).thenReturn(Optional.of(individual));

        CrearRiesgoRequest request = new CrearRiesgoRequest(
                TipoRiesgo.HOGAR,
                "Nuevo inmueble",
                new BigDecimal("25000000.00"),
                new BigDecimal("0.010000")
        );

        assertThatThrownBy(() -> polizaService.agregarRiesgo(1L, request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Solo las polizas colectivas permiten agregar riesgos");
    }

    @Test
    void renovarDebeIncrementarCanonConIpcYRecalcularPrima() {
        Poliza poliza = poliza(TipoPoliza.COLECTIVA, EstadoPoliza.ACTIVA);
        poliza.agregarRiesgo(riesgo(TipoRiesgo.VIDA));
        poliza.setPrima(new PrimaCalculator().calcularPrima(poliza));

        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(polizaRepository.save(any(Poliza.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = polizaService.renovar(1L);

        assertThat(response.estado()).isEqualTo(EstadoPoliza.RENOVADA);
        assertThat(response.canon()).isEqualByComparingTo("1056200.00");
        assertThat(response.prima()).isEqualByComparingTo("2056200.00");
        verify(coreMockService).enviarEvento(any());
    }

    private Poliza poliza(TipoPoliza tipo, EstadoPoliza estado) {
        return Poliza.builder()
                .id(1L)
                .numero("POL-TEST")
                .tipo(tipo)
                .estado(estado)
                .canon(new BigDecimal("1000000.00"))
                .prima(BigDecimal.ZERO)
                .fechaInicio(LocalDate.now())
                .fechaFin(LocalDate.now().plusYears(1))
                .build();
    }

    private Riesgo riesgo(TipoRiesgo tipo) {
        return Riesgo.builder()
                .id(10L)
                .tipo(tipo)
                .estado(EstadoRiesgo.ACTIVO)
                .descripcion("Riesgo de prueba")
                .valorAsegurado(new BigDecimal("50000000.00"))
                .tasaPrima(new BigDecimal("0.020000"))
                .build();
    }
}
