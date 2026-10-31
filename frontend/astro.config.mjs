import { defineConfig } from 'astro/config';
import tailwind from '@tailwindcss/vite';

export default defineConfig({
    site: 'https://app.valoragroup.online',
    i18n: {
        defaultLocale: 'es',
        locales: ['es', 'en', 'pt'],
        routing: {
            prefixDefaultLocale: false
        }
    },
    vite: {
        plugins: [tailwind()],
    },
});