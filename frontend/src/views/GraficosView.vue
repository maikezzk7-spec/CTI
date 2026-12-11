<template>
  <div class="cti-page cti-graficos w-full min-w-0 text-cti-text">
    <!-- Cabeçalho -->
    <header class="mb-8 flex flex-wrap items-start justify-between gap-4">
      <div>
        <div class="mb-2 flex items-center gap-2 text-sm text-cti-muted">
          <i class="fa-solid fa-chart-column text-cti-cyan" aria-hidden="true"></i>
          <span>CTI Insights / Gráficos</span>
        </div>

        <h1 class="text-2xl font-bold tracking-tight sm:text-3xl">
          Gráficos e indicadores
        </h1>

        <p class="mt-2 max-w-2xl text-sm leading-6 text-cti-muted sm:text-base">
          Visualize a distribuição dos clientes, acompanhe as contratações
          e analise os resultados da validação da planilha.
        </p>
      </div>

      <div
        v-if="temDadosGrafico"
        class="flex items-center gap-2 rounded-full border border-cti-border bg-cti-card px-3 py-2 text-sm text-cti-muted"
      >
        <span class="h-2 w-2 rounded-full bg-cti-turquoise"></span>
        Dados atualizados
      </div>
    </header>
    <SeletorImportacao class="mb-6" />
    <section v-if="carregandoBanco || dashboard.carregandoLotes && !dashboard.loteSelecionado" role="status" class="p-5 text-cti-muted">Carregando importação...</section>
    <section v-else-if="erroBanco || dashboard.erroLotes" role="alert" class="p-5 text-red-500">Não foi possível carregar a importação. Utilize Atualizar.</section>
    <section v-else-if="dashboard.loteSelecionado && dashboard.loteSelecionado.status !== 'PROCESSADO'" class="p-5 text-cti-muted">Esta importação ainda não possui resultados disponíveis.</section>

    <!-- Estado vazio -->
    <section
      v-else-if="!temDadosGrafico"
      class="w-full rounded-2xl border border-dashed border-cti-border bg-cti-sidebar px-5 py-12 text-center sm:px-8 sm:py-14"
    >
      <div
        class="mx-auto mb-5 flex h-16 w-16 items-center justify-center rounded-2xl bg-cti-card text-cti-cyan"
      >
        <i class="fa-solid fa-chart-pie text-3xl" aria-hidden="true"></i>
      </div>

      <h2 class="text-lg font-semibold">
        Nenhuma planilha processada
      </h2>

      <p class="mx-auto mt-2 max-w-lg text-sm leading-6 text-cti-muted">
        Para gerar os gráficos, acesse Upload, selecione sua planilha
        e execute o processamento dos dados.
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
      <!-- Indicadores -->
      <section
        class="mb-8 grid min-w-0 grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-4"
        aria-label="Resumo dos indicadores"
      >
        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover" style="--indicador-cor: #22D3EE"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">Total de registros</p>
              <p class="mt-3 text-3xl font-bold">
                {{ totalClientesGrafico }}
              </p>
            </div>

            <div class="flex h-11 w-11 items-center justify-center rounded-xl bg-cti-cyan/10 text-cti-cyan">
              <i class="fa-solid fa-users text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Registros processados
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover" style="--indicador-cor: #34D399"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">Registros válidos</p>
              <p class="mt-3 text-3xl font-bold text-green-400">
                {{ totalValidadosGrafico }}
              </p>
            </div>

            <div class="flex h-11 w-11 items-center justify-center rounded-xl bg-green-400/10 text-green-400">
              <i class="fa-solid fa-circle-check text-lg" aria-hidden="true"></i>
            </div>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Aprovados na validação
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover" style="--indicador-cor: #F87171"
        >
          <div>
            <p class="text-sm text-cti-muted">Registros inválidos</p>
            <p class="mt-3 text-3xl font-bold text-red-400">
              {{ totalInvalidadosGrafico }}
            </p>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Precisam de revisão
          </p>
        </article>

        <article
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover" style="--indicador-cor: #FBBF24"
        >
          <div>
            <p class="text-sm text-cti-muted">Total de erros</p>
            <p class="mt-3 text-3xl font-bold text-amber-400">
              {{ totalErrosGrafico ?? "N/D" }}
            </p>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            Ocorrências identificadas
          </p>
        </article>
      </section>

      <!-- Arquivo analisado -->
      <section
        class="mb-8 flex flex-col gap-3 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:flex-row sm:items-center sm:justify-between"
      >
        <div class="flex min-w-0 items-center gap-3">
          <div class="flex h-11 w-11 shrink-0 items-center justify-center rounded-xl bg-cti-card text-cti-cyan">
            <i class="fa-solid fa-file-excel text-xl" aria-hidden="true"></i>
          </div>

          <div class="min-w-0">
            <p class="text-sm text-cti-muted">Arquivo analisado</p>
            <p class="break-words font-semibold">
              {{ dadosBancoDisponiveis ? indicadoresBanco?.arquivoNome : store.nomeArquivo }}
            </p>
            <p class="mt-1 text-xs text-cti-muted">
              {{ dadosBancoDisponiveis ? indicadoresBanco?.status : store.statusValidacao }}
            </p>
          </div>
        </div>

        <div class="sm:text-right">
          <p class="text-sm text-cti-muted">
            Percentual de registros válidos
          </p>
          <p class="mt-1 text-2xl font-bold text-cti-cyan">
            {{ percentualValidoGrafico }}%
          </p>
        </div>
      </section>

      <!-- Perfil dos clientes -->
      <section class="mb-8">
        <div class="mb-4">
          <h2 class="text-xl font-bold">Perfil dos clientes</h2>
          <p class="mt-1 text-sm text-cti-muted">
            Distribuição dos registros conforme os dados da planilha.
          </p>
        </div>

        <div class="grid min-w-0 grid-cols-1 gap-6 xl:grid-cols-2">
          <!-- Segmentos -->
          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
          >
            <div class="mb-5">
              <h3 class="font-semibold">Clientes por segmento</h3>
              <p class="mt-1 text-sm text-cti-muted">
                Quantidade de clientes em cada segmento.
              </p>
            </div>

            <div
              v-if="!dadosSegmentos.length"
              class="py-10 text-center text-sm text-cti-muted"
            >
              Não há segmentos preenchidos para exibir.
            </div>

            <div v-else class="relative mx-auto h-72 max-w-md">
              <canvas
                ref="segmentoCanvas"
                aria-label="Gráfico de clientes por segmento"
              ></canvas>
            </div>
          </article>

          <!-- Níveis A até Z -->
          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
          >
            <div class="mb-5">
              <h3 class="font-semibold">Clientes por nível</h3>
              <p class="mt-1 text-sm text-cti-muted">
                Distribuição dos clientes classificados de A até Z.
              </p>
            </div>

            <div
              v-if="!dadosNiveis.length"
              class="py-10 text-center text-sm text-cti-muted"
            >
              Não há níveis válidos para exibir.
            </div>

            <div v-else class="relative h-72">
              <canvas
                ref="nivelCanvas"
                aria-label="Gráfico de clientes por nível, de A até Z"
              ></canvas>
            </div>
          </article>
        </div>
      </section>

      <!-- Evolução das contratações -->
      <section
        class="mb-8 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
      >
        <div class="mb-5">
          <h2 class="font-semibold">Evolução das contratações</h2>
          <p class="mt-1 text-sm text-cti-muted">
            Quantidade de registros agrupados por mês e ano de contratação.
          </p>
        </div>

        <div
          v-if="!dadosContratacoes.length"
          class="rounded-xl border border-dashed border-cti-border p-8 text-center text-sm leading-6 text-cti-muted"
        >
          Não há datas de contratação válidas para montar este gráfico.
        </div>

        <div v-else class="relative h-72">
          <canvas
            ref="contratacaoCanvas"
            aria-label="Gráfico de evolução das contratações"
          ></canvas>
        </div>
      </section>


      <!-- DESEMPENHO COMERCIAL -->
      <section v-if="estatisticasBanco" class="mb-8">
        <div class="mb-4">
          <h2 class="flex items-center gap-2 text-xl font-bold">
            <i class="fa-solid fa-chart-line text-cti-cyan" aria-hidden="true"></i>
            Desempenho comercial
          </h2>

          <p class="mt-1 text-sm text-cti-muted">
            Indicadores estat&iacute;sticos processados pelo Python.
          </p>
        </div>

        <div class="grid min-w-0 grid-cols-1 gap-6 xl:grid-cols-2">
          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
            style="--indicador-cor: #22D3EE"
          >
            <h3 class="font-semibold">Faturamento por consultor</h3>
            <p class="mb-5 mt-1 text-sm text-cti-muted">
              Faturamento anual dos clientes sob gest&atilde;o.
            </p>

            <div
              v-if="dadosConsultores.length"
              class="overflow-y-auto"
              style="max-height: 420px"
            >
              <div
                class="relative"
                :style="{ height: Math.max(288, dadosConsultores.length * 38) + 'px' }"
              >
                <canvas ref="consultorCanvas" aria-label="Faturamento por consultor"></canvas>
              </div>
            </div>

            <p v-else class="py-10 text-center text-sm text-cti-muted">
              Nenhum consultor dispon&iacute;vel.
            </p>
          </article>

          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
            style="--indicador-cor: #2DD4BF"
          >
            <h3 class="font-semibold">Servi&ccedil;os mais contratados</h3>
            <p class="mb-5 mt-1 text-sm text-cti-muted">
              Quantidade de clientes por servi&ccedil;o.
            </p>

            <div
              v-if="dadosServicos.length"
              class="overflow-y-auto"
              style="max-height: 420px"
            >
              <div
                class="relative"
                :style="{ height: Math.max(288, dadosServicos.length * 38) + 'px' }"
              >
                <canvas ref="servicoCanvas" aria-label="Servicos mais contratados"></canvas>
              </div>
            </div>

            <p v-else class="py-10 text-center text-sm text-cti-muted">
              Nenhum servi&ccedil;o dispon&iacute;vel.
            </p>
          </article>

          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 xl:col-span-2 cti-card-hover"
            style="--indicador-cor: #A78BFA"
          >
            <h3 class="font-semibold">
              Faturamento por m&ecirc;s de contrata&ccedil;&atilde;o
            </h3>

            <p class="mb-5 mt-1 text-sm text-cti-muted">
              Faturamento anual dos clientes agrupado pelo m&ecirc;s de contrata&ccedil;&atilde;o.
            </p>

            <div v-if="dadosFaturamentoMensal.length" class="relative h-72">
              <canvas ref="faturamentoMensalCanvas" aria-label="Faturamento por mes de contratacao"></canvas>
            </div>

            <p v-else class="py-10 text-center text-sm text-cti-muted">
              Nenhum dado financeiro dispon&iacute;vel.
            </p>
          </article>
        </div>
      </section>

      <!-- RANKING DE CLIENTES -->
      <section
        v-if="estatisticasBanco"
        class="mb-8 min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
        style="--indicador-cor: #FBBF24"
      >
        <h2 class="flex items-center gap-2 text-lg font-bold">
          <i class="fa-solid fa-trophy text-amber-400" aria-hidden="true"></i>
          Ranking dos maiores clientes
        </h2>

        <p class="mb-5 mt-1 text-sm text-cti-muted">
          Os cinco maiores faturamentos anuais da importa&ccedil;&atilde;o.
        </p>

        <div v-if="rankingClientes.length" class="overflow-x-auto">
          <table class="w-full min-w-[680px] text-left text-sm">
            <thead class="border-b border-cti-border text-cti-muted">
              <tr>
                <th scope="col" class="p-3">Posi&ccedil;&atilde;o</th>
                <th scope="col" class="p-3">Cliente</th>
                <th scope="col" class="p-3">Segmento</th>
                <th scope="col" class="p-3">N&iacute;vel</th>
                <th scope="col" class="p-3 text-right">Faturamento</th>
              </tr>
            </thead>

            <tbody>
              <tr
                v-for="(cliente, indice) in rankingClientes"
                :key="cliente.codigo"
                class="border-b border-cti-border transition-colors hover:bg-cti-card"
              >
                <td class="p-3 font-bold" :class="indice === 0 ? 'text-amber-400' : 'text-cti-muted'">
                  {{ indice + 1 }}&ordm;
                </td>

                <td class="p-3">
                  <p class="font-semibold">{{ cliente.nome }}</p>
                  <p class="mt-1 text-xs text-cti-muted">{{ cliente.codigo }}</p>
                </td>

                <td class="p-3">{{ cliente.segmento }}</td>
                <td class="p-3">{{ cliente.nivel }}</td>
                <td class="whitespace-nowrap p-3 text-right font-semibold">
                  {{ formatarMoeda(cliente.faturamento) }}
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <p v-else class="py-10 text-center text-sm text-cti-muted">
          Nenhum cliente dispon&iacute;vel para o ranking.
        </p>
      </section>

      <section
        v-else-if="dadosBancoDisponiveis && !carregandoBanco"
        class="mb-8 rounded-xl border border-cti-border bg-cti-card p-4 text-sm text-cti-muted"
        role="status"
      >
        Estat&iacute;sticas comerciais indispon&iacute;veis para o lote atual.
      </section>

      <!-- Validação -->
      <section class="mb-8">
        <div class="mb-4">
          <h2 class="text-xl font-bold">Resultados da validação</h2>
          <p class="mt-1 text-sm text-cti-muted">
            Visualize a qualidade dos registros e as inconsistências encontradas.
          </p>
        </div>

        <div class="grid min-w-0 grid-cols-1 gap-6 xl:grid-cols-2">
          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
          >
            <div class="mb-5">
              <h3 class="font-semibold">
                Registros válidos e inválidos
              </h3>
              <p class="mt-1 text-sm text-cti-muted">
                Comparação dos resultados da validação.
              </p>
            </div>

            <div
              v-if="!totalClientesGrafico"
              class="py-10 text-center text-sm text-cti-muted"
            >
              Nenhum registro disponível.
            </div>

            <div v-else class="relative mx-auto h-72 max-w-md">
              <canvas
                ref="validacaoCanvas"
                aria-label="Gráfico de registros válidos e inválidos"
              ></canvas>
            </div>
          </article>

          <article
            class="min-w-0 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6 cti-card-hover"
          >
            <div class="mb-5">
              <h3 class="font-semibold">Erros por categoria</h3>
              <p class="mt-1 text-sm text-cti-muted">
                Quantidade de ocorrências em cada tipo de erro.
              </p>
            </div>

            <div
              v-if="dadosBancoDisponiveis"
              class="rounded-xl border border-cti-border bg-cti-card p-5 text-sm text-cti-muted"
            >
              <i class="fa-solid fa-circle-info mr-2" aria-hidden="true"></i>
              Detalhamento dos erros indispon&iacute;vel para o lote persistido.
            </div>

            <div
              v-else-if="!tiposErrosGrafico.length"
              class="rounded-xl border border-green-400/20 bg-green-400/5 p-5 text-sm text-green-400"
            >
              <i class="fa-solid fa-circle-check mr-2" aria-hidden="true"></i>
              Nenhum erro registrado nesta valida&ccedil;&atilde;o.
            </div>

            <div v-else class="relative h-72">
              <canvas
                ref="errosCanvas"
                aria-label="Gráfico de erros por categoria"
              ></canvas>
            </div>
          </article>
        </div>
      </section>

      <!-- Relatório detalhado -->
      <section
        class="flex flex-col gap-4 rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:flex-row sm:items-center sm:justify-between sm:p-6"
      >
        <div>
          <h2 class="font-semibold">
            Precisa investigar uma inconsistência?
          </h2>
          <p class="mt-1 text-sm leading-6 text-cti-muted">
            Consulte as linhas, os campos e as descrições dos erros
            no relatório detalhado.
          </p>
        </div>

        <router-link
          to="/app/relatorios"
          class="inline-flex w-fit shrink-0 items-center gap-2 rounded-xl border border-cti-border bg-cti-card px-4 py-3 text-sm font-semibold transition-colors hover:border-cti-cyan hover:text-cti-cyan"
        >
          <i class="fa-solid fa-file-lines" aria-hidden="true"></i>
          Ver relatório
          <i class="fa-solid fa-arrow-right text-xs" aria-hidden="true"></i>
        </router-link>
      </section>
    </template>
  </div>
