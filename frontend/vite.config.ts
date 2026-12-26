import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';

const modeling = 'http://localhost:8081';
const collaboration = 'http://localhost:8082';

// En production, nginx.conf applique le même routage.
const proxy = {
  '/api/activities': collaboration,
  '/api/exports': collaboration,
  '/api/notifications': collaboration,
  '/api': modeling,
};

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, proxy },
  preview: { port: 4173, proxy },
});
