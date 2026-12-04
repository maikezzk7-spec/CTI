import * as XLSX from "xlsx";

// ============================================================================
// CONFIGURAÇÕES E REGRAS DE VALIDAÇÃO
// ============================================================================

const MAX_LINHAS = 5000;

const LIMITES = {
  codigo_cliente: 60,
  nome_cliente: 255,
  consultor: 120,
  segmento: 80,
  nivel_cliente: 20,
  servicos_contratados: 400,
  cidade: 120,
  uf: 10
};

const OBRIGATORIAS = [
  "codigo_cliente",
  "nome_cliente",
  "consultor",
  "segmento",
  "nivel_cliente",
  "faturamento_anual",
  "servicos_contratados",
  "data_contratacao"
];

const SEGMENTOS = new Map(
  Object.entries({
    ind: "Indústria",
    industria: "Indústria",
    industrial: "Indústria",
    com: "Comércio",
    comercio: "Comércio",
    serv: "Serviços",
    servico: "Serviços",
    servicos: "Serviços",
    saude: "Saúde",
    edu: "Educação",
    educacao: "Educação",
    tec: "Tecnologia",
    ti: "Tecnologia",
    tecnologia: "Tecnologia"
  })
);

// ============================================================================
// FUNÇÕES AUXILIARES
// ============================================================================

// Converte valores para texto sem espaços extras.
function texto(valor) {
  return valor === null || valor === undefined
    ? ""
    : String(valor).trim();
}

// Simplifica textos para comparação.
function simples(s) {
  return s
    .normalize("NFKD")
    .replace(/\p{M}/gu, "")
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, " ")
    .trim();
}

// Converte faturamentos em formatos numéricos e monetários.
// Valores inválidos permanecem como texto para a validação.
function converterFaturamento(valorOriginal) {
  if (valorOriginal == null) return "";

  if (typeof valorOriginal === "number") {
    return valorOriginal;
  }

  if (typeof valorOriginal !== "string") {
    return valorOriginal;
  }

  const original = valorOriginal.trim();

  if (!original) return "";

  let t = original.replace(/^R\$\s*/, "");

  // Formato brasileiro.
  if (/^-?\d{1,3}(?:\.\d{3})+(?:,\d+)?$/.test(t)) {
    t = t.replace(/\./g, "").replace(",", ".");

  // Formato internacional.
  } else if (
    /^-?\d{1,3}(?:,\d{3})+(?:\.\d+)?$/.test(t) &&
    (
      t.includes(".") ||
      (t.match(/,/g) || []).length > 1
    )
  ) {
    t = t.replace(/,/g, "");

  // Formato inteiro ou decimal simples.
  } else if (/^-?\d+(?:[.,]\d+)?$/.test(t)) {
    t = t.replace(",", ".");

  } else {
    return original;
  }

  const n = Number(t);

  return Number.isFinite(n) ? n : original;
}

// Normaliza datas brasileiras e ISO para DD/MM/AAAA.
function normalizarData(s) {
  let m = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(s);

  if (m) {
    return `${m[1].padStart(2, "0")}/${m[2].padStart(2, "0")}/${m[3]}`;
  }

  m = /^(\d{4})-(\d{2})-(\d{2})$/.exec(s);

  return m
    ? `${m[3]}/${m[2]}/${m[1]}`
    : s;
}

// ============================================================================
// TRATAMENTO DOS REGISTROS
// ============================================================================

