import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import tailwindcss from '@tailwindcss/vite'

export default defineConfig({

  plugins: [
    vue(),
    tailwindcss()
  ],

  // ====================================================
  // CONFIGURAÇÕES DE BUILD
  // ====================================================

  build: {

    // Separa o CSS dos módulos carregados sob demanda.
    cssCodeSplit: true,

    // Mantém a minificação de produção.
    minify: true,

    // Não gera source maps no build de produção.
    sourcemap: false,

    // Mantém o aviso original para identificar
    // arquivos JavaScript excessivamente grandes.
    chunkSizeWarningLimit: 500

  }

})