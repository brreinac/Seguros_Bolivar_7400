package com.segurosbolivar.polizas.exception;

public record FieldErrorResponse(
        String field,
        String message
) {
}
