package com.borjamonteagudo.lorien.cliente.ui

/**
 * Estados posibles de la pantalla de login
 */
sealed interface FormularioEstado {
    //Estado esperando, al abrir la pantalla y no haber hecho nada
    data object Esperando : FormularioEstado

    //Estado enviando tras pulsar inicar sesion esperando respuesta
    data object Enviando : FormularioEstado

    // Error en la peticion o fallo de algo
    data class Error(val mensaje: String) : FormularioEstado

    //Inicio sesion guardado en Sesion y salta a la pantalla eventos
    data object Correcto : FormularioEstado
}