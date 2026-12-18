package com.borjamonteagudo.lorien.servidor.exception;

/**
 * Excepcion personalizada para devolver en casa de usuario no autorizado (401)
 */
public class NoAutorizadoException extends RuntimeException {
    public NoAutorizadoException(String message) {
        super(message);
    }
}
