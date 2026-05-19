package com.segurosbolivar.polizas.dto;

import java.time.OffsetDateTime;

public record CoreEventoResponse(
        String estado,
        String evento,
        Long polizaId,
        OffsetDateTime fechaRegistro
) {
}
