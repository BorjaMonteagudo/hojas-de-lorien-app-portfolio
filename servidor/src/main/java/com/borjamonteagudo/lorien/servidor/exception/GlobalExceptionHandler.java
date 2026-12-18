package com.borjamonteagudo.lorien.servidor.exception;

import com.borjamonteagudo.lorien.servidor.dto.salida.ErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Gestor global de excepciones. Cuando un controlador lanza una excepción que no se recoge,
 * Spring busca en esta clase el método marcado con @ExceptionHandler para ese tipo
 * y devuelve la respuesta que este indica (código HTTP y ErrorDto).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Manejo de la exception RecursoNoEncontrado
     *
     * @param e excepcion lanzada
     * @return Status 404, mensaje y fecha (ErrorDTO)
     */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorDto> recursoNoEncontrado(RecursoNoEncontradoException e) {
        ErrorDto error = new ErrorDto(HttpStatus.NOT_FOUND.value(), e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Método que maneja las excepciones por conflicto
     *
     * @param e excepcion lanzada
     * @return Status 409, ErrorDTO -> Datos correctos pero rompen una regla (Correo correcto, pero ya registrado)
     */
    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<ErrorDto> conflictoDatos(ConflictoException e) {
        ErrorDto error = new ErrorDto(HttpStatus.CONFLICT.value(), e.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }

    /**
     * Método que maneja los errores de validación de los datos de entrada (@Valid)
     * Junta en un solo mensaje los mensajes de todos los campos que no cumplen
     *
     * @param e excepcion lanzada al fallar validación
     * @return Status 400, ErrorDto con motivo de los errores
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorDto> datosNoValidos(MethodArgumentNotValidException e) {
        //Recogemos los mensajes de error lanzados
        List<String> mensajes = e.getBindingResult().getFieldErrors().stream()
                .map(campo -> campo.getDefaultMessage())
                .toList();

        String mensaje = String.join(". ", mensajes);

        ErrorDto error = new ErrorDto(HttpStatus.BAD_REQUEST.value(), mensaje);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Método que maneja las excepciones por intentos de inicio no autorizados
     *
     * @param e excepcion lanzanda 401
     * @return Status 401, ErrorDto
     */
    @ExceptionHandler(NoAutorizadoException.class)
    public ResponseEntity<ErrorDto> usuarioNoAutorizado(NoAutorizadoException e) {
        ErrorDto error = new ErrorDto(HttpStatus.UNAUTHORIZED.value(), e.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    /**
     * Método que maneja las excepciones por introdución de datos no válidos
     *
     * @param e excepcion lanzada
     * @return 400 Error con mensaje
     */
    @ExceptionHandler(DatosNoValidosException.class)
    public ResponseEntity<ErrorDto> reglaNoCumplida(DatosNoValidosException e) {
        ErrorDto error = new ErrorDto(HttpStatus.BAD_REQUEST.value(), e.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Método que salta cuando se introduce un tipo de categoria que no existe
     *
     * @param e excepction lanzada
     * @return Mensaje generico y status bad request
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorDto> cuerpoNoLegible(HttpMessageNotReadableException e) {
        ErrorDto error = new ErrorDto(HttpStatus.BAD_REQUEST.value(), "El cuerpo de la petición no tiene formato válido");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Método que salta cuando Google Books u otro servicio externo no responde
     *
     * @param e excepción lanzada
     * @return 503 con el mensaje
     */
    @ExceptionHandler(ServicioExternoException.class)
    public ResponseEntity<ErrorDto> servicioExterno(ServicioExternoException e) {
        ErrorDto error = new ErrorDto(HttpStatus.SERVICE_UNAVAILABLE.value(), e.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }
}
