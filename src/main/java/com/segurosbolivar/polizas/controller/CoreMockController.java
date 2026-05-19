package com.segurosbolivar.polizas.controller;

import com.segurosbolivar.polizas.dto.CoreEventoRequest;
import com.segurosbolivar.polizas.dto.CoreEventoResponse;
import com.segurosbolivar.polizas.service.CoreMockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class CoreMockController {

    private final CoreMockService coreMockService;

    @PostMapping("/core-mock/evento")
    public ResponseEntity<CoreEventoResponse> registrarEvento(@Valid @RequestBody CoreEventoRequest request) {
        return ResponseEntity.ok(coreMockService.enviarEvento(request));
    }
}
