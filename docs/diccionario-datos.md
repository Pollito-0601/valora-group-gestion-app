# Diccionario de Datos — Valora Group Gestión App

## 1. Introducción y Convenciones Generales

Este documento constituye el **Diccionario de Datos oficial** de la aplicación de gestión de **Valora Group**. Su propósito es describir con precisión técnica y funcional la estructura de almacenamiento relacional de la base de datos (MySQL 8), detallando cada una de las tablas, sus columnas, tipos de datos, longitudes, descripciones operativas, restricciones (*constraints*) y relaciones referenciales.

### Convenciones Técnicas

- **Motor de Base de Datos:** MySQL 8.x.
- **Estrategia de Versionamiento:** Control de migraciones mediante Flyway (`src/main/resources/db/migration/`).
- **Identificadores Únicos (Claves Primarias):** Se utilizan identificadores únicos universales (UUID v4) almacenados como `CHAR(36)` para priorizar la legibilidad, facilidad de consulta manual y depuración en auditorías y entornos de desarrollo (conforme a [ADR-003](decisions/ADR-003-identificadores-estados-hash.md)).
- **Campos de Estado:** Se almacenan como `VARCHAR(20)` y son gestionados a nivel de aplicación mediante enumeraciones Java (`@Enumerated(EnumType.STRING)`), permitiendo evolución sin necesidad de alterar el esquema mediante sentencias `ALTER TABLE` DDL.
- **Protección de Credenciales:** Las contraseñas se almacenan mediante un hash criptográfico de tipo BCrypt de longitud `VARCHAR(255)`. Nunca se guarda información sensible en texto plano.
- **Auditoría Temporal:** Las tablas cuentan con campos `DATETIME` (`fecha_creacion`, `fecha_actualizacion`, `fecha_asignacion`, `fecha_cambio`) inicializados de forma predeterminada mediante `CURRENT_TIMESTAMP`.

---

## 2. Catálogo General de Tablas

| # | Tabla | Nombre Físico | Descripción General |
| --- | --- | --- | --- |
| 1 | **Usuario** | `usuario` | Cuentas de acceso, credenciales protegidas y control de caducidad al sistema. |
| 2 | **Rol** | `rol` | Perfiles de autorización que agrupan permisos según las funciones del usuario. |
| 3 | **Permiso** | `permiso` | Privilegios granulares y capacidades operativas por módulo del sistema. |
| 4 | **Usuario-Rol** | `usuario_rol` | Tabla asociativa (N:M) que vincula cuentas de usuario con uno o varios roles. |
| 5 | **Rol-Permiso** | `rol_permiso` | Tabla asociativa (N:M) que asigna permisos específicos a cada rol. |
| 6 | **Cliente** | `cliente` | Información comercial de los clientes (personas o empresas) de Valora Group. |
| 7 | **Empleado** | `empleado` | Información laboral del personal interno de Valora Group. |
| 8 | **Proyecto** | `proyecto` | Proyectos de consultoría/desarrollo contratados por clientes y liderados por empleados. |
| 9 | **Historial de Proyecto** | `historial_proyecto` | Bitácora de trazabilidad de cambios de estado y avance porcentual de los proyectos. |

---

## 3. Especificación Detallada por Tabla

---

### 3.1. Tabla: `usuario`

Almacena las cuentas de usuario con acceso al sistema, incluyendo las credenciales de autenticación cifradas, estado de la cuenta, reglas de expiración de acceso para clientes y marcas temporales de auditoría.

