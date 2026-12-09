import { useDashboardStore } from "./dashboardStore.js";
import { defineStore } from "pinia";
import { api } from "../services/api.js";
import { validarEstruturaArquivo } from "../utils/validarEstruturaArquivo.js";

// ============================================================================
// EXECUÇÃO DO WEB WORKER
// ============================================================================

function executarWorker(buffer) {
  return new Promise((resolve, reject) => {
    let worker;

    try {
      worker = new Worker(
        new URL(
          "../workers/planilha.worker.js",
          import.meta.url
        ),
        { type: "module" }
      );

    } catch (error) {
      reject(error);
      return;
    }

    let finalizado = false;

    function finalizar(erro, resultado) {
      if (finalizado) return;

      finalizado = true;

      worker.onmessage = null;
      worker.onerror = null;
      worker.onmessageerror = null;

      worker.terminate();

      if (erro) {
        reject(erro);
      } else {
        resolve(resultado);
      }
    }

    worker.onmessage = (evento) => {
      const mensagem = evento.data ?? {};

      if (
        mensagem.tipo === "PROCESSAMENTO_CONCLUIDO"
      ) {
        if (
          !mensagem.resultado ||
          typeof mensagem.resultado.sucesso !== "boolean"
        ) {
          finalizar(
            new Error("Resposta inválida do Web Worker.")
          );

          return;
        }

        finalizar(null, mensagem.resultado);

      } else if (
        mensagem.tipo === "ERRO_PROCESSAMENTO"
      ) {
        finalizar(
          new Error(
            mensagem.mensagem ||
              "Erro ao processar a planilha no Web Worker."
          )
        );
      }
    };

    worker.onerror = (evento) => {
      evento.preventDefault();

      finalizar(
        new Error(
          evento.message ||
            "Falha na execução do Web Worker."
        )
      );
    };

    worker.onmessageerror = () => {
      finalizar(
        new Error(
          "Não foi possível receber os dados do Web Worker."
        )
      );
    };

    try {
      worker.postMessage(
        {
          tipo: "PROCESSAR_PLANILHA",
          buffer
        },
        [buffer]
      );

    } catch (error) {
      finalizar(error);
    }
  });
}

// ============================================================================
// CONVERSÃO DOS REGISTROS PARA A API JAVA
// ============================================================================

function converterLinhaParaApi(linha, indice) {
  return {
    numeroLinha: linha.linhaPlanilha ?? indice + 2,

    codigoCliente: String(
      linha.codigo_cliente ?? ""
    ),

    nomeCliente: String(
      linha.nome_cliente ?? ""
    ),

    consultor: String(
      linha.consultor ?? ""
    ),

    segmento: String(
      linha.segmento ?? ""
    ),

    nivelCliente: String(
      linha.nivel_cliente ?? ""
    ),

    faturamentoAnual:
      typeof linha.faturamento_anual === "number"
        ? linha.faturamento_anual.toFixed(2)
        : String(linha.faturamento_anual ?? ""),

    servicosContratados: String(
      linha.servicos_contratados ?? ""
    ),

    dataContratacao: String(
      linha.data_contratacao ?? ""
    ),

    cidade: String(
      linha.cidade ?? ""
    ),

    uf: String(
      linha.uf ?? ""
    )
  };
}

// ============================================================================
// STORE DE UPLOAD
// ============================================================================

