import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

export default defineConfig({
  plugins: [
    vue(),
    vueDevTools({
      launchEditor: false,
      componentInspector: false,
      namespace: 'vite-devtools',
    }),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    },
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    open: true,
    fs: {
      strict: false,
    },
    hmr: {
      overlay: false,   // ❗ DevTools 자동 연결 실패의 원인인 iframe overlay 제거
    },
    proxy: {
      '/api': {
        target: 'https://sunlightnote.site',
        changeOrigin: true,
        secure: false,
      },
      '/uploads': {
        target: 'https://sunlightnote.site',
        changeOrigin: true,
        secure: false,
      },
    },
  },
})
