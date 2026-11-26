# Arquitectura del sistema

## Objetivo

Definir la estructura general de la aplicación de gestión de Valora Group y la forma en que se comunicarán sus principales componentes.

---

## Arquitectura propuesta

El sistema utilizará una arquitectura cliente-servidor, donde las aplicaciones de Windows, Android y web accederán a un backend común encargado de procesar la lógica del sistema y comunicarse con la base de datos.

```text
Windows ─────┐
             │
Android ─────┼──> Backend / API ───> Base de datos
             │
Web ─────────┘
```

### Componentes sugeridos

1. **API central (Spring Boot)**
   - Autenticación con JWT.
   - CRUD de entidades principales.
   - Reglas de negocio en el servidor.
2. **Base de datos central (MySQL 8)**
   - Modelo relacional normalizado.
   - Migraciones con Flyway o Liquibase.
3. **Clientes**
   - Web con Astro y CSS.
   - Android nativo con Android SDK, consumiendo la API REST.
   - Windows empaquetando la web con Electron.
4. **Infraestructura**
   - Docker para API + MySQL.
   - GitHub Actions para CI/CD.

---

## Capas principales

### Presentación

Contendrá las interfaces utilizadas por los usuarios.

Se contemplan tres plataformas:

- Windows.
- Android.
- Web.

Siempre que sea posible, se buscará reutilizar componentes y lógica entre las diferentes plataformas.

### Aplicación

Contendrá los casos de uso y la lógica necesaria para coordinar las operaciones del sistema.

Esta capa no deberá depender directamente de la interfaz utilizada por el usuario.

### Dominio

Contendrá las entidades y reglas principales relacionadas con el funcionamiento de Valora Group.

En este modelo, Usuario representará una cuenta de acceso, Cliente representará a la persona o entidad para la cual se desarrolla un proyecto y Empleado representará a una persona que trabaja para Valora Group.

Ejemplos:

- Usuarios.
- Clientes.
- Empleados.
- Roles y permisos.
- Proyectos.

### Infraestructura

Contendrá la implementación de los servicios externos necesarios para el funcionamiento del sistema.

Entre ellos:

- Acceso a base de datos.
- Persistencia de información.
- Servicios de autenticación.
- Comunicación con recursos externos, si llegan a ser necesarios.

---

## Backend

El backend será el punto central de comunicación entre las diferentes aplicaciones.

Será responsable de:

- Procesar las solicitudes realizadas por los clientes.
- Validar autenticación y permisos.
- Ejecutar la lógica correspondiente.
- Consultar y modificar la información almacenada.
- Devolver los resultados a las aplicaciones.

---

## Base de datos

Todas las plataformas utilizarán una base de datos centralizada.

Las aplicaciones cliente no deberán conectarse directamente a la base de datos, sino realizar sus operaciones a través del backend.

Esto permitirá mantener una única fuente de información y facilitar la sincronización entre plataformas.

La sincronización consistirá en consultar y guardar la información mediante la misma API y base central. No implicará funcionamiento sin conexión ni actualización en tiempo real en la versión 1.0.

---

## Stack tecnológico

Las tecnologías principales aprobadas para la versión 1.0 son:

- Java 21 + Spring Boot.
- Spring Security + JWT (BCrypt para el hash de contraseñas).
- Spring Data JPA (Hibernate) + Bean Validation.
- OpenAPI/Swagger para documentación de API.
- MySQL 8 + Flyway.
- Astro con CSS para el frontend web.
- Android SDK para la aplicación Android.
- Electron para la aplicación de Windows.

Las decisiones tecnológicas importantes deberán ser evaluadas y documentadas mediante ADR cuando sea necesario.

---

## Diagrama de clases

```mermaid
classDiagram

    class Usuario {
        +UUID id
        +String nombre
        +String correo
        -String contrasenaHash
        +EstadoUsuario estado
        +boolean requiereCambioContrasena
        +LocalDateTime fechaExpiracionAcceso
        +LocalDateTime fechaCreacion
        +LocalDateTime fechaActualizacion

        +cambiarContrasena()
        +actualizarPerfil()
        +desactivar()
    }

    class Cliente {
        +UUID id
        +String nombreORazonSocial
        +String telefono
        +String direccion

        +obtenerProyectos()
    }

    class Empleado {
        +UUID id
        +String puesto
        +String telefono
        +LocalDate fechaContratacion

        +obtenerProyectos()
    }

    class Rol {
        +UUID id
        +String nombre
        +String descripcion
        +EstadoRol estado

        +agregarPermiso()
        +removerPermiso()
    }

    class Permiso {
        +UUID id
        +String nombre
        +String descripcion
        +String modulo
        +EstadoPermiso estado
    }

    class Proyecto {
        +UUID id
        +String nombre
        +String descripcion
        +String direccion
        +EstadoProyecto estado
        +int porcentajeProgreso
        +LocalDate fechaInicio
        +LocalDate fechaFinEstimada
        +LocalDate fechaFinReal

        +actualizarEstado()
        +actualizarProgreso()
    }

    class HistorialProyecto {
        +UUID id
        +EstadoProyecto estado
        +int porcentajeProgreso
        +String comentario
        +LocalDateTime fecha
    }

    class EstadoUsuario {
        <<enumeration>>
        ACTIVO
        INACTIVO
    }

    class EstadoRol {
        <<enumeration>>
        ACTIVO
        INACTIVO
    }

    class EstadoPermiso {
        <<enumeration>>
        ACTIVO
        INACTIVO
    }

    class EstadoProyecto {
        <<enumeration>>
        PENDIENTE
        EN_PROGRESO
        FINALIZADO
        CANCELADO
    }

    Cliente "1" -- "0..1" Usuario : accede mediante
    Empleado "1" -- "1" Usuario : accede mediante

    Usuario "*" -- "*" Rol : posee
    Rol "*" -- "*" Permiso : contiene

    Cliente "1" --> "*" Proyecto : posee
    Empleado "1" --> "*" Proyecto : responsable
    Proyecto "1" --> "0..*" HistorialProyecto : registra
    Usuario "1" --> "0..*" HistorialProyecto : realiza

    Usuario --> EstadoUsuario
    Rol --> EstadoRol
    Permiso --> EstadoPermiso
    Proyecto --> EstadoProyecto
```
*Version 1.3 — se agrega `requiereCambioContrasena` para forzar el cambio de contraseñas temporales (ver requirements.md)*
---

## Principios

La arquitectura deberá procurar:

- Separación de responsabilidades.
- Bajo acoplamiento entre componentes.
- Reutilización de código cuando sea posible.
- Facilidad de mantenimiento.
- Posibilidad de ampliar el sistema en el futuro.
- Protección de la información y control de acceso.

## Buenas prácticas desde el inicio

- Usar DTOs y no exponer entidades directamente.
- Versionar la API con prefijos como `/api/v1/...`.
- Implementar manejo global de errores (`@ControllerAdvice`).
- Gestionar variables sensibles con `.env` o secret manager.
- Mantener flujo de trabajo con ramas y PRs.
- Mantener README actualizado con pasos para ejecutar el proyecto.
