<template>
  <div class="cti-page cti-upload w-full min-w-0 space-y-6 text-cti-text">
    <header class="mb-6">
      <div class="mb-2 flex items-center gap-2 text-sm text-cti-cyan">
        <i class="fa-solid fa-cloud-arrow-up" aria-hidden="true"></i>
        <span>Importação de dados</span>
      </div>

      <h1 class="text-2xl font-bold tracking-tight sm:text-3xl">
        Upload de Planilha
      </h1>

      <p class="mt-2 text-sm leading-6 text-cti-muted sm:text-base">
        Importe sua planilha, valide os dados e identifique inconsistências.
      </p>
    </header>

    <section
      class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 shadow-lg shadow-black/10 sm:p-7"
    >
      <div class="mb-5 flex items-center gap-3">
        <div
          class="flex h-11 w-11 items-center justify-center rounded-xl bg-cti-cyan/10 text-cti-cyan"
        >
          <i class="fa-solid fa-file-excel text-xl" aria-hidden="true"></i>
        </div>

        <div>
          <h2 class="font-semibold">Selecionar arquivo</h2>
          <p class="mt-1 text-sm text-cti-muted">
            Formatos aceitos: XLSX, XLS e CSV
          </p>
        </div>
      </div>

      <label
        @dragenter.prevent="aoArrastarSobre"
        @dragover.prevent="aoArrastarSobre"
        @dragleave.prevent="aoSairDaArea"
        @drop.prevent="aoSoltarArquivo"
        :class="[
          'flex flex-col items-center justify-center rounded-xl border border-dashed px-4 py-8 text-center transition duration-200',
          operacaoEmAndamento
            ? 'cursor-not-allowed opacity-60'
            : 'cursor-pointer',
          arrastando
            ? 'border-cti-cyan bg-cti-cyan/10'
            : 'border-cti-border bg-cti-panel/60 hover:border-cti-cyan hover:bg-cti-cyan/5'
        ]"
      >
        <i
          class="fa-solid fa-cloud-arrow-up mb-3 text-3xl text-cti-cyan"
          aria-hidden="true"
        ></i>

        <span class="font-medium">
          {{
            arrastando
              ? "Solte a planilha aqui"
              : "Clique ou arraste sua planilha"
          }}
        </span>

        <span class="mt-2 text-sm text-cti-muted">
          Escolha um arquivo salvo no seu computador
        </span>

        <span
          v-if="nomeArquivo"
          class="mt-3 max-w-full break-all rounded-lg bg-cti-cyan/10 px-3 py-2 text-sm text-cti-cyan"
        >
          <i class="fa-solid fa-file-lines mr-2" aria-hidden="true"></i>
          {{ nomeArquivo }}
        </span>

        <input
          type="file"
          accept=".xlsx,.xls,.csv"
          class="sr-only"
          :disabled="operacaoEmAndamento"
          @change="selecionarArquivo"
        />
      </label>

      <div class="mt-5 flex flex-wrap items-center justify-between gap-4">
        <p class="text-sm text-cti-muted">
          <i
            class="fa-solid fa-shield-halved mr-2 text-cti-cyan"
            aria-hidden="true"
          ></i>
          Os dados serão analisados pela validação do sistema.
        </p>

        <div class="flex flex-wrap gap-3">
          <button
            type="button"
            :disabled="operacaoEmAndamento || !uploadStore.arquivo"
            class="inline-flex items-center justify-center gap-2 rounded-xl bg-cti-cyan px-5 py-3 font-semibold text-slate-950 transition duration-200 hover:bg-cti-turquoise disabled:cursor-not-allowed disabled:opacity-50"
            @click="processarPlanilha"
          >
            <i
              :class="
                uploadStore.carregando
                  ? 'fa-solid fa-spinner animate-spin'
                  : validacaoConcluida
                    ? 'fa-solid fa-circle-check'
                    : 'fa-solid fa-play'
              "
              aria-hidden="true"
            ></i>

            {{
              uploadStore.carregando
                ? "Processando..."
                : validacaoConcluida
                  ? "Validar novamente"
                  : "Processar planilha"
            }}
          </button>

          <button
            type="button"
            :disabled="!uploadStore.podeEnviar || !validacaoConcluida"
            class="inline-flex items-center justify-center gap-2 rounded-xl bg-green-500 px-5 py-3 font-semibold text-white transition duration-200 hover:bg-green-600 disabled:cursor-not-allowed disabled:opacity-50"
            @click="enviarAoServidor"
          >
            <i
              :class="
                uploadStore.enviando
                  ? 'fa-solid fa-spinner animate-spin'
                  : uploadStore.enviado
                    ? 'fa-solid fa-circle-check'
                    : 'fa-solid fa-cloud-arrow-up'
              "
              aria-hidden="true"
            ></i>

            {{
              uploadStore.enviando
                ? "Enviando..."
                : uploadStore.enviado
                  ? "Enviado com sucesso"
                  : "Enviar ao servidor"
            }}
          </button>
        </div>
      </div>

      <div
        v-if="validacaoConcluida"
        role="status"
        aria-live="polite"
        class="mt-4 rounded-xl border px-4 py-3 text-sm"
        :class="
          uploadStore.totalErros > 0
            ? 'border-amber-400/20 bg-amber-400/5 text-amber-300'
            : 'border-green-400/20 bg-green-400/5 text-green-300'
        "
      >
        <p class="font-semibold">
          <i
            :class="
              uploadStore.totalErros > 0
                ? 'fa-solid fa-triangle-exclamation'
                : 'fa-solid fa-circle-check'
            "
            class="mr-2"
            aria-hidden="true"
          ></i>

          {{
            uploadStore.totalErros > 0
              ? `Validação concluída com ${uploadStore.totalErros} inconsistência(s).`
              : "Planilha validada com sucesso!"
          }}
        </p>

        <p class="mt-2 text-cti-muted">
          {{
            uploadStore.totalValidados > 0
              ? `${uploadStore.totalValidados} registros estão prontos para envio.`
              : "Nenhum registro válido disponível para envio."
          }}
        </p>
      </div>

      <div
        v-if="uploadStore.erroEnvio"
        role="alert"
        class="mt-4 rounded-xl border border-red-400/30 bg-red-500/10 p-4 text-sm text-red-300"
      >
        <i
          class="fa-solid fa-circle-exclamation mr-2"
          aria-hidden="true"
        ></i>
        {{ uploadStore.erroEnvio }}
      </div>

      <div
        v-if="uploadStore.enviado && uploadStore.resultadoServidor"
        role="status"
        aria-live="polite"
        class="mt-4 rounded-xl border border-green-400/30 bg-green-500/10 p-4 text-sm text-green-300"
      >
        <p class="font-semibold">
          <i
            class="fa-solid fa-circle-check mr-2"
            aria-hidden="true"
          ></i>
          Processamento confirmado pelo servidor!
        </p>

        <p class="mt-2">
          Arquivo: {{ uploadStore.resultadoServidor.arquivoNome }}
        </p>

        <p>
          Registros válidos:
          {{ uploadStore.resultadoServidor.linhasValidas }}
        </p>

        <p>
          Registros inválidos:
          {{ uploadStore.resultadoServidor.linhasInvalidas }}
        </p>
      </div>
    </section>

    <section
      v-if="uploadStore.totalErros"
      class="rounded-2xl border border-red-400/20 bg-red-500/5 p-5 sm:p-6"
    >
      <div class="mb-4 flex items-center gap-3">
        <i
          class="fa-solid fa-triangle-exclamation text-xl text-red-400"
          aria-hidden="true"
        ></i>

        <h2 class="text-lg font-semibold text-red-300">
          Problemas encontrados
        </h2>
      </div>

      <ul class="space-y-2">
        <li
          v-for="(erro, index) in errosPaginados"
          :key="index"
          class="rounded-lg border border-red-400/10 bg-red-500/5 px-4 py-3 text-sm text-cti-text"
        >
          {{ erro }}
        </li>
      </ul>

      <PaginacaoTabela
        v-model:paginaAtual="paginaErros"
        v-model:tamanhoPagina="tamanhoErros"
        :total-itens="uploadStore.erros.length"
        class="mt-5"
      />
    </section>

    <section v-if="uploadStore.temDados" class="space-y-4">
      <div>
        <h2 class="text-xl font-bold">Resumo da validação</h2>
        <p class="mt-1 text-sm text-cti-muted">
          Confira os principais resultados da análise.
        </p>
      </div>

      <div class="grid grid-cols-1 gap-4 sm:grid-cols-2 xl:grid-cols-3">
        <article
          v-for="indicador in indicadores"
          :key="indicador.titulo"
          class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 cti-card-hover"
          :style="{ '--indicador-cor': indicador.corHover }"
        >
          <div class="flex items-start justify-between gap-3">
            <div>
              <p class="text-sm text-cti-muted">
                {{ indicador.titulo }}
              </p>

              <strong
                class="mt-3 block text-3xl font-bold"
                :class="indicador.cor"
              >
                {{ indicador.valor }}
              </strong>
            </div>

            <span
              class="flex h-11 w-11 items-center justify-center rounded-xl"
              :style="{ color: indicador.corHover, backgroundColor: indicador.corHover + '15' }"
            >
              <i :class="indicador.icone" aria-hidden="true"></i>
            </span>
          </div>

          <p class="mt-4 text-xs text-cti-muted">
            {{ indicador.descricao }}
          </p>

          <div
            v-if="indicador.percentual"
            class="mt-4 h-2 overflow-hidden rounded-full bg-cti-border"
          >
            <div
              class="h-full rounded-full bg-gradient-to-r from-cti-cyan to-cti-turquoise transition-all duration-500"
              :style="{ width: `${uploadStore.percentualValido}%` }"
            ></div>
          </div>
        </article>
      </div>
    </section>

    <section
      v-if="uploadStore.dadosInvalidados.length"
      class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
    >
      <div class="mb-5">
        <h2 class="text-xl font-bold">
          Clientes invalidados
        </h2>

        <p class="mt-1 text-sm text-cti-muted">
          Consulte os registros que precisam de correção.
        </p>
      </div>

      <div class="grid grid-cols-1 gap-4 xl:grid-cols-2">
        <article
          v-for="(cliente, index) in clientesInvalidosPaginados"
          :key="`${cliente.codigo_cliente}-${index}`"
          class="rounded-xl border border-cti-border bg-cti-panel p-4"
        >
          <div class="mb-4 flex items-start justify-between gap-3">
            <div>
              <p class="text-xs text-cti-muted">
                Código do cliente
              </p>

              <h3 class="mt-1 font-semibold">
                {{ cliente.codigo_cliente || "Não informado" }}
              </h3>
            </div>

            <span
              class="rounded-full bg-red-400/10 px-3 py-1 text-xs font-semibold text-red-300"
            >
              Inválido
            </span>
          </div>

          <dl class="grid grid-cols-1 gap-3 text-sm sm:grid-cols-2">
            <div>
              <dt class="text-cti-muted">Nome</dt>
              <dd class="mt-1 break-words">
                {{ cliente.nome_cliente || "Não informado" }}
              </dd>
            </div>

            <div>
              <dt class="text-cti-muted">Consultor</dt>
              <dd class="mt-1 break-words">
                {{ cliente.consultor || "Não informado" }}
              </dd>
            </div>

            <div>
              <dt class="text-cti-muted">Segmento</dt>
              <dd class="mt-1 break-words">
                {{ cliente.segmento || "Não informado" }}
              </dd>
            </div>

            <div>
              <dt class="text-cti-muted">Nível</dt>
              <dd class="mt-1">
                {{ cliente.nivel_cliente || "Não informado" }}
              </dd>
            </div>
          </dl>

          <div class="mt-4 border-t border-cti-border pt-4">
            <p class="mb-2 text-sm font-semibold text-red-300">
              <i
                class="fa-solid fa-circle-exclamation mr-2"
                aria-hidden="true"
              ></i>
              Erros encontrados
            </p>

            <ul class="list-inside list-disc space-y-1 text-sm text-cti-muted">
              <li
                v-for="(erro, erroIndex) in cliente.erros"
                :key="erroIndex"
              >
                {{ erro }}
              </li>
            </ul>
          </div>
        </article>
      </div>

      <PaginacaoTabela
        v-model:paginaAtual="paginaInvalidos"
        v-model:tamanhoPagina="tamanhoInvalidos"
        :total-itens="uploadStore.dadosInvalidados.length"
        class="mt-5"
      />
    </section>

    <section
      v-if="uploadStore.temDados"
      class="rounded-2xl border border-cti-border bg-cti-sidebar p-5 sm:p-6"
    >
      <div class="mb-5">
        <h2 class="text-xl font-bold">Prévia dos dados</h2>

        <p class="mt-1 text-sm text-cti-muted">
          Confira os registros importados da planilha.
        </p>
      </div>

      <div class="cti-table-scroll rounded-xl border border-cti-border">
        <table class="w-full min-w-max border-collapse text-left text-sm">
          <thead class="bg-cti-panel text-cti-muted">
            <tr>
              <th
                v-for="coluna in colunas"
                :key="coluna"
                class="whitespace-nowrap border-b border-cti-border px-4 py-3 font-semibold"
                :class="classeAlinhamentoColuna(coluna)"
              >
                {{ formatarNomeColuna(coluna) }}
              </th>
            </tr>
          </thead>

          <tbody>
            <tr
              v-for="(linha, index) in dadosPreviaPaginados"
              :key="index"
              class="border-b border-cti-border/70 transition hover:bg-cti-cyan/5"
            >
              <td
                v-for="coluna in colunas"
                :key="coluna"
                class="whitespace-nowrap px-4 py-3 text-cti-text"
                :class="classeAlinhamentoColuna(coluna)"
              >
                {{ formatarValorColuna(coluna, linha[coluna]) }}
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <PaginacaoTabela
        v-model:paginaAtual="paginaPrevia"
        v-model:tamanhoPagina="tamanhoPrevia"
        :total-itens="uploadStore.dadosTratados.length"
        class="mt-5"
      />
    </section>
  </div>