</template>

<script setup>
import {
  computed,
  nextTick,
  onBeforeUnmount,
  onMounted,
  ref,
  watch
} from "vue";

import Chart from "chart.js/auto";
import { useUploadStore } from "../stores/uploadStore";
import { api } from "../services/api.js";
import { useDashboardStore } from "../stores/dashboardStore.js";
import SeletorImportacao from "../components/SeletorImportacao.vue";

const store = useUploadStore();
const dashboard = useDashboardStore();
let consultaLote = 0;
let encerrado = false;
let polling = null;

const segmentoCanvas = ref(null);
const nivelCanvas = ref(null);
const contratacaoCanvas = ref(null);
const validacaoCanvas = ref(null);
const errosCanvas = ref(null);
const consultorCanvas = ref(null);
const servicoCanvas = ref(null);
const faturamentoMensalCanvas = ref(null);
const estatisticasBanco = ref(null);

const carregandoBanco = ref(false);
const erroBanco = ref(null);
const dadosBancoDisponiveis = ref(false);
const indicadoresBanco = ref(null);
const segmentosBanco = ref([]);
const niveisBanco = ref([]);

let graficos = [];
let versaoAtualizacao = 0;

// Paleta oficial do CTI Insights.
const cores = {
  cyan: "#22D3EE",
  turquoise: "#2DD4BF",
  green: "#4ADE80",
  red: "#F87171",
  amber: "#FBBF24",
  blue: "#60A5FA",
  purple: "#A78BFA",
  pink: "#F472B6",
  muted: "#94A3B8",
  grid: "rgba(148, 163, 184, 0.16)"
};

