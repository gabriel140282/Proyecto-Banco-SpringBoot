# Arquitectura

> Todos los diagramas (PlantUML) están en [diagramas/](diagramas/README.md).

## Capas

![Capas](diagramas/svg/07-capas.svg)

```
   Cliente HTTP (Swagger UI, Bruno, frontend)
            │  JSON (DTOs)
   ┌────────▼────────┐
   │   Controller    │  valida la entrada, traduce DTO ⇄ dominio, códigos HTTP
   ├─────────────────┤
   │     Service     │  reglas de negocio y @Transactional
   ├─────────────────┤
   │   Repository    │  Spring Data JPA
   └────────┬────────┘
            │  SQL
        PostgreSQL       (esquema versionado con Flyway)
```

| Capa | Responsabilidad | Lo que NO hace |
|---|---|---|
| **Controller** | Recibe la petición, valida el DTO (`@Valid`), llama al servicio y elige el código HTTP | Lógica de negocio. Devolver entidades. |
| **Service** | Orquesta el caso de uso y define el límite de la transacción (`@Transactional`) | Conocer HTTP (ni `ResponseEntity` ni códigos de estado) |
| **Entidad (dominio)** | Protege sus propias reglas (por ejemplo, `Cuenta.cargar()` comprueba el saldo) | Acceder a la base de datos |
| **Repository** | Acceso a datos con Spring Data JPA y consultas con bloqueo | Reglas de negocio |

## Paquetes por funcionalidad

El código se agrupa por funcionalidad, no por tipo técnico. Todo lo relativo a las cuentas está junto en `cuenta/`, en lugar de repartido entre `controllers/`, `services/` y `repositories/`.

![Paquetes](diagramas/svg/06-paquetes.svg)

```
com.gabrielk.banco
 ├─ BancoApplication
 ├─ cliente/        Cliente, ClienteController, ClienteService, ClienteRepository, dto/
 ├─ cuenta/         (fase 1)
 ├─ movimiento/     (fase 1)
 ├─ transferencia/  (fase 1)
 ├─ seguridad/      (fase 2)
 ├─ contabilidad/   (fase 3: asientos y apuntes)
 ├─ extractos/      (fase 4)
 └─ common/         excepciones, GlobalExceptionHandler, configuración
```

## Modelo de datos

> Se completará en la fase 1 con el diagrama de `cliente`, `cuenta` y `movimiento`.

## Infraestructura

| Entorno | Base de datos | Cómo se levanta |
|---|---|---|
| Desarrollo | PostgreSQL 16 en Docker | `compose.yaml` (automático al arrancar desde el IDE) |
| Tests | PostgreSQL 16 desechable | Testcontainers (`TestcontainersConfiguration`) |
| Producción | PostgreSQL gestionado | Variables de entorno (fase 5) |

### Contenedores (previsto)

Back y front irán en **contenedores separados**: el frontend Angular lo sirve Nginx, que además reenvía `/api/**` al backend Spring Boot. Motivos y calendario en [DECISIONES.md #9](DECISIONES.md#9-back-y-front-en-contenedores-separados-angular--nginx).

![Contenedores](diagramas/svg/10-contenedores.svg)

| Contenedor | Imagen | Puerto | Estado |
|---|---|---|---|
| `db` | `postgres:16` | 5432 | ✅ existe (`compose.yaml`) |
| `backend` | Dockerfile en `backend/` (JRE 21 + jar) | 8080 | ⏳ fase 5 |
| `frontend` | Dockerfile en `frontend/` (Node compila → Nginx) | 80 | ⏳ tras la fase 2 (app) y fase 5 (imagen) |

### Clientes de la API

| Cliente | Tecnología | Cómo llega a la API | Estado |
|---|---|---|---|
| Web | Angular, servido por Nginx | Mismo origen, Nginx reenvía `/api/**` | ⏳ tras la fase 2 |
| Android | Kotlin + Jetpack Compose (`android/`) | HTTPS a `/api/**`, JWT en Keystore | ⏳ tras la fase 5 |
| iPhone | Swift + SwiftUI (`ios/`) | HTTPS a `/api/**`, JWT en Keychain | ⏳ tras la fase 5 |
| Desarrollo | Swagger UI, Bruno | Directo a `:8080` | ✅ Swagger disponible |

Los cuatro usan la misma API REST. Motivos de las apps nativas en [DECISIONES.md #10](DECISIONES.md#10-apps-móviles-nativas-kotlin-android-y-swift-ios).

### Desarrollo local

![Entorno de desarrollo](diagramas/svg/01-entorno-desarrollo.svg)

### Tests

![Entorno de tests](diagramas/svg/02-entorno-tests.svg)

### De dónde sale la conexión a la base de datos

![Resolución del DataSource](diagramas/svg/08-resolucion-datasource.svg)