</template>

<script setup>
import { computed, ref, watch } from "vue";
import { useUploadStore } from "../stores/uploadStore";
import PaginacaoTabela from "../components/PaginacaoTabela.vue";

const uploadStore = useUploadStore();

const arrastando = ref(false);
const nomeArquivo = ref("");
const validacaoConcluida = ref(false);

const paginaPrevia = ref(1);
const tamanhoPrevia = ref(50);

const paginaInvalidos = ref(1);
const tamanhoInvalidos = ref(50);

const paginaErros = ref(1);
const tamanhoErros = ref(50);

const operacaoEmAndamento = computed(
  () => uploadStore.carregando || uploadStore.enviando
);

const dadosPreviaPaginados = computed(() => {
  const inicio = (paginaPrevia.value - 1) * tamanhoPrevia.value;

  return uploadStore.dadosTratados.slice(
    inicio,
    inicio + tamanhoPrevia.value
  );
});

const clientesInvalidosPaginados = computed(() => {
  const inicio =
    (paginaInvalidos.value - 1) * tamanhoInvalidos.value;

  return uploadStore.dadosInvalidados.slice(
    inicio,
    inicio + tamanhoInvalidos.value
  );
});

const errosPaginados = computed(() => {
  const inicio = (paginaErros.value - 1) * tamanhoErros.value;

  return uploadStore.erros.slice(
    inicio,
    inicio + tamanhoErros.value
  );
});

