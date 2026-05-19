package com.segurosbolivar.polizas.dto;

import com.segurosbolivar.polizas.entity.EstadoRiesgo;
import com.segurosbolivar.polizas.entity.TipoRiesgo;

import java.math.BigDecimal;

public record RiesgoResponse(
        Long id,
        Long polizaId,
        TipoRiesgo tipo,
        EstadoRiesgo estado,
        String descripcion,
        BigDecimal valorAsegurado,
        BigDecimal tasaPrima
) {
}
