# Diagramas

Diagramas del proyecto en **PlantUML** (`.puml`). Cada uno tiene su imagen generada en [`svg/`](svg), que es la que se muestra en GitHub.

## Índice

| # | Diagrama | Tipo | Qué muestra | Fase |
|---|---|---|---|---|
| 01 | [Entorno de desarrollo](01-entorno-desarrollo.puml) | Despliegue | Piezas que intervienen al arrancar la app en local con Docker Compose | 0 |
| 02 | [Entorno de tests](02-entorno-tests.puml) | Despliegue | Cómo los tests usan un PostgreSQL real con Testcontainers | 0 |
| 03 | [Secuencia de arranque](03-secuencia-arranque.puml) | Secuencia | Orden de arranque: compose → pool → Flyway → Hibernate → Tomcat | 0 |
| 04 | [Secuencia del test](04-secuencia-test.puml) | Secuencia | Ejecución de `BancoApplicationTests` y reutilización del contexto | 0 |
| 05 | [Clases](05-clases.puml) | Clases | Clases Java existentes y sus relaciones | 0 |
| 06 | [Paquetes](06-paquetes.puml) | Paquetes | Paquetes por funcionalidad: existentes y previstos | 0 |
| 07 | [Capas](07-capas.puml) | Componentes | Convención Controller → Service → Repository y sus reglas | 0 |
| 08 | [Resolución del DataSource](08-resolucion-datasource.puml) | Actividad | De dónde sale la conexión a la BD según cómo se arranque | 0 |
| 09 | [Estructura del repositorio](09-estructura-repositorio.puml) | WBS | Ficheros y carpetas del proyecto | 0 |
| 10 | [Contenedores y clientes](10-contenedores.puml) | Despliegue | Arquitectura prevista: db, backend y frontend (Angular + Nginx) en contenedores separados, y apps nativas Android/iOS | 0 (previsto) |

`_estilo.puml` no es un diagrama: contiene el estilo común que incluyen todos los demás (`!include _estilo.puml`).

## Vista previa

### 01 · Entorno de desarrollo
![Entorno de desarrollo](svg/01-entorno-desarrollo.svg)

### 02 · Entorno de tests
![Entorno de tests](svg/02-entorno-tests.svg)

### 03 · Secuencia de arranque
![Secuencia de arranque](svg/03-secuencia-arranque.svg)

### 04 · Secuencia del test
![Secuencia del test](svg/04-secuencia-test.svg)

### 05 · Clases
![Clases](svg/05-clases.svg)

### 06 · Paquetes
![Paquetes](svg/06-paquetes.svg)

### 07 · Capas
![Capas](svg/07-capas.svg)

### 08 · Resolución del DataSource
![Resolución del DataSource](svg/08-resolucion-datasource.svg)

### 09 · Estructura del repositorio
![Estructura del repositorio](svg/09-estructura-repositorio.svg)

### 10 · Contenedores y clientes (previsto)
![Contenedores](svg/10-contenedores.svg)

## Cómo editarlos y regenerarlos

**En IntelliJ:** instala el plugin *PlantUML Integration* y abre cualquier `.puml` para ver la vista previa en vivo. No hace falta Graphviz: el estilo común activa `!pragma layout smetana`, el motor de layout interno de PlantUML.

**Desde la terminal** (para regenerar los SVG después de un cambio):

```bash
# Descarga única del jar de PlantUML (desde Maven Central)
curl -Lo plantuml.jar https://repo1.maven.org/maven2/net/sourceforge/plantuml/plantuml/1.2026.10/plantuml-1.2026.10.jar

# Desde docs/diagramas/
java -jar plantuml.jar -tsvg -charset UTF-8 -o svg [0-9]*.puml
```

**Convención:** `NN-nombre.puml`, numerados por orden de lectura. Al terminar cada fase se añaden los diagramas nuevos (modelo de datos, secuencia de la transferencia…) y se actualizan los que hayan cambiado.