const indicadores = computed(() => [
  {
    titulo: "Total de clientes",
    valor: uploadStore.totalClientes,
    descricao: "Registros identificados na planilha",
    icone: "fa-solid fa-users",
    cor: "text-cti-text",
    corHover: "#22D3EE"
  },
  {
    titulo: "Clientes",
    valor: uploadStore.totalClientes,
    descricao: "Clientes de todos os níveis",
    icone: "fa-solid fa-user-check",
    cor: "text-blue-400",
    corHover: "#60A5FA"
  },
  {
    titulo: "Clientes validados",
    valor: uploadStore.totalValidados,
    descricao: "Registros sem inconsistências",
    icone: "fa-solid fa-circle-check",
    cor: "text-green-400",
    corHover: "#34D399"
  },
  {
    titulo: "Clientes invalidados",
    valor: uploadStore.totalInvalidados,
    descricao: "Registros que precisam de correção",
    icone: "fa-solid fa-triangle-exclamation",
    cor: "text-red-400",
    corHover: "#F87171"
  },
  {
    titulo: "Percentual válido",
    valor: `${uploadStore.percentualValido}%`,
    descricao: "Proporção de registros aprovados",
    icone: "fa-solid fa-chart-pie",
    cor: "text-cti-cyan",
    corHover: "#22D3EE",
    percentual: true
  },
  {
    titulo: "Total de erros",
    valor: uploadStore.totalErros,
    descricao: "Inconsistências identificadas",
    icone: "fa-solid fa-bug",
    cor: "text-amber-400",
    corHover: "#FBBF24"
  }
]);

