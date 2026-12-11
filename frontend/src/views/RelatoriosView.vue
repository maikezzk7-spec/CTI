<template>
  <div class="cti-page cti-relatorios min-w-0 space-y-6 text-cti-text">
    <!-- Cabeçalho da página -->
    <header class="mb-8 flex flex-wrap items-start justify-between gap-4">
      <div>
        <div class="mb-2 flex items-center gap-2 text-sm text-cti-muted">
          <i class="fa-solid fa-chart-column text-cti-cyan" aria-hidden="true"></i>
          <span>Relatórios</span>
        </div>

        <h1 class="text-2xl font-bold tracking-tight sm:text-3xl">
          Relatórios
        </h1>

        <p class="mt-2 max-w-2xl text-sm leading-6 text-cti-muted sm:text-base">
          Acompanhe os resultados da validação e identifique inconsistências
          nos dados da sua planilha.
        </p>
      </div>

      <div
        v-if="temDadosRelatorio"
        class="flex items-center gap-2 rounded-full border border-cti-border bg-cti-card px-3 py-2 text-sm text-cti-muted"
      >
        <span class="h-2 w-2 rounded-full bg-cti-turquoise"></span>
        Relatório disponível
      </div>
    </header>

    <!-- Estado vazio -->
    <section
      v-if="!temDadosRelatorio"
      class="rounded-2xl border border-dashed border-cti-border bg-cti-sidebar px-5 py-12 text-center sm:px-8"
    >
      <div
        class="mx-auto mb-5 flex h-16 w-16 items-center justify-center rounded-2xl bg-cti-card text-cti-cyan"
      >
        <i class="fa-solid fa-file-circle-question text-3xl" aria-hidden="true"></i>
      </div>

      <h2 class="text-lg font-semibold text-cti-text">
        Nenhuma planilha processada
      </h2>

      <p class="mx-auto mt-2 max-w-lg text-sm leading-6 text-cti-muted">
        Acesse a tela de Upload, selecione uma planilha e execute a validação
        para visualizar os indicadores, os erros encontrados e os detalhes
        dos registros.
      </p>

      <router-link
        to="/app/upload"
        class="mt-6 inline-flex items-center gap-2 rounded-xl bg-cti-cyan px-5 py-3 text-sm font-semibold text-slate-950 transition-colors duration-200 hover:bg-cti-turquoise focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-cti-cyan"
      >
        <i class="fa-solid fa-cloud-arrow-up" aria-hidden="true"></i>
        Ir para Upload
      </router-link>
    </section>

    <template v-else>

      <!-- Resumo geral persistido -->
      <section
        class="mb-6 grid grid-cols-1 gap-4 sm:grid-cols-2"
        aria-label="Resumo dos dados persistidos"
      >
        <!-- Importações registradas -->
        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #22D3EE"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Importações registradas
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight">
                {{ resumoBanco?.total_importacoes ?? historicoImportacoes.length }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-cti-cyan/10 text-cti-cyan"
            >
              <i
                class="fa-solid fa-file-import text-lg"
                aria-hidden="true"
              ></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Histórico salvo no PostgreSQL
          </p>
        </article>

        <!-- Clientes persistidos -->
        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #34D399"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Clientes persistidos
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight">
                {{ resumoBanco?.total_clientes_persistidos ?? 0 }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-green-400/10 text-green-400"
            >
              <i
                class="fa-solid fa-database text-lg"
                aria-hidden="true"
              ></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Registros armazenados no banco
          </p>
        </article>
      </section>

      <!-- Histórico persistido no PostgreSQL -->
      <section
        class="mb-8 min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5 flex flex-wrap items-start justify-between gap-3">
          <div>
            <h2 class="text-lg font-semibold">
              Histórico de importações
            </h2>

            <p class="mt-1 text-sm text-cti-muted">
              Importações registradas no banco de dados.
            </p>
          </div>

          <span
            class="rounded-full border border-cti-border bg-cti-card px-3 py-1.5 text-xs text-cti-muted"
          >
            {{ historicoImportacoes.length }} registro(s)
          </span>
        </div>

        <div
          v-if="carregandoBanco"
          class="rounded-xl border border-cti-border bg-cti-card p-5 text-sm text-cti-muted"
        >
          <i class="fa-solid fa-spinner fa-spin mr-2" aria-hidden="true"></i>
          Carregando histórico...
        </div>

        <div
          v-else-if="erroBanco"
          class="rounded-xl border border-amber-400/20 bg-amber-400/5 p-4 text-sm text-amber-400"
        >
          <i class="fa-solid fa-triangle-exclamation mr-2" aria-hidden="true"></i>
          {{ erroBanco }}
        </div>

        <div
          v-else-if="!historicoImportacoes.length"
          class="rounded-xl border border-dashed border-cti-border p-5 text-sm text-cti-muted"
        >
          Nenhuma importação foi registrada no banco de dados ainda.
        </div>

        <div
          v-else
          class="cti-table-scroll rounded-xl border border-cti-border"
        >
          <table class="w-full min-w-[860px] border-collapse text-sm">
            <thead class="bg-cti-card text-xs uppercase tracking-wider text-cti-muted">
              <tr>
                <th
                  scope="col"
                  class="px-4 py-4 text-left font-semibold"
                >
                  Arquivo
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Data
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Hora
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Status
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Total
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Válidos
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Inválidos
                </th>

                <th
                  scope="col"
                  class="px-4 py-4 text-center font-semibold"
                >
                  Avisos
                </th>
              </tr>
            </thead>

            <tbody class="divide-y divide-cti-border">
              <tr
                v-for="item in historicoImportacoes"
                :key="item.id"
                class="transition-colors hover:bg-cti-card/70"
              >
                <td
                  class="max-w-[240px] truncate px-4 py-4 text-left font-medium text-cti-text"
                  :title="item.arquivo_nome"
                >
                  {{ item.arquivo_nome }}
                </td>

                <td class="whitespace-nowrap px-4 py-4 text-center align-middle text-cti-muted">
                  {{ formatarData(item.enviado_em) }}
                </td>

                <td class="whitespace-nowrap px-4 py-4 text-center align-middle tabular-nums text-cti-muted">
                  {{ formatarHora(item.enviado_em) }}
                </td>

                <td class="px-4 py-4 text-center align-middle">
                  <span
                    class="inline-flex items-center justify-center gap-1.5 whitespace-nowrap rounded-lg px-2.5 py-1 text-xs font-medium"
                    :class="classeStatusImportacao(item.status)"
                  >
                    <i
                      :class="iconeStatusImportacao(item.status)"
                      aria-hidden="true"
                    ></i>

                    {{ item.status || "—" }}
                  </span>
                </td>

                <td class="px-4 py-4 text-center align-middle tabular-nums text-cti-text">
                  {{ item.total_linhas ?? 0 }}
                </td>

                <td class="px-4 py-4 text-center align-middle tabular-nums text-green-400">
                  {{ item.linhas_validas ?? 0 }}
                </td>

                <td class="px-4 py-4 text-center align-middle tabular-nums text-red-400">
                  {{ item.linhas_invalidas ?? 0 }}
                </td>

                <td class="px-4 py-4 text-center align-middle tabular-nums text-amber-400">
                  {{ item.linhas_com_aviso ?? 0 }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <!-- Informações do arquivo -->
      <section
        class="mb-6 flex flex-col gap-4 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:flex-row sm:items-center sm:justify-between sm:p-6"
      >
        <div class="flex min-w-0 items-start gap-4">
          <div
            class="flex h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-cti-card text-cti-cyan"
          >
            <i class="fa-solid fa-file-excel text-xl" aria-hidden="true"></i>
          </div>

          <div class="min-w-0">
            <p class="text-sm text-cti-muted">
              Arquivo analisado
            </p>

            <h2 class="mt-1 break-words text-base font-semibold sm:text-lg">
              {{ nomeArquivoRelatorio }}
            </h2>

            <p class="mt-1 text-xs text-cti-muted">
              {{ totalClientesRelatorio }} registros encontrados
            </p>
          </div>
        </div>

        <span
          class="inline-flex w-fit max-w-full items-center gap-2 rounded-full border border-cti-border bg-cti-card px-3 py-2 text-xs font-medium text-cti-cyan sm:text-sm"
        >
          <i class="fa-solid fa-circle-check" aria-hidden="true"></i>
          {{ statusRelatorio }}
        </span>
      </section>

      <!-- Indicadores principais -->
      <section
        class="mb-8 grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4"
        aria-label="Indicadores da validação"
      >
        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #22D3EE"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Total de clientes
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight">
                {{ totalClientesRelatorio }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 items-center justify-center rounded-xl bg-cti-cyan/10 text-cti-cyan"
            >
              <i class="fa-solid fa-users text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Registros identificados na planilha
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #34D399"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Clientes válidos
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight text-green-400">
                {{ totalValidadosRelatorio }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 items-center justify-center rounded-xl bg-green-400/10 text-green-400"
            >
              <i class="fa-solid fa-circle-check text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Registros sem inconsistências
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #F87171"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Clientes inválidos
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight text-red-400">
                {{ totalInvalidosRelatorio }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 items-center justify-center rounded-xl bg-red-400/10 text-red-400"
            >
              <i class="fa-solid fa-triangle-exclamation text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Registros que precisam de correção
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          style="--indicador-cor: #FBBF24"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                Total de erros
              </p>

              <p class="mt-3 text-3xl font-bold tracking-tight text-amber-400">
                {{ totalErrosRelatorio }}
              </p>
            </div>

            <div
              class="flex h-11 w-11 items-center justify-center rounded-xl bg-amber-400/10 text-amber-400"
            >
              <i class="fa-solid fa-bug text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Inconsistências identificadas
          </p>
        </article>
      </section>

      <!-- Percentual de validação -->
      <section
        class="mb-8 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5 flex flex-wrap items-start justify-between gap-4">
          <div>
            <h2 class="text-lg font-semibold">
              Resultado da validação
            </h2>

            <p class="mt-1 text-sm text-cti-muted">
              Proporção de registros aprovados na análise.
            </p>
          </div>

          <span
            class="rounded-xl bg-cti-cyan/10 px-3 py-2 text-xl font-bold text-cti-cyan"
          >
            {{ percentualValidoRelatorio }}%
          </span>
        </div>

        <div
          class="h-3 overflow-hidden rounded-full bg-cti-border"
          role="progressbar"
          :aria-valuenow="percentualValidoRelatorio"
          aria-valuemin="0"
          aria-valuemax="100"
          aria-label="Percentual de registros válidos"
        >
          <div
            class="h-full rounded-full bg-gradient-to-r from-cti-cyan to-cti-turquoise transition-all duration-500"
            :style="{ width: `${percentualValidoRelatorio}%` }"
          ></div>
        </div>

        <div class="mt-4 flex flex-wrap items-center justify-between gap-2 text-sm">
          <span class="text-cti-muted">
            {{ totalValidadosRelatorio }} de {{ totalClientesRelatorio }} clientes válidos
          </span>

          <span class="font-medium text-cti-text">
            {{ totalInvalidosRelatorio }} precisam de revisão
          </span>
        </div>
      </section>

      <!-- Tipos de erros -->
      <section
        class="mb-8 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5">
          <h2 class="text-lg font-semibold">
            Tipos de erros encontrados
          </h2>

          <p class="mt-1 text-sm text-cti-muted">
            Quantidade de ocorrências agrupadas por categoria.
          </p>
        </div>

        <div
          v-if="!totalErrosRelatorio"
          class="rounded-xl border border-green-400/20 bg-green-400/5 p-5 text-sm text-green-400"
        >
          <i class="fa-solid fa-circle-check mr-2" aria-hidden="true"></i>
          Nenhum erro foi encontrado na validação.
        </div>

        <div
          v-else
          class="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:grid-cols-3"
        >
          <article
            v-for="(quantidade, tipo) in tiposErrosRelatorio"
            :key="tipo"
            class="flex items-center justify-between gap-4 rounded-xl border border-cti-border bg-cti-card p-4 transition-colors hover:border-cti-cyan/40"
          >
            <div class="flex min-w-0 items-center gap-3">
              <div
                class="flex h-9 w-9 shrink-0 items-center justify-center rounded-lg bg-amber-400/10 text-amber-400"
              >
                <i class="fa-solid fa-circle-exclamation" aria-hidden="true"></i>
              </div>

              <span class="break-words text-sm text-cti-text">
                {{ tipo }}
              </span>
            </div>

            <span
              class="shrink-0 rounded-lg bg-cti-sidebar px-3 py-1.5 text-sm font-bold text-amber-400"
            >
              {{ quantidade }}
            </span>
          </article>
        </div>
      </section>

      <!-- Detalhamento dos erros -->
      <section
        class="mb-8 min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5">
          <h2 class="text-lg font-semibold">
            Detalhamento dos erros
          </h2>

          <p class="mt-1 text-sm text-cti-muted">
            Consulte a linha, o campo e a descrição de cada inconsistência.
          </p>
        </div>

        <div
          v-if="!store.detalhesErros.length"
          class="rounded-xl border border-green-400/20 bg-green-400/5 p-5 text-sm text-green-400"
        >
          <i class="fa-solid fa-circle-check mr-2" aria-hidden="true"></i>
          Não existem erros para exibir.
        </div>

        <div
          v-else
          class="cti-table-scroll rounded-xl border border-cti-border"
        >
          <table class="w-full min-w-[650px] border-collapse text-left text-sm">
            <thead class="bg-cti-card text-xs uppercase tracking-wider text-cti-muted">
              <tr>
                <th scope="col" class="px-4 py-4 font-semibold">
                  Linha
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Campo
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Tipo de erro
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Descrição
                </th>
              </tr>
            </thead>

            <tbody class="divide-y divide-cti-border">
              <tr
                v-for="(erro, indice) in errosPaginados"
                :key="`${erro.linha}-${erro.campo}-${indice}`"
                class="transition-colors hover:bg-cti-card/70"
              >
                <td class="whitespace-nowrap px-4 py-4 text-cti-muted">
                  {{ erro.linha }}
                </td>

                <td class="px-4 py-4 font-medium text-cti-text">
                  {{ erro.campo }}
                </td>

                <td class="px-4 py-4">
                  <span
                    class="inline-flex rounded-lg bg-red-400/10 px-2.5 py-1 text-xs font-medium text-red-400"
                  >
                    {{ erro.tipo }}
                  </span>
                </td>

                <td class="min-w-64 px-4 py-4 leading-6 text-cti-muted">
                  {{ erro.descricao }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <PaginacaoTabela
          v-if="store.detalhesErros.length > 0"
          v-model:paginaAtual="paginaErros"
          v-model:tamanhoPagina="tamanhoErros"
          :total-itens="store.detalhesErros.length"
          class="mt-5"
        />
      </section>

      <!-- Clientes invalidados -->
      <section
        class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5">
          <h2 class="text-lg font-semibold">
            Clientes invalidados
          </h2>

          <p class="mt-1 text-sm text-cti-muted">
            Registros que precisam de atenção antes de serem utilizados.
          </p>
        </div>

        <div
          v-if="!store.dadosInvalidados.length"
          class="rounded-xl border border-green-400/20 bg-green-400/5 p-5 text-sm text-green-400"
        >
          <i class="fa-solid fa-circle-check mr-2" aria-hidden="true"></i>
          Todos os clientes foram validados.
        </div>

        <div
          v-else
          class="cti-table-scroll rounded-xl border border-cti-border"
        >
          <table class="w-full min-w-[700px] border-collapse text-left text-sm">
            <thead class="bg-cti-card text-xs uppercase tracking-wider text-cti-muted">
              <tr>
                <th scope="col" class="px-4 py-4 font-semibold">
                  Código
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Nome do cliente
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Nível
                </th>

                <th scope="col" class="px-4 py-4 font-semibold">
                  Erros encontrados
                </th>
              </tr>
            </thead>

            <tbody class="divide-y divide-cti-border">
              <tr
                v-for="(cliente, indice) in clientesInvalidosPaginados"
                :key="`${cliente.codigo_cliente}-${indice}`"
                class="transition-colors hover:bg-cti-card/70"
              >
                <td class="whitespace-nowrap px-4 py-4 text-cti-muted">
                  {{ cliente.codigo_cliente || "Não informado" }}
                </td>

                <td class="px-4 py-4 font-medium text-cti-text">
                  {{ cliente.nome_cliente || "Não informado" }}
                </td>

                <td class="px-4 py-4">
                  <span
                    class="inline-flex rounded-lg bg-cti-cyan/10 px-2.5 py-1 text-xs font-semibold text-cti-cyan"
                  >
                    {{ cliente.nivel_cliente || "Não informado" }}
                  </span>
                </td>

                <td class="px-4 py-4">
                  <ul class="space-y-2">
                    <li
                      v-for="(erro, posicao) in cliente.erros"
                      :key="posicao"
                      class="flex items-start gap-2 leading-5 text-cti-muted"
                    >
                      <i
                        class="fa-solid fa-circle-exclamation mt-1 text-xs text-red-400"
                        aria-hidden="true"
                      ></i>

                      <span>{{ erro }}</span>
                    </li>
                  </ul>

                  <p class="mt-3 text-xs text-cti-muted">
                    Linha da planilha: {{ cliente.linhaPlanilha }}
                  </p>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <PaginacaoTabela
          v-if="store.dadosInvalidados.length > 0"
          v-model:paginaAtual="paginaInvalidos"
          v-model:tamanhoPagina="tamanhoInvalidos"
          :total-itens="store.dadosInvalidados.length"
          class="mt-5"
        />
      </section>
    </template>
  </div>
</template>

<script setup>
import { formatarDataBrasil, formatarHoraBrasil } from "../utils/datas.js";
import { computed, onMounted, ref, watch } from "vue";
import { useUploadStore } from "../stores/uploadStore";
import { api } from "../services/api.js";
import PaginacaoTabela from "../components/PaginacaoTabela.vue";

const store = useUploadStore();

const paginaErros = ref(1);
const tamanhoErros = ref(50);

const paginaInvalidos = ref(1);
const tamanhoInvalidos = ref(50);

const indicadoresBanco = ref(null);
const historicoImportacoes = ref([]);
const resumoBanco = ref(null);
const carregandoBanco = ref(false);
const erroBanco = ref("");

const temDadosRelatorio = computed(() =>
  Boolean(
    indicadoresBanco.value?.temDados ||
    store.temDados ||
    historicoImportacoes.value.length
  )
);

const usarBanco = computed(() =>
  Boolean(indicadoresBanco.value?.temDados)
);

const totalClientesRelatorio = computed(() =>
  usarBanco.value
    ? Number(indicadoresBanco.value?.totalClientes ?? 0)
    : store.totalClientes
);

const totalValidadosRelatorio = computed(() =>
  usarBanco.value
    ? Number(indicadoresBanco.value?.totalValidos ?? 0)
    : store.totalValidados
);

const totalInvalidosRelatorio = computed(() =>
  usarBanco.value
    ? Number(indicadoresBanco.value?.totalInvalidos ?? 0)
    : store.totalInvalidados
);

const totalErrosRelatorio = computed(() =>
  usarBanco.value
    ? Number(indicadoresBanco.value?.totalAvisos ?? 0)
    : store.totalErros
);

const percentualValidoRelatorio = computed(() =>
  totalClientesRelatorio.value > 0
    ? Math.round(
        (totalValidadosRelatorio.value / totalClientesRelatorio.value) * 100
      )
    : 0
);

const nomeArquivoRelatorio = computed(() =>
  usarBanco.value
    ? indicadoresBanco.value?.arquivoNome || "Importação registrada"
    : store.nomeArquivo || store.arquivo?.name || "Arquivo analisado"
);

const statusRelatorio = computed(() =>
  usarBanco.value
    ? indicadoresBanco.value?.status || "Registrado no banco"
    : store.statusValidacao
);

const tiposErrosRelatorio = computed(() =>
  usarBanco.value
    ? totalErrosRelatorio.value
      ? { "Avisos registrados": totalErrosRelatorio.value }
      : {}
    : store.tiposErros
);

const errosPaginados = computed(() => {
  const inicio = (paginaErros.value - 1) * tamanhoErros.value;

  return store.detalhesErros.slice(
    inicio,
    inicio + tamanhoErros.value
  );
});

const clientesInvalidosPaginados = computed(() => {
  const inicio = (paginaInvalidos.value - 1) * tamanhoInvalidos.value;

  return store.dadosInvalidados.slice(
    inicio,
    inicio + tamanhoInvalidos.value
  );
});

// Define a cor do status de cada importação.
function classeStatusImportacao(status) {
  const valor = String(status ?? "").trim().toUpperCase();

  switch (valor) {
    case "PROCESSADO":
      return "bg-green-400/10 text-green-400";

    case "ERRO":
      return "bg-red-400/10 text-red-400";

    case "PROCESSANDO":
    case "PENDENTE":
      return "bg-amber-400/10 text-amber-400";

    default:
      return "bg-cti-cyan/10 text-cti-cyan";
  }
}

// Define o ícone correspondente ao status.
function iconeStatusImportacao(status) {
  const valor = String(status ?? "").trim().toUpperCase();

  switch (valor) {
    case "PROCESSADO":
      return "fa-solid fa-circle-check";

    case "ERRO":
      return "fa-solid fa-circle-exclamation";

    case "PROCESSANDO":
      return "fa-solid fa-spinner fa-spin";

    case "PENDENTE":
      return "fa-solid fa-clock";

    default:
      return "fa-solid fa-circle-info";
  }
}

// Formata a data para o padrão brasileiro.
function formatarData(valor) {
  return formatarDataBrasil(valor);
}

// Consulta os dados disponibilizados pelo backend.
function formatarHora(valor) {
  return formatarHoraBrasil(valor);
}

async function carregarRelatorios() {
  carregandoBanco.value = true;
  erroBanco.value = "";

  try {
    const [indicadores, historico, resumo] = await Promise.all([
      api.get("/dashboard/indicadores"),
      api.get("/dashboard/historico"),
      api.get("/dashboard/resumo-geral")
    ]);

    indicadoresBanco.value = indicadores.data || null;

    historicoImportacoes.value = Array.isArray(historico.data)
      ? historico.data
      : [];

    resumoBanco.value = resumo.data || null;
  } catch (erro) {
    console.error("Erro ao carregar dados dos relatórios:", erro);

    erroBanco.value =
      "Não foi possível carregar os dados persistidos. Os dados da validação local continuam disponíveis, se houver.";
  } finally {
    carregandoBanco.value = false;
  }
}

onMounted(carregarRelatorios);

watch(
  () => [store.detalhesErros, store.dadosInvalidados],
  () => {
    paginaErros.value = 1;
    paginaInvalidos.value = 1;
  }
);
</script>
