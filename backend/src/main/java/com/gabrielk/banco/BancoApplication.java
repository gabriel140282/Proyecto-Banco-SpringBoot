package com.gabrielk.banco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API bancaria.
 *
 * <p>{@code @SpringBootApplication} activa tres cosas a la vez:
 * <ul>
 *   <li>{@code @Configuration}: esta clase puede declarar beans.</li>
 *   <li>{@code @EnableAutoConfiguration}: Spring Boot configura solo lo que encuentra en el
 *       classpath (DataSource para PostgreSQL, JPA, Flyway, Spring MVC…).</li>
 *   <li>{@code @ComponentScan}: busca componentes ({@code @Service}, {@code @RestController}…)
 *       en este paquete y en sus subpaquetes. Por eso la clase vive en la raíz
 *       {@code com.gabrielk.banco} y cada funcionalidad cuelga de ella
 *       ({@code cliente/}, {@code cuenta/}, {@code transferencia/}…).</li>
 * </ul>
 */
@SpringBootApplication
public class BancoApplication {

    public static void main(String[] args) {
        SpringApplication.run(BancoApplication.class, args);
    }

}
