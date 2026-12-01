import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import Components from 'unplugin-vue-components/vite'
import AutoImport from 'unplugin-auto-import/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'

export default defineConfig({
  plugins: [
    vue(),
    // Element Plus 按需引入：模板里真实用到的组件会自动引入，
    // 未用到的组件与图标不会进产物，避免主包膨胀。
    AutoImport({
      imports: ['vue', 'vue-router', 'pinia'],
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false
    }),
    Components({
      resolvers: [ElementPlusResolver({ importStyle: 'css' })],
      dts: false
    })
  ],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  },
  build: {
    rollupOptions: {
      output: {
        // 拆包策略（沿用模板实测结论）：
        //  - element-plus 按需引入后由 rollup 自动按「用到的组件」分块，不手动合并。
        //  - echarts 体积大且几乎不变，单独成块便于长期缓存（只在看板页加载）。
        //  - 图标单独成块。
        manualChunks(id) {
          if (!id.includes('node_modules')) return undefined
          if (id.includes('echarts') || id.includes('zrender')) return 'vendor-echarts'
          if (id.includes('@element-plus/icons-vue')) return 'vendor-icons'
          if (id.includes('node_modules/vue') || id.includes('node_modules/pinia')) return 'vendor-vue'
          return undefined
        }
      }
    },
    chunkSizeWarningLimit: 900
  }
})
