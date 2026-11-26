# ADR-006: Inclusión del campo dirección en la entidad Proyecto

## Estado

Aceptado

## Fecha

26/11/2026

## Contexto

En la operación de Valora Group, los proyectos ejecutados para clientes pueden desarrollarse en una ubicación física o sede específica que no necesariamente coincide con la dirección fiscal o principal registrada en la entidad `Cliente`. Un mismo cliente puede contratar múltiples proyectos en distintas sedes o direcciones de obra/ejecución.

## Opciones consideradas

### Opción 1: Reutilizar la dirección registrada en `Cliente`

**Ventajas:**

- No requiere modificar el esquema de base de datos ni los DTOs de `Proyecto`.

**Desventajas:**

- Impide diferenciar ubicaciones cuando un mismo cliente tiene varios proyectos en distintas direcciones.
- Obliga a modificar el registro maestro del cliente si cambia la ubicación de un proyecto puntual.

### Opción 2: Agregar el atributo propio `direccion` (anulable) en `Proyecto`

**Ventajas:**

- Cada proyecto conserva su propia ubicación de ejecución de forma independiente al domicilio del cliente.
- Al ser `NULL`-able (`VARCHAR(255)`), mantiene compatibilidad total con proyectos existentes o proyectos puramente digitales sin dirección física.
- Expone la ubicación directamente en el detalle administrativo y en el portal del cliente.

**Desventajas:**

- Requiere una nueva migración Flyway (`V10`) y actualizar entidad, DTOs, servicio, frontend y documentación del modelo de datos.

## Decisión

Se elige la **Opción 2**: agregar la columna `direccion VARCHAR(255) NULL` en la tabla `proyecto` mediante la migración Flyway `V10__agregar_direccion_a_proyecto.sql`, e incorporarla en la entidad `Proyecto`, `ProyectoRequest`, `ProyectoResponse`, `ProyectoClienteResponse`, `ProyectoService` y el formulario/detalle de proyectos en el frontend.

## Consecuencias

### Positivas

- Mayor precisión operativa al asociar cada proyecto con su ubicación real de ejecución.
- Compatibilidad hacia atrás garantizada para registros existentes.

### Negativas

- Incrementa ligeramente el tamaño de los payloads de proyecto en la API REST.
