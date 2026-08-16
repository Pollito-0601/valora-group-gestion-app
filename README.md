# App de Gestión empresarial Valora

Esta es una app de gestión para Valora Group. Se busca que la aplicación pueda ejecutarse en Windows, Android y web, manteniendo una arquitectura por definir, considerando Clean Architecture.

---

## Objetivo

Agilizar la gestión de Valora Group mediante una aplicación independiente que permita suplir las necesidades de gestión que surjan dentro de la empresa.

---

## Estado actual del proyecto

- Documentación/Diseño - Inicio: 11/08/2026

---

## Ruta recomendada (práctica para el stack actual)

### Opción 1 (recomendada)

Backend Java + Web + Android nativo + Windows como app web empaquetada.

- **Backend/API:** Java con Spring Boot.
- **Base de datos:** MySQL 8.
- **Web frontend:** Astro (SSR/static) o HTML/CSS/JS simple al inicio.
- **Android:** Java nativo consumiendo API REST.
- **Windows:** empaquetar la web con Tauri o Electron.

### Ventajas

- Aprovecha Java al máximo.
- Permite trabajar una arquitectura profesional con API central y múltiples clientes.
- Facilita sacar un MVP rápido y mejorar cada plataforma de forma incremental.

---

## Documentación

La documentación necesaria para este proyecto se encuentra en la carpeta [docs.](/docs/)

---

## Ejecución del programa

Aún no definida.