#### Diccionario de Columnas — Usuario

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `usuario` | `id_usuario` | `CHAR` | 36 | Identificador único universal (UUID v4) de la cuenta de usuario. Clave primaria del registro. | `PRIMARY KEY` (`pk_usuario`), `NOT NULL` | Referenciado por:\- `cliente.id_usuario`\- `empleado.id_usuario`\- `usuario_rol.id_usuario`\- `historial_proyecto.id_usuario` |
| `usuario` | `nombre` | `VARCHAR` | 150 | Nombre completo o representativo de la persona o titular de la cuenta. | `NOT NULL` | Ninguna |
| `usuario` | `correo` | `VARCHAR` | 150 | Correo electrónico principal del usuario. Se utiliza como identificador de login (username) para autenticarse en el sistema. | `NOT NULL`, `UNIQUE` (`uk_usuario_correo`) | Ninguna |
| `usuario` | `contrasena_hash` | `VARCHAR` | 255 | Hash criptográfico de la contraseña del usuario generado mediante el algoritmo BCrypt de Spring Security. Nunca almacena contraseñas en texto claro. | `NOT NULL` | Ninguna |
| `usuario` | `estado` | `VARCHAR` | 20 | Estado operativo de la cuenta de usuario. Valores válidos controlados por la aplicación (`EstadoUsuario`): `ACTIVO`, `INACTIVO`. | `NOT NULL` | Ninguna |
| `usuario` | `requiere_cambio_contrasena` | `BOOLEAN` (`TINYINT(1)`) | 1 | Bandera lógica que exige forzar el cambio de contraseña en el siguiente inicio de sesión. Inicia en `TRUE` para contraseñas provisionales o reactivaciones. | `NOT NULL`, `DEFAULT TRUE` | Ninguna |
| `usuario` | `fecha_expiracion_acceso` | `DATETIME` | N/A (8 bytes) | Fecha y hora en la que vence el acceso temporal al portal. Aplica exclusivamente a usuarios de clientes (hasta 10 días tras concluir su último proyecto). En empleados permanece nulo. | `NULL` (Opcional / Anulable) | Ninguna |
| `usuario` | `fecha_creacion` | `DATETIME` | N/A (8 bytes) | Marca de tiempo que registra el momento exacto del alta del usuario en el sistema. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Ninguna |
| `usuario` | `fecha_actualizacion` | `DATETIME` | N/A (8 bytes) | Marca de tiempo que se actualiza automáticamente ante cualquier modificación en los datos del usuario. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Ninguna |

---

### 3.2. Tabla: `rol`

Catálogo maestro de roles o perfiles que determinan el nivel de autorización y acceso dentro de la aplicación (por ejemplo: `ADMIN`, `DIRECTIVO`, `EMPLEADO`, `CLIENTE`).

#### Diccionario de Columnas — Rol

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `rol` | `id_rol` | `CHAR` | 36 | Identificador único universal (UUID v4) del rol. Clave primaria del registro. | `PRIMARY KEY` (`pk_rol`), `NOT NULL` | Referenciado por:\- `usuario_rol.id_rol`\- `rol_permiso.id_rol` |
| `rol` | `nombre` | `VARCHAR` | 100 | Nombre único descriptivo del rol o perfil de usuario en el sistema. | `NOT NULL`, `UNIQUE` (`uk_rol_nombre`) | Ninguna |
| `rol` | `descripcion` | `TEXT` | Hasta 65,535 caracteres | Explicación detallada del alcance, responsabilidades y contexto de uso del rol en la organización. | `NULL` (Opcional / Anulable) | Ninguna |
| `rol` | `estado` | `VARCHAR` | 20 | Estado administrativo del rol. Valores válidos controlados por la aplicación (`EstadoRol`): `ACTIVO`, `INACTIVO`. | `NOT NULL` | Ninguna |

---

### 3.3. Tabla: `permiso`

Catálogo granular de capacidades, privilegios o acciones concretas que pueden concederse dentro de cada módulo funcional de la aplicación.