watch(
  () => uploadStore.dadosTratados,
  () => {
    paginaPrevia.value = 1;
    paginaInvalidos.value = 1;
    paginaErros.value = 1;
  }
);

function formatoPermitido(arquivo) {
  const extensao = arquivo.name
    .split(".")
    .pop()
    ?.toLowerCase();

  return ["xlsx", "xls", "csv"].includes(extensao);
}

function recusarArquivo() {
  if (operacaoEmAndamento.value) return;

  validacaoConcluida.value = false;
  uploadStore.selecionarArquivo(null);
  nomeArquivo.value = "";

  uploadStore.erros = [
    "Formato de arquivo não permitido. Selecione um arquivo XLSX, XLS ou CSV."
  ];

  uploadStore.statusValidacao = "Formato de arquivo inválido.";
}

function definirArquivo(arquivo) {
  if (!arquivo || operacaoEmAndamento.value) return;

  validacaoConcluida.value = false;

  if (!formatoPermitido(arquivo)) {
    recusarArquivo();
    return;
  }

  nomeArquivo.value = arquivo.name;
  uploadStore.selecionarArquivo(arquivo);
}

function selecionarArquivo(event) {
  const arquivo = event.target.files?.[0];

  definirArquivo(arquivo);

  event.target.value = "";
}

