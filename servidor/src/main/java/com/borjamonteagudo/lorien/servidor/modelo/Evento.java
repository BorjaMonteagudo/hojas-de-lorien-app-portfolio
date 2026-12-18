package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "evento", check = {
        @CheckConstraint(name = "ck_evento_fechas",
                constraint = "fecha_hora_fin > fecha_hora_inicio"),
        @CheckConstraint(name = "ck_evento_aforo",
                constraint = "modalidad= 'ONLINE' or (aforo is not null and aforo > 0)")
})
public class Evento {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "libro_id")
    private Libro libro;
    @Column(nullable = false, length = 150)
    private String titulo;
    @Column(columnDefinition = "text")
    private String descripcion;
    @Column(nullable = false)
    private LocalDateTime fechaHoraInicio;
    @Column(nullable = false)
    private LocalDateTime fechaHoraFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Modalidad modalidad;
    @Column(length = 500)
    private String urlExterna;

    private Integer aforo;

    @Column(precision = 6, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private boolean cancelado;

    public Evento() {
    }

    public Evento(Categoria categoria, Libro libro, String titulo, String descripcion, LocalDateTime fechaHoraInicio, LocalDateTime fechaHoraFin, Modalidad modalidad, String urlExterna, Integer aforo, BigDecimal precio) {
        this.categoria = categoria;
        this.libro = libro;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaHoraInicio = fechaHoraInicio;
        this.fechaHoraFin = fechaHoraFin;
        this.modalidad = modalidad;
        this.urlExterna = urlExterna;
        this.aforo = aforo;
        this.precio = precio;
        this.cancelado = false;
    }

    public Long getId() {
        return id;
    }


    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    public Libro getLibro() {
        return libro;
    }

    public void setLibro(Libro libro) {
        this.libro = libro;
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

    public boolean isCancelado() {
        return cancelado;
    }

    public void setCancelado(boolean cancelado) {
        this.cancelado = cancelado;
    }
}
