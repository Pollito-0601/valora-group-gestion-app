# Valora Group · Gestión

Frontend estático construido con Astro para el espacio de gestión de Valora Group. La app se publica en `https://app.valoragroup.online`, separada del sitio corporativo.

## Desarrollo

```sh
npm install
npm run dev
```

La API local usa `http://localhost:8080/api/v1` por defecto. Para otra instancia, configura `PUBLIC_API_BASE_URL` al compilar:

```text
PUBLIC_API_BASE_URL=https://<host-publico-de-la-api>/api/v1
```

El host de API de producción debe ser el que publique el despliegue del backend; no está definido en este repositorio. La aplicación guarda el JWT, el rol y el perfil de la sesión en `sessionStorage`, separados por pestaña; la caché de respuestas de API también es por pestaña. El tema visual se conserva en `localStorage` como preferencia compartida.

### Construcción y despliegue

```sh
npm run build
npm run preview
```

El directorio de publicación es `dist/`. El dominio `app.valoragroup.online` ya está configurado como `site` de Astro y el CORS del backend incluye ese origen. El backend debe permitir también el método HTTP `PATCH`: la configuración actual no lo incluye, y las operaciones de avance de proyectos y desactivación de registros lo requieren. Este cambio corresponde al despliegue del backend.

### Idiomas y perfiles

La interfaz tiene rutas en español (predeterminado), inglés y portugués. El perfil se infiere mediante las rutas protegidas de proyectos y empleados que ya expone la API. El backend sigue siendo la fuente de autorización.
