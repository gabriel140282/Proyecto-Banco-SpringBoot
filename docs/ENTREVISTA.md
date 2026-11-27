# Preparación de entrevista

Preguntas técnicas que este proyecto permite responder. La idea es contestarlas **con tus propias palabras y señalando el código del proyecto** donde se aplica cada concepto. Rellena cada respuesta al terminar la fase correspondiente e intenta decirla en voz alta sin mirar.

## Fase 0

### ¿Qué te aporta Testcontainers frente a H2?
*Pista:* tests contra el mismo motor que en producción: bloqueos, tipos, restricciones y SQL reales.
*Dónde:* `TestcontainersConfiguration.java`, [DECISIONES.md #4](DECISIONES.md#4-testcontainers-en-lugar-de-h2)

> Tu respuesta:

### ¿Por qué `ddl-auto: validate` y no `update`?
*Pista:* esquema versionado, migraciones revisables y fallar pronto.
*Dónde:* `application.yml`, [DECISIONES.md #1](DECISIONES.md#1-flyway-gestiona-el-esquema-hibernate-solo-lo-valida)

> Tu respuesta:

### ¿Qué es Open Session in View y por qué lo desactivas?
*Pista:* consultas perezosas fuera de la transacción y N+1 ocultos.
*Dónde:* `application.yml`, [DECISIONES.md #2](DECISIONES.md#2-open-session-in-view-desactivado)

> Tu respuesta:

## Fase 1

### ¿Por qué no usar `double` para el dinero?
*Pista:* en coma flotante binaria, 0,1 + 0,2 ≠ 0,3. `BigDecimal` es decimal exacto y permite controlar la escala y el redondeo.

> Tu respuesta:

### ¿Qué hace `@Transactional` y cuándo no funciona?
*Pista:* es un proxy. No funciona en llamadas internas de la misma clase ni en métodos privados, y por defecto solo hace rollback con excepciones no comprobadas.

> Tu respuesta:

### ¿Bloqueo optimista o pesimista?
*Pista:* `@Version` detecta el conflicto al guardar y obliga a reintentar; `FOR UPDATE` espera. El pesimista va mejor cuando hay mucha contención.

> Tu respuesta:

### ¿Cómo evitas los deadlocks en las transferencias?
*Pista:* bloquear siempre en el mismo orden (por id), transacciones cortas y un tiempo máximo de espera del bloqueo.

> Tu respuesta:

### ¿Qué son los niveles de aislamiento?
*Pista:* READ COMMITTED (el de PostgreSQL por defecto), REPEATABLE READ y SERIALIZABLE; lecturas sucias, no repetibles y fantasma.

> Tu respuesta:

### ¿Qué es el problema N+1 y cómo lo resuelves?
*Pista:* `JOIN FETCH`, `@EntityGraph` o proyecciones a DTO.

> Tu respuesta:

## Fase 2

### ¿Cómo funciona la autenticación con JWT?
> Tu respuesta:

### ¿Diferencia entre 401 y 403?
> Tu respuesta:

### ¿Por qué un cliente que pide la cuenta de otro recibe 404 y no 403?
> Tu respuesta:

## Fase 3

### ¿Por qué contabilidad de doble entrada?
> Tu respuesta:

### ¿Qué es la idempotencia y cómo la implementas?
> Tu respuesta:

## Fase 4

### ¿Por qué el antifraude va en un evento después del commit?
> Tu respuesta:
