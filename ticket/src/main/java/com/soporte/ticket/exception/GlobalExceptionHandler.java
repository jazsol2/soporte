package com.soporte.ticket.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.http.converter.HttpMessageNotReadableException;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    // Manejar enums inválidos y JSON mal formado
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> handleInvalidFormat(HttpMessageNotReadableException ex) {
        Throwable cause = ex.getCause();
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.BAD_REQUEST.value());
        error.put("error", "Valor inválido");

        if (cause instanceof InvalidFormatException invalidEx) {
            String fieldName = invalidEx.getPath().isEmpty()
                    ? "campo desconocido"
                    : invalidEx.getPath().get(0).getFieldName();

            if (invalidEx.getTargetType().isEnum()) {
                Object[] valores = invalidEx.getTargetType().getEnumConstants();
                error.put("message", "El campo '" + fieldName +
                        "' tiene un valor no válido. Valores permitidos: " + java.util.Arrays.toString(valores));
            } else {
                error.put("message", "El campo '" + fieldName + "' tiene un valor no válido.");
            }
        } else {
            error.put("message", "El formato del JSON es inválido.");
        }

        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    // Manejar recursos no encontrados
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(RecursoNoEncontradoException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("error", "No encontrado");
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    // Otros errores internos
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneralError(Exception ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("status", HttpStatus.INTERNAL_SERVER_ERROR.value());
        error.put("error", "Error interno");
        error.put("message", ex.getMessage());
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    public static class RecursoNoEncontradoException extends RuntimeException {
        public RecursoNoEncontradoException(String mensaje) {
            super(mensaje);
        }
    }
}
