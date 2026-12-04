package com.tcnocenter.tcnocenter_backend.exception;

/**
 * Se lanza cuando se incumple una regla de negocio del dominio (HTTP 422).
 */
public class ReglaNegocioException extends RuntimeException {

    private final String code;

    public ReglaNegocioException(String message) {
        this("REGLA_NEGOCIO", message);
    }

    public ReglaNegocioException(String code, String message) {
        super(message);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
