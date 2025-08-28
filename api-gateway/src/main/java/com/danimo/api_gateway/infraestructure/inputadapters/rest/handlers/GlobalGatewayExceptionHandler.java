package com.danimo.api_gateway.infraestructure.inputadapters.rest.handlers;

import com.danimo.api_gateway.infraestructure.shared.exceptions.GatewayException;
import com.danimo.api_gateway.infraestructure.shared.exceptions.TokenExpiredException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(-1)
public class GlobalGatewayExceptionHandler {

    @ExceptionHandler(GatewayException.class)
    public ResponseEntity<?> handleGatewayException(GatewayException ex) {
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ErrorResponseDTO("Error en el gateway", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleAny(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponseDTO("Error inesperado", ex.getMessage()));
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<?> handleTokenExpiredException(TokenExpiredException ex) {
        return ResponseEntity.status(419)
                .body(new ErrorResponseDTO(String.valueOf(419), ex.getMessage()));
    }

    public record ErrorResponseDTO(String error, String detail) {}
}
