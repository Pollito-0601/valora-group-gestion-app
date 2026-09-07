# App de Gestión empresarial Valora

Esta es una app de gestión para Valora Group. Se busca que la aplicación pueda ejecutarse en Windows, Android y web, manteniendo una arquitectura por capas inspirada en Clean Architecture (ver [architecture.md](/docs/architecture.md)).

---

## Objetivo

Agilizar la gestión de Valora Group mediante una aplicación independiente que permita suplir las necesidades de gestión que surjan dentro de la empresa.

---

## Estado actual del proyecto

- Documentación y diseño base definidos.
- Backend/API inicial configurado con Spring Boot.
- Esquema inicial de MySQL definido mediante migraciones Flyway: usuarios, roles, permisos, clientes, empleados, proyectos e historial.
- Próximo paso: implementar las entidades JPA y la lógica de autenticación.
- Meta: versión 1.0 funcional, entregada a inicios de noviembre de 2026 (ver [scope.md](/docs/scope.md) y [roadmap.md](/docs/roadmap.md)).

---

## Stack tecnológico

- **Backend/API:** Java con Spring Boot.
- **Base de datos:** MySQL 8.
- **Web:** Astro con CSS.
- **Windows:** Electron, empaquetando la aplicación web.
- **Android:** Android SDK, consumiendo la API REST.

### Ventajas

- Aprovecha Java en el backend y Android.
- Permite trabajar una arquitectura profesional con API central y múltiples clientes.
- Facilita entregar una versión 1.0 funcional dentro del plazo y mejorar cada plataforma de forma incremental.

---

## Documentación

La documentación necesaria para este proyecto se encuentra en la carpeta [docs.](/docs/)

---

## Ejecución del programa

La aplicación requiere una instancia de MySQL y las variables de entorno `DB_USER`, `DB_PASSWORD` y `JWT_SECRET`. Las instrucciones completas de ejecución se documentarán cuando el backend pueda iniciarse contra la base de datos.
