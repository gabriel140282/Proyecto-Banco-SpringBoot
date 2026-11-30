# API

La documentación interactiva y siempre actualizada está en **Swagger UI**: <http://localhost:8080/swagger-ui.html> (con la app arrancada). Este documento resume los endpoints y las convenciones.

## Convenciones

- **Formato:** JSON. Los importes viajan como *string* con dos decimales (`"150.00"`) para no perder precisión al pasar por tipos de coma flotante en el cliente.
- **Fechas:** ISO-8601 en UTC (`"2026-11-27T13:45:10Z"`).
- **Identificación de cuentas:** por IBAN, nunca por id interno (un id incremental se puede adivinar).
- **Paginación:** `?page=0&size=20`.
- **Errores:** formato `ProblemDetail` (RFC 9457). Nunca se devuelven trazas de error.

## Endpoints

> Se documentarán a medida que se implementen (fase 1).

| Método | Ruta | Descripción | Éxito | Fase |
|---|---|---|---|---|
| POST | `/api/clientes` | Crear un cliente | 201 | 1 |
| GET | `/api/clientes/{id}` | Datos del cliente | 200 | 1 |
| GET | `/api/clientes/{id}/cuentas` | Cuentas del cliente | 200 | 1 |
| POST | `/api/cuentas` | Abrir una cuenta | 201 | 1 |
| GET | `/api/cuentas/{iban}` | Datos y saldo | 200 | 1 |
| POST | `/api/cuentas/{iban}/depositos` | Ingresar dinero | 201 | 1 |
| POST | `/api/cuentas/{iban}/retiradas` | Sacar dinero | 201 | 1 |
| POST | `/api/transferencias` | Transferir entre cuentas | 201 | 1 |
| GET | `/api/cuentas/{iban}/movimientos` | Movimientos paginados | 200 | 1 |

## Errores

| Situación | Código | Excepción |
|---|---|---|
| Validación de entrada | 400 | `MethodArgumentNotValidException` (Spring) |
| Cliente o cuenta inexistente | 404 | `RecursoNoEncontradoException` |
| Email duplicado | 409 | `ConflictoException` |
| Saldo insuficiente | 422 | `SaldoInsuficienteException` |
| Cuenta bloqueada o misma cuenta | 422 | `OperacionNoPermitidaException` |

Además de los campos estándar, hay dos propiedades extra:

- **`errores`** (solo en el 400 de validación): un mapa campo → mensaje, para marcar cada campo en el formulario.
- **`idError`** (solo en el 500): un identificador que aparece también en el log del servidor, para localizar el fallo.

Ejemplo:

```json
{
  "type": "https://banco.example/errores/saldo-insuficiente",
  "title": "Saldo insuficiente",
  "status": 422,
  "detail": "La cuenta ES76… tiene 100.00 EUR y la operación requiere 150.00 EUR",
  "instance": "/api/transferencias"
}
```
