package com.gabrielk.banco;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

/**
 * Test de humo: comprueba que el contexto de Spring arranca completo contra un PostgreSQL real
 * (Testcontainers), lo que incluye que las migraciones de Flyway se aplican y que el esquema
 * cuadra con las entidades JPA ({@code ddl-auto: validate}).
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class BancoApplicationTests {

    @Test
    void contextLoads() {
        // Si el contexto no arranca, el test falla antes de llegar aquí.
    }

}
