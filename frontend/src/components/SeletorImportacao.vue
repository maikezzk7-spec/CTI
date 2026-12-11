<script setup>
import { useDashboardStore } from "../stores/dashboardStore.js";

const dashboard = useDashboardStore();

function formatarLote(lote) {
  return `#${lote.id} - ${lote.arquivo_nome} (${lote.status})`;
}
</script>

<template>
  <section
    class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5"
  >
    <div class="flex flex-wrap items-center justify-between gap-4">
      <div class="flex items-center gap-3">
        <div class="rounded-xl bg-cyan-400/10 p-3 text-cyan-400">
          <i
            class="fa-solid fa-file-excel text-xl"
            aria-hidden="true"
          ></i>
        </div>

        <div>
          <h2 class="font-semibold">
            Importa&ccedil;&atilde;o selecionada
          </h2>
          <p class="text-sm text-cti-muted">
            Selecione a planilha que deseja analisar.
          </p>
        </div>
      </div>

      <span
        v-if="dashboard.loteSelecionado"
        class="rounded-full px-3 py-1 text-xs font-semibold"
        :class="{
          'bg-emerald-400/10 text-emerald-500':
            dashboard.loteSelecionado.status === 'PROCESSADO',
          'bg-red-400/10 text-red-500':
            dashboard.loteSelecionado.status === 'ERRO',
          'bg-amber-400/10 text-amber-500':
            !['PROCESSADO', 'ERRO'].includes(
              dashboard.loteSelecionado.status
            )
        }"
      >
        {{ dashboard.loteSelecionado.status }}
      </span>
    </div>

    <div class="mt-4 flex flex-col gap-3 sm:flex-row">
      <select
        aria-label="Selecionar importacao"
        :value="dashboard.loteSelecionadoId ?? ''"
        :disabled="dashboard.carregandoLotes || !dashboard.lotes.length"
        class="w-full max-w-full min-w-0 flex-1 rounded-xl border border-cti-border bg-cti-card px-4 py-3 text-sm text-cti-text outline-none focus:border-cyan-500 disabled:opacity-60"
        @change="dashboard.selecionarLote($event.target.value)"
      >
        <option value="" disabled>
          Nenhuma importa&ccedil;&atilde;o dispon&iacute;vel
        </option>

        <option
          v-for="lote in dashboard.lotes"
          :key="lote.id"
          :value="lote.id"
        >
          {{ formatarLote(lote) }}
        </option>
      </select>

      <button
        type="button"
        :disabled="dashboard.carregandoLotes"
        class="rounded-xl border border-cti-border px-4 py-3 text-sm font-semibold text-cti-text transition-colors hover:bg-cyan-400/10 disabled:opacity-60"
        @click="dashboard.carregarLotes(true)"
      >
        <i
          class="fa-solid fa-rotate-right mr-2"
          :class="{ 'fa-spin': dashboard.carregandoLotes }"
          aria-hidden="true"
        ></i>
        Atualizar
      </button>
    </div>

    <p
      v-if="dashboard.erroLotes"
      role="alert"
      class="mt-3 text-sm text-red-500"
    >
      {{ dashboard.erroLotes }}
    </p>

    <p
      v-else-if="dashboard.loteProcessando"
      role="status"
      class="mt-3 text-sm text-amber-500"
    >
      A importa&ccedil;&atilde;o est&aacute; sendo processada.
    </p>

    <p
      v-else-if="dashboard.loteSelecionado?.status === 'ERRO'"
      role="status"
      class="mt-3 text-sm text-red-500"
    >
      Esta importa&ccedil;&atilde;o apresentou um erro.
    </p>
  </section>
</template>
