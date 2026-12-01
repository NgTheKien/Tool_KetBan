import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Khi phát triển, /api được chuyển tới backend Spring Boot → cùng nguồn, cookie phiên và CSRF hoạt động bình thường.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: { '/api': { target: 'http://localhost:8080', changeOrigin: false } },
  },
});