const paleta = [
  cores.cyan,
  cores.turquoise,
  cores.blue,
  cores.purple,
  cores.green,
  cores.amber,
  cores.pink,
  "#818CF8"
];

// Aceita respostas de API tanto em array quanto em objetos encapsulados.
function extrairLista(resposta, chaves = []) {
  let valor = resposta?.data ?? resposta;

  for (const chave of chaves) {
    if (Array.isArray(valor?.[chave])) return valor[chave];
  }

  if (Array.isArray(valor)) return valor;
  if (Array.isArray(valor?.dados)) return valor.dados;
  if (Array.isArray(valor?.items)) return valor.items;
  if (Array.isArray(valor?.content)) return valor.content;

  return [];
}

function numeroDoObjeto(item, chaves = []) {
  for (const chave of chaves) {
    const valor = Number(item?.[chave]);
    if (Number.isFinite(valor)) return valor;
  }
  return 0;
}

function normalizarAgrupamento(lista, chavesNome, chavesQuantidade) {
  return lista
    .map((item) => {
      if (Array.isArray(item)) {
        return [String(item[0] ?? "").trim(), Number(item[1]) || 0];
      }

      return [
        String(
          chavesNome.map((chave) => item?.[chave]).find((valor) => valor != null) ?? ""
        ).trim(),
        numeroDoObjeto(item, chavesQuantidade)
      ];
    })
    .filter(([nome, quantidade]) => nome && quantidade > 0);
}

