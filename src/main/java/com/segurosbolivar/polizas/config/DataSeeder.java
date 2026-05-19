package com.segurosbolivar.polizas.config;

import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.EstadoRiesgo;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.Riesgo;
import com.segurosbolivar.polizas.entity.TipoPoliza;
import com.segurosbolivar.polizas.entity.TipoRiesgo;
import com.segurosbolivar.polizas.repository.PolizaRepository;
import com.segurosbolivar.polizas.service.PrimaCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DataSeeder {

    private final PrimaCalculator primaCalculator;

    @Bean
    CommandLineRunner seedData(PolizaRepository polizaRepository) {
        return args -> {
            if (polizaRepository.count() > 0) {
                return;
            }

            Poliza colectiva = Poliza.builder()
                    .numero("POL-COLECTIVA-001")
                    .tipo(TipoPoliza.COLECTIVA)
                    .estado(EstadoPoliza.ACTIVA)
                    .canon(new BigDecimal("1200000.00"))
                    .prima(BigDecimal.ZERO)
                    .fechaInicio(LocalDate.now().minusMonths(2))
                    .fechaFin(LocalDate.now().plusMonths(10))
                    .build();
            colectiva.agregarRiesgo(riesgo(TipoRiesgo.VIDA, "Grupo empleados administrativos", "75000000.00", "0.015000"));
            colectiva.agregarRiesgo(riesgo(TipoRiesgo.SALUD, "Cobertura familiar basica", "50000000.00", "0.012000"));
            colectiva.setPrima(primaCalculator.calcularPrima(colectiva));

            Poliza individual = Poliza.builder()
                    .numero("POL-INDIVIDUAL-001")
                    .tipo(TipoPoliza.INDIVIDUAL)
                    .estado(EstadoPoliza.ACTIVA)
                    .canon(new BigDecimal("650000.00"))
                    .prima(BigDecimal.ZERO)
                    .fechaInicio(LocalDate.now().minusMonths(1))
                    .fechaFin(LocalDate.now().plusMonths(11))
                    .build();
            individual.agregarRiesgo(riesgo(TipoRiesgo.AUTO, "Vehiculo particular asegurado", "42000000.00", "0.018000"));
            individual.setPrima(primaCalculator.calcularPrima(individual));

            polizaRepository.save(colectiva);
            polizaRepository.save(individual);
        };
    }

    private Riesgo riesgo(TipoRiesgo tipo, String descripcion, String valorAsegurado, String tasaPrima) {
        return Riesgo.builder()
                .tipo(tipo)
                .estado(EstadoRiesgo.ACTIVO)
                .descripcion(descripcion)
                .valorAsegurado(new BigDecimal(valorAsegurado))
                .tasaPrima(new BigDecimal(tasaPrima))
                .build();
    }
}
