import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({
  plugins: [vue(), tailwindcss()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    port: 5173,
    host: 'localhost',
    proxy: {
      // 业务接口：/api/emps -> http://localhost:8080/emps
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
      // 上传后的图片：/img/xxx.jpg -> http://localhost:8080/img/xxx.jpg
      '/img': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
