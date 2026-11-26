package com.valoragroup.presentacion.exception;

import java.time.LocalDateTime;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.security.authentication.DisabledException;

import com.valoragroup.aplicacion.RecursoNoEncontradoException;
import com.valoragroup.aplicacion.OperacionInvalidaException;
import com.valoragroup.aplicacion.ConfirmacionVinculacionRequeridaException;
import com.valoragroup.presentacion.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> manejarCredencialesInvalidas(HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("Correo o contraseña no validos.", LocalDateTime.now(), request.getRequestURI(), 401);
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarArgumentosInvalidos(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String mensaje = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .reduce((msg1, msg2) -> msg1 + ", " + msg2)
                .orElse("Argumentos invalidos");

        ErrorResponse error = new ErrorResponse(mensaje, LocalDateTime.now(), request.getRequestURI(), 400);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler (AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> manejarAccesoDenegado(AccessDeniedException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), LocalDateTime.now(), request.getRequestURI(), 403);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler (Exception.class)
    public ResponseEntity<ErrorResponse> manejarExcepcionGenerica(Exception ex, HttpServletRequest request) {
        log.error("Error inesperado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        ErrorResponse error = new ErrorResponse("Ocurrió un error inesperado", LocalDateTime.now(), request.getRequestURI(), 500);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    @ExceptionHandler (RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarRecursoNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), LocalDateTime.now(), request.getRequestURI(), 404);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler (DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarViolacionIntegridadDatos(HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("Ya existe un registro con estos datos.", LocalDateTime.now(), request.getRequestURI(), 409);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler (OperacionInvalidaException.class)
    public ResponseEntity<ErrorResponse> manejarOperacionInvalida(OperacionInvalidaException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), LocalDateTime.now(), request.getRequestURI(), 400);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler(ConfirmacionVinculacionRequeridaException.class)
    public ResponseEntity<ErrorResponse> manejarConfirmacionVinculacion(ConfirmacionVinculacionRequeridaException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), LocalDateTime.now(), request.getRequestURI(), 409, "CONFIRMACION_VINCULACION_REQUERIDA");
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    @ExceptionHandler (HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarHttpStatusNotReadable(HttpMessageNotReadableException ex, HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse(ex.getMessage(), LocalDateTime.now(), request.getRequestURI(), 400);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    @ExceptionHandler (DisabledException.class)
    public ResponseEntity<ErrorResponse> manejarCuentaDeshabilitada(HttpServletRequest request) {
        ErrorResponse error = new ErrorResponse("La cuenta para este usuario s encuentra inactiva o deshabilitada. Si se trata de un error, contacte a un administrador.", LocalDateTime.now(), request.getRequestURI(), 403);
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }
}
