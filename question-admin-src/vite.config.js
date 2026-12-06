import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  base: '/CMA-ZONE/question-admin/',
  build: { outDir: '../question-admin', emptyOutDir: true }
});