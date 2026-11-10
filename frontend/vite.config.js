import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { createRequire } from 'module'
import fs from 'fs'
const require = createRequire(import.meta.url)
const nodeCrypto = require('crypto')
import path from 'path'
import { fileURLToPath } from 'url'
const __dirname = path.dirname(fileURLToPath(import.meta.url))

// Ensure Web Crypto API exists in Node (vite and some deps expect globalThis.crypto.getRandomValues)
if (typeof globalThis.crypto === 'undefined') {
  globalThis.crypto = {
    getRandomValues(array) {
      if (!(array instanceof Uint8Array)) {
        throw new TypeError('Expected Uint8Array')
      }
      return nodeCrypto.randomFillSync(array)
    },
    randomUUID: typeof nodeCrypto.randomUUID === 'function' ? () => nodeCrypto.randomUUID() : undefined
  }
} else if (typeof globalThis.crypto.getRandomValues !== 'function') {
  globalThis.crypto.getRandomValues = (array) => {
    if (!(array instanceof Uint8Array)) {
      throw new TypeError('Expected Uint8Array')
    }
    return nodeCrypto.randomFillSync(array)
  }
}

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': path.resolve(__dirname, 'src')
    }
  },
  server: {
    port: 5173,
    open: true,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    },
    // 配置 middlewares 来处理 SPA 路由回退
    setupMiddlewares: (middlewares, env) => {
      // 在所有 middlewares 之后添加 fallback 中间件
      return middlewares.concat(
        (req, res, next) => {
          // 跳过 API 请求、静态资源和 node_modules
          if (req.url.startsWith('/api') || /\.[a-zA-Z0-9]+$/.test(req.url)) {
            return next()
          }
          
          // 对于所有其他路径，返回 index.html
          const indexPath = path.join(__dirname, 'index.html')
          const html = fs.readFileSync(indexPath, 'utf-8')
          res.setHeader('Content-Type', 'text/html; charset=utf-8')
          res.setHeader('Cache-Control', 'no-cache, no-store, must-revalidate')
          res.setHeader('Pragma', 'no-cache')
          res.end(html)
        }
      )
    }
  },
  preview: {
    port: 5173,
    strictPort: false
  }
})