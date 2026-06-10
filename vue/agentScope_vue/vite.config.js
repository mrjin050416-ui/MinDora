import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    host: true, // 监听所有可用网络接口 (0.0.0.0)
    port: 5173, // 明确设置端口为 5173
    allowedHosts: ['7f876a7a02ca4cf29b913401b4c64642.hn.takin.cc', '1203212gigm85.vicp.fun'], // 添加允许的主机
    proxy: {
      '/api': { // 匹配所有 /api 开头的请求
        target: 'http://localhost:8091', // 后端服务的地址
        changeOrigin: true, // 改变源，以匹配后端服务器的域名
        rewrite: (path) => path.replace(/^\/api/, '') // 重写请求路径，去除 /api 前缀
      }
    }
  }
})
