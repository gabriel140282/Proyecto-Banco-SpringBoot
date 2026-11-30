# Progreso

Regla: no se empieza una fase hasta que la anterior cumple su lista de "terminado" con los tests en verde. Cada parte se desarrolla en su propia rama (`feat/…`) y se integra con un pull request.

## Fase 0 · Puesta en marcha

- [x] Paquete raíz `com.gabrielk.banco` y coordenadas Maven `com.gabrielk:banco`
- [x] `compose.yaml` con PostgreSQL 16, volumen y healthcheck
- [x] `application.yml` (`ddl-auto: validate`, `open-in-view: false`, UTC y variables de entorno)
- [x] Testcontainers con la misma versión de PostgreSQL
- [x] `.gitignore`, licencia y estructura de `docs/`
- [x] `./mvnw test` en verde
- [x] Monorepo: proyecto Spring en `backend/`, `compose.yaml` y `docs/` en la raíz (preparado para `frontend/`)

## Fase 1 · Núcleo bancario

| Parte | Contenido | Rama | Estado |
|---|---|---|---|
| 1.1 | `common/`: excepciones, `GlobalExceptionHandler` (ProblemDetail), utilidad IBAN | `feat/common` | ✅ |
| 1.2 | Migración `V1__esquema_inicial.sql` | `feat/esquema-inicial` | ⏳ |
| 1.3 | `cliente/` completo y tests | `feat/clientes` | ⏳ |
| 1.4 | `cuenta/`: entidad rica, apertura y consulta | `feat/cuentas` | ⏳ |
| 1.5 | Depósitos, retiradas y movimientos paginados | `feat/movimientos` | ⏳ |
| 1.6 | Transferencias con bloqueo pesimista ordenado | `feat/transferencias` | ⏳ |
| 1.7 | Tests de integración, test de concurrencia y colección de Bruno | `test/integracion` | ⏳ |
| 1.8 | Swagger, README y repo público | `docs/fase-1` | ⏳ |

**Terminado cuando…**
- [ ] Todos los endpoints funcionan y aparecen documentados en Swagger UI
- [ ] Todos los tests pasan, incluido el de concurrencia
- [ ] `docker compose up` levanta la base de datos y la app arranca contra ella
- [ ] El README explica qué hace, cómo arrancarlo, por qué `BigDecimal` y por qué ese bloqueo
- [ ] Repo público en GitHub, con una colección de peticiones de ejemplo

## Fase 2 · Seguridad

- [ ] 2.1 Usuario, BCrypt, registro y login con `JwtEncoder`
- [ ] 2.2 `SecurityFilterChain`, roles, propiedad de los datos y `/api/me`
- [ ] 2.3 Refresh tokens (hash en BD), botón Authorize en Swagger y tests 401/403

## Frontend · Angular (ampliación, tras la fase 2)

No está en la guía: es una ampliación propia. Ver [DECISIONES.md #9](DECISIONES.md#9-back-y-front-en-contenedores-separados-angular--nginx).

- [ ] F.1 Crear el proyecto Angular en `frontend/` (el backend ya está en `backend/` desde la fase 0)
- [ ] F.2 Login y registro, interceptor que añade el JWT y renovación con el refresh token
- [ ] F.3 Pantallas: mis cuentas, movimientos paginados y transferencia
- [ ] F.4 Proxy de desarrollo de Angular (`/api` → `localhost:8080`) para no necesitar CORS

## Fase 3 · Banca de verdad

- [ ] 3.1 Asiento/apunte, cuentas internas y migración de `movimiento`
- [ ] 3.2 Conciliación
- [ ] 3.3 Idempotency-Key
- [ ] 3.4 Auditoría y límites diarios

## Fase 4 · Procesos, 2FA y antifraude

- [ ] 4.1 Extractos con Spring Batch
- [ ] 4.2 2FA por email (Mailpit)
- [ ] 4.3 Rate limiting con Bucket4j
- [ ] 4.4 Antifraude con eventos AFTER_COMMIT

## Fase 5 · Producción

- [ ] 5.1 Actuator, Micrometer, Prometheus, Grafana y logs JSON
- [ ] 5.2 Caché con Redis
- [ ] 5.3 Dockerfile multi-etapa del backend y perfiles
- [ ] 5.3b Dockerfile del frontend (Node compila → Nginx sirve y hace de proxy de `/api`) y `compose.yaml` completo: db + backend + frontend
- [ ] 5.4 GitHub Actions, JaCoCo y despliegue

## Móvil · Android e iOS nativas (ampliación, tras la fase 5)

No está en la guía: es una ampliación propia. Ver [DECISIONES.md #10](DECISIONES.md#10-apps-móviles-nativas-kotlin-android-y-swift-ios).

- [ ] M.1 Android: proyecto Kotlin + Jetpack Compose en `android/`, cliente Retrofit y login JWT con los tokens en Android Keystore
- [ ] M.2 Android: cuentas, movimientos, transferencias y desbloqueo con huella (`BiometricPrompt`)
- [ ] M.3 iOS: proyecto Swift + SwiftUI en `ios/`, cliente `URLSession` y login JWT con los tokens en Keychain
- [ ] M.4 iOS: cuentas, movimientos, transferencias y Face ID (`LocalAuthentication`)
- [ ] M.5 Distribución: APK firmado en GitHub Releases (keystore fuera del repo), instalación en iPhone con Xcode y vídeo de demo en el README
