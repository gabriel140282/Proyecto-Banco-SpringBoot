# Banco: API bancaria con Spring Boot

![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-blue)
![Licencia MIT](https://img.shields.io/badge/licencia-MIT-lightgrey)
<!-- Fase 5: insignias de CI (GitHub Actions) y cobertura (JaCoCo) -->

> 🚧 **En desarrollo.** Estado actual: **Fase 0 (puesta en marcha)**. El progreso detallado está en [docs/PROGRESO.md](docs/PROGRESO.md).

## Qué es

Un **banco simulado**: una API REST para abrir cuentas, mover dinero entre ellas, consultar movimientos y generar extractos, con las garantías que se esperan de un sistema financiero: **consistencia, seguridad y trazabilidad**. Más adelante tendrá un frontend web en **Angular**, con back y front en contenedores Docker separados, y **apps móviles nativas** para Android (Kotlin) e iPhone (Swift).

<!-- Fase 5: enlace a la demo desplegada y a Swagger UI -->

## Funcionalidades

| Fase | Contenido | Estado |
|---|---|---|
| 0 · Puesta en marcha | Proyecto base, Docker Compose, configuración y documentación | ✅ |
| 1 · Núcleo | Clientes, cuentas, depósitos, retiradas y transferencias atómicas con bloqueo pesimista | ⏳ |
| 2 · Seguridad | Registro, login con JWT, roles y propiedad de los datos | ⏳ |
| Frontend | Aplicación Angular (login, cuentas, movimientos, transferencias) | ⏳ |
| Móvil | Apps nativas Android (Kotlin) e iOS (Swift), descargables | ⏳ |
| 3 · Banca de verdad | Contabilidad de doble entrada, idempotencia, auditoría y límites | ⏳ |
| 4 · Procesos | Extractos con Spring Batch, 2FA por email, rate limiting y antifraude | ⏳ |
| 5 · Producción | Métricas, caché con Redis, CI/CD y despliegue | ⏳ |

## Stack

- **Java 21** y **Spring Boot 4.2** (Web MVC, Data JPA, Validation)
- **PostgreSQL 16** con el esquema versionado con **Flyway**
- **springdoc-openapi** para Swagger UI
- **JUnit 5, AssertJ, Mockito y Testcontainers** para los tests
- **Docker Compose** para la infraestructura local
- **Angular + Nginx** para el frontend (previsto), en su propio contenedor
- **Kotlin + Jetpack Compose** (Android) y **Swift + SwiftUI** (iOS) para las apps móviles (previsto)

## Estructura del repositorio

```
Proyecto-Banco-SpringBoot/
 ├─ backend/      API REST con Spring Boot (Maven)
 ├─ frontend/     aplicación Angular (prevista, tras la fase 2)
 ├─ android/      app nativa Kotlin (prevista, tras la fase 5)
 ├─ ios/          app nativa Swift (prevista, tras la fase 5)
 ├─ compose.yaml  contenedores de desarrollo (hoy: PostgreSQL)
 └─ docs/         arquitectura, decisiones, API, progreso y diagramas
```

Back y front van en contenedores Docker separados. El porqué está en [docs/DECISIONES.md #9](docs/DECISIONES.md#9-back-y-front-en-contenedores-separados-angular--nginx).

## Arquitectura

Aplicación en capas (Controller → Service → Repository) con **paquetes por funcionalidad**. Más detalle en [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md).

## Decisiones técnicas

Cada decisión importante, con su porqué y las alternativas descartadas, está en [docs/DECISIONES.md](docs/DECISIONES.md).

## Cómo arrancarlo

### Requisitos

- JDK 21
- Docker Desktop (arrancado)

### Opción A: desde el IDE (recomendada)

Abre la carpeta raíz del repositorio y ejecuta `BancoApplication` (en `backend/`). Gracias a `spring-boot-docker-compose`, Spring Boot levanta solo el PostgreSQL de `compose.yaml` (en la raíz) y se conecta a él.

### Opción B: desde la terminal

```bash
docker compose up -d      # desde la raíz: PostgreSQL en localhost:5432 (banco/banco)
cd backend
./mvnw spring-boot:run    # la API en http://localhost:8080
```

### Opción C: sin Docker Compose

Ejecuta `TestBancoApplication` (en `backend/src/test`): arranca la app contra un PostgreSQL desechable de Testcontainers. Al parar la app, los datos se pierden.

### Swagger UI

Con la app arrancada: <http://localhost:8080/swagger-ui.html>

## Tests

```bash
cd backend
./mvnw test
```

Necesitan Docker en marcha: los tests de integración usan un PostgreSQL real con Testcontainers en lugar de una base de datos en memoria. El porqué está en [docs/DECISIONES.md](docs/DECISIONES.md).

## Documentación

| Documento | Contenido |
|---|---|
| [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) | Capas, paquetes y modelo de datos |
| [docs/DECISIONES.md](docs/DECISIONES.md) | Decisiones técnicas y sus motivos |
| [docs/API.md](docs/API.md) | Endpoints, ejemplos y formato de errores |
| [docs/PROGRESO.md](docs/PROGRESO.md) | Checklist de cada fase |
| [docs/ENTREVISTA.md](docs/ENTREVISTA.md) | Preguntas técnicas respondidas con el código del proyecto |
| [docs/diagramas/](docs/diagramas/README.md) | Diagramas PlantUML (despliegue, secuencias, clases, paquetes, capas) |

## Licencia

[MIT](LICENSE)
