# ADR-002: Justificación del cambio de stack tecnológico

## Estado

Aceptado

## Fecha

16/08/2026

## Contexto

El proyecto necesita avanzar hacia un MVP funcional sin frenar el ritmo por una curva de aprendizaje alta en tecnologías no dominadas actualmente.

La experiencia técnica disponible hoy se concentra en Java, conocimiento inicial de Astro y CSS, y aprendizaje activo de MySQL. Por este motivo, se prioriza un stack alineado con estas capacidades para reducir riesgo de retrasos y mantener foco en entregar valor.

Esta decisión establece el stack principal para el MVP.

## Opciones consideradas

### Opción 1 — Mantener el stack alineado con habilidades actuales

Utilizar Java con Spring Boot para el backend y la API, MySQL 8 como base de datos, Astro con CSS para la web, Electron para Windows y Android SDK para Android.

**Ventajas:**
- Menor curva de aprendizaje inmediata.
- Mayor velocidad para construir el MVP.
- Menor riesgo de bloqueos técnicos tempranos.

**Desventajas:**
- Algunas decisiones pueden priorizar rapidez inicial sobre estandarización futura.
- Puede requerir ajustes posteriores al escalar el producto.

### Opción 2 — Adoptar un stack distinto al conocimiento actual

Migrar a tecnologías menos dominadas en esta etapa.

**Ventajas:**
- Posible acceso a herramientas o ecosistemas alternativos.
- Oportunidad de evaluar otras estrategias técnicas.

**Desventajas:**
- Mayor tiempo de aprendizaje.
- Aumento del riesgo de retrasar la creación del MVP.
- Mayor probabilidad de errores en fases iniciales.

## Decisión

Se elige la **Opción 1**: desarrollar con el stack más alineado al conocimiento actual del equipo responsable del desarrollo inicial.

El stack tecnológico del MVP queda definido de la siguiente forma:

- **Backend/API:** Java con Spring Boot.
- **Base de datos:** MySQL 8.
- **Web:** Astro con CSS.
- **Windows:** Electron, empaquetando la aplicación web.
- **Android:** Android SDK, consumiendo la API REST.

La prioridad es acelerar la construcción del MVP con una base técnica conocida, reducir la fricción de arranque y asegurar continuidad de ejecución.

## Consecuencias

### Positivas

- Mejora la velocidad de implementación en la fase inicial.
- Reduce riesgo de retrasos por aprendizaje de nuevas herramientas.
- Permite concentrarse en arquitectura, reglas de negocio y calidad funcional.

### Negativas

- Puede ser necesario reevaluar componentes del stack cuando cambien necesidades del proyecto.
- La decisión deberá revisarse periódicamente para validar si sigue siendo la opción más conveniente.

## Nota de revisión futura

El stack podrá revisarse mediante un nuevo ADR si cambian de manera significativa las necesidades de costo, mantenimiento, rendimiento o escalabilidad.