async function carregarDadosBanco() {
  const versao = ++consultaLote;
  const loteId = dashboard.loteSelecionadoId;
  const atual = () => !encerrado && versao === consultaLote && loteId === dashboard.loteSelecionadoId;
  indicadoresBanco.value = null;
  estatisticasBanco.value = null;
  niveisBanco.value = [];
  segmentosBanco.value = [];
  dadosBancoDisponiveis.value = false;
  erroBanco.value = null;
  if (loteId == null || dashboard.loteSelecionado?.status !== "PROCESSADO") {
    carregandoBanco.value = false;
    return;
  }
  const parametros = { params: { loteId } };
  carregandoBanco.value = true;

  try {
    const [
      indicadoresResposta,
      niveisResposta,
      segmentosResposta,
      estatisticasResposta
    ] =
      await Promise.all([
        api.get("/dashboard/indicadores", parametros),
        api.get("/dashboard/clientes/niveis", parametros),
        api.get("/dashboard/clientes/segmentos", parametros),
        api.get("/dashboard/estatisticas", parametros)
      ]);
    if (!atual()) return;
    if (String(indicadoresResposta.data?.loteId) !== String(loteId)) throw new Error("Lote divergente.");


    const indicadores = indicadoresResposta?.data ?? indicadoresResposta;
    const niveis = extrairLista(niveisResposta, [
      "niveis", "clientesPorNivel", "dados"
    ]);
    const segmentos = extrairLista(segmentosResposta, [
      "segmentos", "clientesPorSegmento", "dados"
    ]);

    indicadoresBanco.value = indicadores ?? null;

    const resultado = estatisticasResposta?.data;

    estatisticasBanco.value =
      resultado?.temDados === true &&
      indicadores?.temDados === true &&
      resultado.loteId != null &&
      String(resultado.loteId) === String(indicadores.loteId)
        ? resultado.estatisticas
        : null;
    niveisBanco.value = normalizarAgrupamento(
      niveis,
      ["nivel", "nome", "categoria", "label", "chave"],
      ["quantidade", "total", "totalClientes", "clientes", "valor"]
    ).sort(([a], [b]) => a.localeCompare(b));

    segmentosBanco.value = normalizarAgrupamento(
      segmentos,
      ["segmento", "nome", "categoria", "label", "chave"],
      ["quantidade", "total", "totalClientes", "clientes", "valor"]
    ).sort((a, b) => b[1] - a[1]);

    dadosBancoDisponiveis.value = indicadores?.temDados === true;
  } catch (erro) {
    if (!atual()) return;
    erroBanco.value = erro;
    // Mantém a experiência local caso a sessão ou a API não esteja disponível.
    console.warn("Não foi possível carregar os gráficos do PostgreSQL:", erro);
    indicadoresBanco.value = null;
    estatisticasBanco.value = null;
    niveisBanco.value = [];
    segmentosBanco.value = [];
    dadosBancoDisponiveis.value = false;
  } finally {
    if (!atual()) return;
    carregandoBanco.value = false;
    await atualizarGraficos();
  }
}

