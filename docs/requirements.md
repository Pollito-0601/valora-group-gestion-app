# Requisitos funcionales y no funcionales

## Funcionales

- RF-001: El sistema debe permitir a los usuarios autenticarse mediante sus credenciales al momento de iniciar sesión.
- RF-002: El sistema debe administrar las funcionalidades disponibles para cada usuario mediante roles y permisos.
- RF-003: El sistema debe permitir a los jefes y directivos administrar los roles y permisos de los demás usuarios.
- RF-004: El sistema debe permitir la creación, consulta, modificación y administración de proyectos.
- RF-005: El sistema debe permitir a los clientes consultar únicamente sus propios proyectos mediante una vista limitada con el nombre, la descripción general, el estado, el porcentaje de avance y las fechas generales.
- RF-006: El sistema debe gestionar la vigencia de las credenciales de acceso temporales de los clientes. Si un cliente tiene varios proyectos, el plazo de hasta 10 días comenzará después de finalizar el último proyecto y cuando no exista otro proyecto activo.
- RF-007: El sistema debe permitir cerrar sesión de forma segura.
- RF-008: El sistema debe permitir a los jefes y directivos crear, modificar y desactivar usuarios.
- RF-009: El sistema debe registrar el estado y progreso de cada proyecto.
- RF-010: El sistema debe impedir que un usuario acceda a información o funciones para las cuales no tenga permisos.

- RF-011: El sistema debe permitir a los usuarios con los roles y permisos necesarios acceder al historial de cambios de estado y progreso del proyecto, incluyendo la fecha y el usuario responsable del cambio.
- RF-012: El sistema debe permitir asociar como máximo una cuenta de usuario a cada cliente y una cuenta de usuario a cada empleado. Un cliente podrá existir sin una cuenta asociada.
- RF-013: El sistema debe permitir reactivar la cuenta de un cliente cuya cuenta haya sido marcada como inactiva por vencimiento, cuando se le asigne un nuevo proyecto. Al reactivarla, el sistema deberá generar una nueva contraseña temporal en lugar de reutilizar la anterior.
- RF-014: El sistema debe permitir a cualquier usuario autenticado cambiar su propia contraseña. Cuando la cuenta reciba una contraseña temporal (creación inicial o reactivación), el sistema deberá exigir su cambio antes de permitir el acceso al resto de las funcionalidades.

## Estados de las entidades

Para evitar ambigüedad entre el modelo de dominio, la base de datos y la implementación, los campos de estado utilizarán los siguientes valores:

- **EstadoUsuario:** `ACTIVO`, `INACTIVO`.
- **EstadoRol:** `ACTIVO`, `INACTIVO`.
- **EstadoPermiso:** `ACTIVO`, `INACTIVO`.
- **EstadoProyecto:** `PENDIENTE`, `EN_PROGRESO`, `FINALIZADO`, `CANCELADO`.

## No Funcionales

- RNF-001: Todas las aplicaciones utilizarán la misma API y base central. Después de guardar una operación correctamente, una nueva consulta desde cualquier plataforma deberá obtener esa información. No se requiere funcionamiento sin conexión ni actualización en tiempo real.
- RNF-002: El sistema debe contar con una interfaz responsiva y adaptable al dispositivo utilizado.
- RNF-003: El sistema debe proteger el acceso a la información mediante autenticación y autorización.
- RNF-004: El sistema debe mantener una arquitectura que facilite su mantenimiento y ampliación futura.
- RNF-005: El sistema debe conservar la integridad de la información almacenada ante errores de validación o entradas incorrectas.
- RNF-006: El sistema debe mostrar mensajes claros cuando ocurra un error durante una operación.
- RNF-007: El sistema debe funcionar mediante conexiones seguras al comunicarse con el servidor.
- RNF-008: Las credenciales y contraseñas no deben almacenarse en texto plano.
- RNF-009: El sistema debe hacer un uso eficiente de los recursos del hosting, evitando consumos innecesarios de CPU, memoria, almacenamiento y transferencia de datos.
