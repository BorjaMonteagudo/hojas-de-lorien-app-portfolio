package com.borjamonteagudo.lorien.servidor.exception;

/**
 * Excepcion personalizada para devolver en caso de no existir un dato buscado
 */
public class RecursoNoEncontradoException extends RuntimeException {
    public RecursoNoEncontradoException(String message) {
        super(message);
    }
}
