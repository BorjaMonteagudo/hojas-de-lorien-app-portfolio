package com.borjamonteagudo.lorien.servidor.dto.entrada;

import com.borjamonteagudo.lorien.servidor.modelo.Modalidad;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Datos enviados de entrada mandados por la librera al crear un evento
 */
public class EventoEntradaDto {
    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título debe tener un máximo de 150 caracteres")
    private String titulo;

    private String descripcion;
    @NotNull(message = "La categoría es obligatoria")
    private Long categoriaId;

    private Long libroId;
    @NotNull(message = "La fecha de inicio es obligatoria")
    @Future(message = "La fecha de inicio debe ser posterior a hoy")
    private LocalDateTime fechaHoraInicio;
    @NotNull(message = "La fecha de fin es obligatoria")
    private LocalDateTime fechaHoraFin;
    @NotNull(message = "La modalidad es obligatoria")
    private Modalidad modalidad;
    @Size(max = 500, message = "El enlace debe tener un máximo de 500 caracteres")
    private String urlExterna;
    @Positive(message = "El aforo debe ser mayor que 0")
    private Integer aforo;
    @PositiveOrZero(message = "El precio no puede ser negativo")
    @Digits(integer = 4, fraction = 2, message = "El precio debe tener como máximo 4 cifras enteras y 2 decimales")
    private BigDecimal precio;

    public EventoEntradaDto() {
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public Long getLibroId() {
        return libroId;
    }

    public void setLibroId(Long libroId) {
        this.libroId = libroId;
    }

    public LocalDateTime getFechaHoraInicio() {
        return fechaHoraInicio;
    }

    public void setFechaHoraInicio(LocalDateTime fechaHoraInicio) {
        this.fechaHoraInicio = fechaHoraInicio;
    }

    public LocalDateTime getFechaHoraFin() {
        return fechaHoraFin;
    }

    public void setFechaHoraFin(LocalDateTime fechaHoraFin) {
        this.fechaHoraFin = fechaHoraFin;
    }

    public Modalidad getModalidad() {
        return modalidad;
    }

    public void setModalidad(Modalidad modalidad) {
        this.modalidad = modalidad;
    }

    public String getUrlExterna() {
        return urlExterna;
    }

    public void setUrlExterna(String urlExterna) {
        this.urlExterna = urlExterna;
    }

    public Integer getAforo() {
        return aforo;
    }

    public void setAforo(Integer aforo) {
        this.aforo = aforo;
    }

    public BigDecimal getPrecio() {
        return precio;
    }

    public void setPrecio(BigDecimal precio) {
        this.precio = precio;
    }
}
