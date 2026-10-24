# ADR-005: Estrategia de invalidación de tokens en logout mediante lista negra en memoria

## Estado

Aceptado

## Fecha

17/10/2026

## Contexto

El requisito funcional **RF-007** exige "cierre de sesión seguro e invalidación de token". Al implementar una autenticación basada en JSON Web Tokens (JWT) sin estado (*stateless*), el servidor habitualmente no mantiene registros de sesión y confía en la firma criptográfica y el tiempo de expiración del token.

Para invalidar activamente un token antes de que concluya su periodo de vigencia natural (60 minutos según configuración actual) se requiere un mecanismo que permita registrar los tokens revocados en el evento de cierre de sesión (`POST /api/v1/auth/logout`).

## Opciones consideradas

### Opción A — Persistencia de tokens revocados en base de datos relacional (MySQL)

- **Ventajas:** Sobrevive a reinicios del servidor backend.
- **Desventajas:** Genera lecturas constantes contra la base de datos en cada petición HTTP autenticada a través del filtro de seguridad; requiere tareas periódicas de purga en disco de registros vencidos; impacta la latencia y rendimiento de las demás consultas de negocio.

### Opción B — Lista negra (*Blacklist*) en memoria del servidor backend

- **Ventajas:** Acceso y comprobación de tiempo constante $O(1)$; cero impacto y sobrecarga en la base de datos relacional; implementación ligera y de alta velocidad sin dependencias de infraestructura adicionales (como Redis) para la escala de la versión 1.0.
- **Desventajas:** La lista negra se pierde al reiniciar la instancia del servidor (mitigado por la corta vida de los tokens: 60 minutos).

## Decisión

Se adopta la **Opción B**: implementar un componente gestor de lista negra en memoria (`TokenBlacklistService`) utilizando una estructura concurrente (`ConcurrentHashMap` o `ConcurrentSkipListSet`).

1. Al invocar el endpoint de cierre de sesión (`POST /api/v1/auth/logout`), el token actual es extraído del encabezado y almacenado en la lista negra junto con su fecha de expiración.
2. `JwtAuthenticationFilter` verificará de manera inmediata en memoria si el token entrante ha sido revocado.
3. Se programará una tarea de limpieza en memoria para descartar automáticamente tokens cuya fecha de expiración natural ya haya transcurrido, manteniendo el consumo de memoria acotado y estable.

## Consecuencias

### Positivas

- Cumplimiento estricto de **RF-007** con invalidación inmediata del token en el servidor.
- Rendimiento óptimo en el filtro de seguridad sin penalizar MySQL.
- Simplicidad operativa sin necesidad de instalar ni aprovisionar Redis en la entrega 1.0.

### Negativas / Mitigaciones

- Si el backend se reinicia, los tokens que habían sido cerrados antes del reinicio podrían teóricamente volver a ser válidos hasta completar su ventana de 60 minutos. Este compromiso es plenamente aceptable para el volumen y arquitectura actual de la aplicación.
