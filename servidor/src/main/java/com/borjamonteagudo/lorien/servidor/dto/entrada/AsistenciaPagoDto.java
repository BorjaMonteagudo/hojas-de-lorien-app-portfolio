package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.NotNull;

/**
 * Datos de entrada de la vista de inscritos a un evento (chips)
 */
public class AsistenciaPagoDto {
    @NotNull(message = "Indica si asistió")
    private Boolean asistio;
    @NotNull(message = "Indica si pagó")
    private Boolean pagado;

    public AsistenciaPagoDto() {
    }

    public Boolean getAsistio() {
        return asistio;
    }

    public void setAsistio(Boolean asistio) {
        this.asistio = asistio;
    }

    public Boolean getPagado() {
        return pagado;
    }

    public void setPagado(Boolean pagado) {
        this.pagado = pagado;
    }
}
