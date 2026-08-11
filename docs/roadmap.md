# Roadmap

**Periodo:** 11/08/2026 - 11/12/2026

> Este roadmap funciona como una guía de planificación y podrá modificarse según el avance real del proyecto, dificultades técnicas o cambios de prioridad.

## Mes 1 — Base técnica y primera implementación

### Etapa 1 — Documentación inicial
**Estado:** Completada

- README.
- Visión.
- Alcance.
- Requisitos.
- Arquitectura.
- Base de datos.
- Seguridad.
- Roadmap.
- Reglas de contribución.

### Etapa 2 — Decisiones técnicas

- Aprobar las tecnologías principales mediante ADR.
- Definir la estructura del proyecto.
- Definir estrategia de autenticación.
- Definir acceso a PostgreSQL.
- Definir cómo se compartirán los componentes entre plataformas.
- Definir la relación entre Usuario, Cliente y Empleado.
- Definir el almacenamiento del historial de proyectos.

### Etapa 3 — Base del proyecto

- Crear la solución en .NET.
- Crear los proyectos principales.
- Configurar Git y ramas.
- Configurar PostgreSQL.
- Implementar las entidades iniciales.
- Crear la primera migración de base de datos.
- Crear una API inicial funcional.
- Crear una interfaz compartida mínima.
- Ejecutar una pantalla o flujo técnico mínimo en Web, Windows y Android.
- Verificar la comunicación de las tres plataformas con la API.
- Comprobar que los proyectos de las tres plataformas puedan compilarse desde el inicio.

### Resultado esperado

Proyecto ejecutable en desarrollo, conectado a PostgreSQL y con una estructura preparada para comenzar las funcionalidades del MVP. También deberá existir una prueba técnica mínima de comunicación entre la API y Web, Windows y Android, sin que esto represente todavía el MVP funcional.

---

## Mes 2 — Funcionalidades principales y web

### Objetivos

- Implementar autenticación.
- Implementar roles y permisos.
- Implementar administración de usuarios.
- Implementar administración de proyectos.
- Desarrollar la interfaz web responsiva.
- Integrar la aplicación web con el backend.

### Resultado esperado

Primera versión funcional del sistema mediante web.

---

## Mes 3 — Windows y Android

### Objetivos

- Completar y adaptar los componentes compartidos para Windows y Android.
- Generar la aplicación de Windows.
- Generar la aplicación de Android.
- Conectar ambas aplicaciones al backend.
- Verificar la sincronización entre plataformas.

### Resultado esperado

MVP funcional en Windows, Android y web.

---

## Mes 4 — Pruebas y entrega

### Objetivos

- Realizar pruebas funcionales y de seguridad.
- Corregir errores.
- Optimizar el consumo de recursos.
- Realizar pruebas con hasta 4 usuarios simultáneos.
- Preparar ejecutables o instaladores.
- Actualizar la documentación técnica.
- Preparar la primera versión entregable.

### Resultado esperado

Primera versión estable del MVP de la aplicación de gestión de Valora Group.
