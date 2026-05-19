package com.segurosbolivar.polizas.mapper;

import com.segurosbolivar.polizas.dto.PolizaResponse;
import com.segurosbolivar.polizas.dto.RiesgoResponse;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.Riesgo;
import org.springframework.stereotype.Component;

@Component
public class PolizaMapper {

    public PolizaResponse toResponse(Poliza poliza) {
        return new PolizaResponse(
                poliza.getId(),
                poliza.getNumero(),
                poliza.getTipo(),
                poliza.getEstado(),
                poliza.getCanon(),
                poliza.getPrima(),
                poliza.getFechaInicio(),
                poliza.getFechaFin(),
                poliza.getRiesgos().size()
        );
    }

    public RiesgoResponse toResponse(Riesgo riesgo) {
        return new RiesgoResponse(
                riesgo.getId(),
                riesgo.getPoliza().getId(),
                riesgo.getTipo(),
                riesgo.getEstado(),
                riesgo.getDescripcion(),
                riesgo.getValorAsegurado(),
                riesgo.getTasaPrima()
        );
    }
}
