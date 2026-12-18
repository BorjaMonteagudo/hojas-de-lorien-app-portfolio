package com.borjamonteagudo.lorien.cliente

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.borjamonteagudo.lorien.cliente.modelo.LibroGoogle
import com.borjamonteagudo.lorien.cliente.red.clienteHttp
import com.borjamonteagudo.lorien.cliente.repositorio.*
import com.borjamonteagudo.lorien.cliente.sesion.Sesion
import com.borjamonteagudo.lorien.cliente.ui.ArranquePantalla
import com.borjamonteagudo.lorien.cliente.ui.categorias.CategoriasPantalla
import com.borjamonteagudo.lorien.cliente.ui.categorias.CrearCategoriaPantalla
import com.borjamonteagudo.lorien.cliente.ui.categorias.CrearCategoriaViewModel
import com.borjamonteagudo.lorien.cliente.ui.deseos.EngadirDeseoPantalla
import com.borjamonteagudo.lorien.cliente.ui.deseos.EngadirDeseoViewModel
import com.borjamonteagudo.lorien.cliente.ui.deseos.ListaDeseosPantalla
import com.borjamonteagudo.lorien.cliente.ui.deseos.ListaDeseosViewModel
import com.borjamonteagudo.lorien.cliente.ui.detalle.DetalleEventoPantalla
import com.borjamonteagudo.lorien.cliente.ui.detalle.DetalleViewModel
import com.borjamonteagudo.lorien.cliente.ui.detalle.ValorarPantalla
import com.borjamonteagudo.lorien.cliente.ui.detalle.ValorarViewModel
import com.borjamonteagudo.lorien.cliente.ui.diario.*
import com.borjamonteagudo.lorien.cliente.ui.estadisticas.EstadisticasPantalla
import com.borjamonteagudo.lorien.cliente.ui.estadisticas.EstadisticasViewModel
import com.borjamonteagudo.lorien.cliente.ui.eventos.CrearEventoPantalla
import com.borjamonteagudo.lorien.cliente.ui.eventos.CrearEventoViewModel
import com.borjamonteagudo.lorien.cliente.ui.eventos.EventosPantalla
import com.borjamonteagudo.lorien.cliente.ui.gestion.GestionEventosPantalla
import com.borjamonteagudo.lorien.cliente.ui.gestion.GestionViewModel
import com.borjamonteagudo.lorien.cliente.ui.inscritos.InscritosPantalla
import com.borjamonteagudo.lorien.cliente.ui.inscritos.InscritosViewModel
import com.borjamonteagudo.lorien.cliente.ui.login.*
import com.borjamonteagudo.lorien.cliente.ui.navegacion.*
import com.borjamonteagudo.lorien.cliente.ui.novedades.*
import com.borjamonteagudo.lorien.cliente.ui.perfil.*
import com.borjamonteagudo.lorien.cliente.ui.reservas.ReservasPantalla
import com.borjamonteagudo.lorien.cliente.ui.reservas.ReservasViewModel
import com.borjamonteagudo.lorien.cliente.ui.tema.LorienTema
import com.borjamonteagudo.lorien.cliente.ui.valoraciones.ValoracionesPantalla
import com.borjamonteagudo.lorien.cliente.ui.valoraciones.ValoracionesViewModel


/**
 * Inicio App
 */
