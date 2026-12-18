package com.borjamonteagudo.lorien.servidor.exception;

/**
 * Error cuando el servicio externo de google no responde
 */
public class ServicioExternoException extends RuntimeException {
    public ServicioExternoException(String message) {
        super(message);
    }
}