const totalClientesGrafico = computed(() => {
  const valor = Number(
    indicadoresBanco.value?.totalClientes ??
    indicadoresBanco.value?.total ??
    indicadoresBanco.value?.totalRegistros
  );

  return Number.isFinite(valor) && valor >= 0
    ? valor
    : 0;
});

const totalValidadosGrafico = computed(() => {
  const valor = Number(
    indicadoresBanco.value?.totalValidos ??
    indicadoresBanco.value?.totalValidados ??
    indicadoresBanco.value?.linhasValidas ??
    indicadoresBanco.value?.validos
  );

  return Number.isFinite(valor) && valor >= 0
    ? valor
    : 0;
});

const totalInvalidadosGrafico = computed(() => {
  const valor = Number(
    indicadoresBanco.value?.totalInvalidos ??
    indicadoresBanco.value?.totalInvalidados ??
    indicadoresBanco.value?.linhasInvalidas ??
    indicadoresBanco.value?.invalidos
  );

  return Number.isFinite(valor) && valor >= 0
    ? valor
    : 0;
});

const totalErrosGrafico = computed(() => {
  if (dadosBancoDisponiveis.value) {
    const valor = indicadoresBanco.value?.totalErros;

    return valor != null && Number.isFinite(Number(valor))
      ? Number(valor)
      : null;
  }

  return store.totalErros;
});

