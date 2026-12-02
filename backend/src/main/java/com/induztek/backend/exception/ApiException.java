package com.induztek.backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Excepción de negocio con código HTTP.
 *
 * Ejemplos:
 *   new ApiException(HttpStatus.NOT_FOUND, "Usuario 5 no existe")
 *   new ApiException(HttpStatus.CONFLICT, "Ya existe una empresa con ese nombre")
 *
 * GlobalExceptionHandler la transforma en { "error": "..." }.
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
