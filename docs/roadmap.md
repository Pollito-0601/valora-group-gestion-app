# Roadmap

> Este roadmap funciona como una guía de planificación y podrá modificarse según el avance real del proyecto, dificultades técnicas o cambios de prioridad.

## Plan por fases (ruta recomendada)

### Fase 1 — API + Base de datos

- Diseñar entidades principales.
- Implementar CRUD completo.
- Implementar login/registro con JWT.
- Configurar MySQL 8 y migraciones con Flyway.

### Fase 2 — Web MVP

- Pantalla de login.
- Listado + alta/edición/baja de 1-2 módulos clave.
- Consumo de API desde Astro (o frontend inicial simple).

### Fase 3 — Android MVP

- Login.
- Consultar y registrar datos esenciales.
- Cliente Android en Java con Retrofit/OkHttp.

### Fase 4 — Windows

- Empaquetar la versión web con Tauri o Electron.
- Validar autenticación, navegación y operaciones clave.

### Fase 5 — Calidad

- Pruebas funcionales.
- Roles y permisos.
- Auditoría y logs.
- Estrategia de backup de base de datos.