const percentualValidoGrafico = computed(() => {
  const percentual = Number(
    indicadoresBanco.value?.percentualValido ??
    indicadoresBanco.value?.percentual_valido
  );

  if (Number.isFinite(percentual)) return percentual;

  return totalClientesGrafico.value > 0
    ? Number(
        ((totalValidadosGrafico.value / totalClientesGrafico.value) * 100).toFixed(1)
      )
    : 0;
});

const temDadosGrafico = computed(() =>
  dadosBancoDisponiveis.value && !carregandoBanco.value && !dashboard.erroLotes && dashboard.loteSelecionado?.status === "PROCESSADO" && String(indicadoresBanco.value?.loteId) === String(dashboard.loteSelecionadoId)
);

// Agrupamento de clientes por segmento: PostgreSQL primeiro, Pinia como fallback.
const dadosSegmentos = computed(() => {
  if (dadosBancoDisponiveis.value) {
    return estatisticasBanco.value
      ? normalizarAgrupamento(
          estatisticasBanco.value.porSegmento ?? [],
          ["segmento"],
          ["clientes"]
        ).sort((a, b) => b[1] - a[1])
      : segmentosBanco.value;
  }

  const contagem = new Map();

  for (const cliente of store.dadosTratados) {
    const segmento = String(cliente.segmento ?? "").trim();
    if (!segmento) continue;
    contagem.set(segmento, (contagem.get(segmento) || 0) + 1);
  }

  return [...contagem.entries()].sort((a, b) => b[1] - a[1]);
});

// Níveis permitidos: A até Z.
const dadosNiveis = computed(() => {
  if (dadosBancoDisponiveis.value) {
    const lista = estatisticasBanco.value
      ? normalizarAgrupamento(
          estatisticasBanco.value.porNivel ?? [],
          ["nivel"],
          ["clientes"]
        )
      : niveisBanco.value;

    return lista
      .filter(([nivel]) => /^[A-Z]$/.test(nivel.toUpperCase()))
      .sort(([a], [b]) => a.localeCompare(b));
  }

  const contagem = new Map();

  for (const cliente of store.dadosTratados) {
    const nivel = String(
      cliente.nivel_cliente ?? cliente.nivel ?? ""
    ).trim().toUpperCase();

    if (!/^[A-Z]$/.test(nivel)) continue;
    contagem.set(nivel, (contagem.get(nivel) || 0) + 1);
  }

  return [...contagem.entries()].sort(([a], [b]) => a.localeCompare(b));
});

// Prioriza as estatisticas persistidas do lote atual.
const dadosContratacoes = computed(() => {
  if (dadosBancoDisponiveis.value) {
    return (estatisticasBanco.value?.porMes ?? [])
      .filter(item => /^\d{4}-(0[1-9]|1[0-2])$/.test(item.mes))
      .map(item => [item.mes, Number(item.clientes) || 0])
      .sort(([a], [b]) => a.localeCompare(b));
  }

  const contagem = {};

  for (const cliente of store.dadosTratados) {
    const data = String(cliente.data_contratacao ?? "").trim();
    const correspondencia = data.match(/^(\d{2})\/(\d{2})\/(\d{4})$/);
    if (!correspondencia) continue;

    const dia = Number(correspondencia[1]);
    const mes = Number(correspondencia[2]);
    const ano = Number(correspondencia[3]);
    const dataValida = new Date(Date.UTC(ano, mes - 1, dia));

    if (
      dataValida.getUTCFullYear() !== ano ||
      dataValida.getUTCMonth() !== mes - 1 ||
      dataValida.getUTCDate() !== dia
    ) continue;

    const chave = `${ano}-${String(mes).padStart(2, "0")}`;
    contagem[chave] = (contagem[chave] || 0) + 1;
  }

  return Object.entries(contagem).sort(([a], [b]) => a.localeCompare(b));
});

const tiposErrosGrafico = computed(() =>
  Object.entries(
    dadosBancoDisponiveis.value ? {} : (store.tiposErros || {})
  )
    .filter(([, quantidade]) => Number(quantidade) > 0)
    .sort((a, b) => b[1] - a[1])
);


const dadosConsultores = computed(() =>
  (estatisticasBanco.value?.porConsultor ?? [])
    .map(item => [
      String(item.consultor ?? ""),
      Number(item.faturamentoTotal ?? item.total)
    ])
    .filter(([nome, valor]) => nome && Number.isFinite(valor) && valor >= 0)
    .sort((a, b) => b[1] - a[1])
);