function tratarLinha(linha) {
  const dados = { ...linha };

  dados.codigo_cliente = texto(
    dados.codigo_cliente
  ).toUpperCase();

  dados.nome_cliente = texto(dados.nome_cliente);
  dados.consultor = texto(dados.consultor);

  // Níveis de clientes permitidos: A até Z.
  dados.nivel_cliente = texto(
    dados.nivel_cliente
  ).toUpperCase();

  // Cidade e UF são opcionais.
  dados.cidade = texto(dados.cidade);
  dados.uf = texto(dados.uf).toUpperCase();

  dados.servicos_contratados = texto(
    dados.servicos_contratados
  );

  // Padronização dos segmentos.
  const segmentoOriginal = texto(dados.segmento);

  dados.segmento =
    SEGMENTOS.get(simples(segmentoOriginal)) ??
    segmentoOriginal;

  // Conversão dinâmica do faturamento anual.
  dados.faturamento_anual = converterFaturamento(
    dados.faturamento_anual
  );

  // Normaliza datas para DD/MM/AAAA.
  const data = dados.data_contratacao;

  if (
    data instanceof Date &&
    !Number.isNaN(data.getTime())
  ) {
    const dia = String(data.getDate()).padStart(2, "0");
    const mes = String(data.getMonth() + 1).padStart(2, "0");
    const ano = data.getFullYear();

    dados.data_contratacao = `${dia}/${mes}/${ano}`;

  } else if (
    typeof data === "number" &&
    Number.isFinite(data)
  ) {
    const dataExcel = XLSX.SSF.parse_date_code(data);

    if (dataExcel) {
      const dia = String(dataExcel.d).padStart(2, "0");
      const mes = String(dataExcel.m).padStart(2, "0");
      const ano = dataExcel.y;

      dados.data_contratacao = `${dia}/${mes}/${ano}`;
    }

  } else {
    dados.data_contratacao = normalizarData(
      texto(data)
    );
  }

  return dados;
}

// ============================================================================
// VALIDAÇÃO DOS REGISTROS
// ============================================================================

