# ADR-007: Almacenamiento de sesión por pestaña

## Estado

Aceptado

## Fecha

26/11/2026

## Contexto

La aplicación almacenaba el token JWT, el rol y el perfil en `localStorage`. Ese almacenamiento se comparte entre todas las pestañas del mismo origen. Al iniciar sesión con una cuenta distinta en otra pestaña, el token podía cambiar mientras el rol anterior permanecía guardado. Las cuentas con contraseña temporal agravan el problema porque la aplicación resuelve el rol solo después del cambio obligatorio de contraseña.

La caché de respuestas de API ya usa `sessionStorage`, pero debe limpiarse cuando comienza un nuevo login para que no se reutilicen respuestas de otra sesión de esa pestaña.

## Opciones consideradas

### Opción 1: Mantener la sesión en `localStorage`

Todas las pestañas comparten la misma sesión.

**Ventajas:**

- La sesión se mantiene disponible en otras pestañas del mismo navegador.

**Desventajas:**

- No permite usar cuentas distintas al mismo tiempo en pestañas separadas.
- Token, rol y perfil pueden quedar desincronizados durante el login o el cambio obligatorio de contraseña.

### Opción 2: Guardar la sesión en `sessionStorage`

Cada pestaña mantiene su propia sesión y su propia caché de API.

**Ventajas:**

- Permite usar cuentas diferentes en pestañas distintas.
- Evita que el rol o la caché de una pestaña se reutilicen en otra.

**Desventajas:**

- La sesión de una pestaña no se comparte con las demás y deja de estar disponible al cerrar esa pestaña.

## Decisión

Se adopta la **Opción 2**. El token, rol, correo, nombre y el indicador de cambio obligatorio de contraseña se guardarán en `sessionStorage`. La aplicación limpiará esos valores y la caché de API de la pestaña antes de cada intento de login, y también al cerrar sesión o invalidarse el token.

`localStorage` se conservará únicamente para preferencias compartidas, como el tema visual. Las rutas de entrada comprobarán que exista token y rol válidos, y enviarán las cuentas con cambio obligatorio pendiente a la pantalla de cambio de contraseña.

## Consecuencias

### Positivas

- Cada pestaña tiene su propia identidad, rol y caché de API.
- El login no hereda información de sesión antigua de la misma pestaña.
- Las cuentas temporales permanecen en el flujo de cambio de contraseña hasta resolver su rol.

### Negativas

- Abrir otra pestaña requiere autenticarse en esa pestaña.
- Cerrar la pestaña elimina el acceso local a su sesión; el token del servidor conserva su expiración e invalidación habituales.
