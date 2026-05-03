package com.shashanktrading.web;

import com.shashanktrading.broker.BrokerException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BrokerException.class)
    public ResponseEntity<Map<String, Object>> broker(BrokerException ex) {
        HttpStatus status =
                switch (ex.getCode()) {
                    case "NOT_FOUND" -> HttpStatus.NOT_FOUND;
                    case "UNAUTHORIZED", "TOKEN_MISSING" -> HttpStatus.UNAUTHORIZED;
                    default -> HttpStatus.BAD_REQUEST;
                };
        return ResponseEntity.status(status).body(Map.of("code", ex.getCode(), "message", ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException ex) {
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(Map.of("code", "VALIDATION", "message", msg));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> illegalArg(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("code", "INVALID_ARGUMENT", "message", ex.getMessage()));
    }
}