#### Diccionario de Columnas — Permiso

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `permiso` | `id_permiso` | `CHAR` | 36 | Identificador único universal (UUID v4) del permiso. Clave primaria del registro. | `PRIMARY KEY` (`pk_permiso`), `NOT NULL` | Referenciado por:\- `rol_permiso.id_permiso` |
| `permiso` | `nombre` | `VARCHAR` | 100 | Identificador nominal único del privilegio en el sistema (ej. `PROYECTO_CREAR`, `USUARIO_MODIFICAR`). | `NOT NULL`, `UNIQUE` (`uk_permiso_nombre`) | Ninguna |
| `permiso` | `descripcion` | `TEXT` | Hasta 65,535 caracteres | Detalle descriptivo de las acciones específicas o recursos a los que este permiso da acceso. | `NULL` (Opcional / Anulable) | Ninguna |
| `permiso` | `modulo` | `VARCHAR` | 50 | Módulo funcional o subsistema al que está adscrito el permiso (ej. `PROYECTOS`, `USUARIOS`, `ROLES`, `CLIENTES`). | `NOT NULL` | Ninguna |
| `permiso` | `estado` | `VARCHAR` | 20 | Estado operativo del permiso. Valores válidos controlados por la aplicación (`EstadoPermiso`): `ACTIVO`, `INACTIVO`. | `NOT NULL` | Ninguna |

---

### 3.4. Tabla: `usuario_rol`

Tabla asociativa intermedia que implementa la relación muchos a muchos (N:M) entre usuarios y roles, permitiendo que un usuario tenga múltiples roles y un rol esté presente en múltiples usuarios.

#### Diccionario de Columnas — Usuario-Rol

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `usuario_rol` | `id_usuario` | `CHAR` | 36 | Identificador del usuario al que se le asocia el rol. Clave foránea y componente de la clave primaria compuesta. | `PRIMARY KEY` (compuesta), `NOT NULL`, `FOREIGN KEY` (`fk_usuario_rol_usuario`) | Clave foránea que referencia a `usuario(id_usuario)`. Relación N a 1. |
| `usuario_rol` | `id_rol` | `CHAR` | 36 | Identificador del rol asignado al usuario. Clave foránea y componente de la clave primaria compuesta. | `PRIMARY KEY` (compuesta), `NOT NULL`, `FOREIGN KEY` (`fk_usuario_rol_rol`) | Clave foránea que referencia a `rol(id_rol)`. Relación N a 1. |
| `usuario_rol` | `fecha_asignacion` | `DATETIME` | N/A (8 bytes) | Fecha y hora en la que se realizó la asignación del rol al usuario. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Ninguna |

> **Nota sobre restricciones:** La clave primaria compuesta está nombrada en la base de datos como `pk_usuario_rol (id_usuario, id_rol)`.

---

### 3.5. Tabla: `rol_permiso`

Tabla asociativa intermedia que implementa la relación muchos a muchos (N:M) entre roles y permisos, definiendo el conjunto de permisos que conforman a cada perfil de rol.

#### Diccionario de Columnas — Rol-Permiso

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `rol_permiso` | `id_rol` | `CHAR` | 36 | Identificador del rol que recibe el permiso. Clave foránea y componente de la clave primaria compuesta. | `PRIMARY KEY` (compuesta), `NOT NULL`, `FOREIGN KEY` (`fk_rol_permiso_rol`) | Clave foránea que referencia a `rol(id_rol)`. Relación N a 1. |
| `rol_permiso` | `id_permiso` | `CHAR` | 36 | Identificador del permiso concedido al rol. Clave foránea y componente de la clave primaria compuesta. | `PRIMARY KEY` (compuesta), `NOT NULL`, `FOREIGN KEY` (`fk_rol_permiso_permiso`) | Clave foránea que referencia a `permiso(id_permiso)`. Relación N a 1. |
| `rol_permiso` | `fecha_asignacion` | `DATETIME` | N/A (8 bytes) | Fecha y hora en la que se concedió el permiso al rol correspondiente. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Ninguna |

> **Nota sobre restricciones:** La clave primaria compuesta está nombrada en la base de datos como `pk_rol_permiso (id_rol, id_permiso)`.

---

### 3.6. Tabla: `cliente`

Almacena la información de las personas físicas o empresas contratantes de los servicios y proyectos desarrollados por Valora Group.

