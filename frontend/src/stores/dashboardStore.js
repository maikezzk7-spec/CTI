import { defineStore } from "pinia";
import { api } from "../services/api.js";

let versaoSessao = 0;

export const useDashboardStore = defineStore("dashboard", {
  state: () => ({
    lotes: [],
    revisao: 0,
    loteSelecionadoId: null,
    carregandoLotes: false,
    erroLotes: null
  }),

  getters: {
    loteSelecionado: (state) =>
      state.lotes.find(
        lote => String(lote.id) === String(state.loteSelecionadoId)
      ) ?? null,

    loteProcessando() {
      return this.loteSelecionado?.status === "PROCESSANDO";
    }
  },

  actions: {
    async carregarLotes(atualizar = false) {
      if (this.carregandoLotes) return;

      const versao = versaoSessao;
      this.carregandoLotes = true;
      this.erroLotes = null;

      try {
        const resposta = await api.get("/dashboard/lotes");

        if (versao !== versaoSessao) return;

        if (!Array.isArray(resposta.data)) {
          throw new Error("Resposta de lotes invalida.");
        }

        this.lotes = resposta.data;

        const selecaoExiste = this.lotes.some(
          lote => String(lote.id) === String(this.loteSelecionadoId)
        );

        if (!selecaoExiste) {
          const ultimoProcessado = this.lotes.find(
            lote => lote.status === "PROCESSADO"
          );

          this.loteSelecionadoId =
            ultimoProcessado?.id ??
            this.lotes[0]?.id ??
            null;
        }

        if (atualizar) this.revisao++;

      } catch (erro) {
        if (versao !== versaoSessao) return;

        this.erroLotes =
          "N\u00e3o foi poss\u00edvel consultar as importa\u00e7\u00f5es.";

      } finally {
        if (versao === versaoSessao) {
          this.carregandoLotes = false;
        }
      }
    },

    selecionarLote(id) {
      const lote = this.lotes.find(
        item => String(item.id) === String(id)
      );

      if (lote) {
        this.loteSelecionadoId = lote.id;
      }
    },

    limpar() {
      versaoSessao++;
      this.$reset();
    }
  }
})