@Composable
fun App() {
    LorienTema {
        // Usuario con sesión iniciada o null. Si cambia (login, cerrar sesión, 401), App se redibuja
        val usuario by Sesion.usuario.collectAsStateWithLifecycle()

        // Android -> si no hay sesion(null) se muestra el login, si usuario !=null no se muestra login
        var mostrarLogin by rememberSaveable { mutableStateOf(usuario == null) }

        var mostrarRegistro by rememberSaveable { mutableStateOf(false) }

        // Escritorio
        val pedirLogin = if (esEscritorio) usuario == null else mostrarLogin

        var mostrarRecuperacion by rememberSaveable { mutableStateOf(false) }

        //Pantalla de arranque, solo en el móvil y al abrir la app
        var mostrarArranque by rememberSaveable { mutableStateOf(true) }

        if (mostrarArranque){
            ArranquePantalla(alContinuar = {mostrarArranque=false})
        }else if (pedirLogin) {
            if (mostrarRecuperacion) {
                // Recuperar contraseña
                RecuperacionPantalla(
                    viewModel = viewModel { RecuperacionViewModel(AuthRepositorio(clienteHttp)) },
                    alVolver = { mostrarRecuperacion = false }
                )
            } else if (mostrarRegistro) {
                // Registro, al crear la cuenta, sesión iniciada y se entra
                RegistroPantalla(
                    viewModel = viewModel { RegistroViewModel(AuthRepositorio(clienteHttp)) },
                    alEntrar = {
                        mostrarRegistro = false
                        mostrarLogin = false
                    },
                    alVolver = { mostrarRegistro = false }
                )
            } else {
                // Login
                LoginPantalla(
                    viewModel = viewModel { LoginVIewModel(AuthRepositorio(clienteHttp)) },
                    alEntrar = { mostrarLogin = false },
                    alContinuarInvitado = { mostrarLogin = false },
                    alCrearConta = { mostrarRegistro = true },
                    alOlvidarContraseña = { mostrarRecuperacion = true }

                )
            }
        } else {
            //Si cambia la persona(cerrrar o iniciar sesion) la navegacion empieza de cero
            //Key dice que si lo de edntro de las llaves cambia de valor (ya no es usuario con id x), dehazte de todo
            key(usuario?.id) {
                AppConNavegacion(
                    alIniciarSesion = { mostrarLogin = true },
                    alCrearCuenta = {
                        mostrarRegistro = true
                        mostrarLogin = true
                    }
                )
            }
        }
    }
}

/**
 * La app con navegacion y pantallas
 */
@Composable
private fun AppConNavegacion(alIniciarSesion: () -> Unit, alCrearCuenta: () -> Unit) {
    //Se crea una vez, es el que sabe en que pantalla estamos y cambia a otra
    val navController = rememberNavController()

    //Pantalla actual, al cambiar de pantalla se redibuja con el valor nuevo
    val entradaActual by navController.currentBackStackEntryAsState()

    //Que ruta es el destino, ? porque al cargar al principio no hay ninguna
    val destinoActual = entradaActual?.destination

    val secciones = if (esEscritorio) seccionesLibrera else seccionesLectores

    //Que seccion es la activa. Busca el primer elemento que cumple condicion
    val seleccionada = secciones.find { seccion ->
        destinoActual?.hierarchy?.any { it.hasRoute(seccion.ruta::class) } == true
    } ?: when {
        //Pantallas que no son seccion, pero pertenecen a una
        destinoActual?.hasRoute(RutaDetalleEvento::class) == true -> secciones.find { it.ruta == RutaEventos }
        destinoActual?.hasRoute(RutaCrearCategoria::class) == true -> secciones.find { it.ruta == RutaCategorias }
        destinoActual?.hasRoute(RutaCrearEvento::class) == true -> secciones.find { it.ruta == RutaEventos }
        destinoActual?.hasRoute(RutaInscritos::class) == true -> secciones.find { it.ruta == RutaEventos }
        destinoActual?.hasRoute(RutaEditarEvento::class) == true -> secciones.find { it.ruta == RutaEventos }
        destinoActual?.hasRoute(RutaValorar::class) == true -> secciones.find { it.ruta == RutaReservas }
        destinoActual?.hasRoute(RutaValoraciones::class) == true -> secciones.find { it.ruta == RutaEventos }
        destinoActual?.hasRoute(RutaNovedad::class) == true -> secciones.find { it.ruta == RutaNovedades }
        destinoActual?.hasRoute(RutaEditarCategoria::class) == true -> secciones.find { it.ruta == RutaCategorias }
        destinoActual?.hasRoute(RutaSobreLibreria::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaTextoLegal::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaEditarPerfil::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaDiario::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaDeseos::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaEngadirDeseo::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaBuscarLibroDiario::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaEngadirLectura::class) == true -> secciones.find { it.ruta == RutaPerfil }
        destinoActual?.hasRoute(RutaEditarLectura::class) == true -> secciones.find { it.ruta == RutaPerfil }
        else -> null
    }

    //Ir a una seccion
    fun irA(ruta: Any) {
        //Si ya estás en esa sección, vuelve a su pantalla principal en vez de navegar
        if (ruta == seleccionada?.ruta) {
            navController.popBackStack(ruta, inclusive = false)
            return
        }
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    if (esEscritorio) {
        Row(Modifier.fillMaxSize()) {
            MenuLateral(
                secciones = secciones,
                seleccionada = seleccionada,
                alPulsar = { seccion -> irA(seccion.ruta) },
                alPulsarPerfil = { irA(RutaPerfil) }
            )
            Box(Modifier.weight(1f).fillMaxHeight()) {
                Pantallas(navController, alIniciarSesion, alCrearCuenta)
            }
        }
    } else {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) {
                Pantallas(navController, alIniciarSesion, alCrearCuenta)
            }
            BarraInferior(
                secciones = secciones,
                seleccionada = seleccionada,
                alPulsar = { seccion -> irA(seccion.ruta) }
            )
        }
    }
}

