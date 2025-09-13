import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  root: '.',
  plugins: [react()],
  build: {
    outDir: 'dist',
    emptyOutDir: true,
  },
  server: { port: 8080 },
  define: {
    global: 'globalThis',
  },
  resolve: {
    alias: {
      ws: 'ws/browser'
    }
  },
  optimizeDeps: {
    exclude: ['ws']
  }
});