package com.borjamonteagudo.lorien.servidor.dto.salida;

/**
 * Resultado de comprobar el código de recuperación
 */
public class VerificacionDto {
    private final boolean valido;            //true si el código es correcto
    private final int intentosRestantes;     //Intentos que quedan (0 = hay que pedir otro código)

    public VerificacionDto(boolean valido, int intentosRestantes) {
        this.valido = valido;
        this.intentosRestantes = intentosRestantes;
    }

    public boolean isValido() {
        return valido;
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }
}