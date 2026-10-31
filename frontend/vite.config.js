import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 构建产物直接输出到 Spring Boot 静态资源目录；emptyOutDir 关闭，
// 避免清空 static 下由后端/文档使用的 images 等非前端资产
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      // 注意键带尾部斜杠：/document 精确路径是前端 SPA 路由，不应被代理
      '/document/': 'http://127.0.0.1:8888',
      '/dataSource': 'http://127.0.0.1:8888',
      '/database': 'http://127.0.0.1:8888'
    }
  },
  build: {
    outDir: '../src/main/resources/static',
    emptyOutDir: false,
    chunkSizeWarningLimit: 2048
  }
})
