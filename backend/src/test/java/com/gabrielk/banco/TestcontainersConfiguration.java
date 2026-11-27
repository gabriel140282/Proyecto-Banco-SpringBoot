package com.gabrielk.banco;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Configuración compartida de Testcontainers para los tests de integración.
 *
 * <p>Levanta un PostgreSQL real en Docker en lugar de una base de datos en memoria (H2). Así los
 * tests prueban el mismo motor que se usa en desarrollo y producción: bloqueos
 * {@code SELECT … FOR UPDATE}, restricciones {@code CHECK}, tipos {@code NUMERIC} y
 * {@code TIMESTAMPTZ}, y el SQL de las migraciones de Flyway.
 *
 * <p>{@code @ServiceConnection} hace que Spring Boot lea la URL, el usuario y la contraseña del
 * contenedor y configure el DataSource con ellos, sin tener que escribir propiedades a mano.
 *
 * <p>Como el contenedor es un bean y Spring cachea el contexto de test, todas las clases de test
 * que importen esta configuración comparten <b>una sola instancia</b> de PostgreSQL, lo que hace
 * la batería mucho más rápida.
 */
@TestConfiguration(proxyBeanMethods = false)
class TestcontainersConfiguration {

    /**
     * La versión de la imagen se fija a la misma que usa {@code compose.yaml} (postgres:16).
     * Con {@code latest}, un test podría pasar en local y fallar en CI (o al revés) por una
     * versión distinta del motor.
     */
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse("postgres:16"));
    }

}
