package com.gabrielk.banco.common.excepcion;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.http.HttpServletRequest;

import com.gabrielk.banco.common.iban.Iban;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Punto ÚNICO donde las excepciones se convierten en respuestas HTTP.
 *
 * <p>Todas las respuestas de error usan el formato estándar {@link ProblemDetail}
 * (RFC 9457, "Problem Details for HTTP APIs"):
 * <pre>{@code
 * {
 *   "type":     "https://banco.example/errores/saldo-insuficiente",
 *   "title":    "Saldo insuficiente",
 *   "status":   422,
 *   "detail":   "La cuenta ... tiene 100.00 EUR y la operación requiere 150.00 EUR",
 *   "instance": "/api/transferencias"
 * }
 * }</pre>
 *
 * <p>Cómo funciona:
 * <ul>
 *   <li>{@code @RestControllerAdvice} hace que Spring aplique esta clase a TODOS los
 *       controladores: cuando un controlador (o algo que llama, como un servicio) lanza
 *       una excepción, Spring busca aquí el {@code @ExceptionHandler} más específico.</li>
 *   <li>Hereda de {@link ResponseEntityExceptionHandler}, que ya traduce a ProblemDetail
 *       los errores propios de Spring MVC: JSON mal formado (400), método no permitido (405),
 *       ruta inexistente (404)… Solo personalizamos la validación de {@code @Valid}.</li>
 * </ul>
 *
 * <p>Regla de oro: el cliente NUNCA recibe trazas ni detalles internos. Los errores
 * inesperados se registran completos en el log y al cliente le llega un 500 genérico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * Base de las URIs del campo {@code type}. Identifican el TIPO de error de forma estable
     * (el cliente puede programar contra ellas). No hace falta que la URL exista; en un banco
     * real apuntaría a la documentación de cada error.
     */
    private static final String BASE_TIPOS = "https://banco.example/errores/";

    // =====================================================================
    //  Excepciones de negocio (las nuestras)
    // =====================================================================

    /** 404: el cliente o la cuenta no existen. */
    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ProblemDetail recursoNoEncontrado(RecursoNoEncontradoException ex, HttpServletRequest peticion) {
        return problemaDeNegocio(HttpStatus.NOT_FOUND, "recurso-no-encontrado", "Recurso no encontrado", ex, peticion);
    }

    /** 409: choca con otro recurso existente (por ejemplo, email duplicado). */
    @ExceptionHandler(ConflictoException.class)
    public ProblemDetail conflicto(ConflictoException ex, HttpServletRequest peticion) {
        return problemaDeNegocio(HttpStatus.CONFLICT, "conflicto", "Conflicto con un recurso existente", ex, peticion);
    }

    /** 422: la cuenta no tiene saldo suficiente. */
    @ExceptionHandler(SaldoInsuficienteException.class)
    public ProblemDetail saldoInsuficiente(SaldoInsuficienteException ex, HttpServletRequest peticion) {
        return problemaDeNegocio(HttpStatus.UNPROCESSABLE_CONTENT, "saldo-insuficiente", "Saldo insuficiente", ex, peticion);
    }

    /** 422: regla de negocio incumplida (cuenta bloqueada, misma cuenta…). */
    @ExceptionHandler(OperacionNoPermitidaException.class)
    public ProblemDetail operacionNoPermitida(OperacionNoPermitidaException ex, HttpServletRequest peticion) {
        return problemaDeNegocio(HttpStatus.UNPROCESSABLE_CONTENT, "operacion-no-permitida", "Operación no permitida", ex, peticion);
    }

    // =====================================================================
    //  Validación de entrada (@Valid en los DTOs)
    // =====================================================================

    /**
     * 400: el cuerpo de la petición no cumple las anotaciones de validación del DTO
     * ({@code @NotBlank}, {@code @Positive}, {@code @Email}…).
     *
     * <p>Spring ya devuelve un ProblemDetail, pero genérico. Lo enriquecemos con la propiedad
     * {@code errores}: un mapa "campo → mensaje" para que el cliente pueda marcar cada campo.
     * <pre>{@code
     * "errores": { "email": "debe ser una dirección de correo bien formada", "nombre": "no debe estar vacío" }
     * }</pre>
     */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {

        // LinkedHashMap conserva el orden; si un campo tiene varios errores, se queda el primero.
        Map<String, String> errores = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errores.putIfAbsent(error.getField(), error.getDefaultMessage()));

        ProblemDetail problema = ex.getBody();
        problema.setType(URI.create(BASE_TIPOS + "validacion"));
        problema.setTitle("Datos no válidos");
        problema.setDetail("La petición contiene campos no válidos.");
        problema.setProperty("errores", errores);
        if (request instanceof ServletWebRequest web) {
            problema.setInstance(URI.create(web.getRequest().getRequestURI()));
        }

        return ResponseEntity.status(status).headers(headers).body(problema);
    }

    // =====================================================================
    //  Red de seguridad: cualquier error que no esperábamos (bugs)
    // =====================================================================

    /**
     * 500: cualquier excepción no prevista (un {@code NullPointerException}, la BD caída…).
     *
     * <p>Spring elige siempre el handler MÁS específico, así que este solo se usa cuando
     * ningún otro encaja.
     *
     * <ul>
     *   <li><b>Log:</b> nivel ERROR con la traza completa, para poder depurarlo.</li>
     *   <li><b>Cliente:</b> mensaje genérico, sin detalles internos (revelarían clases,
     *       versiones o consultas a un posible atacante).</li>
     *   <li><b>idError:</b> un identificador aleatorio que aparece en la respuesta Y en el log.
     *       Si un usuario reporta el fallo, con ese id se encuentra su traza exacta.</li>
     * </ul>
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail errorInesperado(Exception ex, HttpServletRequest peticion) {
        String idError = UUID.randomUUID().toString();
        log.error("Error inesperado [idError={}] en {} {}", idError, peticion.getMethod(), peticion.getRequestURI(), ex);

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Se ha producido un error interno. Si persiste, contacta con soporte indicando el idError.");
        problema.setType(URI.create(BASE_TIPOS + "error-interno"));
        problema.setTitle("Error interno");
        problema.setInstance(URI.create(peticion.getRequestURI()));
        problema.setProperty("idError", idError);
        return problema;
    }

    // =====================================================================
    //  Utilidades
    // =====================================================================

    /**
     * Construye el ProblemDetail de una excepción de negocio y la registra con nivel WARN:
     * no es un fallo del sistema, sino una regla que ha funcionado rechazando la operación.
     * Por eso no se registra la traza (sería ruido en el log).
     */
    private ProblemDetail problemaDeNegocio(HttpStatus estado, String tipo, String titulo,
                                           BancoException ex, HttpServletRequest peticion) {
        // En el log, los IBAN van enmascarados (ES76****0123). Al cliente sí se le devuelve el
        // mensaje completo: es SU propia cuenta, la que él mismo ha enviado en la petición.
        log.warn("Operación rechazada en {} {}: {}", peticion.getMethod(),
                Iban.enmascararEnTexto(peticion.getRequestURI()), Iban.enmascararEnTexto(ex.getMessage()));

        ProblemDetail problema = ProblemDetail.forStatusAndDetail(estado, ex.getMessage());
        problema.setType(URI.create(BASE_TIPOS + tipo));
        problema.setTitle(titulo);
        // "instance": la ruta concreta que falló. Spring no la rellena sola, así que se pone aquí.
        problema.setInstance(URI.create(peticion.getRequestURI()));
        return problema;
    }
}
