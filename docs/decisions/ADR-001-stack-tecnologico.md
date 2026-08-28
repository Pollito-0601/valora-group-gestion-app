# ADR-001: Stack tecnológico principal

## Estado

Reemplazado

## Fecha

11/08/2026

## Reemplazado por

[ADR-002: Justificación del cambio de stack tecnológico](ADR-002-justificacion-cambio-stack.md).

## Contexto

El proyecto debe entregar en un periodo de 4 meses un MVP funcional para Windows, Android y web.

La aplicación utilizará un backend y una base de datos central para mantener la misma información entre las tres plataformas. También debe facilitar el mantenimiento, la reutilización de código y el crecimiento futuro sin agregar complejidad innecesaria.

El sistema está dirigido inicialmente a un máximo de 4 usuarios conectados al mismo tiempo, por lo que no requiere tecnologías orientadas a una carga elevada ni una arquitectura distribuida.

Esta decisión define únicamente las tecnologías principales. La estructura de la solución, la autenticación, el acceso detallado a PostgreSQL y la forma de compartir componentes se definirán en decisiones posteriores.

## Opciones consideradas

### Opción 1 — C# y .NET para todas las plataformas

Utilizar C# y .NET 10 como base común, ASP.NET Core para el backend y la API, Blazor Web App para la interfaz web, .NET MAUI Blazor Hybrid para Windows y Android, y PostgreSQL como base de datos.

La estrategia de renderizado de Blazor y la forma de compartir componentes entre plataformas se definirán en una decisión posterior.

**Ventajas:**

- Permite utilizar C# en la mayor parte de la solución.
- Facilita compartir componentes y lógica entre Windows, Android y web.
- Reduce la cantidad de tecnologías que deben aprenderse y mantenerse.
- ASP.NET Core permite crear el backend y la API central requeridos.
- .NET 10 es una versión con soporte de largo plazo.
- PostgreSQL es una base de datos estable y adecuada para las necesidades del MVP.

**Desventajas:**

- .NET MAUI requiere configurar y probar cada plataforma de forma independiente.
- Algunas funciones de Windows y Android podrán necesitar código específico para cada plataforma.
- Blazor Hybrid depende del componente WebView disponible en cada dispositivo.

### Opción 2 — Tecnologías diferentes para web y aplicaciones nativas

Utilizar ASP.NET Core para el backend, un framework JavaScript para web y tecnologías nativas diferentes para Windows y Android.

**Ventajas:**

- Permite elegir herramientas especializadas para cada plataforma.
- Ofrece acceso directo a todas las funciones nativas de cada sistema.

**Desventajas:**

- Aumenta la cantidad de lenguajes, herramientas y proyectos que deben mantenerse.
- Reduce la reutilización de interfaz y lógica entre plataformas.
- Aumenta el tiempo necesario para desarrollar y probar el MVP.
- Representa un riesgo mayor para el plazo de 4 meses.

### Opción 3 — Aplicación web instalable para todas las plataformas

Desarrollar únicamente una aplicación web adaptable e instalarla como PWA en Windows y Android.

**Ventajas:**

- Requiere una sola aplicación de interfaz.
- Simplifica el desarrollo y la publicación inicial.

**Desventajas:**

- No ofrece una aplicación nativa o híbrida independiente para Windows y Android.
- Puede tener limitaciones de integración con funciones del dispositivo.
- No cumple completamente el objetivo actual de generar aplicaciones para las plataformas contempladas.

## Decisión

Se elige la opción 1.

El stack tecnológico principal estará compuesto por:

- C#.
- .NET 10.
- ASP.NET Core para el backend y la API.
- Blazor Web App para la aplicación web.
- .NET MAUI Blazor Hybrid para las aplicaciones de Windows y Android.
- PostgreSQL como base de datos central.

Esta combinación se considera la más adecuada porque permite mantener un stack común, reutilizar código entre las tres plataformas y reducir el tiempo de desarrollo y mantenimiento del MVP.

La elección no obliga a compartir todo el código. Las funciones específicas de Windows o Android podrán mantenerse en sus respectivos proyectos cuando sea necesario.

La herramienta concreta de acceso a PostgreSQL y la estrategia de persistencia se definirán en un ADR posterior.

## Consecuencias

### Positivas

- La mayor parte del sistema podrá desarrollarse con C# y .NET.
- Se podrá reutilizar parte de la interfaz y la lógica entre web, Windows y Android.
- El backend y la base de datos serán comunes para todas las plataformas.
- Se reduce la cantidad de tecnologías y dependencias principales del proyecto.
- El stack permite continuar ampliando el sistema después del MVP.

### Negativas

- Será necesario instalar y mantener las cargas de trabajo de .NET MAUI.
- Windows y Android deberán probarse desde las primeras etapas del proyecto.
- Podrán existir diferencias visuales o de comportamiento entre la web y las aplicaciones híbridas.
- Algunas funciones específicas de los dispositivos no podrán compartirse completamente.
