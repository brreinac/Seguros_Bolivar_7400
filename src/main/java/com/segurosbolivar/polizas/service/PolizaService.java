package com.segurosbolivar.polizas.service;

import com.segurosbolivar.polizas.dto.CoreEventoRequest;
import com.segurosbolivar.polizas.dto.CrearRiesgoRequest;
import com.segurosbolivar.polizas.dto.PolizaResponse;
import com.segurosbolivar.polizas.dto.RiesgoResponse;
import com.segurosbolivar.polizas.entity.EstadoPoliza;
import com.segurosbolivar.polizas.entity.EstadoRiesgo;
import com.segurosbolivar.polizas.entity.Poliza;
import com.segurosbolivar.polizas.entity.Riesgo;
import com.segurosbolivar.polizas.entity.TipoPoliza;
import com.segurosbolivar.polizas.exception.BusinessException;
import com.segurosbolivar.polizas.exception.ResourceNotFoundException;
import com.segurosbolivar.polizas.mapper.PolizaMapper;
import com.segurosbolivar.polizas.repository.PolizaRepository;
import com.segurosbolivar.polizas.repository.RiesgoRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PolizaService {

    private final PolizaRepository polizaRepository;
    private final RiesgoRepository riesgoRepository;
    private final PolizaMapper mapper;
    private final PrimaCalculator primaCalculator;
    private final CoreMockService coreMockService;

    @Value("${app.business.ipc-rate}")
    private BigDecimal ipcRate;

    @Transactional(readOnly = true)
    public List<PolizaResponse> listar(TipoPoliza tipo, EstadoPoliza estado) {
        return polizaRepository.findAll(byFilters(tipo, estado))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RiesgoResponse> obtenerRiesgos(Long polizaId) {
        validarExistePoliza(polizaId);
        return riesgoRepository.findByPolizaId(polizaId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public PolizaResponse renovar(Long polizaId) {
        Poliza poliza = buscarPoliza(polizaId);
        if (EstadoPoliza.CANCELADA == poliza.getEstado()) {
            throw new BusinessException("POLICY_CANCELLED", "No se puede renovar una poliza cancelada", HttpStatus.CONFLICT);
        }

        BigDecimal nuevoCanon = poliza.getCanon()
                .multiply(BigDecimal.ONE.add(ipcRate))
                .setScale(2, RoundingMode.HALF_UP);

        poliza.setCanon(nuevoCanon);
        poliza.setPrima(primaCalculator.calcularPrima(poliza));
        poliza.setEstado(EstadoPoliza.RENOVADA);
        poliza.setFechaInicio(LocalDate.now());
        poliza.setFechaFin(LocalDate.now().plusYears(1));

        Poliza renovada = polizaRepository.save(poliza);
        notificarCore("RENOVACION_POLIZA", renovada.getId());
        log.info("policy_renewed polizaId={} canon={} prima={}", renovada.getId(), renovada.getCanon(), renovada.getPrima());
        return mapper.toResponse(renovada);
    }

    @Transactional
    public PolizaResponse cancelar(Long polizaId) {
        Poliza poliza = buscarPoliza(polizaId);
        poliza.setEstado(EstadoPoliza.CANCELADA);
        poliza.getRiesgos().forEach(riesgo -> riesgo.setEstado(EstadoRiesgo.CANCELADO));
        poliza.setPrima(primaCalculator.calcularPrima(poliza));

        Poliza cancelada = polizaRepository.save(poliza);
        notificarCore("CANCELACION_POLIZA", cancelada.getId());
        log.info("policy_cancelled polizaId={} riesgosCancelados={}", cancelada.getId(), cancelada.getRiesgos().size());
        return mapper.toResponse(cancelada);
    }

    @Transactional
    public RiesgoResponse agregarRiesgo(Long polizaId, CrearRiesgoRequest request) {
        Poliza poliza = buscarPoliza(polizaId);
        validarPolizaPermiteRiesgo(poliza);

        Riesgo riesgo = Riesgo.builder()
                .tipo(request.tipo())
                .estado(EstadoRiesgo.ACTIVO)
                .descripcion(request.descripcion())
                .valorAsegurado(request.valorAsegurado())
                .tasaPrima(request.tasaPrima())
                .build();

        poliza.agregarRiesgo(riesgo);
        poliza.setPrima(primaCalculator.calcularPrima(poliza));
        Poliza actualizada = polizaRepository.save(poliza);

        Riesgo creado = actualizada.getRiesgos().get(actualizada.getRiesgos().size() - 1);
        notificarCore("CREACION_RIESGO", actualizada.getId());
        log.info("risk_created riesgoId={} polizaId={} tipo={}", creado.getId(), actualizada.getId(), creado.getTipo());
        return mapper.toResponse(creado);
    }

    @Transactional
    public RiesgoResponse cancelarRiesgo(Long riesgoId) {
        Riesgo riesgo = riesgoRepository.findById(riesgoId)
                .orElseThrow(() -> new ResourceNotFoundException("Riesgo", riesgoId));

        riesgo.setEstado(EstadoRiesgo.CANCELADO);
        Poliza poliza = riesgo.getPoliza();
        poliza.setPrima(primaCalculator.calcularPrima(poliza));
        Riesgo cancelado = riesgoRepository.save(riesgo);

        notificarCore("CANCELACION_RIESGO", poliza.getId());
        log.info("risk_cancelled riesgoId={} polizaId={}", cancelado.getId(), poliza.getId());
        return mapper.toResponse(cancelado);
    }

    private void validarPolizaPermiteRiesgo(Poliza poliza) {
        if (EstadoPoliza.CANCELADA == poliza.getEstado()) {
            throw new BusinessException("POLICY_CANCELLED", "No se pueden agregar riesgos a una poliza cancelada", HttpStatus.CONFLICT);
        }

        if (TipoPoliza.COLECTIVA != poliza.getTipo()) {
            throw new BusinessException("POLICY_TYPE_NOT_ALLOWED", "Solo las polizas colectivas permiten agregar riesgos", HttpStatus.CONFLICT);
        }
    }

    private void validarExistePoliza(Long polizaId) {
        if (!polizaRepository.existsById(polizaId)) {
            throw new ResourceNotFoundException("Poliza", polizaId);
        }
    }

    private Poliza buscarPoliza(Long polizaId) {
        return polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Poliza", polizaId));
    }

    private void notificarCore(String evento, Long polizaId) {
        coreMockService.enviarEvento(new CoreEventoRequest(evento, polizaId));
    }

    private Specification<Poliza> byFilters(TipoPoliza tipo, EstadoPoliza estado) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (tipo != null) {
                predicates.add(criteriaBuilder.equal(root.get("tipo"), tipo));
            }
            if (estado != null) {
                predicates.add(criteriaBuilder.equal(root.get("estado"), estado));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }
}
