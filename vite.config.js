import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'
import { getCurrentEnvConfig } from './src/utils/envConfig.js'

// 获取环境配置
const envConfig = getCurrentEnvConfig();

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    proxy: {
      // 配置跨域代理
      '/api': {
        target: envConfig.baseUrl,
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
        configure: (proxy, options) => {
          // 添加ngrok跳过浏览器警告的头信息
          if (envConfig.skipBrowserWarning) {
            proxy.on('proxyReq', (proxyReq, req, res) => {
              proxyReq.setHeader('ngrok-skip-browser-warning', 'true');
            });
          }
        }
      }
    }
  }
})