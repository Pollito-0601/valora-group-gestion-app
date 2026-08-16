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
   - Web con Astro.
   - Android nativo en Java (Retrofit/OkHttp).
   - Windows empaquetando la web con Tauri o Electron.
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

La sincronización consistirá en consultar y guardar la información mediante la misma API y base central. No implicará funcionamiento sin conexión ni actualización en tiempo real durante el MVP.

---

## Tecnologías propuestas

Las tecnologías aún no se consideran decisiones definitivas.

Actualmente se contemplan:

- Java 21 + Spring Boot.
- Spring Security + JWT.
- Spring Data JPA (Hibernate) + Bean Validation.
- OpenAPI/Swagger para documentación de API.
- MySQL 8 + Flyway.
- Astro para frontend web.
- Android nativo en Java con Retrofit/OkHttp.
- Tauri o Electron para aplicación de Windows.

Las decisiones tecnológicas importantes deberán ser evaluadas y documentadas mediante ADR cuando sea necesario.

---

## Diagrama de clases

```mermaid
classDiagram

    class Usuario {
        +Guid Id
        +string Nombre
        +string Correo
        -string ContrasenaHash
        +EstadoUsuario Estado
        +DateTime? FechaExpiracionAcceso
        +DateTime FechaCreacion
        +DateTime FechaActualizacion

        +CambiarContrasena()
        +ActualizarPerfil()
        +Desactivar()
    }

    class Cliente {
        +Guid Id
        +string NombreORazonSocial
        +string Telefono
        +string Direccion

        +ObtenerProyectos()
    }

    class Empleado {
        +Guid Id
        +string Puesto
        +string Telefono
        +Date FechaContratacion

        +ObtenerProyectos()
    }

    class Rol {
        +Guid Id
        +string Nombre
        +string Descripcion
        +EstadoRol Estado

        +AgregarPermiso()
        +RemoverPermiso()
    }

    class Permiso {
        +Guid Id
        +string Nombre
        +string Descripcion
        +string Modulo
        +EstadoPermiso Estado
    }

    class Proyecto {
        +Guid Id
        +string Nombre
        +string Descripcion
        +EstadoProyecto Estado
        +int PorcentajeProgreso
        +Date FechaInicio
        +Date FechaFinEstimada
        +Date FechaFinReal

        +ActualizarEstado()
        +ActualizarProgreso()
    }

    class HistorialProyecto {
        +Guid Id
        +EstadoProyecto Estado
        +int PorcentajeProgreso
        +string Comentario
        +DateTime Fecha
    }

    Cliente "1" -- "0..1" Usuario : accede mediante
    Empleado "1" -- "1" Usuario : accede mediante

    Usuario "*" -- "*" Rol : posee
    Rol "*" -- "*" Permiso : contiene

    Cliente "1" --> "*" Proyecto : posee
    Empleado "1" --> "*" Proyecto : responsable
    Proyecto "1" --> "0..*" HistorialProyecto : registra
    Usuario "1" --> "0..*" HistorialProyecto : realiza
```
*Version 1.1*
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
