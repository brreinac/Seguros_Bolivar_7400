package com.segurosbolivar.polizas.repository;

import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.TipoPoliza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface PolizaRepository extends JpaRepository<Poliza, Long>, JpaSpecificationExecutor<Poliza> {

    boolean existsByNumero(String numero);

    long countByIdAndTipo(Long id, TipoPoliza tipo);

    long countByIdAndEstado(Long id, EstadoPoliza estado);
}
