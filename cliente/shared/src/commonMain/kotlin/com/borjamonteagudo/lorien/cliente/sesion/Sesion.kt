package com.borjamonteagudo.lorien.cliente.sesion

import com.borjamonteagudo.lorien.cliente.modelo.Token
import com.borjamonteagudo.lorien.cliente.modelo.Usuario
import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

/**
 * La sesión de la persona en este dispositivo.
 * Guarda el token y el usuario para que la sesión siga al volver a abrir la app.
 * Es un object: hay una sola sesión en toda la app.
 */
object Sesion {

    // Almacén clave → valor del dispositivo (SharedPreferences en Android, Preferences en escritorio)
    private val ajustes: Settings = Settings()

    private const val CLAVE_TOKEN = "token"
    private const val CLAVE_USUARIO = "usuario"

    // Usuario con sesión iniciada, o null si es invitado. Se observa como el estado de un ViewModel
    private val _usuario = MutableStateFlow(leerUsuario())
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    // Token guardado, o null si no hay sesión
    val token: String?
        get() = ajustes.getStringOrNull(CLAVE_TOKEN)

    /**
     * Guarda la sesión tras el login o el registro.
     */
    fun guardar(datos: Token) {
        ajustes.putString(CLAVE_TOKEN, datos.token)
        // El usuario se guarda como texto JSON
        ajustes.putString(CLAVE_USUARIO, Json.encodeToString(datos.usuario))
        _usuario.value = datos.usuario
    }

    /**
     * Actualiza los datos del usuario guardado (tras editar el perfil). El token no cambia
     */
    fun actualizarUsuario(usuario: Usuario) {
        ajustes.putString(CLAVE_USUARIO, Json.encodeToString(usuario))
        _usuario.value = usuario
    }

    /**
     * Cierra la sesión, borra todo y la persona pasa a invitado.
     */
    fun cerrar() {
        ajustes.remove(CLAVE_TOKEN)
        ajustes.remove(CLAVE_USUARIO)
        _usuario.value = null
    }

    /**
     * Lee el usuario guardado al abrir la app. Si no hay o no se puede leer-> null.
     */
    private fun leerUsuario(): Usuario? {
        val texto = ajustes.getStringOrNull(CLAVE_USUARIO) ?: return null
        return try {
            Json.decodeFromString<Usuario>(texto)
        } catch (e: Exception) {
            null
        }
    }
}