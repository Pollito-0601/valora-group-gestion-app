# Seguridad

## Objetivo

Definir las medidas básicas de seguridad que deberá cumplir la aplicación de gestión de Valora Group durante el desarrollo y funcionamiento del MVP.

---

## Autenticación

- Todo usuario deberá autenticarse mediante credenciales antes de acceder al sistema.
- Las contraseñas nunca se almacenarán en texto plano.
- Las contraseñas deberán almacenarse utilizando un mecanismo seguro de hash.
- Las sesiones deberán invalidarse correctamente al cerrar sesión.
- Las credenciales de los clientes serán temporales y tendrán una vigencia máxima de 10 días después de la finalización de su último proyecto.
- Mientras un cliente tenga otro proyecto activo no comenzará el plazo de expiración. La cuenta podrá desactivarse antes si corresponde.
- La fecha de expiración pertenecerá a la cuenta de Usuario asociada con el Cliente. Para las cuentas de empleados podrá permanecer vacía.

---

## Autorización

El acceso a las funcionalidades del sistema será administrado mediante roles y permisos.

- Los usuarios únicamente podrán acceder a las funcionalidades autorizadas para sus roles.
- Los jefes y directivos serán empleados con roles administrativos.
- Los jefes y directivos podrán administrar roles y permisos de otros usuarios.
- Cada empleado tendrá una cuenta de Usuario. Un Cliente podrá tener como máximo una cuenta de Usuario, aunque podrá existir sin una cuenta asociada.
- Los clientes únicamente podrán consultar la información de sus propios proyectos mediante una vista limitada con el nombre, la descripción general, el estado, el porcentaje de avance y las fechas generales.
- Los clientes no tendrán acceso al historial interno, comentarios técnicos ni información administrativa de los proyectos.
- La validación de permisos deberá realizarse en el backend y no depender únicamente de la interfaz.

---

## Protección de datos

- La información sensible solo podrá ser consultada por usuarios autorizados.
- Las comunicaciones entre las aplicaciones y el backend deberán realizarse mediante conexiones seguras HTTPS.
- No se almacenarán contraseñas, claves de acceso ni secretos directamente en el código fuente.
- Los secretos y credenciales del sistema deberán almacenarse mediante variables de entorno o mecanismos seguros equivalentes.
- La información recibida por el sistema deberá ser validada antes de ser procesada o almacenada.

---

## Base de datos

- Las aplicaciones de Windows, Android y web no tendrán acceso directo a la base de datos.
- Toda operación deberá realizarse mediante el backend.
- El acceso utilizado por el backend tendrá únicamente los permisos necesarios para su funcionamiento.
- La base de datos contará con copias de seguridad automáticas diarias conservadas durante 7 días.
- Se realizará una copia manual antes de cambios importantes en producción.

---

## Control de errores

Los mensajes de error mostrados al usuario no deberán revelar:

- Contraseñas.
- Credenciales.
- Consultas internas.
- Cadenas de conexión.
- Información técnica sensible del servidor.

Los errores técnicos podrán registrarse internamente para facilitar su diagnóstico.

---

## Pruebas de seguridad

Antes de considerar terminado el MVP se realizarán pruebas básicas enfocadas en:

- Autenticación.
- Control de roles y permisos.
- Acceso no autorizado a información.
- Validación de entradas.
- Manejo de sesiones.
- Protección de credenciales.
- Comunicación segura con el backend.
