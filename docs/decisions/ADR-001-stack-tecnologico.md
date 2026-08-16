# ADR-001: Stack tecnológico principal

## Estado

Aceptado

## Fecha

11/08/2026

## Contexto

El proyecto debe entregar un MVP funcional para Windows, Android y web con una arquitectura cliente-servidor y una API central.

Se prioriza una ruta práctica que aproveche Java en backend y Android, permita un arranque rápido en web y facilite empaquetar la experiencia para escritorio.

La decisión define el stack principal para iniciar el MVP y organizar las primeras fases de desarrollo.

## Opciones consideradas

### Opción 1 — Backend Java + Web + Android nativo + Windows empaquetado

Utilizar Spring Boot para backend/API, MySQL 8 como base de datos, Astro (o frontend simple) para web, Android nativo en Java consumiendo REST y empaquetar web en Windows con Tauri o Electron.

**Ventajas:**

- Aprovecha Java al máximo.
- Permite una arquitectura profesional con API central y múltiples clientes.
- Facilita sacar un MVP rápido y mejorar UX por plataforma.

**Desventajas:**

- Requiere mantener más de un cliente (web y Android).
- Windows depende inicialmente de una app web empaquetada.

### Opción 2 — Stack único C#/.NET en todas las plataformas

Usar .NET para backend, web y clientes de escritorio/móvil.

**Ventajas:**

- Menor diversidad de tecnologías.
- Posible mayor reutilización de componentes UI.

**Desventajas:**

- Menor alineación con enfoque Java/Android del equipo actual.
- Mayor riesgo de curva de aprendizaje en esta etapa.

### Opción 3 — Solo web para todas las plataformas

Construir únicamente la web y usarla en todas las plataformas.

**Ventajas:**

- Menor complejidad inicial.
- Salida rápida.

**Desventajas:**

- Menor capacidad para una app Android nativa.
- No cubre completamente el objetivo de app por plataforma.

## Decisión

Se elige la **Opción 1**.

El stack principal será:

- Backend/API: Java + Spring Boot.
- Seguridad: Spring Security + JWT.
- Persistencia: Spring Data JPA (Hibernate) + Bean Validation.
- Documentación de API: OpenAPI/Swagger.
- Base de datos: MySQL 8 con migraciones Flyway.
- Web: Astro (o frontend simple al inicio).
- Android: Java nativo + Retrofit/OkHttp.
- Windows: app web empaquetada con Tauri o Electron.
- Infra: Docker para API + MySQL y GitHub Actions para CI/CD.

## Consecuencias

### Positivas

- El backend y Android comparten el mismo lenguaje base (Java).
- Se mantiene una API central para sincronización entre plataformas.
- Permite entregar MVP incremental por fases.

### Negativas

- Aumenta la coordinación entre múltiples clientes.
- Requiere definir y cuidar manejo de token/sesión en cada plataforma.
- El empaquetado desktop depende del frontend web.