function validarDados(dadosTratados) {
  const dadosValidados = [];
  const dadosInvalidados = [];
  const erros = [];
  const detalhesErros = [];
  const tiposErros = {};

  const codigos = new Set();

  // Apenas os oito primeiros campos são obrigatórios.
  // Cidade e UF são opcionais.
  const camposObrigatorios = [
    ["codigo_cliente", "Código do cliente"],
    ["nome_cliente", "Nome do cliente"],
    ["consultor", "Consultor"],
    ["segmento", "Segmento"],
    ["nivel_cliente", "Nível do cliente"],
    ["faturamento_anual", "Faturamento anual"],
    ["servicos_contratados", "Serviços contratados"],
    ["data_contratacao", "Data de contratação"]
  ];

  dadosTratados.forEach((linha, index) => {
    const numeroLinha = linha.linhaPlanilha ?? index + 2;

    const errosLinha = [];
    const detalhesLinha = [];

    function registrarErro(campo, tipo, descricao) {
      const detalhe = {
        linha: numeroLinha,
        campo,
        tipo,
        descricao
      };

      errosLinha.push(descricao);
      detalhesLinha.push(detalhe);
      detalhesErros.push(detalhe);

      erros.push(
        `Linha ${numeroLinha} — ${campo}: ${descricao}`
      );

      tiposErros[tipo] =
        (tiposErros[tipo] || 0) + 1;
    }

    // ========================================================================
    // 1. CAMPOS OBRIGATÓRIOS
    // ========================================================================

    camposObrigatorios.forEach(([campo, nomeCampo]) => {
      const valor = linha[campo];

      if (
        valor === null ||
        valor === undefined ||
        String(valor).trim() === ""
      ) {
        registrarErro(
          nomeCampo,
          "Campo obrigatório",
          `${nomeCampo} não foi preenchido.`
        );
      }
    });

    // ========================================================================
    // 2. LIMITES DE CARACTERES
    // ========================================================================

    for (const [campo, max] of Object.entries(LIMITES)) {
      if (texto(linha[campo]).length > max) {
        registrarErro(
          campo,
          "Tamanho excedido",
          `Limite de ${max} caracteres.`
        );
      }
    }

    // ========================================================================
    // 3. FORMATO DO CÓDIGO DO CLIENTE
    // ========================================================================

    if (
      linha.codigo_cliente &&
      !/^[A-Za-z0-9_-]{1,60}$/.test(linha.codigo_cliente)
    ) {
      registrarErro(
        "Código do cliente",
        "Código inválido",
        "Use letras ASCII, números, - ou _."
      );
    }

    // ========================================================================
    // 4. SEGMENTO
    // ========================================================================

    if (
      linha.segmento &&
      !SEGMENTOS.has(simples(linha.segmento))
    ) {
      registrarErro(
        "Segmento",
        "Segmento inválido",
        "Segmento não reconhecido."
      );
    }

    // ========================================================================
    // 5. SERVIÇOS CONTRATADOS
    // ========================================================================

    if (linha.servicos_contratados) {
      const servicos = linha.servicos_contratados
        .split(";")
        .map(s => s.trim())
        .filter(Boolean);

      if (
        !servicos.length ||
        servicos.some(s => s.length > 120)
      ) {
        registrarErro(
          "Serviços contratados",
          "Serviço inválido",
          "Informe serviços de até 120 caracteres cada."
        );
      }
    }

    // ========================================================================
    // 6. NÍVEIS A ATÉ Z
    // ========================================================================

    if (
      linha.nivel_cliente &&
      !/^[A-Z]$/.test(linha.nivel_cliente)
    ) {
      registrarErro(
        "Nível do cliente",
        "Nível inválido",
        "O nível deve ser uma letra de A até Z."
      );
    }

    // ========================================================================
    // 7. CÓDIGOS DUPLICADOS
    // ========================================================================

    const codigo = String(
      linha.codigo_cliente || ""
    )
      .trim()
      .toUpperCase();

    if (codigo) {
      if (codigos.has(codigo)) {
        registrarErro(
          "Código do cliente",
          "Código duplicado",
          `O código ${codigo} já apareceu em outro registro.`
        );
      } else {
        codigos.add(codigo);
      }
    }

    // ========================================================================
    // 8. FATURAMENTO ANUAL
    // ========================================================================

    const faturamento = linha.faturamento_anual;

    if (
      faturamento !== "" &&
      faturamento !== null &&
      faturamento !== undefined
    ) {
      if (
        typeof faturamento !== "number" ||
        !Number.isFinite(faturamento)
      ) {
        registrarErro(
          "Faturamento anual",
          "Faturamento inválido",
          "O faturamento deve ser um número válido."
        );

      } else if (
        faturamento >= 1e12 ||
        Number(faturamento.toFixed(2)) >= 1e12
      ) {
        registrarErro(
          "Faturamento anual",
          "Faturamento inválido",
          "Valor acima do permitido."
        );

      } else if (faturamento < 0) {
        registrarErro(
          "Faturamento anual",
          "Faturamento inválido",
          "O faturamento não pode ser negativo."
        );
      }
    }

    // ========================================================================
    // 9. DATA DE CONTRATAÇÃO
    // ========================================================================

    const data = String(
      linha.data_contratacao || ""
    ).trim();

    if (data) {
      const correspondencia = data.match(
        /^(\d{2})\/(\d{2})\/(\d{4})$/
      );

      if (correspondencia) {
        const dia = Number(correspondencia[1]);
        const mes = Number(correspondencia[2]);
        const ano = Number(correspondencia[3]);

        const dataTeste = new Date(
          ano,
          mes - 1,
          dia
        );

        const dataValida =
          ano >= 1990 &&
          dataTeste.getFullYear() === ano &&
          dataTeste.getMonth() === mes - 1 &&
          dataTeste.getDate() === dia;

        if (!dataValida) {
          registrarErro(
            "Data de contratação",
            "Data inválida",
            "A data informada não existe no calendário."
          );
        }

      } else {
        registrarErro(
          "Data de contratação",
          "Data inválida",
          "Utilize o formato DD/MM/AAAA."
        );
      }
    }

    // ========================================================================
    // 10. UF OPCIONAL
    // ========================================================================

    if (
      linha.uf &&
      !/^[A-Z]{2}$/.test(linha.uf)
    ) {
      registrarErro(
        "UF",
        "UF inválida",
        "A UF deve conter duas letras."
      );
    }

    // ========================================================================
    // 11. SEPARAÇÃO DOS REGISTROS
    // ========================================================================

    if (errosLinha.length === 0) {
      dadosValidados.push(linha);

    } else {
      dadosInvalidados.push({
        ...linha,
        linhaPlanilha: numeroLinha,
        erros: errosLinha,
        detalhesErros: detalhesLinha
      });
    }
  });

  const statusValidacao =
    dadosInvalidados.length === 0
      ? "Validação concluída com sucesso."
      : "Arquivo possui inconsistências.";

  return {
    dadosValidados,
    dadosInvalidados,
    erros,
    detalhesErros,
    tiposErros,
    statusValidacao
  };
}

