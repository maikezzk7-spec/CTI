import { useDashboardStore } from "./dashboardStore.js";
import { defineStore } from 'pinia'
import { api, limparCsrf } from '../services/api'

let versaoAutenticacao = 0
let verificacaoPendente = null

function limparAutenticacaoAntiga() {
  localStorage.removeItem('token')
  localStorage.removeItem('usuario')
}

export const useAuthStore = defineStore('auth', {
  state: () => ({
    usuario: null,
    sessaoVerificada: false
  }),

  getters: {
    logado: (state) =>
      !!state.usuario &&
      state.usuario.status === 'APROVADO',

    isAdmin: (state) =>
      state.usuario?.perfil === 'ADMIN' &&
      state.usuario?.status === 'APROVADO'
  },

  actions: {
    limparSessaoLocal() {
      useDashboardStore().limpar()
      versaoAutenticacao++

      this.usuario = null
      this.sessaoVerificada = true

      verificacaoPendente = null

      limparCsrf()
      limparAutenticacaoAntiga()
    },

    async login(email, senha) {
      const versao = ++versaoAutenticacao

      verificacaoPendente = null

      const { data } = await api.post('/auth/login', {
        email: email.trim(),
        senha
      })

      if (versao !== versaoAutenticacao) {
        return
      }

      this.usuario = data.usuario
      this.sessaoVerificada = true

      limparCsrf()
      limparAutenticacaoAntiga()
    },

    async verificarSessao() {
      if (verificacaoPendente) {
        return verificacaoPendente
      }

      const versao = versaoAutenticacao

      const consulta = (async () => {
        try {
          const { data } = await api.get('/auth/me')

          if (versao !== versaoAutenticacao) {
            return this.logado
          }

          if (data?.status !== 'APROVADO') {
            this.limparSessaoLocal()
            return false
          }

          this.usuario = data
          this.sessaoVerificada = true

          limparAutenticacaoAntiga()

          return true
        } catch (erro) {
          if (versao !== versaoAutenticacao) {
            return this.logado
          }

          if (erro.response?.status === 401) {
            this.limparSessaoLocal()
            return false
          }

          this.sessaoVerificada = false

          throw erro
        }
      })()

      verificacaoPendente = consulta

      try {
        return await consulta
      } finally {
        if (verificacaoPendente === consulta) {
          verificacaoPendente = null
        }
      }
    },

    async logout() {
      versaoAutenticacao++
      verificacaoPendente = null

      try {
        await api.post('/auth/logout')

        this.limparSessaoLocal()
      } catch (erro) {
        if (erro.response?.status === 401) {
          this.limparSessaoLocal()
          return
        }

        // Não afirmar que o servidor encerrou
        // a sessão quando ocorreu uma falha.
        throw erro
      }
    }
  }
})