const dadosServicos = computed(() =>
  normalizarAgrupamento(
    estatisticasBanco.value?.porServico ?? [],
    ["servico"],
    ["contratos"]
  ).sort((a, b) => b[1] - a[1])
);

const dadosFaturamentoMensal = computed(() =>
  (estatisticasBanco.value?.porMes ?? [])
    .filter(item => /^\d{4}-(0[1-9]|1[0-2])$/.test(item.mes))
    .map(item => [item.mes, Number(item.faturamento)])
    .filter(([, valor]) => Number.isFinite(valor) && valor >= 0)
    .sort(([a], [b]) => a.localeCompare(b))
);

const rankingClientes = computed(() =>
  [...(estatisticasBanco.value?.topClientes ?? [])]
    .sort((a, b) => Number(b.faturamento) - Number(a.faturamento))
    .slice(0, 5)
);

const moedaBRL = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL"
});

function formatarMoeda(valor) {
  return valor != null && Number.isFinite(Number(valor))
    ? moedaBRL.format(Number(valor))
    : "N/D";
}

function formatarMes(chave) {
  const [ano, mes] = chave.split("-");
  return `${mes}/${ano}`;
}

function criarBarrasComerciais(canvas, lista, cor, monetario) {
  if (!canvas || !lista.length) return;

  const opcoes = opcoesComuns();

  adicionarGrafico(canvas, {
    type: "bar",
    data: {
      labels: lista.map(([nome]) => nome),
      datasets: [{
        label: monetario ? "Faturamento" : "Contratos",
        data: lista.map(([, valor]) => valor),
        backgroundColor: cor,
        borderRadius: 6,
        maxBarThickness: 40
      }]
    },
    options: {
      ...opcoes,
      indexAxis: "y",
      plugins: {
        ...opcoes.plugins,
        legend: { display: false },
        tooltip: {
          callbacks: {
            label: contexto => monetario
              ? formatarMoeda(contexto.parsed.x)
              : `${contexto.parsed.x} contratos`
          }
        }
      },
      scales: {
        x: {
          beginAtZero: true,
          ticks: {
            color: cores.muted,
            ...(monetario
              ? { callback: valor => formatarMoeda(valor) }
              : { precision: 0 })
          },
          grid: { color: cores.grid }
        },
        y: {
          ticks: { color: cores.muted },
          grid: { display: false }
        }
      }
    }
  });
}

function criarGraficosComerciais() {
  criarBarrasComerciais(
    consultorCanvas.value,
    dadosConsultores.value,
    cores.cyan,
    true
  );

  criarBarrasComerciais(
    servicoCanvas.value,
    dadosServicos.value,
    cores.turquoise,
    false
  );

  if (
    faturamentoMensalCanvas.value &&
    dadosFaturamentoMensal.value.length
  ) {
    const opcoes = opcoesComuns();

    adicionarGrafico(faturamentoMensalCanvas.value, {
      type: "line",
      data: {
        labels: dadosFaturamentoMensal.value.map(
          ([mes]) => formatarMes(mes)
        ),
        datasets: [{
          label: "Faturamento anual agrupado",
          data: dadosFaturamentoMensal.value.map(
            ([, valor]) => valor
          ),
          borderColor: cores.purple,
          backgroundColor: "rgba(167, 139, 250, 0.12)",
          pointBackgroundColor: cores.purple,
          pointRadius: 4,
          tension: 0.3,
          fill: true
        }]
      },
      options: {
        ...opcoes,
        plugins: {
          ...opcoes.plugins,
          tooltip: {
            callbacks: {
              label: contexto => formatarMoeda(contexto.parsed.y)
            }
          }
        },
        scales: {
          x: {
            ticks: { color: cores.muted },
            grid: { display: false }
          },
          y: {
            beginAtZero: true,
            ticks: {
              color: cores.muted,
              callback: valor => formatarMoeda(valor)
            },
            grid: { color: cores.grid }
          }
        }
      }
    });
  }
}

function opcoesComuns() {
  return {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: {
        labels: {
          color: cores.muted,
          padding: 18,
          usePointStyle: true
        }
      },
      tooltip: { enabled: true }
    }
  };
}

function destruirGraficos() {
  for (const grafico of graficos) grafico.destroy();
  graficos = [];
}

function adicionarGrafico(canvas, configuracao) {
  if (!canvas) return;
  graficos.push(new Chart(canvas, configuracao));
}

