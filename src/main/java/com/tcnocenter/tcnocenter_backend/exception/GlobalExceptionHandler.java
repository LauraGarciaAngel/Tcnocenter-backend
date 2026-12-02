package com.tcnocenter.tcnocenter_backend.exception;

import com.tcnocenter.tcnocenter_backend.dto.response.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Centraliza el manejo de excepciones para devolver siempre un JSON consistente (ApiError).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ApiError> manejarNoEncontrado(
            RecursoNoEncontradoException ex, HttpServletRequest request) {
        return responder(HttpStatus.NOT_FOUND, "RECURSO_NO_ENCONTRADO", ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(StockInsuficienteException.class)
    public ResponseEntity<ApiError> manejarStockInsuficiente(
            StockInsuficienteException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "STOCK_INSUFICIENTE", ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ApiError> manejarReglaNegocio(
            ReglaNegocioException ex, HttpServletRequest request) {
        return responder(HttpStatus.UNPROCESSABLE_CONTENT, ex.getCode(), ex.getMessage(), request, List.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<ApiError.FieldDetail> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> new ApiError.FieldDetail(err.getField(), err.getDefaultMessage()))
                .toList();
        return responder(HttpStatus.BAD_REQUEST, "VALIDACION_FALLIDA",
                "Hay campos inválidos en la solicitud", request, detalles);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> manejarTipoInvalido(
            MethodArgumentTypeMismatchException ex, HttpServletRequest request) {
        String mensaje = "Valor inválido para el parámetro '" + ex.getName() + "'";
        return responder(HttpStatus.BAD_REQUEST, "PARAMETRO_INVALIDO", mensaje, request, List.of());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> manejarIntegridad(
            DataIntegrityViolationException ex, HttpServletRequest request) {
        return responder(HttpStatus.CONFLICT, "CONFLICTO_DATOS",
                "La operación viola una restricción de unicidad o integridad en la base de datos",
                request, List.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarErrorGenerico(
            Exception ex, HttpServletRequest request) {
        log.error("Error no controlado en {} {}", request.getMethod(), request.getRequestURI(), ex);
        return responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                "Ocurrió un error inesperado. Intenta de nuevo más tarde.", request, List.of());
    }

    private ResponseEntity<ApiError> responder(HttpStatus status, String code, String message,
                                               HttpServletRequest request,
                                               List<ApiError.FieldDetail> details) {
        ApiError body = new ApiError(
                OffsetDateTime.now(),
                status.value(),
                status.getReasonPhrase(),
                code,
                message,
                request.getRequestURI(),
                details
        );
        return ResponseEntity.status(status).body(body);
    }
}
