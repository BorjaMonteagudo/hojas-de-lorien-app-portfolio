package com.borjamonteagudo.lorien.servidor.modelo;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "codigo_recuperacion")
public class CodigoRecuperacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Column(nullable = false, length = 60)
    private String codigoHash;

    @Column(nullable = false)
    private LocalDateTime fechaCaducidad;

    @Column(nullable = false)
    private boolean usado;

    @Column(nullable = false)
    private int intentos;

    public CodigoRecuperacion() {
    }

    public CodigoRecuperacion(Usuario usuario, String codigoHash) {
        this.usuario = usuario;
        this.codigoHash = codigoHash;
        this.fechaCaducidad = LocalDateTime.now().plusMinutes(15);
        this.usado = false;
        this.intentos = 0;
    }

    public Long getId() {
        return id;
    }


    public Usuario getUsuario() {
        return usuario;
    }


    public String getCodigoHash() {
        return codigoHash;
    }


    public LocalDateTime getFechaCaducidad() {
        return fechaCaducidad;
    }


    public boolean isUsado() {
        return usado;
    }

    public void setUsado(boolean usado) {
        this.usado = usado;
    }

    public int getIntentos() {
        return intentos;
    }

    public void setIntentos(int intentos) {
        this.intentos = intentos;
    }
}
