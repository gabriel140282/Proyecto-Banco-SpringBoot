package com.gabrielk.banco.common.excepcion;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Comprueba que cada excepción se traduce al código HTTP y al ProblemDetail correctos.
 *
 * <p>{@code @WebMvcTest} arranca SOLO la capa web (controladores, {@code @RestControllerAdvice},
 * conversión JSON y validación), sin base de datos ni servicios: es rápido y no necesita Docker.
 * Como aún no hay controladores reales, se usa {@link ControladorDePrueba}, que existe solo en
 * los tests y lanza cada excepción a propósito.
 *
 * <p>{@link MockMvcTester} simula peticiones HTTP sin levantar un servidor real y permite
 * comprobar la respuesta con AssertJ.
 *
 * <p>{@code @Import} es necesario: Spring Boot NO registra automáticamente las clases anidadas
 * dentro de una clase de test (para que no se cuelen en otros tests), así que hay que
 * registrar el controlador de prueba a mano.
 */
@WebMvcTest(GlobalExceptionHandlerTest.ControladorDePrueba.class)
@Import(GlobalExceptionHandlerTest.ControladorDePrueba.class)
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvcTester mvc;

    @Test
    void recursoNoEncontradoDevuelve404() {
        MvcTestResult respuesta = mvc.get().uri("/prueba/no-encontrado").exchange();

        assertThat(respuesta).hasStatus(404).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(respuesta).bodyJson().extractingPath("$.type").isEqualTo("https://banco.example/errores/recurso-no-encontrado");
        assertThat(respuesta).bodyJson().extractingPath("$.title").isEqualTo("Recurso no encontrado");
        assertThat(respuesta).bodyJson().extractingPath("$.detail").isEqualTo("No existe la cuenta ES00");
        assertThat(respuesta).bodyJson().extractingPath("$.instance").isEqualTo("/prueba/no-encontrado");
    }

    @Test
    void conflictoDevuelve409() {
        MvcTestResult respuesta = mvc.get().uri("/prueba/conflicto").exchange();

        assertThat(respuesta).hasStatus(409);
        assertThat(respuesta).bodyJson().extractingPath("$.type").isEqualTo("https://banco.example/errores/conflicto");
    }

    @Test
    void saldoInsuficienteDevuelve422() {
        MvcTestResult respuesta = mvc.get().uri("/prueba/saldo-insuficiente").exchange();

        assertThat(respuesta).hasStatus(422);
        assertThat(respuesta).bodyJson().extractingPath("$.type").isEqualTo("https://banco.example/errores/saldo-insuficiente");
        assertThat(respuesta).bodyJson().extractingPath("$.title").isEqualTo("Saldo insuficiente");
    }

    @Test
    void operacionNoPermitidaDevuelve422() {
        MvcTestResult respuesta = mvc.get().uri("/prueba/no-permitida").exchange();

        assertThat(respuesta).hasStatus(422);
        assertThat(respuesta).bodyJson().extractingPath("$.type").isEqualTo("https://banco.example/errores/operacion-no-permitida");
    }

    @Test
    void validacionDevuelve400ConLosCamposQueFallan() {
        MvcTestResult respuesta = mvc.post().uri("/prueba/validacion")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nombre": "", "email": "esto-no-es-un-email" }
                        """)
                .exchange();

        assertThat(respuesta).hasStatus(400).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(respuesta).bodyJson().extractingPath("$.title").isEqualTo("Datos no válidos");
        // Un error por cada campo inválido, para que el cliente pueda marcarlos en el formulario
        assertThat(respuesta).bodyJson().extractingPath("$.errores.nombre").isNotNull();
        assertThat(respuesta).bodyJson().extractingPath("$.errores.email").isNotNull();
    }

    @Test
    void errorInesperadoDevuelve500SinDetallesInternos() {
        MvcTestResult respuesta = mvc.get().uri("/prueba/inesperado").exchange();

        assertThat(respuesta).hasStatus(500).hasContentType(MediaType.APPLICATION_PROBLEM_JSON);
        assertThat(respuesta).bodyJson().extractingPath("$.title").isEqualTo("Error interno");
        assertThat(respuesta).bodyJson().extractingPath("$.idError").isNotNull();
        // Lo más importante: el mensaje interno de la excepción NO llega al cliente
        assertThat(respuesta).bodyText().doesNotContain("SELECT", "secreto");
    }

    // ---------------------------------------------------------------------
    //  Controlador falso: solo existe en los tests
    // ---------------------------------------------------------------------

    /** Cuerpo de prueba para comprobar la validación de {@code @Valid}. */
    record PeticionDePrueba(@NotBlank String nombre, @Email String email) {
    }

    @RestController
    @RequestMapping("/prueba")
    static class ControladorDePrueba {

        @GetMapping("/no-encontrado")
        void noEncontrado() {
            throw new RecursoNoEncontradoException("No existe la cuenta ES00");
        }

        @GetMapping("/conflicto")
        void conflicto() {
            throw new ConflictoException("Ya existe un cliente con ese email");
        }

        @GetMapping("/saldo-insuficiente")
        void saldoInsuficiente() {
            throw new SaldoInsuficienteException("La cuenta tiene 100.00 EUR y la operación requiere 150.00 EUR");
        }

        @GetMapping("/no-permitida")
        void noPermitida() {
            throw new OperacionNoPermitidaException("La cuenta está bloqueada");
        }

        @PostMapping("/validacion")
        void validacion(@Valid @RequestBody PeticionDePrueba peticion) {
            // Si la validación pasara, no haría nada: el test comprueba que NO pasa.
        }

        @GetMapping("/inesperado")
        void inesperado() {
            // Simula un bug con información interna que jamás debe llegar al cliente
            throw new IllegalStateException("fallo secreto en SELECT * FROM cuenta");
        }
    }
}