/**
 * Pantalla que dibuja cada ruta
 */
@Composable
private fun Pantallas(
    navController: NavHostController, alIniciarSesion: () -> Unit,
    alCrearCuenta: () -> Unit
) {
    //Empieza en eventos
    NavHost(navController = navController, startDestination = RutaEventos) {

        composable<RutaEventos> {
            if (esEscritorio) {
                GestionEventosPantalla(
                    viewModel = viewModel { GestionViewModel(EventoRepositorio(clienteHttp)) },
                    alCrearEvento = { navController.navigate(RutaCrearEvento) },
                    alVerInscritos = { id -> navController.navigate(RutaInscritos(id)) },
                    alEditar = { id -> navController.navigate(RutaEditarEvento(id)) },
                    alVerValoraciones = { id -> navController.navigate(RutaValoraciones(id)) }
                )
            } else {
                EventosPantalla(
                    alPulsarEvento = { id -> navController.navigate(RutaDetalleEvento(id)) },
                    alNuevoEvento = { navController.navigate(RutaCrearEvento) }
                )
            }
        }
        composable<RutaCrearEvento> {
            CrearEventoPantalla(
                viewModel = viewModel {
                    CrearEventoViewModel(
                        EventoRepositorio(clienteHttp),
                        CategoriaRepositorio(clienteHttp),
                        LibroRepositorio(clienteHttp)
                    )
                },
                alTerminar = { navController.popBackStack() },
                alCancelar = { navController.popBackStack() }
            )
        }
        composable<RutaReservas> {
            ReservasPantalla(
                viewModel = viewModel { ReservasViewModel(InscripcionRepositorio(clienteHttp)) },
                alPulsarReserva = { id -> navController.navigate(RutaDetalleEvento(id)) },
                alIniciarSesion = alIniciarSesion
            )
        }
        composable<RutaNovedades> {
            if (esEscritorio) {
                GestionNovedadesPantalla(
                    viewModel = viewModel { GestionNovedadesViewModel(NovedadRepositorio(clienteHttp)) }
                )
            } else {
                NovedadesPantalla(
                    viewModel = viewModel { NovedadesViewModel(NovedadRepositorio(clienteHttp)) },
                    alPulsarNovedad = { id -> navController.navigate(RutaNovedad(id)) }
                )
            }
        }
        composable<RutaNovedad> { entrada ->
            val ruta = entrada.toRoute<RutaNovedad>()
            NovedadPantalla(
                viewModel = viewModel { NovedadViewModel(ruta.id, NovedadRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() }
            )
        }
        composable<RutaPerfil> {
            if (esEscritorio) {
                PerfilEscritorioPantalla(
                    viewModel = viewModel { EditarPerfilViewModel(AuthRepositorio(clienteHttp)) }
                )
            } else {
                PerfilPantalla(
                    viewModel = viewModel { PerfilViewModel(AuthRepositorio(clienteHttp)) },
                    alIniciarSesion = alIniciarSesion,
                    alCrearCuenta = alCrearCuenta,
                    alSobreLibreria = { navController.navigate(RutaSobreLibreria) },
                    alEditarPerfil = { navController.navigate(RutaEditarPerfil) },
                    alDiario = { navController.navigate(RutaDiario) },
                    alDeseos = { navController.navigate(RutaDeseos) }
                )
            }
        }
        composable<RutaDiario> {
            DiarioPantalla(
                viewModel = viewModel { DiarioViewModel(DiarioRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() },
                alEngadir = { navController.navigate(RutaBuscarLibroDiario) },
                alEditar = { id -> navController.navigate(RutaEditarLectura(id)) }
            )
        }
        composable<RutaBuscarLibroDiario> {
            BuscarLibroDiarioPantalla(
                viewModel = viewModel { BuscarLibroDiarioViewModel(LibroRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() },
                alElegir = { libro ->
                    navController.navigate(
                        RutaEngadirLectura(
                            libro.googleBooksId, libro.titulo, libro.autor,
                            libro.portadaUrl, libro.isbn, libro.sinopsis
                        )
                    )
                }
            )
        }

        composable<RutaEngadirLectura> { entrada ->
            val ruta = entrada.toRoute<RutaEngadirLectura>()
            val libro =
                LibroGoogle(ruta.googleBooksId, ruta.isbn, ruta.titulo, ruta.autor, ruta.portadaUrl, ruta.sinopsis)
            FormularioLecturaPantalla(
                viewModel = viewModel {
                    FormularioLecturaViewModel(
                        DiarioRepositorio(clienteHttp),
                        libroNuevo = libro
                    )
                },
                editando = false,
                alVolver = { navController.popBackStack() },
                //Al guardar, vuelve al Diario saltándose «Buscar libro»
                alTerminar = { navController.popBackStack(RutaDiario, inclusive = false) }
            )
        }
        composable<RutaEditarLectura> { entrada ->
            val ruta = entrada.toRoute<RutaEditarLectura>()
            FormularioLecturaPantalla(
                viewModel = viewModel {
                    FormularioLecturaViewModel(
                        DiarioRepositorio(clienteHttp),
                        lecturaId = ruta.id
                    )
                },
                editando = true,
                alVolver = { navController.popBackStack() },
                alTerminar = { navController.popBackStack() }
            )
        }

        composable<RutaDeseos> {
            ListaDeseosPantalla(
                viewModel = viewModel { ListaDeseosViewModel(ListaDeseosRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() },
                alEngadir = { navController.navigate(RutaEngadirDeseo) }
            )
        }
        composable<RutaEngadirDeseo> {
            EngadirDeseoPantalla(
                viewModel = viewModel {
                    EngadirDeseoViewModel(LibroRepositorio(clienteHttp), ListaDeseosRepositorio(clienteHttp))
                },
                alVolver = { navController.popBackStack() }
            )
        }
        composable<RutaEditarPerfil> {
            EditarPerfilPantalla(
                viewModel = viewModel { EditarPerfilViewModel(AuthRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() }
            )
        }
        composable<RutaSobreLibreria> {
            SobreLibreriaPantalla(
                alVolver = { navController.popBackStack() },
                alAbrirTexto = { texto -> navController.navigate(RutaTextoLegal(texto.name)) }
            )
        }
        composable<RutaTextoLegal> { entrada ->
            val ruta = entrada.toRoute<RutaTextoLegal>()
            TextoLegalPantalla(
                texto = TextoLegal.valueOf(ruta.tipo),
                alVolver = { navController.popBackStack() }
            )
        }
        composable<RutaCategorias> {
            CategoriasPantalla(
                alNuevaCategoria = { navController.navigate(RutaCrearCategoria) },
                alEditar = { id -> navController.navigate(RutaEditarCategoria(id)) }
            )
        }
        composable<RutaCrearCategoria> {
            CrearCategoriaPantalla(
                viewModel = viewModel { CrearCategoriaViewModel(CategoriaRepositorio(clienteHttp)) },
                alTerminar = { navController.popBackStack() },
                alCancelar = { navController.popBackStack() }
            )
        }
        //Editar una categoría
        composable<RutaEditarCategoria> { entrada ->
            val ruta = entrada.toRoute<RutaEditarCategoria>()
            CrearCategoriaPantalla(
                viewModel = viewModel { CrearCategoriaViewModel(CategoriaRepositorio(clienteHttp), ruta.id) },
                alTerminar = { navController.popBackStack() },
                alCancelar = { navController.popBackStack() },
                editando = true
            )
        }
        composable<RutaEstatisticas> {
            EstadisticasPantalla(
                viewModel = viewModel { EstadisticasViewModel(EstadisticasRepositorio(clienteHttp)) }
            )
        }
        //Ruta detalle eventos
        composable<RutaDetalleEvento> { entrada ->
            val ruta = entrada.toRoute<RutaDetalleEvento>()
            DetalleEventoPantalla(
                viewModel = viewModel {
                    DetalleViewModel(
                        ruta.id, EventoRepositorio(clienteHttp),
                        InscripcionRepositorio(clienteHttp),
                    )
                },
                alVolver = { navController.popBackStack() },
                alIniciarSesion = alIniciarSesion,
                alValorar = { evento ->
                    navController.navigate(RutaValorar(evento.id, evento.titulo, evento.categoria.nombre))
                }
            )
        }
        //Valorar un evento al que se asistio
        composable<RutaValorar> { entrada ->
            val ruta = entrada.toRoute<RutaValorar>()
            ValorarPantalla(
                viewModel = viewModel { ValorarViewModel(ruta.id, InscripcionRepositorio(clienteHttp)) },
                titulo = ruta.titulo,
                categoria = ruta.categoria,
                alVolver = { navController.popBackStack() },
                alTerminar = { navController.popBackStack() }
            )
        }
        //Inscritos de un evento (librera)
        composable<RutaInscritos> { entrada ->
            val ruta = entrada.toRoute<RutaInscritos>()
            InscritosPantalla(
                viewModel = viewModel { InscritosViewModel(ruta.id, InscripcionRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() }
            )
        }
        //Valoraciones de un evento (librera)
        composable<RutaValoraciones> { entrada ->
            val ruta = entrada.toRoute<RutaValoraciones>()
            ValoracionesPantalla(
                viewModel = viewModel { ValoracionesViewModel(ruta.id, InscripcionRepositorio(clienteHttp)) },
                alVolver = { navController.popBackStack() }
            )
        }
        //Editar un evento, es el formulario de crear pero, en modo edicion
        composable<RutaEditarEvento> { entrada ->
            val ruta = entrada.toRoute<RutaEditarEvento>()
            CrearEventoPantalla(
                viewModel = viewModel {
                    CrearEventoViewModel(
                        EventoRepositorio(clienteHttp),
                        CategoriaRepositorio(clienteHttp),
                        LibroRepositorio(clienteHttp),
                        ruta.id
                    )
                },
                alTerminar = { navController.popBackStack() },
                alCancelar = { navController.popBackStack() },
                editando = true
            )
        }
    }
}