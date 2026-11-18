# App de Gestión empresarial Valora

Esta es una app de gestión para Valora Group. Se busca que la aplicación pueda ejecutarse en Windows, Android y web, manteniendo una arquitectura por capas inspirada en Clean Architecture (ver [architecture.md](/docs/architecture.md)).

---

## Objetivo

Agilizar la gestión de Valora Group mediante una aplicación independiente que permita suplir las necesidades de gestión que surjan dentro de la empresa.

---

## Estado actual del proyecto

- Documentación y diseño base definidos.
- Backend/API configurado con Spring Boot y Java 21.
- Entidades JPA y repositorios de persistencia implementados.
- Esquema inicial de MySQL administrado mediante migraciones Flyway: usuarios, roles, permisos, clientes, empleados, proyectos e historial.
- Autenticación stateless mediante JWT, contraseñas con BCrypt y autorización basada en roles.
- Gestión inicial de roles disponible mediante la API REST.
- CRUD completos para los objetos.
- Se garantiza que un cliente que tenga un proyecto activo tenga una cuenta, y que se desactive luego de 10 días en caso de finalizar su proyecto.
- Entrega de contraseña temporal por correo.
- Restricción de acceso por tokens usando blacklist.
- Ejecución de pruebas unitarias para garantizar el funcionamiento de logica de negocio y bloqueo de tokens.
- Versión inicial de la API REST finalizada.
- Versión actual: 0.1.0 (MVP - API REST finalizada y Web en desarrollo).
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

La aplicación requiere JDK 21, Maven y una instancia de MySQL. Configura las variables de entorno `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` y `JWT_SECRET` antes de iniciar el backend.

Puedes ejecutar la aplicación con:

```powershell
mvn spring-boot:run
```

Flyway aplicará automáticamente las migraciones disponibles en `src/main/resources/db/migration`. Para ejecutar las pruebas:

```powershell
mvn test
```