// ============================================================================
// PROCESSAMENTO DA PLANILHA
// ============================================================================

function processarPlanilha(buffer) {
  const workbook = XLSX.read(buffer, {
    type: "array",
    cellDates: true,
    WTF: true
  });

  if (workbook.SheetNames.length === 0) {
    return {
      sucesso: false,
      mensagem: "A planilha não possui abas para leitura.",
      statusValidacao: "Planilha sem abas para leitura."
    };
  }

  // Prioriza a aba upload_clientes.
  const nomeAba = workbook.SheetNames.includes(
    "upload_clientes"
  )
    ? "upload_clientes"
    : workbook.SheetNames[0];

  const planilha = workbook.Sheets[nomeAba];

  const linhas = XLSX.utils.sheet_to_json(
    planilha,
    {
      defval: "",
      raw: true,
      blankrows: false
    }
  );

  // Verifica se existem registros.
  if (linhas.length === 0) {
    return {
      sucesso: false,
      mensagem: "A planilha não contém registros para validar.",
      statusValidacao: "Nenhum registro encontrado."
    };
  }

  // Limite sincronizado com Java e Python.
  if (linhas.length > MAX_LINHAS) {
    return {
      sucesso: false,
      mensagem: `Limite de ${MAX_LINHAS} registros excedido.`,
      statusValidacao: "Quantidade de registros excedida."
    };
  }

  // Verifica os cabeçalhos obrigatórios.
  const cabecalhos = Object.keys(linhas[0]);

  const faltantes = OBRIGATORIAS.filter(
    c => !cabecalhos.includes(c)
  );

  if (faltantes.length) {
    return {
      sucesso: false,
      mensagem: `Colunas obrigatórias ausentes: ${faltantes.join(", ")}`,
      statusValidacao: "Cabeçalhos inválidos."
    };
  }

  // Preserva a numeração original das linhas da planilha.
  const dadosOriginais = linhas.map((linha, i) => ({
    ...linha,
    linhaPlanilha: Number.isInteger(linha.__rowNum__)
      ? linha.__rowNum__ + 1
      : i + 2
  }));

  const dadosTratados = dadosOriginais.map(tratarLinha);

  const resultadoValidacao = validarDados(
    dadosTratados
  );

  return {
    sucesso: true,
    dadosOriginais,
    dadosTratados,
    ...resultadoValidacao
  };
}

// ============================================================================
// COMUNICAÇÃO COM VUE/PINIA
// ============================================================================

self.onmessage = (evento) => {
  const { tipo, buffer } = evento.data ?? {};

  if (tipo === "TESTAR_WORKER") {
    self.postMessage({
      tipo: "WORKER_PRONTO",
      mensagem: "Web Worker funcionando corretamente!"
    });

    return;
  }

  if (tipo !== "PROCESSAR_PLANILHA") {
    return;
  }

  try {
    if (!(buffer instanceof ArrayBuffer)) {
      throw new Error(
        "O conteúdo enviado para processamento é inválido."
      );
    }

    const resultado = processarPlanilha(buffer);

    self.postMessage({
      tipo: "PROCESSAMENTO_CONCLUIDO",
      resultado
    });

  } catch (error) {
    self.postMessage({
      tipo: "ERRO_PROCESSAMENTO",
      mensagem:
        error instanceof Error
          ? error.message
          : "Erro desconhecido ao processar a planilha."
    });
  }
};