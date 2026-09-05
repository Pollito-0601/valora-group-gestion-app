# Roadmap

> Este roadmap funciona como una guía de planificación y podrá modificarse según el avance real del proyecto, dificultades técnicas o cambios de prioridad.
>
> Meta de entrega: versión 1.0 funcional a inicios de noviembre de 2026 (ver [scope.md](scope.md)).

## Plan por fases (ruta recomendada)

### Fase 1 — API + Base de datos

- Diseñar entidades principales.
- Implementar CRUD completo.
- Implementar login/registro con JWT.
- Implementar roles y permisos básicos (los necesarios para diferenciar Jefes/Directivos, Empleados y Clientes desde el inicio).
- Configurar MySQL 8 y migraciones con Flyway.

### Fase 2 — Web

- Pantalla de login.
- Listado + alta/edición/baja de 1-2 módulos clave.
- Consumo de API desde Astro con CSS.

### Fase 3 — Android

- Login.
- Consultar y registrar datos esenciales.
- Cliente Android desarrollado con Android SDK y conectado a la API REST.

### Fase 4 — Windows

- Empaquetar la versión web con Electron.
- Validar autenticación, navegación y operaciones clave.

### Fase 5 — Calidad y cierre de versión 1.0

- Pruebas funcionales.
- Refinamiento de roles y permisos (casos de borde, administración desde la UI).
- Auditoría y logs.
- Estrategia de backup de base de datos.
