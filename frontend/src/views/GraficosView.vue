<template>
  <div class="w-full min-w-0 text-cti-text">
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

    <!-- Estado vazio -->
    <section
      v-if="!temDadosGrafico"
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
              <p class="text-sm text-cti-muted">Total de clientes</p>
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
            Sem inconsistências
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
              {{ totalErrosGrafico }}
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
              {{ store.nomeArquivo }}
            </p>
            <p class="mt-1 text-xs text-cti-muted">
              {{ store.statusValidacao }}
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
              v-if="!tiposErrosGrafico.length"
              class="rounded-xl border border-green-400/20 bg-green-400/5 p-5 text-sm text-green-400"
            >
              <i class="fa-solid fa-circle-check mr-2" aria-hidden="true"></i>
              Nenhum erro registrado nesta validação.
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

const store = useUploadStore();

const segmentoCanvas = ref(null);
const nivelCanvas = ref(null);
const contratacaoCanvas = ref(null);
const validacaoCanvas = ref(null);
const errosCanvas = ref(null);

const carregandoBanco = ref(false);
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
  carregandoBanco.value = true;

  try {
    const [indicadoresResposta, niveisResposta, segmentosResposta] =
      await Promise.all([
        api.get("/dashboard/indicadores"),
        api.get("/dashboard/clientes/niveis"),
        api.get("/dashboard/clientes/segmentos")
      ]);

    const indicadores = indicadoresResposta?.data ?? indicadoresResposta;
    const niveis = extrairLista(niveisResposta, [
      "niveis", "clientesPorNivel", "dados"
    ]);
    const segmentos = extrairLista(segmentosResposta, [
      "segmentos", "clientesPorSegmento", "dados"
    ]);

    indicadoresBanco.value = indicadores ?? null;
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

    dadosBancoDisponiveis.value =
      indicadores?.temDados === true ||
      niveisBanco.value.length > 0 ||
      segmentosBanco.value.length > 0;
  } catch (erro) {
    // Mantém a experiência local caso a sessão ou a API não esteja disponível.
    console.warn("Não foi possível carregar os gráficos do PostgreSQL:", erro);
    indicadoresBanco.value = null;
    niveisBanco.value = [];
    segmentosBanco.value = [];
    dadosBancoDisponiveis.value = false;
  } finally {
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
    : store.totalClientes;
});

const totalValidadosGrafico = computed(() => {
  const valor = Number(
    indicadoresBanco.value?.totalValidados ??
    indicadoresBanco.value?.linhasValidas ??
    indicadoresBanco.value?.validos
  );

  return Number.isFinite(valor) && valor >= 0
    ? valor
    : store.totalValidados;
});

const totalInvalidadosGrafico = computed(() => {
  const valor = Number(
    indicadoresBanco.value?.totalInvalidados ??
    indicadoresBanco.value?.linhasInvalidas ??
    indicadoresBanco.value?.invalidos
  );

  return Number.isFinite(valor) && valor >= 0
    ? valor
    : store.totalInvalidados;
});

const totalErrosGrafico = computed(() => {
  const valor = Number(indicadoresBanco.value?.totalErros);
  return Number.isFinite(valor) && valor >= 0
    ? valor
    : store.totalErros;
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
  dadosBancoDisponiveis.value || store.temDados
);

// Agrupamento de clientes por segmento: PostgreSQL primeiro, Pinia como fallback.
const dadosSegmentos = computed(() => {
  if (segmentosBanco.value.length) return segmentosBanco.value;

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
  if (niveisBanco.value.length) {
    return niveisBanco.value.filter(([nivel]) => /^[A-Z]$/.test(nivel.toUpperCase()));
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

// Agrupa contratações por mês e ano. Os registros ainda vêm da planilha em memória;
// a persistência dos clientes será conectada junto ao fluxo de importação/ETL.
const dadosContratacoes = computed(() => {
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
  Object.entries(store.tiposErros || {})
    .filter(([, quantidade]) => Number(quantidade) > 0)
    .sort((a, b) => b[1] - a[1])
);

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
  await carregarDadosBanco();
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
    niveisBanco.value
  ],
  atualizarGraficos,
  { deep: true }
);

onBeforeUnmount(() => {
  versaoAtualizacao++;
  destruirGraficos();
});
</script>