#### Diccionario de Columnas — Cliente

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `cliente` | `id_cliente` | `CHAR` | 36 | Identificador único universal (UUID v4) del cliente. Clave primaria del registro. | `PRIMARY KEY` (`pk_cliente`), `NOT NULL` | Referenciado por:\- `proyecto.id_cliente` |
| `cliente` | `id_usuario` | `CHAR` | 36 | Identificador de la cuenta de usuario vinculada al cliente, permitiéndole autenticarse en el portal. Es anulable si el cliente no requiere acceso web. | `NULL` (Opcional / Anulable), `UNIQUE` (`uk_cliente_usuario`), `FOREIGN KEY` (`fk_cliente_usuario`) | Clave foránea que referencia a `usuario(id_usuario)`. Relación 1 a 0..1 (Uno a cero o uno). |
| `cliente` | `nombre_razon_social` | `VARCHAR` | 200 | Nombre comercial, nombre completo de la persona natural o razón social de la entidad corporativa. | `NOT NULL` | Ninguna |
| `cliente` | `telefono` | `VARCHAR` | 20 | Número telefónico principal de contacto de la entidad o persona cliente. | `NULL` (Opcional / Anulable) | Ninguna |
| `cliente` | `direccion` | `VARCHAR` | 255 | Domicilio fiscal, comercial o dirección física del cliente. | `NULL` (Opcional / Anulable) | Ninguna |

---

### 3.7. Tabla: `empleado`

Registra la información del personal interno y colaboradores de Valora Group que desempeñan tareas técnicas, directivas o de gestión en la empresa.

#### Diccionario de Columnas — Empleado

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `empleado` | `id_empleado` | `CHAR` | 36 | Identificador único universal (UUID v4) del empleado. Clave primaria del registro. | `PRIMARY KEY` (`pk_empleado`), `NOT NULL` | Referenciado por:\- `proyecto.id_empleado_responsable` |
| `empleado` | `id_usuario` | `CHAR` | 36 | Identificador de la cuenta de usuario obligatoria asociada al empleado para operar en el sistema. | `NOT NULL`, `UNIQUE` (`uk_empleado_usuario`), `FOREIGN KEY` (`fk_empleado_usuario`) | Clave foránea que referencia a `usuario(id_usuario)`. Relación 1 a 1 estricta (Cada empleado posee exactamente una cuenta). |
| `empleado` | `puesto` | `VARCHAR` | 100 | Cargo, especialidad laboral o rol funcional dentro de la organización (ej. `Líder de Proyecto`, `Desarrollador Backend`, `Director de Operaciones`). | `NOT NULL` | Ninguna |
| `empleado` | `telefono` | `VARCHAR` | 20 | Número de contacto telefónico institucional o personal del empleado. | `NULL` (Opcional / Anulable) | Ninguna |
| `empleado` | `fecha_contratacion` | `DATE` | N/A (3 bytes) | Fecha formal de vinculación o ingreso laboral del empleado a Valora Group. | `NOT NULL` | Ninguna |

---

### 3.8. Tabla: `proyecto`

Entidad central de gestión de negocio que contiene los proyectos contratados por clientes, supervisados por empleados y sobre los cuales se registra el avance físico y financiero.

