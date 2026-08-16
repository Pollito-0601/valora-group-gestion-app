# Base de datos

## Objetivo

Definir la información que deberá almacenar el sistema y las relaciones principales entre sus datos.

---

## Motor propuesto

- MySQL 8.

La elección todavía se considera provisional hasta ser aprobada mediante una decisión técnica.

Migraciones recomendadas: Flyway (o Liquibase).

---

## Entidades principales

- Usuario
- Rol
- Permiso
- Proyecto
- Cliente
- Empleado
- HistorialProyecto

---

## Relaciones principales

- Un usuario tendrá uno o varios roles.
- Un rol tendrá determinados permisos.
- Un cliente podrá tener uno o varios proyectos.
- Un proyecto tendrá un empleado responsable principal.
- Cada empleado estará asociado con una cuenta de usuario.
- Un cliente podrá tener como máximo una cuenta de usuario, aunque podrá existir sin una cuenta asociada.
- Una cuenta de usuario corresponderá a un cliente o a un empleado, pero no a ambos durante el MVP.

---

## Información inicial a almacenar

### Usuario

- Identificador.
- Nombre.
- Correo.
- Contraseña protegida.
- Estado de la cuenta.
- Fecha de expiración del acceso, cuando corresponda a un cliente.
- Fecha de creación.
- Fecha de actualización.

### Cliente

- Identificador propio.
- Cuenta de usuario asociada, si tiene acceso al sistema.
- Nombre o razón social.
- Teléfono.
- Dirección.

### Empleado

- Identificador propio.
- Cuenta de usuario asociada.
- Puesto.
- Teléfono.
- Fecha de contratación.

### Rol

- Identificador.
- Nombre.
- Descripción.
- Estado.

### Permiso

- Identificador.
- Nombre.
- Descripción.
- Módulo relacionado.
- Estado.

### Proyecto

- Identificador.
- Nombre.
- Descripción.
- Cliente.
- Empleado responsable.
- Estado.
- Porcentaje de progreso.
- Fecha de inicio.
- Fecha de finalización estimada.
- Fecha de finalización real.
- Fecha de creación.
- Fecha de actualización.

### HistorialProyecto

- Identificador.
- Proyecto.
- Usuario responsable del cambio.
- Estado.
- Porcentaje de progreso.
- Comentario opcional.
- Fecha del cambio.

---

## Reglas generales

- Las contraseñas no se almacenarán en texto plano.
- Cada registro deberá contar con un identificador único.
- La información sensible solo podrá ser consultada por usuarios autorizados.
- Se deberá evitar la duplicación innecesaria de información.
- El porcentaje de progreso de un proyecto deberá mantenerse entre 0 y 100.
- Los permisos de los usuarios serán administrados mediante roles.
- Usuario almacenará la cuenta de acceso, Cliente representará a la persona o entidad para la cual se desarrolla el proyecto y Empleado representará a una persona que trabaja para Valora Group.
- La fecha de expiración del acceso se almacenará en Usuario y solo se utilizará para cuentas de clientes. Para los empleados podrá permanecer vacía.
- Mientras un cliente tenga un proyecto activo no comenzará el plazo de expiración. Después de finalizar el último proyecto, el acceso podrá mantenerse hasta 10 días.
- El historial del proyecto registrará los cambios de estado y progreso.

---

## Diagrama entidad-relación

```mermaid
erDiagram
    USUARIO o|--o| CLIENTE : permite_acceso
    USUARIO ||--o| EMPLEADO : permite_acceso

    USUARIO ||--o{ USUARIO_ROL : tiene
    ROL ||--o{ USUARIO_ROL : asignado

    ROL ||--o{ ROL_PERMISO : contiene
    PERMISO ||--o{ ROL_PERMISO : asignado

    CLIENTE ||--o{ PROYECTO : posee
    EMPLEADO ||--o{ PROYECTO : gestiona
    PROYECTO ||--o{ HISTORIAL_PROYECTO : registra
    USUARIO ||--o{ HISTORIAL_PROYECTO : realiza

    USUARIO {
        uuid id_usuario PK
        string nombre
        string correo
        string contrasena_hash
        string estado
        datetime fecha_expiracion_acceso
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    CLIENTE {
        uuid id_cliente PK
        uuid id_usuario FK, UK
        string nombre_razon_social
        string telefono
        string direccion
    }

    EMPLEADO {
        uuid id_empleado PK
        uuid id_usuario FK, UK
        string puesto
        string telefono
        date fecha_contratacion
    }

    ROL {
        uuid id_rol PK
        string nombre
        string descripcion
        string estado
    }

    PERMISO {
        uuid id_permiso PK
        string nombre
        string descripcion
        string modulo
        string estado
    }

    USUARIO_ROL {
        uuid id_usuario PK, FK
        uuid id_rol PK, FK
        datetime fecha_asignacion
    }

    ROL_PERMISO {
        uuid id_rol PK, FK
        uuid id_permiso PK, FK
        datetime fecha_asignacion
    }

    PROYECTO {
        uuid id_proyecto PK
        uuid id_cliente FK
        uuid id_empleado_responsable FK
        string nombre
        string descripcion
        string estado
        int porcentaje_progreso
        date fecha_inicio
        date fecha_fin_estimada
        date fecha_fin_real
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    HISTORIAL_PROYECTO {
        uuid id_historial PK
        uuid id_proyecto FK
        uuid id_usuario FK
        string estado
        int porcentaje_progreso
        string comentario
        datetime fecha_cambio
    }
```

---

## Diseño inicial de almacenamiento

### Tablas y columnas

La estructura inicial estará compuesta por las siguientes tablas:

- `usuario`
- `cliente`
- `empleado`
- `rol`
- `permiso`
- `usuario_rol`
- `rol_permiso`
- `proyecto`
- `historial_proyecto`

Las columnas principales de cada tabla se encuentran representadas en el diagrama entidad-relación anterior.

---

### Tipos de datos

Se utilizarán inicialmente los siguientes tipos de datos en MySQL:

- **UUID:** identificadores principales y claves foráneas (almacenados como `CHAR(36)` o `BINARY(16)` según la estrategia adoptada).
- **VARCHAR:** nombres, correos, teléfonos, estados, puestos y otros textos cortos.
- **TEXT:** descripciones o contenido de longitud variable.
- **DATE:** fechas relacionadas con proyectos y empleados.
- **DATETIME/TIMESTAMP:** fechas de creación, actualización, asignación, expiración de acceso y cambios del historial.
- **SMALLINT:** porcentaje de progreso de los proyectos.

El porcentaje de progreso deberá mantenerse dentro del rango de **0 a 100**.

---

### Índices

Se crearán inicialmente índices para los campos utilizados con mayor frecuencia en búsquedas y relaciones:

- `usuario.correo` — índice único.
- `cliente.id_usuario` — índice único.
- `empleado.id_usuario` — índice único.
- `proyecto.id_cliente`.
- `proyecto.id_empleado_responsable`.
- `proyecto.estado`.
- `historial_proyecto.id_proyecto` y `historial_proyecto.fecha_cambio`.
- `usuario_rol.id_usuario`.
- `rol_permiso.id_rol`.

Se podrán agregar nuevos índices durante el desarrollo si las pruebas de rendimiento demuestran que son necesarios.

---

### Estrategia de respaldo

La base de datos deberá contar con:

- Una copia de seguridad automática diaria.
- Conservación de las copias correspondientes a los últimos **7 días**.
- Copias de seguridad manuales antes de realizar cambios importantes en producción.

La estrategia podrá ser ajustada posteriormente según las capacidades y costos del servicio de hosting utilizado.