function aoArrastarSobre(event) {
  event.preventDefault();

  if (operacaoEmAndamento.value) return;

  arrastando.value = true;
}

function aoSairDaArea(event) {
  event.preventDefault();
  arrastando.value = false;
}

function aoSoltarArquivo(event) {
  event.preventDefault();
  arrastando.value = false;

  if (operacaoEmAndamento.value) return;

  definirArquivo(event.dataTransfer?.files?.[0]);
}

async function processarPlanilha() {
  if (operacaoEmAndamento.value) return;

  validacaoConcluida.value = false;

  const sucesso = await uploadStore.processarPlanilha();

  validacaoConcluida.value = sucesso;
}

async function enviarAoServidor() {
  if (
    !validacaoConcluida.value ||
    !uploadStore.podeEnviar
  ) {
    return;
  }

  await uploadStore.enviarValidadas();
}

function formatarNomeColuna(coluna) {
  const nomesEspeciais = {
    codigo: "Código",
    nivel: "Nível",
    contratacao: "Contratação"
  };

  return String(coluna)
    .replace(/_/g, " ")
    .trim()
    .split(/\s+/)
    .map((palavra) => {
      const minuscula = palavra.toLowerCase();

      return (
        nomesEspeciais[minuscula] ||
        minuscula.charAt(0).toUpperCase() +
          minuscula.slice(1)
      );
    })
    .join(" ");
}

function classeAlinhamentoColuna(coluna) {
  return [
    "nivel_cliente",
    "faturamento_anual",
    "data_contratacao",
    "uf"
  ].includes(String(coluna).toLowerCase())
    ? "text-center"
    : "text-left";
}

const formatadorMoeda = new Intl.NumberFormat("pt-BR", {
  style: "currency",
  currency: "BRL",
  minimumFractionDigits: 2,
  maximumFractionDigits: 2
});

function formatarValorColuna(coluna, valor) {
  if (String(coluna).toLowerCase() !== "faturamento_anual") {
    return valor;
  }

  if (
    valor === null ||
    valor === undefined ||
    String(valor).trim() === ""
  ) {
    return valor;
  }

  let numero;

  if (typeof valor === "number") {
    numero = valor;
  } else {
    const texto = String(valor).trim();

    if (/^-?\d+(?:[.,]\d+)?$/.test(texto)) {
      numero = Number(texto.replace(",", "."));
    } else if (/^-?\d{1,3}(?:\.\d{3})+(?:,\d+)?$/.test(texto)) {
      numero = Number(
        texto.replace(/\./g, "").replace(",", ".")
      );
    } else {
      return valor;
    }
  }

  return Number.isFinite(numero)
    ? formatadorMoeda.format(numero)
    : valor;
}

const colunas = computed(() => {
  if (!uploadStore.dadosTratados.length) {
    return [];
  }

  return Object.keys(uploadStore.dadosTratados[0]);
});
</script>
