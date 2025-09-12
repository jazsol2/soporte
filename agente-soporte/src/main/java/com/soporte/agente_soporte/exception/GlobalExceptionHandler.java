package com.soporte.agente_soporte.exception;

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

    // Manejar enums inválidos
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
}

