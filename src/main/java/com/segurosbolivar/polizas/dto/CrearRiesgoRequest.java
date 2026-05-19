package com.segurosbolivar.polizas.dto;

import com.segurosbolivar.polizas.entity.TipoRiesgo;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CrearRiesgoRequest(
        @NotNull(message = "El tipo de riesgo es obligatorio")
        TipoRiesgo tipo,

        @NotBlank(message = "La descripcion es obligatoria")
        @Size(max = 120, message = "La descripcion no puede superar 120 caracteres")
        String descripcion,

        @NotNull(message = "El valor asegurado es obligatorio")
        @DecimalMin(value = "1.00", message = "El valor asegurado debe ser mayor a cero")
        @Digits(integer = 17, fraction = 2, message = "El valor asegurado debe tener maximo 17 enteros y 2 decimales")
        BigDecimal valorAsegurado,

        @NotNull(message = "La tasa prima es obligatoria")
        @DecimalMin(value = "0.000001", message = "La tasa prima debe ser mayor a cero")
        @Digits(integer = 2, fraction = 6, message = "La tasa prima debe tener maximo 2 enteros y 6 decimales")
        BigDecimal tasaPrima
) {
}
