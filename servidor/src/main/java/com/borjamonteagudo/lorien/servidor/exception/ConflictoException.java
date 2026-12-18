package com.borjamonteagudo.lorien.servidor.exception;

/**
 * Excepcion personalizada para devolver en caso de conflicto (409)
 */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String message) {
        super(message);
    }
}
