package com.puce.resourceloop.shared.error;

/** Regla de negocio incumplida (422). */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String mensaje) {
        super(mensaje);
    }
}
