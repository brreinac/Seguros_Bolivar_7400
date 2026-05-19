package com.segurosbolivar.polizas.service;

import com.segurosbolivar.polizas.dto.CoreEventoRequest;
import com.segurosbolivar.polizas.dto.CoreEventoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Slf4j
@Service
public class CoreMockService {

    public CoreEventoResponse enviarEvento(CoreEventoRequest request) {
        log.info("core_event_sent evento={} polizaId={}", request.evento(), request.polizaId());
        return new CoreEventoResponse("ENVIADO", request.evento(), request.polizaId(), OffsetDateTime.now());
    }
}