function criarGraficos() {
  destruirGraficos();

  if (!temDadosGrafico.value) return;

  criarGraficosComerciais();

  const opcoes = opcoesComuns();

  if (dadosSegmentos.value.length && segmentoCanvas.value) {
    adicionarGrafico(segmentoCanvas.value, {
      type: "doughnut",
      data: {
        labels: dadosSegmentos.value.map(([nome]) => nome),
        datasets: [{
          data: dadosSegmentos.value.map(([, quantidade]) => quantidade),
          backgroundColor: paleta,
          borderColor: "#172235",
          borderWidth: 3,
          hoverOffset: 8
        }]
      },
      options: { ...opcoes, cutout: "62%" }
    });
  }

  if (dadosNiveis.value.length && nivelCanvas.value) {
    adicionarGrafico(nivelCanvas.value, {
      type: "bar",
      data: {
        labels: dadosNiveis.value.map(([nivel]) => `Nível ${nivel}`),
        datasets: [{
          label: "Clientes",
          data: dadosNiveis.value.map(([, quantidade]) => quantidade),
          backgroundColor: dadosNiveis.value.map(
            (_, indice) => paleta[indice % paleta.length]
          ),
          borderRadius: 8,
          maxBarThickness: 64
        }]
      },
      options: {
        ...opcoes,
        scales: {
          x: {
            ticks: { color: cores.muted, autoSkip: true, maxRotation: 45 },
            grid: { display: false }
          },
          y: {
            beginAtZero: true,
            ticks: { color: cores.muted, precision: 0 },
            grid: { color: cores.grid }
          }
        }
      }
    });
  }

  if (dadosContratacoes.value.length && contratacaoCanvas.value) {
    const nomesMeses = [
      "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
      "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    ];

    const rotulos = dadosContratacoes.value.map(([chave]) => {
      const [ano, mes] = chave.split("-");
      return `${nomesMeses[Number(mes) - 1]}/${ano}`;
    });

    adicionarGrafico(contratacaoCanvas.value, {
      type: "line",
      data: {
        labels: rotulos,
        datasets: [{
          label: "Contratações",
          data: dadosContratacoes.value.map(([, quantidade]) => quantidade),
          borderColor: cores.cyan,
          backgroundColor: "rgba(34, 211, 238, 0.12)",
          fill: true,
          tension: 0.3,
          pointBackgroundColor: cores.turquoise,
          pointRadius: 4
        }]
      },
      options: {
        ...opcoes,
        scales: {
          x: { ticks: { color: cores.muted }, grid: { display: false } },
          y: {
            beginAtZero: true,
            ticks: { color: cores.muted, precision: 0 },
            grid: { color: cores.grid }
          }
        }
      }
    });
  }

  if (validacaoCanvas.value) {
    adicionarGrafico(validacaoCanvas.value, {
      type: "doughnut",
      data: {
        labels: ["Válidos", "Inválidos"],
        datasets: [{
          data: [totalValidadosGrafico.value, totalInvalidadosGrafico.value],
          backgroundColor: [cores.green, cores.red],
          borderColor: "#172235",
          borderWidth: 3,
          hoverOffset: 8
        }]
      },
      options: { ...opcoes, cutout: "62%" }
    });
  }

  if (tiposErrosGrafico.value.length && errosCanvas.value) {
    adicionarGrafico(errosCanvas.value, {
      type: "bar",
      data: {
        labels: tiposErrosGrafico.value.map(([tipo]) => tipo),
        datasets: [{
          label: "Ocorrências",
          data: tiposErrosGrafico.value.map(([, quantidade]) => quantidade),
          backgroundColor: cores.amber,
          borderRadius: 6,
          maxBarThickness: 48
        }]
      },
      options: {
        ...opcoes,
        indexAxis: "y",
        scales: {
          x: {
            beginAtZero: true,
            ticks: { color: cores.muted, precision: 0 },
            grid: { color: cores.grid }
          },
          y: { ticks: { color: cores.muted }, grid: { display: false } }
        }
      }
    });
  }
}

async function atualizarGraficos() {
  const versao = ++versaoAtualizacao;
  await nextTick();
  if (versao !== versaoAtualizacao) return;
  criarGraficos();
}

onMounted(async () => {
  await dashboard.carregarLotes();
  if (encerrado) return;
  polling = setInterval(() => {
    if (dashboard.loteProcessando) void dashboard.carregarLotes();
  }, 5000);
  await atualizarGraficos();
});

watch(
  () => [
    store.dadosTratados,
    store.dadosValidados,
    store.dadosInvalidados,
    store.tiposErros,
    store.temDados,
    indicadoresBanco.value,
    segmentosBanco.value,
    niveisBanco.value,
    estatisticasBanco.value
  ],
  atualizarGraficos,
  { deep: true }
);

watch(
  [() => dashboard.loteSelecionadoId, () => dashboard.loteSelecionado?.status, () => dashboard.revisao],
  () => { if (!encerrado) void carregarDadosBanco(); },
  { immediate: true }
);

onBeforeUnmount(() => {
  encerrado = true;
  consultaLote++;
  clearInterval(polling);
  versaoAtualizacao++;
  destruirGraficos();
});
</script>
