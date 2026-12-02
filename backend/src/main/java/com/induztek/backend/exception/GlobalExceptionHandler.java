package com.induztek.backend.exception;

import com.induztek.backend.model.dto.ErrorResponse;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Manejo centralizado de errores para todos los controllers.
 *
 * Convierte excepciones en respuestas JSON uniformes:
 *   { "error": "mensaje" }
 *   { "error": "Datos inválidos", "errores": { "campo": "mensaje" } }
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> manejarApi(ApiException ex) {
        return ResponseEntity
            .status(ex.getStatus())
            .body(ErrorResponse.builder().error(ex.getMessage()).build());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new LinkedHashMap<>();

        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errores.putIfAbsent(error.getField(), error.getDefaultMessage());
        }

        return ResponseEntity
            .badRequest()
            .body(
                ErrorResponse.builder()
                    .error("Datos inválidos")
                    .errores(errores)
                    .build()
            );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(DataIntegrityViolationException ex) {
        log.warn("Conflicto de integridad de datos", ex);
        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                ErrorResponse.builder()
                    .error("Conflicto al guardar los datos (valor duplicado o relación en uso)")
                    .build()
            );
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity
            .badRequest()
            .body(
                ErrorResponse.builder()
                    .error("El cuerpo JSON es inválido o tiene tipos de datos incorrectos")
                    .build()
            );
    }

    @ExceptionHandler({
        MissingServletRequestParameterException.class,
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ErrorResponse> manejarParametros(Exception ex) {
        return ResponseEntity
            .badRequest()
            .body(
                ErrorResponse.builder()
                    .error("Parámetro de la petición inválido o faltante")
                    .build()
            );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarGeneral(Exception ex) {
        log.error("Error no controlado", ex);
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ErrorResponse.builder().error("Error interno del servidor").build());
    }
}
