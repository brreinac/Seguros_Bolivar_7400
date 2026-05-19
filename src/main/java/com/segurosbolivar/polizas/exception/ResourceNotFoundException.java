package com.segurosbolivar.polizas.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resource, Long id) {
        super("RESOURCE_NOT_FOUND", resource + " no encontrado con id " + id, HttpStatus.NOT_FOUND);
    }
}
