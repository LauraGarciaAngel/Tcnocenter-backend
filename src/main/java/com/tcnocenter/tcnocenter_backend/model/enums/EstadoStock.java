package com.tcnocenter.tcnocenter_backend.model.enums;

/**
 * Estado derivado del stock total de un producto.
 * Regla unificada: 0 = AGOTADO, 1..umbralBajo = STOCK_BAJO, > umbralBajo = EN_STOCK.
 */
public enum EstadoStock {
    EN_STOCK,
    STOCK_BAJO,
    AGOTADO;

    public static EstadoStock calcular(Long stockTotal, int umbralBajo) {
        if (stockTotal == null || stockTotal <= 0) {
            return AGOTADO;
        }
        if (stockTotal <= umbralBajo) {
            return STOCK_BAJO;
        }
        return EN_STOCK;
    }
}
