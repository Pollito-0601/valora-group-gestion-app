# ADR-003: Identificadores, mapeo de estados y hash de contraseñas

## Estado

Aceptado

## Fecha

05/09/2026

## Contexto

Durante la revisión de la documentación técnica (arquitectura y base de datos) quedaron tres puntos abiertos que debían resolverse antes de comenzar la implementación de la versión 1.0:

1. Cómo almacenar los identificadores `UUID` en MySQL.
2. Cómo representar en base de datos los campos de estado del dominio (`EstadoUsuario`, `EstadoRol`, `EstadoPermiso`, `EstadoProyecto`).
3. Qué mecanismo de hash utilizar para las contraseñas.

El sistema es una aplicación de gestión interna para una sola empresa (Valora Group), no un producto multi-tenant de alta escala, por lo que el rendimiento adicional de estrategias más complejas no compensa la simplicidad perdida, especialmente en un proyecto con fines académicos donde la claridad del modelo de datos es relevante. Si más adelante el volumen de datos o usuarios lo justifica, estas decisiones pueden revisarse mediante un nuevo ADR.

## Opciones consideradas

### 1. Almacenamiento de UUID

**Opción A — `CHAR(36)`**

Ventajas: legible directamente en consultas SQL, sin conversión adicional, más simple de depurar y de explicar/documentar.
Desventajas: ocupa más espacio e indexa un poco más lento que un binario.

**Opción B — `BINARY(16)`**

Ventajas: más eficiente en espacio e índices.
Desventajas: requiere conversión en cada consulta manual y dificulta la inspección directa de la base de datos.

### 2. Mapeo de estados

**Opción A — `VARCHAR` + enum de Java (`@Enumerated(EnumType.STRING)`)**

Ventajas: agregar un nuevo valor de estado no requiere alterar la tabla; el valor queda legible en la fila; la validación de los valores permitidos vive en el código de la aplicación.
Desventajas: no hay restricción a nivel de motor de base de datos que impida insertar un valor no definido si se escribe por fuera de la aplicación.

**Opción B — `ENUM` nativo de MySQL**

Ventajas: restricción a nivel de motor de base de datos.
Desventajas: agregar o quitar un valor requiere un `ALTER TABLE`; menos portable si se cambia de motor más adelante.

### 3. Hash de contraseñas

**Opción A — BCrypt (`BCryptPasswordEncoder` de Spring Security)**

Ventajas: viene integrado con Spring Security, ampliamente usado y documentado, adecuado para el volumen de usuarios del sistema.
Desventajas: ninguna relevante para este proyecto.

**Opción B — Argon2 u otro algoritmo**

Ventajas: parámetros de coste más configurables.
Desventajas: requiere dependencias y configuración adicional sin beneficio claro frente a BCrypt para este caso de uso.

## Decisión

- Los `UUID` se almacenarán como **`CHAR(36)`**.
- Los estados se mapearán como **`VARCHAR` + enum de Java con `@Enumerated(EnumType.STRING)`**, con los valores definidos en [requirements.md](../requirements.md).
- Las contraseñas se protegerán con **BCrypt**, mediante `BCryptPasswordEncoder` de Spring Security.

Las tres decisiones priorizan simplicidad, legibilidad y consistencia con el stack ya definido (ADR-002) por sobre optimizaciones que no son necesarias para la escala del proyecto.

## Consecuencias

### Positivas

- El modelo de datos queda completamente cerrado, sin ambigüedades pendientes para comenzar la implementación.
- Las consultas manuales sobre la base de datos (útiles para el curso de Bases de Datos) son directamente legibles, sin necesidad de convertir binarios.
- Agregar nuevos estados en el futuro no requiere migraciones de esquema.

### Negativas

- Ligeramente menos eficiente en espacio e índices que `BINARY(16)`, aceptable dado que no se espera un volumen de datos que lo justifique en esta etapa del proyecto.
- La validez de los valores de estado depende de la aplicación y no del motor de base de datos.
