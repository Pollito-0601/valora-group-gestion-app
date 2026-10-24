# Contribución al proyecto

Este documento establece las reglas básicas para realizar cambios en el proyecto de gestión de Valora Group.

---

## Ramas

La rama `main` contendrá únicamente versiones estables del proyecto.

El desarrollo se realizará mediante ramas independientes.

Formato recomendado:

```text
feature/nombre-funcionalidad
fix/nombre-error
docs/nombre-documentacion
refactor/nombre-cambio
```

Ejemplos:

```text
feature/autenticacion
feature/proyectos
fix/error-inicio-sesion
docs/database
```

---

## Commits

Los commits deberán describir claramente el cambio realizado.

Formato recomendado:

```text
tipo: descripción breve
```

Tipos principales:

- `feat`: nueva funcionalidad.
- `fix`: corrección de errores.
- `docs`: cambios en documentación.
- `refactor`: reorganización de código sin modificar su comportamiento.
- `test`: creación o modificación de pruebas.
- `chore`: mantenimiento o configuración del proyecto.

Ejemplos:

```text
feat: agrega autenticación de usuarios
fix: corrige validación de permisos
docs: actualiza diagrama de clases
```

---

## Cambios en `main`

No se desarrollará directamente sobre `main`.

Los cambios deberán:

1. Realizarse en una rama independiente.
2. Ser revisados antes de integrarse.
3. No introducir errores conocidos en las funcionalidades existentes.
4. Mantener actualizada la documentación cuando el cambio lo requiera.

---

## Código

El código deberá procurar:

- Mantener nombres claros y descriptivos.
- Evitar duplicación innecesaria.
- Mantener separación de responsabilidades.
- Respetar la arquitectura definida para el proyecto.
- Evitar incluir credenciales o secretos en el repositorio.
- Eliminar código sin uso antes de integrar cambios.

---

## Documentación

La documentación deberá actualizarse cuando una modificación cambie:

- Requisitos.
- Arquitectura.
- Base de datos.
- Seguridad.
- Alcance.
- Decisiones técnicas importantes.

Las decisiones que afecten significativamente la arquitectura o tecnologías utilizadas deberán registrarse mediante un ADR.

---

## Pruebas

Antes de integrar una funcionalidad deberá comprobarse que:

- Funciona según su requisito.
- No rompe funcionalidades existentes.
- Respeta los roles y permisos correspondientes.
- Maneja correctamente entradas inválidas.
- No expone información sensible.

---

## Pull Requests

Cada Pull Request deberá:

- Tener un propósito específico.
- Describir brevemente los cambios realizados.
- Evitar incluir modificaciones que no estén relacionadas con su objetivo.
- Estar listo para revisión antes de integrarse a `main`.
