# ADR-004: Adopción de servicio de correo electrónico para entrega de credenciales provisionales

## Estado

Aceptado

## Fecha

08/10/2026

## Contexto

El alcance original del proyecto ([scope.md](../scope.md)) excluyó explícitamente "integraciones con servicios externos que no resulten esenciales, como WhatsApp, correo, calendarios o plataformas de terceros" con el fin de acotar la entrega de la versión 1.0.

Sin embargo, para dar cumplimiento a los requisitos funcionales del sistema:

- **RF-008:** Creación de usuarios con contraseña inicial.
- **RF-013:** Reactivación de clientes inactivos con generación de nueva contraseña provisional.
- **RF-014:** Cambio obligatorio de contraseña en el primer inicio de sesión o reactivación.

Surgió la necesidad de entregar las credenciales provisionales autogeneradas al destinatario de forma confidencial. Retornar la contraseña en la respuesta JSON del endpoint `POST /api/v1/usuarios` o comunicarla verbalmente expone credenciales en logs de red, herramientas de pruebas (como Swagger o Postman) e interfaces administrativas, comprometiendo la seguridad del sistema y el principio de confidencialidad.

## Opciones consideradas

### Opción A — Devolver la contraseña provisional en el JSON de respuesta del endpoint de creación

- **Ventajas:** No requiere dependencias externas ni configuración de red adicional.
- **Desventajas:** El administrador o quien ejecute la petición visualiza la contraseña del usuario; los clientes HTTP y proxies intermedios registran la credencial en respuestas; fomenta la entrega de credenciales por canales no seguros (chats, notas).

### Opción B — Entrega mediante correo electrónico transaccional básico (SMTP)

- **Ventajas:** Canal directo y confidencial al buzón privado del usuario; la contraseña provisional nunca viaja en el payload de la API ni queda visible en pantalla administrativa; cumple con los estándares habituales de aprovisionamiento de cuentas.
- **Desventajas:** Requiere una integración mínima con un servidor de correo (dependencia `spring-boot-starter-mail` y configuración SMTP).

## Decisión

Se aprueba la **Opción B**: incorporar un servicio de correo electrónico transaccional básico exclusivamente para:

1. Enviar la contraseña provisional al usuario tras su creación (`RF-008`).
2. Enviar la contraseña de reactivación a cuentas de clientes (`RF-013`).

Esta decisión constituye una excepción controlada y justificada a la exclusión general de integraciones de correo planteada en [scope.md](../scope.md). No se habilitarán otras funcionalidades de correo (como alertas de proyecto, marketing, recordatorios o resúmenes periódicos) para mantener el alcance bajo control.

## Consecuencias

### Positivas

- Se garantiza la confidencialidad de las credenciales de acceso iniciales y temporales.
- Permite que `UsuarioResponse` no exponga ninguna contraseña ni hash en sus atributos.
- Se alinea con los requisitos `RF-008`, `RF-013` y `RF-014`.

### Negativas / Mitigaciones

- Agrega una dependencia adicional al proyecto (`spring-boot-starter-mail`).
- Requiere configurar credenciales SMTP en el entorno (ej. variables `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`), lo cual se gestionará mediante variables de entorno siguiendo las pautas de seguridad del proyecto.
