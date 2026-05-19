package com.segurosbolivar.polizas.dto;

import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.TipoPoliza;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolizaResponse(
        Long id,
        String numero,
        TipoPoliza tipo,
        EstadoPoliza estado,
        BigDecimal canon,
        BigDecimal prima,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        int totalRiesgos
) {
}
