import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';
import path from 'path';

// https://vite.dev/config/
export default defineConfig({
    plugins: [
        react(),
        tailwindcss()
    ],
    build: {
        outDir: "../src/main/resources/META-INF/resources/",
        emptyOutDir: true,
    },
    resolve: {
        alias: {
            react: path.resolve('./node_modules/react'),
            'react-dom': path.resolve('./node_modules/react-dom'),
        },
    },
    // Seulement pour le dev
    server: {
        proxy: {
            '^/(teachers|students|exercises)': {
                target: 'http://localhost:8080',
                changeOrigin: true
            }
        }
    }
})