#### Diccionario de Columnas — Proyecto

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `proyecto` | `id_proyecto` | `CHAR` | 36 | Identificador único universal (UUID v4) del proyecto. Clave primaria del registro. | `PRIMARY KEY` (`pk_proyecto`), `NOT NULL` | Referenciado por:\- `historial_proyecto.id_proyecto` |
| `proyecto` | `id_cliente` | `CHAR` | 36 | Identificador del cliente propietario o solicitante del proyecto. | `NOT NULL`, `FOREIGN KEY` (`fk_proyecto_cliente`) | Clave foránea que referencia a `cliente(id_cliente)`. Relación N a 1 (Un cliente puede tener muchos proyectos). |
| `proyecto` | `id_empleado_responsable` | `CHAR` | 36 | Identificador del empleado de Valora Group designado como responsable principal o director del proyecto. | `NOT NULL`, `FOREIGN KEY` (`fk_proyecto_empleado`) | Clave foránea que referencia a `empleado(id_empleado)`. Relación N a 1 (Un empleado puede gestionar muchos proyectos). |
| `proyecto` | `nombre` | `VARCHAR` | 200 | Título oficial o nombre identificativo del proyecto. | `NOT NULL` | Ninguna |
| `proyecto` | `descripcion` | `TEXT` | Hasta 65,535 caracteres | Alcance extendido, especificaciones técnicas, requerimientos o resumen general del proyecto. | `NULL` (Opcional / Anulable) | Ninguna |
| `proyecto` | `direccion` | `VARCHAR` | 255 | Dirección física o ubicación asociada a la ejecución del proyecto. | `NULL` (Opcional / Anulable) | Ninguna |
| `proyecto` | `estado` | `VARCHAR` | 20 | Estado actual en el ciclo de vida del proyecto. Valores válidos controlados por la aplicación (`EstadoProyecto`): `PENDIENTE`, `EN_PROGRESO`, `FINALIZADO`, `CANCELADO`. | `NOT NULL` | Ninguna |
| `proyecto` | `porcentaje_progreso` | `SMALLINT` | 2 bytes (entero corto) | Porcentaje actual de avance físico del proyecto. Debe mantenerse en el intervalo inclusivo de 0 a 100. | `NOT NULL`, `DEFAULT 0`, `CHECK` (`ck_proyecto_progreso`: `porcentaje_progreso BETWEEN 0 AND 100`) | Ninguna |
| `proyecto` | `fecha_inicio` | `DATE` | N/A (3 bytes) | Fecha formal de inicio programado o efectivo del proyecto. | `NOT NULL` | Ninguna |
| `proyecto` | `fecha_fin_estimada` | `DATE` | N/A (3 bytes) | Fecha tentativa o proyectada de conclusión del proyecto de acuerdo al cronograma inicial. | `NULL` (Opcional / Anulable) | Ninguna |
| `proyecto` | `fecha_fin_real` | `DATE` | N/A (3 bytes) | Fecha en la que efectivamente se entregó o finalizó el proyecto. Se consigna al alcanzar el estado `FINALIZADO` o `CANCELADO`. | `NULL` (Opcional / Anulable) | Ninguna |
| `proyecto` | `fecha_creacion` | `DATETIME` | N/A (8 bytes) | Marca de tiempo del registro inicial del proyecto en la base de datos. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Ninguna |
| `proyecto` | `fecha_actualizacion` | `DATETIME` | N/A (8 bytes) | Marca de tiempo de la última modificación realizada sobre cualquier dato del proyecto. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP` | Ninguna |

---

### 3.9. Tabla: `historial_proyecto`

Tabla de auditoría y trazabilidad cronológica que almacena un registro inmutable de cada cambio de estado o avance porcentual de un proyecto, identificando quién lo realizó y un comentario explicativo.

#### Diccionario de Columnas — Historial de Proyecto

| Tabla | Nombre de la Columna | Tipo de Dato | Longitud | Descripción | Restricciones (*constraints*) | Relaciones |
| --- | --- | --- | --- | --- | --- | --- |
| `historial_proyecto` | `id_historial` | `CHAR` | 36 | Identificador único universal (UUID v4) del evento de auditoría. Clave primaria del registro. | `PRIMARY KEY` (`pk_historial_proyecto`), `NOT NULL` | Ninguna |
| `historial_proyecto` | `id_proyecto` | `CHAR` | 36 | Identificador del proyecto al cual corresponde el evento de cambio registrado. | `NOT NULL`, `FOREIGN KEY` (`fk_historial_proyecto`) | Clave foránea que referencia a `proyecto(id_proyecto)`. Relación N a 1. |
| `historial_proyecto` | `id_usuario` | `CHAR` | 36 | Identificador del usuario que ejecutó la modificación sobre el proyecto. | `NOT NULL`, `FOREIGN KEY` (`fk_historial_usuario`) | Clave foránea que referencia a `usuario(id_usuario)`. Relación N a 1. |
| `historial_proyecto` | `estado` | `VARCHAR` | 20 | Estado del proyecto asignado en este cambio histórico (`EstadoProyecto`: `PENDIENTE`, `EN_PROGRESO`, `FINALIZADO`, `CANCELADO`). | `NOT NULL` | Ninguna |
| `historial_proyecto` | `porcentaje_progreso` | `SMALLINT` | 2 bytes (entero corto) | Porcentaje de avance asentado al momento de la actualización (entre 0 y 100). | `NOT NULL`, `CHECK` (`ck_historial_progreso`: `porcentaje_progreso BETWEEN 0 AND 100`) | Ninguna |
| `historial_proyecto` | `comentario` | `TEXT` | Hasta 65,535 caracteres | Justificación, observación o nota explicativa del motivo del cambio o trabajo realizado en el periodo. | `NULL` (Opcional / Anulable) | Ninguna |
| `historial_proyecto` | `fecha_cambio` | `DATETIME` | N/A (8 bytes) | Fecha y hora exacta en la que se efectuó y persistió el cambio en la base de datos. | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Ninguna |

---

## 4. Matriz Resumen de Relaciones y Cardinalidades

| Tabla Origen (Hija / Referente) | Columna Foránea | Tabla Destino (Padre / Referenciada) | Columna Destino | Cardinalidad | Tipo de Restricción |
| --- | --- | --- | --- | --- | --- |
| `usuario_rol` | `id_usuario` | `usuario` | `id_usuario` | N : 1 | `FOREIGN KEY` (`fk_usuario_rol_usuario`) |
| `usuario_rol` | `id_rol` | `rol` | `id_rol` | N : 1 | `FOREIGN KEY` (`fk_usuario_rol_rol`) |
| `rol_permiso` | `id_rol` | `rol` | `id_rol` | N : 1 | `FOREIGN KEY` (`fk_rol_permiso_rol`) |
| `rol_permiso` | `id_permiso` | `permiso` | `id_permiso` | N : 1 | `FOREIGN KEY` (`fk_rol_permiso_permiso`) |
| `cliente` | `id_usuario` | `usuario` | `id_usuario` | 0..1 : 1 (Unívoca) | `FOREIGN KEY` (`fk_cliente_usuario`) + `UNIQUE` (`uk_cliente_usuario`) |
| `empleado` | `id_usuario` | `usuario` | `id_usuario` | 1 : 1 (Unívoca) | `FOREIGN KEY` (`fk_empleado_usuario`) + `UNIQUE` (`uk_empleado_usuario`) |
| `proyecto` | `id_cliente` | `cliente` | `id_cliente` | N : 1 | `FOREIGN KEY` (`fk_proyecto_cliente`) |
| `proyecto` | `id_empleado_responsable` | `empleado` | `id_empleado` | N : 1 | `FOREIGN KEY` (`fk_proyecto_empleado`) |
| `historial_proyecto` | `id_proyecto` | `proyecto` | `id_proyecto` | N : 1 | `FOREIGN KEY` (`fk_historial_proyecto`) |
| `historial_proyecto` | `id_usuario` | `usuario` | `id_usuario` | N : 1 | `FOREIGN KEY` (`fk_historial_usuario`) |

---

## 5. Matriz de Restricciones Específicas (*Constraints*)

### Claves Primarias (*Primary Keys*)

| Tabla | Nombre del Constraint | Columnas |
| --- | --- | --- |
| `usuario` | `pk_usuario` | `id_usuario` |
| `rol` | `pk_rol` | `id_rol` |
| `permiso` | `pk_permiso` | `id_permiso` |
| `usuario_rol` | `pk_usuario_rol` | `(id_usuario, id_rol)` |
| `rol_permiso` | `pk_rol_permiso` | `(id_rol, id_permiso)` |
| `cliente` | `pk_cliente` | `id_cliente` |
| `empleado` | `pk_empleado` | `id_empleado` |
| `proyecto` | `pk_proyecto` | `id_proyecto` |
| `historial_proyecto` | `pk_historial_proyecto` | `id_historial` |

### Claves Únicas (*Unique Keys*)

| Tabla | Nombre del Constraint | Columnas | Comportamiento |
| --- | --- | --- | --- |
| `usuario` | `uk_usuario_correo` | `correo` | Impide que dos cuentas compartan el mismo correo electrónico. |
| `rol` | `uk_rol_nombre` | `nombre` | Asegura que no existan roles duplicados con el mismo nombre. |
| `permiso` | `uk_permiso_nombre` | `nombre` | Asegura que no existan permisos duplicados con el mismo identificador. |
| `cliente` | `uk_cliente_usuario` | `id_usuario` | Garantiza que una cuenta de usuario pertenezca como máximo a un cliente (admite `NULL`). |
| `empleado` | `uk_empleado_usuario` | `id_usuario` | Garantiza que una cuenta de usuario pertenezca a un único empleado. |

### Verificaciones (*Check Constraints*)

| Tabla | Nombre del Constraint | Expresión SQL | Descripción |
| --- | --- | --- | --- |
| `proyecto` | `ck_proyecto_progreso` | `porcentaje_progreso BETWEEN 0 AND 100` | Garantiza que el avance porcentual del proyecto sea un valor válido entre 0% y 100%. |
| `historial_proyecto` | `ck_historial_progreso` | `porcentaje_progreso BETWEEN 0 AND 100` | Garantiza que el avance porcentual registrado en el historial se mantenga entre 0% y 100%. |

---

## 6. Diagrama Relacional (Entidad-Relación)

A continuación se presenta el esquema estructural de la base de datos y sus interconexiones:

```mermaid
erDiagram
    USUARIO ||--o| CLIENTE : "id_usuario (0..1 a 1)"
    USUARIO ||--|| EMPLEADO : "id_usuario (1 a 1)"
    USUARIO ||--o{ USUARIO_ROL : "id_usuario (1 a N)"
    ROL ||--o{ USUARIO_ROL : "id_rol (1 a N)"
    ROL ||--o{ ROL_PERMISO : "id_rol (1 a N)"
    PERMISO ||--o{ ROL_PERMISO : "id_permiso (1 a N)"
    CLIENTE ||--o{ PROYECTO : "id_cliente (1 a N)"
    EMPLEADO ||--o{ PROYECTO : "id_empleado_responsable (1 a N)"
    PROYECTO ||--o{ HISTORIAL_PROYECTO : "id_proyecto (1 a N)"
    USUARIO ||--o{ HISTORIAL_PROYECTO : "id_usuario (1 a N)"

    USUARIO {
        char(36) id_usuario PK
        varchar(150) nombre
        varchar(150) correo UK
        varchar(255) contrasena_hash
        varchar(20) estado
        boolean requiere_cambio_contrasena
        datetime fecha_expiracion_acceso
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    CLIENTE {
        char(36) id_cliente PK
        char(36) id_usuario FK, UK
        varchar(200) nombre_razon_social
        varchar(20) telefono
        varchar(255) direccion
    }

    EMPLEADO {
        char(36) id_empleado PK
        char(36) id_usuario FK, UK
        varchar(100) puesto
        varchar(20) telefono
        date fecha_contratacion
    }

    ROL {
        char(36) id_rol PK
        varchar(100) nombre UK
        text descripcion
        varchar(20) estado
    }

    PERMISO {
        char(36) id_permiso PK
        varchar(100) nombre UK
        text descripcion
        varchar(50) modulo
        varchar(20) estado
    }

    USUARIO_ROL {
        char(36) id_usuario PK, FK
        char(36) id_rol PK, FK
        datetime fecha_asignacion
    }

    ROL_PERMISO {
        char(36) id_rol PK, FK
        char(36) id_permiso PK, FK
        datetime fecha_asignacion
    }

    PROYECTO {
        char(36) id_proyecto PK
        char(36) id_cliente FK
        char(36) id_empleado_responsable FK
        varchar(200) nombre
        text descripcion
        varchar(20) estado
        smallint porcentaje_progreso
        date fecha_inicio
        date fecha_fin_estimada
        date fecha_fin_real
        datetime fecha_creacion
        datetime fecha_actualizacion
    }

    HISTORIAL_PROYECTO {
        char(36) id_historial PK
        char(36) id_proyecto FK
        char(36) id_usuario FK
        varchar(20) estado
        smallint porcentaje_progreso
        text comentario
        datetime fecha_cambio
    }
```
