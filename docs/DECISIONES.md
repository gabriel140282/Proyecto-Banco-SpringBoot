# Decisiones técnicas

Registro de las decisiones de diseño del proyecto. Cada entrada responde a tres preguntas: **qué** se decidió, **por qué** y **qué alternativa se descartó**. Es la base para defender el proyecto en una entrevista.

## Índice

| # | Decisión | Fase |
|---|---|---|
| 1 | [Flyway gestiona el esquema; Hibernate solo lo valida](#1-flyway-gestiona-el-esquema-hibernate-solo-lo-valida) | 0 |
| 2 | [Open Session in View desactivado](#2-open-session-in-view-desactivado) | 0 |
| 3 | [Fechas siempre en UTC](#3-fechas-siempre-en-utc) | 0 |
| 4 | [Testcontainers en lugar de H2](#4-testcontainers-en-lugar-de-h2) | 0 |
| 5 | [Versión de PostgreSQL fijada](#5-versión-de-postgresql-fijada) | 0 |
| 6 | [Paquetes por funcionalidad](#6-paquetes-por-funcionalidad) | 0 |
| 7 | [Configuración por variables de entorno](#7-configuración-por-variables-de-entorno) | 0 |
| 8 | [Parches de seguridad en dependencias](#8-parches-de-seguridad-en-dependencias) | 0 |
| 9 | [Back y front en contenedores separados (Angular + Nginx)](#9-back-y-front-en-contenedores-separados-angular--nginx) | 0 (se construye en la 5) |
| 10 | [Apps móviles nativas: Kotlin (Android) y Swift (iOS)](#10-apps-móviles-nativas-kotlin-android-y-swift-ios) | 0 (se construye tras la 5) |
| 11 | [Excepciones no comprobadas y un único handler con ProblemDetail](#11-excepciones-no-comprobadas-y-un-único-handler-con-problemdetail) | 1 |
| 12 | [IBAN aleatorio con entidad ficticia](#12-iban-aleatorio-con-entidad-ficticia) | 1 |

---

## 1. Flyway gestiona el esquema; Hibernate solo lo valida

**Decisión:** `spring.jpa.hibernate.ddl-auto: validate`. Las tablas se crean con migraciones SQL versionadas (`db/migration/V1__…`, `V2__…`).

**Por qué:**
- El esquema queda versionado en Git junto al código, y cada cambio es un fichero nuevo que se aplica igual en todos los entornos.
- `ddl-auto: update` no sabe renombrar columnas ni migrar datos, y puede dejar el esquema en un estado que nadie ha revisado.
- Con `validate`, si una entidad no cuadra con la tabla, la aplicación **no arranca**. Es preferible fallar al arrancar que fallar con una petición real.

**Regla:** una migración que ya se ha aplicado no se edita nunca. Cualquier cambio va en una migración nueva.

## 2. Open Session in View desactivado

**Decisión:** `spring.jpa.open-in-view: false`.

**Por qué:** con OSIV activado (el valor por defecto en Spring Boot), la sesión de Hibernate sigue abierta hasta que se escribe la respuesta HTTP. Si el controlador o el serializador JSON tocan una relación perezosa, se lanzan consultas **fuera de la transacción** y sin que se note (problemas N+1 ocultos). Al desactivarlo, esos accesos fallan con `LazyInitializationException` durante el desarrollo, lo que obliga a cargar explícitamente lo necesario en el servicio (`JOIN FETCH`, `@EntityGraph` o proyecciones a DTO).

## 3. Fechas siempre en UTC

**Decisión:** en Java se usa `Instant` y en PostgreSQL `TIMESTAMPTZ`. Además, `hibernate.jdbc.time_zone: UTC`.

**Por qué:** un `Instant` es un punto exacto en el tiempo, sin ambigüedad. Si se guardan horas locales, el cambio de horario de verano o un servidor en otra zona producen datos inconsistentes. La zona horaria se aplica solo al **mostrar** los datos (por ejemplo, en los extractos).

## 4. Testcontainers en lugar de H2

**Decisión:** los tests de integración usan un PostgreSQL real en Docker.

**Por qué:** H2 no se comporta como PostgreSQL en lo que más importa en este proyecto: `SELECT … FOR UPDATE`, restricciones `CHECK`, `NUMERIC` y `TIMESTAMPTZ`, y la sintaxis de las migraciones. Un test que pasa en H2 puede fallar en producción.

**Coste asumido:** los tests necesitan Docker y tardan algo más. Para compensarlo, todas las clases de test comparten un único contenedor (el contexto de Spring se cachea).

## 5. Versión de PostgreSQL fijada

**Decisión:** `postgres:16` en `compose.yaml` y en Testcontainers, nunca `latest`.

**Por qué:** con `latest`, la versión cambia sin aviso. Un test podría pasar en local con una versión y fallar en CI con otra. Las builds tienen que ser reproducibles.

## 6. Paquetes por funcionalidad

**Decisión:** `cliente/`, `cuenta/`, `transferencia/`… en lugar de `controllers/`, `services/`, `repositories/`.

**Por qué:** lo que cambia junto vive junto. Para tocar las transferencias no hace falta saltar entre cuatro carpetas. Además, las clases internas de una funcionalidad pueden ser *package-private*, de modo que otras partes del código no dependan de ellas.

## 7. Configuración por variables de entorno

**Decisión:** `application.yml` usa `${VARIABLE:valor-por-defecto}`. Los valores por defecto solo sirven para desarrollo local.

**Por qué:** las contraseñas y las claves no se guardan nunca en el repositorio. En producción se inyectan por variables de entorno, y el mismo artefacto (jar o imagen Docker) sirve para cualquier entorno. `.env` está en `.gitignore`.

## 8. Parches de seguridad en dependencias

**Decisión:** cuando una librería que gestiona Spring Boot tiene un CVE corregido y la versión de Spring Boot más reciente aún no trae el arreglo, se sobrescribe **solo la propiedad de esa librería** en el `<properties>` de `backend/pom.xml` (por ejemplo `<postgresql.version>`), con un comentario que nombra los CVE.

**Por qué:**
- Spring Boot prueba juntas las versiones de su BOM. Cambiar una sola propiedad mantiene todo lo demás alineado. Declarar la librería suelta con `<version>` en la dependencia, en cambio, se olvida y se queda anclada para siempre.
- La propiedad se borra en cuanto una versión de Spring Boot traiga el arreglo. El comentario del `pom.xml` lo recuerda.

**Estado (27-11-2026, Spring Boot 4.2.0)**, detectado con el Package Checker de IntelliJ (Mend.io):

| Librería | De → a | CVE | Alcance |
|---|---|---|---|
| `org.postgresql:postgresql` | 42.7.14 → 42.7.15 | CVE-2026-134841/134842/134843/134844, entre otros | runtime |
| `tomcat-embed-*` | 11.0.27 → 11.0.29 | CVE-2026-116561/118028/116830/118233, entre otros | compile |
| `commons-codec` | 1.22.1 → 1.23.0 | CVE-2026-119078/124077 | solo tests (vía Testcontainers) |

**Riesgo aceptado:** `com.vaadin.external.google:android-json` (CVE-2026-110974, DoS por JSON muy anidado). No existe versión corregida. Llega solo en **tests** a través de `jsonassert` (`spring-boot-starter-webmvc-test`), no entra en el jar de producción y solo procesa JSON que escriben los propios tests. Se marca como ignorado en IntelliJ y se revisa al subir de versión Spring Boot.

**Comprobación:** `./mvnw dependency:tree` (desde `backend/`) muestra las versiones efectivas. En la fase 5, la CI de GitHub Actions comprobará las dependencias en cada push.

## 9. Back y front en contenedores separados (Angular + Nginx)

![Contenedores](diagramas/svg/10-contenedores.svg)

**Decisión:** el proyecto tendrá un frontend en **Angular** (ampliación sobre la guía, que solo pide la API). Back y front viven en el **mismo repositorio**, cada uno en su carpeta y con **su propio contenedor Docker**:

```
Proyecto-Banco-SpringBoot/
 ├─ backend/      proyecto Spring Boot + Dockerfile (JRE 21 + jar)
 ├─ frontend/     proyecto Angular + Dockerfile (Node compila → Nginx sirve)
 ├─ compose.yaml  db + backend + frontend
 └─ docs/
```

**Por qué:**
- **Contenedores separados:** cada parte tiene su ciclo de vida. Se puede reconstruir y redesplegar el front sin tocar el back (y al revés), y cada imagen lleva solo lo que necesita: el back no lleva Node y el front no lleva Java.
- **Nginx en el contenedor del front:** sirve los ficheros estáticos que genera `ng build` y hace de **proxy inverso** de `/api/**` hacia el back. El navegador ve la web y la API en el **mismo origen**, así que no hace falta configurar CORS. Además, en producción solo se expone el puerto del front.
- **Mismo repositorio (monorepo):** un único enlace para el portfolio y un solo `docker compose up` que levanta todo. Un cambio que toca la API y la pantalla que la usa va en el mismo pull request.
- **Angular:** muy usado junto a Spring en empresas españolas (banca, consultoras). Es TypeScript con estructura fija (módulos, servicios, inyección de dependencias), una forma de trabajar parecida a la de Spring.

**Alternativas descartadas:**
- *Servir el front desde Spring Boot* (`src/main/resources/static`): un solo contenedor, pero mezcla las dos compilaciones y obliga a redesplegar el back por cada cambio visual.
- *Dos repositorios:* más independencia, pero el `compose.yaml` que une ambos tendría que vivir en uno de los dos y el portfolio quedaría partido.

**Cuándo:**
- **Ya (fase 0):** el proyecto Spring vive en `backend/` desde antes del primer commit, así que el historial nace con la estructura definitiva. `compose.yaml` se queda en la raíz y la app lo encuentra con `spring.docker.compose.file: ../compose.yaml`.
- **Después de la fase 2:** se crea el proyecto Angular en `frontend/`. Va después del login con JWT porque sin él las pantallas de un banco no tienen sentido.
- **Fase 5:** los Dockerfile multi-etapa de los dos y el `compose.yaml` completo.

## 10. Apps móviles nativas: Kotlin (Android) y Swift (iOS)

**Decisión:** además de la web, el banco tendrá dos apps móviles **nativas**, descargables y completas (ampliación sobre la guía):

| | Android | iPhone (iOS) |
|---|---|---|
| Lenguaje e interfaz | Kotlin + Jetpack Compose | Swift + SwiftUI |
| Llamadas a la API | Retrofit + OkHttp (corrutinas) | `URLSession` con `async/await` |
| Dónde se guardan los tokens | Android Keystore (cifrado) | Keychain |
| Desbloqueo biométrico | `BiometricPrompt` (huella/cara) | `LocalAuthentication` (Face ID/Touch ID) |
| IDE | Android Studio | Xcode (solo existe en macOS) |
| Carpeta del repo | `android/` | `ios/` |

Las dos consumen **la misma API REST** que la web (`https://…/api/**`, JSON y JWT de la fase 2). El backend no cambia por tener apps.

**Por qué nativas:** es como trabajan los bancos de verdad, y demuestra dominar las dos plataformas (sus lenguajes, su ciclo de vida y su almacenamiento seguro), no solo una capa web.

**Alternativas descartadas:**
- *Capacitor + Angular:* reutiliza la web y un único código, pero la app es una web dentro de un contenedor nativo.
- *Flutter:* un solo código para las dos plataformas, pero es otro lenguaje (Dart) y otro proyecto además de la web.

**Coste asumido:** hay tres interfaces (web, Android e iOS) que mantener sobre la misma API.

**Distribución (sin coste):**
- **Android:** APK de *release* firmado, publicado en **GitHub Releases**. Cualquiera lo instala activando "instalar apps de origen desconocido". El *keystore* de firma **nunca** se sube al repositorio.
- **iPhone:** instalación desde Xcode en un iPhone propio con un Apple ID gratuito. La firma caduca a los 7 días y hay que reinstalar. Para enseñarla a otros: simulador de iOS y un vídeo de demo en el README.
- **No se publica en las tiendas:** Apple exige que las apps de banca las publique la entidad que presta el servicio (guía de revisión 5.1.1(ix)), y Google Play es igual de estricto con las apps financieras. Si algún día hiciera falta repartir la app de iPhone a otros, la opción sería TestFlight con el Apple Developer Program (99 $/año).

**Consecuencias en el backend:**
- **Sin CORS:** CORS es una regla de los navegadores, y las apps nativas no la aplican.
- **API compatible hacia atrás:** una app instalada no se actualiza sola. Si un endpoint cambia de forma incompatible, se crea uno nuevo en vez de romper el existente.
- **Necesita estar desplegada:** para que la app funcione en un móvil real fuera de casa, el backend tiene que estar desplegado con HTTPS (fase 5). En desarrollo: el emulador de Android llega al Mac por `http://10.0.2.2:8080`, el simulador de iOS por `http://localhost:8080`, y un móvil real por la IP del Mac en la red local. El HTTP sin cifrar solo se permite en las compilaciones de depuración.
- **Aviso de app de demostración:** la app se presenta claramente como un banco simulado, sin parecerse a ninguna entidad real.

**Cuándo:** después de la fase 5, cuando la API está completa y desplegada. Hacerlo antes obligaría a rehacer pantallas cada vez que cambie la API.

## 11. Excepciones no comprobadas y un único handler con ProblemDetail

**Decisión:** todas las excepciones de negocio heredan de `BancoException extends RuntimeException` (`common/excepcion/`). Un único `GlobalExceptionHandler` (`@RestControllerAdvice`) las traduce a HTTP con el formato `ProblemDetail` (RFC 9457).

**Por qué:**
- **No comprobadas:** `@Transactional` solo hace rollback por defecto ante `RuntimeException`. Con una excepción comprobada, una transferencia que falla a mitad se guardaría a medias. Además, se evita arrastrar `throws` por todas las capas.
- **Las excepciones no conocen HTTP:** `SaldoInsuficienteException` no sabe que es un 422. La traducción vive solo en el handler, de modo que el dominio no depende de la web (la misma excepción serviría en un proceso batch de la fase 4).
- **Errores inesperados:** el cliente recibe un 500 genérico con un `idError`. El log guarda la traza completa con ese mismo `idError`. Nunca se devuelven trazas: revelarían clases, versiones y consultas a un atacante.
- **Logs:** `WARN` sin traza para las reglas de negocio rechazadas (es el sistema funcionando bien) y `ERROR` con traza para los fallos. Los IBAN se registran enmascarados.

## 12. IBAN aleatorio con entidad ficticia

**Decisión:** `common/iban/Iban` genera IBAN españoles válidos con la entidad `9999`, la oficina `0001` y un número de cuenta de 10 dígitos **aleatorio**, generado con `SecureRandom`. Calcula los dígitos de control nacionales y los del IBAN (módulo 97, ISO 13616).

**Por qué:**
- **Entidad ficticia:** el banco es simulado; usar el código de un banco real sería hacerse pasar por él.
- **Aleatorio y no secuencial:** las cuentas se identifican por IBAN precisamente para que no se puedan adivinar. Un número secuencial (el id + 1) anularía esa ventaja.
- **`SecureRandom` y no `Random`:** la salida de `Random` se puede predecir a partir de valores anteriores. `SecureRandom` no.

**Unicidad:** que sea aleatorio no garantiza que sea único. El servicio de cuentas (parte 1.4) comprueba que no exista y reintenta si coincide, y la columna `iban` tiene una restricción `UNIQUE` como última garantía.

**Enmascarado:** en los logs, `ES76****0123` (país, control y los 4 últimos dígitos).

