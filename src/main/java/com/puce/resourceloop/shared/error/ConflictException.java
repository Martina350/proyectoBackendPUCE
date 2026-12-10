package com.puce.resourceloop.shared.error;

/** Conflicto con el estado actual (409). */
public class ConflictException extends RuntimeException {

    public ConflictException(String mensaje) {
        super(mensaje);
    }
}
