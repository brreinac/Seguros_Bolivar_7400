package com.segurosbolivar.polizas.controller;

import com.segurosbolivar.polizas.dto.RiesgoResponse;
import com.segurosbolivar.polizas.service.PolizaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class RiesgoController {

    private final PolizaService polizaService;

    @PostMapping("/riesgos/{id}/cancelar")
    public ResponseEntity<RiesgoResponse> cancelarRiesgo(@PathVariable Long id) {
        return ResponseEntity.ok(polizaService.cancelarRiesgo(id));
    }
}
