package com.borjamonteagudo.lorien.servidor.dto.entrada;

import jakarta.validation.constraints.*;

/**
 * DTO de entrada de Registro
 */
public class RegistroDto {
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    private String nombre;

    @NotBlank(message = "Los apellidos son obligatorios")
    @Size(max = 100, message = "Los apellidos no pueden superar los 100 caracteres")
    private String apellidos;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El email no tiene un formato válido")
    @Size(max = 254, message = "El correo no puede superar los 254 caracteres")
    private String email;

    @Pattern(regexp = "\\+?[0-9 ]{9,19}", message = "El teléfono no tiene un formato válido")
    private String telefono;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres") //Capacidad BCrypt de hasta 72
    private String contrasena;

    @AssertTrue(message = "Debes tener 14 años o más")
    private boolean mayorDe14;

    @AssertTrue(message = "Debes aceptar la política de privacidad")
    private boolean aceptarPrivacidad;

    /**
     * Constructor vacío para que Jackson convierta los datos de entradq
     */
    public RegistroDto() {
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public boolean isMayorDe14() {
        return mayorDe14;
    }

    public void setMayorDe14(boolean mayorDe14) {
        this.mayorDe14 = mayorDe14;
    }

    public boolean isAceptarPrivacidad() {
        return aceptarPrivacidad;
    }

    public void setAceptarPrivacidad(boolean aceptarPrivacidad) {
        this.aceptarPrivacidad = aceptarPrivacidad;
    }
}
