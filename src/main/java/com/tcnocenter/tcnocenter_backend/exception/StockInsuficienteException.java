package com.tcnocenter.tcnocenter_backend.exception;

/**
 * Se lanza cuando la cantidad solicitada supera el stock disponible de una variante (HTTP 409).
 */
public class StockInsuficienteException extends RuntimeException {

    public StockInsuficienteException(String message) {
        super(message);
    }
}
