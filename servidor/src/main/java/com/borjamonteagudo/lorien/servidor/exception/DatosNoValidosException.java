package com.borjamonteagudo.lorien.servidor.exception;

/**
 * Excepcion personalizada se lanza cuando los datos recibidos no son válidos y no se puede comprobar
 *  * con anotaciones porque la regla depende de varios campos
 */
public class DatosNoValidosException extends RuntimeException {
    public DatosNoValidosException(String message) {
        super(message);
    }
}
