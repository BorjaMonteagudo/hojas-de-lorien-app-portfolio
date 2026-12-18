package com.borjamonteagudo.lorien.servidor.service;

import com.borjamonteagudo.lorien.servidor.dto.entrada.LoginDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.PerfilEntradaDto;
import com.borjamonteagudo.lorien.servidor.dto.entrada.RegistroDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.TokenDto;
import com.borjamonteagudo.lorien.servidor.dto.salida.UsuarioDto;
import com.borjamonteagudo.lorien.servidor.exception.ConflictoException;
import com.borjamonteagudo.lorien.servidor.exception.DatosNoValidosException;
import com.borjamonteagudo.lorien.servidor.exception.NoAutorizadoException;
import com.borjamonteagudo.lorien.servidor.modelo.*;
import com.borjamonteagudo.lorien.servidor.repositorio.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AuthService {

    private final UsuarioRepositorio usuarioRepositorio;

    private final PasswordEncoder passwordEncoder;

    private final TokenService tokenService;
    private final InscripcionRepositorio inscripcionRepositorio;
    private final EventoRepositorio eventoRepositorio;
    private final DiarioLecturaRepositorio diarioLecturaRepositorio;
    private final ListaDeseosRepositorio listaDeseosRepositorio;
    private final CodigoRecuperacionRepositorio codigoRecuperacionRepositorio;

    public AuthService(UsuarioRepositorio usuarioRepositorio, PasswordEncoder passwordEncoder, TokenService tokenService, InscripcionRepositorio inscripcionRepositorio, EventoRepositorio eventoRepositorio, DiarioLecturaRepositorio diarioLecturaRepositorio, ListaDeseosRepositorio listaDeseosRepositorio, CodigoRecuperacionRepositorio codigoRecuperacionRepositorio) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.inscripcionRepositorio = inscripcionRepositorio;
        this.eventoRepositorio = eventoRepositorio;
        this.diarioLecturaRepositorio = diarioLecturaRepositorio;
        this.listaDeseosRepositorio = listaDeseosRepositorio;
        this.codigoRecuperacionRepositorio = codigoRecuperacionRepositorio;
    }

    /**
     * Método que registra a un nuevo usuario
     *
     * @param dto Datos de formulario de registro
     * @return Datos respuesta usaruio creado
     */
    @Transactional
    public TokenDto registrar(RegistroDto dto) {
        // Comprobacion de existencia de email
        String email = dto.getEmail().toLowerCase();

        if (usuarioRepositorio.existsByEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo.");
        }

        //Contrasena->hasehada a 60 caracteres
        String contrasenaHash = passwordEncoder.encode(dto.getContrasena());

        //Creacion usuario guardar en bd
        Usuario usuario = new Usuario(
                dto.getNombre(), dto.getApellidos(), email, dto.getTelefono(), contrasenaHash, Rol.LECTOR);

        Usuario guardado = usuarioRepositorio.save(usuario);
        String token = tokenService.generarToken(guardado);
        return new TokenDto(token, guardado);
    }

    /**
     * Inicia sesion de un usuario y genera su token
     *
     * @param loginDto correo y contraseña
     * @return token y los datos publicos del usuario
     */
    public TokenDto iniciarSesion(LoginDto loginDto) {
        String email = loginDto.getEmail().toLowerCase();

        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new NoAutorizadoException("Correo o contraseña incorrectos"));

        if (!passwordEncoder.matches(loginDto.getContrasena(), usuario.getContrasenaHash())) {
            throw new NoAutorizadoException("Correo o contraseña incorrectos");
        }

        String token = tokenService.generarToken(usuario);
        return new TokenDto(token, usuario);
    }

    /**
     * Devuelve los datos del usuario identificado por el token
     *
     * @param id id del usuario sacado del token (sub)
     * @return los datos publicos del usuario
     */
    @Transactional(readOnly = true)
    public UsuarioDto obtenerUsuario(Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new NoAutorizadoException("La cuenta no existe"));
        return new UsuarioDto(usuario);
    }

    /**
     * Modifica los datos de la persona
     * Si trae contraseña nueva, comprueba antes la actual
     *
     * @param id    Id del usuario
     * @param datos nombre, apellidos, correo, teléfono y, opcionalmente, las contraseñas
     * @return los datos actualizados
     */
    @Transactional
    public UsuarioDto modificarPerfil(Long id, PerfilEntradaDto datos) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new NoAutorizadoException("La cuenta no existe"));

        //El correo no puede ser el de otra persona
        String email = datos.getEmail().trim().toLowerCase();
        if (usuarioRepositorio.existsByEmailAndIdNot(email, id)) {
            throw new ConflictoException("Ya existe una cuenta con ese correo.");
        }

        //Cambiar la contraseña
        String nueva = datos.getContrasenaNueva();
        if (nueva != null && !nueva.isBlank()) {
            String actual = datos.getContrasenaActual();
            if (actual == null || !passwordEncoder.matches(actual, usuario.getContrasenaHash())) {
                throw new DatosNoValidosException("La contraseña actual no es correcta");
            }
            usuario.setContrasenaHash(passwordEncoder.encode(nueva));
        }

        //Teléfono
        String telefono = datos.getTelefono() == null || datos.getTelefono().isBlank()
                ? null : datos.getTelefono().trim();

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(datos.getApellidos().trim());
        usuario.setEmail(email);
        usuario.setTelefono(telefono);

        //Sin save, dirty checking
        return new UsuarioDto(usuario);
    }

    /**
     * Elimina la cuenta de un usuario
     * Cancela sus inscripciones futuras y deja todas sus inscripciones sin dueño
     * para no alterar las estadísticas y borra al usuario
     *
     * @param id Id usuario
     */
    @Transactional
    public void eliminarCuenta(Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new NoAutorizadoException("La cuenta no existe"));

        if (usuario.getRol() == Rol.LIBRERA) {
            throw new ConflictoException("La cuenta de la librera no se puede eliminar");
        }

        LocalDateTime ahora = LocalDateTime.now();
        List<Inscripcion> inscripciones = inscripcionRepositorio.findByUsuarioId(id);

        for (Inscripcion inscripcion : inscripciones) {
            Evento evento = inscripcion.getEvento();
            boolean futura = evento.getFechaHoraInicio().isAfter(ahora);

            //Si el evento no ha empezado y la inscripción sigue activa, se cancela
            if (futura && inscripcion.getEstado() != EstadoInscripcion.CANCELADA) {
                eventoRepositorio.findConBloqueoById(evento.getId());

                EstadoInscripcion estadoAnterior = inscripcion.getEstado();
                inscripcion.setEstado(EstadoInscripcion.CANCELADA);

                //Si tenía plaza, sube la primera de la lista de espera
                if (estadoAnterior == EstadoInscripcion.CONFIRMADA) {
                    inscripcionRepositorio
                            .findFirstByEventoIdAndEstadoOrderByFechaInscripcionAsc(evento.getId(), EstadoInscripcion.LISTA_ESPERA)
                            .ifPresent(siguiente -> siguiente.setEstado(EstadoInscripcion.CONFIRMADA));
                }
            }
            //Todas sus inscripciones se quedan sin dueño
            inscripcion.anonimizar();
        }
        //Diario y deseos son datos personales, se borran
        diarioLecturaRepositorio.deleteByUsuarioId(id);
        listaDeseosRepositorio.deleteByUsuarioId(id);
        codigoRecuperacionRepositorio.deleteByUsuarioId(id);
        //Se borra al usuario
        usuarioRepositorio.delete(usuario);
    }
}
