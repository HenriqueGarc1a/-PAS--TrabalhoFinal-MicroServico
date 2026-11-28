package com.pucrs.pastfmicro.demo.infrastructure.adapter.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.pucrs.pastfmicro.demo.aplication.exception.LocalidadeNotFoundException;

@RestControllerAdvice
public class LocalidadeExceptionHandler {

    @ExceptionHandler(LocalidadeNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleLocalidadeNotFound(
            LocalidadeNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", exception.getMessage()));
    }
}
