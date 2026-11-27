package com.gabrielk.banco;

import org.springframework.boot.SpringApplication;

/**
 * Arranca la aplicación en local usando el PostgreSQL de Testcontainers en lugar del de
 * {@code compose.yaml}.
 *
 * <p>Útil para probar la API a mano sin tener que levantar Docker Compose: al ejecutar este
 * {@code main} desde el IDE, se crea un contenedor de PostgreSQL desechable y la aplicación se
 * conecta a él. Al parar la aplicación, el contenedor (y sus datos) desaparecen.
 */
public class TestBancoApplication {

    public static void main(String[] args) {
        SpringApplication.from(BancoApplication::main)
                .with(TestcontainersConfiguration.class)
                .run(args);
    }

}
