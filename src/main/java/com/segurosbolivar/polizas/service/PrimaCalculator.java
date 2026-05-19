package com.segurosbolivar.polizas.service;

import com.segurosbolivar.polizas.entity.EstadoRiesgo;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.Riesgo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class PrimaCalculator {

    public BigDecimal calcularPrima(Poliza poliza) {
        BigDecimal primaRiesgos = poliza.getRiesgos()
                .stream()
                .filter(riesgo -> EstadoRiesgo.ACTIVO == riesgo.getEstado())
                .map(this::calcularPrimaRiesgo)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return poliza.getCanon()
                .add(primaRiesgos)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularPrimaRiesgo(Riesgo riesgo) {
        return riesgo.getValorAsegurado().multiply(riesgo.getTasaPrima());
    }
}