export const useUploadStore = defineStore("upload", {

  // ==========================================================================
  // ESTADOS
  // ==========================================================================

  state: () => ({
    arquivo: null,

    dadosOriginais: [],
    dadosTratados: [],
    dadosValidados: [],
    dadosInvalidados: [],

    erros: [],
    detalhesErros: [],
    tiposErros: {},

    statusValidacao: "Aguardando o arquivo",

    carregando: false,

    enviando: false,
    enviado: false,

    resultadoServidor: null,
    erroEnvio: ""
  }),

  // ==========================================================================
  // GETTERS
  // ==========================================================================

  getters: {
    totalClientes: (state) =>
      state.dadosTratados.length,

    totalErros: (state) =>
      state.erros.length,

    clientesNivelA: (state) =>
      state.dadosTratados.filter(
        (cliente) => cliente.nivel_cliente === "A"
      ).length,

    temDados: (state) =>
      state.dadosTratados.length > 0,

    totalValidados: (state) =>
      state.dadosValidados.length,

    totalInvalidados: (state) =>
      state.dadosInvalidados.length,

    nomeArquivo: (state) =>
      state.arquivo?.name ||
      "Nenhum arquivo selecionado",

    percentualValido: (state) =>
      state.dadosTratados.length === 0
        ? 0
        : Math.round(
            (
              state.dadosValidados.length /
              state.dadosTratados.length
            ) * 100
          ),

    podeEnviar: (state) =>
      !state.carregando &&
      !state.enviando &&
      !state.enviado &&
      state.arquivo !== null &&
      state.dadosValidados.length > 0
  },

  // ==========================================================================
  // ACTIONS
  // ==========================================================================

  actions: {

    // ========================================================================
    // LIMPEZA DOS RESULTADOS
    // ========================================================================

    limparResultados() {
      this.dadosOriginais = [];
      this.dadosTratados = [];
      this.dadosValidados = [];
      this.dadosInvalidados = [];

      this.erros = [];
      this.detalhesErros = [];
      this.tiposErros = {};

      this.enviado = false;
      this.resultadoServidor = null;
      this.erroEnvio = "";
    },

    // ========================================================================
    // SELEÇÃO DO ARQUIVO
    // ========================================================================

    selecionarArquivo(arquivo) {
      if (this.carregando || this.enviando) return;

      this.arquivo = arquivo;

      this.limparResultados();

      this.statusValidacao = arquivo
        ? "Arquivo selecionado"
        : "Aguardando o arquivo";
    },

    // ========================================================================
    // VALIDAÇÃO INICIAL DO ARQUIVO
    // ========================================================================

    validarArquivo() {
      this.erros = [];
      this.detalhesErros = [];
      this.tiposErros = {};

      if (!this.arquivo) {
        this.erros = [
          "Selecione um arquivo."
        ];

        this.statusValidacao =
          "Nenhum arquivo selecionado.";

        return false;
      }

      // Limite de 50 MB.
      if (this.arquivo.size > 50 * 1024 * 1024) {
        this.erros = [
          "O arquivo ultrapassa o limite permitido de 50 MB."
        ];

        this.statusValidacao =
          "Arquivo muito grande.";

        return false;
      }

      const nome = this.arquivo.name.toLowerCase();

      // Formatos permitidos.
      if (
        ![".xlsx", ".xls", ".csv"].some(
          (ext) => nome.endsWith(ext)
        )
      ) {
        this.erros = [
          "Formato de arquivo não permitido."
        ];

        this.statusValidacao =
          "Formato de arquivo inválido.";

        return false;
      }

      return true;
    },

    // ========================================================================
    // PROCESSAMENTO DA PLANILHA
    // ========================================================================

    async processarPlanilha() {
      if (this.carregando || this.enviando) {
        return false;
      }

      if (!this.validarArquivo()) {
        return false;
      }

      const arquivoAtual = this.arquivo;

      this.carregando = true;

      this.limparResultados();

      this.statusValidacao =
        "Verificando arquivo";

      try {
        // Verifica a estrutura real do arquivo.
        const verificacao =
          await validarEstruturaArquivo(
            arquivoAtual
          );

        if (!verificacao.valido) {
          this.erros = [
            verificacao.mensagem
          ];

          this.statusValidacao =
            "Estrutura do arquivo inválida.";

          return false;
        }

        this.statusValidacao =
          "Processando arquivo";

        // Envia o buffer para o Web Worker.
        const buffer =
          await arquivoAtual.arrayBuffer();

        const resultado =
          await executarWorker(buffer);

        if (!resultado.sucesso) {
          this.erros = [
            resultado.mensagem ||
              "Não foi possível processar a planilha."
          ];

          this.statusValidacao =
            resultado.statusValidacao ||
            "Falha ao processar o arquivo.";

          return false;
        }

        // Atualiza os estados com os resultados.
        this.dadosOriginais =
          resultado.dadosOriginais ?? [];

        this.dadosTratados =
          resultado.dadosTratados ?? [];

        this.dadosValidados =
          resultado.dadosValidados ?? [];

        this.dadosInvalidados =
          resultado.dadosInvalidados ?? [];

        this.erros =
          resultado.erros ?? [];

        this.detalhesErros =
          resultado.detalhesErros ?? [];

        this.tiposErros =
          resultado.tiposErros ?? {};

        this.statusValidacao =
          resultado.statusValidacao ||
          "Validação concluída.";

        return true;

      } catch (error) {

        // Evita expor informações internas no console.
        if (import.meta.env.DEV) {
          console.warn(
            "[CTI Insights] Falha no processamento."
          );
        }

        this.erros = [
          "Não foi possível processar o arquivo selecionado."
        ];

        this.statusValidacao =
          "Falha ao processar o arquivo.";

        return false;

      } finally {
        this.carregando = false;
      }
    },

    // ========================================================================
    // ENVIO DOS REGISTROS VALIDADOS PARA O BACKEND
    // ========================================================================

    async enviarValidadas() {
      if (!this.podeEnviar) {
        return false;
      }

      this.enviando = true;
      this.erroEnvio = "";
      this.resultadoServidor = null;

      try {
        const payload = {
          arquivoNome: this.arquivo.name,

          descartadas:
            this.dadosInvalidados.length,

          linhas:
            this.dadosValidados.map(
              converterLinhaParaApi
            )
        };

        // Java valida novamente e encaminha ao ETL Python.
        const { data } = await api.post(
          "/uploads/validadas",
          payload,
          {
            timeout: 360000
          }
        );

        // Confere o status e a consistência das contagens.
        if (
          data?.status !== "PROCESSADO" ||

          !Number.isSafeInteger(
            data.totalLinhas
          ) ||

          !Number.isSafeInteger(
            data.linhasValidas
          ) ||

          !Number.isSafeInteger(
            data.linhasInvalidas
          ) ||

          data.linhasValidas <= 0 ||

          data.linhasValidas >
            payload.linhas.length ||

          data.linhasInvalidas <
            payload.descartadas ||

          data.totalLinhas !==
            payload.linhas.length +
            payload.descartadas ||

          data.totalLinhas !==
            data.linhasValidas +
            data.linhasInvalidas
        ) {
          throw new Error(
            "Resposta inesperada do servidor."
          );
        }

        useDashboardStore().limpar();
        this.resultadoServidor = data;
        this.enviado = true;

        return true;

      } catch (error) {

        // Não registra payloads ou detalhes internos.
        if (import.meta.env.DEV) {
          console.warn(
            "[CTI Insights] Falha no envio."
          );
        }

        const status =
          error.response?.status;

        // Sessão expirada ou acesso negado.
        if (status === 401 || status === 403) {
          this.erroEnvio =
            "Sessão expirada ou acesso não autorizado. Entre novamente.";

        // Limite de tamanho excedido.
        } else if (status === 413) {
          this.erroEnvio =
            "O envio ultrapassou o limite permitido pelo servidor.";

        // Dados inválidos.
        } else if (status === 422 || status === 400) {
          this.erroEnvio =
            "O servidor rejeitou os dados. Confira a validação.";

        // Serviço ETL indisponível ou timeout.
        } else if (
          status === 502 ||
          status === 503 ||
          status === 504
        ) {
          this.erroEnvio =
            "Não foi possível confirmar o processamento. Confira o histórico antes de reenviar.";

        // Falha de conexão.
        } else if (!error.response) {
          this.erroEnvio =
            "Não foi possível confirmar o envio. Verifique a conexão e o servidor antes de tentar novamente.";

        // Demais erros.
        } else {
          this.erroEnvio =
            "Não foi possível concluir o envio ao servidor.";
        }

        return false;

      } finally {
        this.enviando = false;
      }
    }
  }
});