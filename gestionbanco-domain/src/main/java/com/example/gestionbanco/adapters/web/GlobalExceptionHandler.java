package com.example.gestionbanco.adapters.web;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.example.gestionbanco.domain.exceptions.BusinessException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Map<String, Object>> handleBusiness(BusinessException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", "business_error");
        body.put("message", ex.getMessage());
        // Devuelve 409 Conflict para violaciones de unicidad/colisiones identificadas
        String msg = ex.getMessage() != null ? ex.getMessage() : "";
        if (msg.contains("Ya existe") || msg.contains("ya existe") || msg.contains("No se pudo generar")) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
