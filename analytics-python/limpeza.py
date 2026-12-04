"""Transformação: limpeza, padronização e conversão de tipos.

CTI Insights - Processamento ETL.
"""

from __future__ import annotations

import math
import re
import string
import unicodedata
from decimal import Decimal, ROUND_HALF_UP

from dataclasses import dataclass, field
from datetime import date, datetime

import pandas as pd


# ============================================================================
# CONFIGURAÇÕES E REGRAS DE VALIDAÇÃO
# ============================================================================

COLUNAS = [
    "codigo_cliente",
    "nome_cliente",
    "consultor",
    "segmento",
    "nivel_cliente",
    "faturamento_anual",
    "servicos_contratados",
    "data_contratacao",
    "cidade",
    "uf",
]

OBRIGATORIAS = COLUNAS[:8]

LIMITE_FATURAMENTO = 1_000_000_000_000
ANO_MINIMO = 1990

RE_CODIGO = re.compile(r"^[A-Za-z0-9_-]{1,60}$")
RE_UF = re.compile(r"^[A-Za-z]{2}$")

SEGMENTOS = {
    "ind": "Indústria",
    "industria": "Indústria",
    "industrial": "Indústria",
    "com": "Comércio",
    "comercio": "Comércio",
    "serv": "Serviços",
    "servico": "Serviços",
    "servicos": "Serviços",
    "saude": "Saúde",
    "edu": "Educação",
    "educacao": "Educação",
    "tec": "Tecnologia",
    "ti": "Tecnologia",
    "tecnologia": "Tecnologia",
}

SERVICOS = {
    "internet dedicada": "Internet Dedicada",
    "link empresarial": "Link Empresarial",
    "firewall": "Firewall",
    "backup": "Backup",
    "mpls": "MPLS",
    "cloud": "Cloud",
}

NIVEIS = set(string.ascii_uppercase)

PARTICULAS = {
    "de", "da", "do", "das", "dos", "e"
}


# ============================================================================
# FUNÇÕES AUXILIARES
# ============================================================================

def _simples(texto: str) -> str:
    """Remove acentos e caracteres especiais para comparação."""

    sem_acento = "".join(
        c
        for c in unicodedata.normalize("NFKD", str(texto))
        if not unicodedata.combining(c)
    )

    return re.sub(
        r"[^a-z0-9]+",
        " ",
        sem_acento.lower()
    ).strip()


def _vazio(v) -> bool:
    """Identifica valores ausentes."""

    if v is None:
        return True

    try:
        return bool(pd.isna(v))

    except (TypeError, ValueError):
        return False


def limpar_texto(v) -> str | None:
    """Remove espaços desnecessários e rejeita tipos inadequados."""

    if _vazio(v):
        return None

    if isinstance(v, (bool, dict, list, tuple, set)):
        return None

    texto = re.sub(
        r"\s+",
        " ",
        str(v)
    ).strip()

    return texto or None


def _aplicar(
    serie: pd.Series,
    funcao
) -> pd.Series:
    """Preserva None e dtype object, inclusive no pandas 3."""

    return pd.Series(
        [funcao(v) for v in serie],
        index=serie.index,
        dtype=object
    )


def titulo(texto: str | None) -> str | None:
    """Padroniza nomes, preservando partículas em minúsculo."""

    if texto is None:
        return None

    palavras = texto.lower().split(" ")

    return " ".join(
        p if i > 0 and p in PARTICULAS
        else p.capitalize()
        for i, p in enumerate(palavras)
    )


# ============================================================================
# PADRONIZAÇÃO DOS DADOS
# ============================================================================

def padronizar_segmento(
    texto: str | None
) -> tuple[str | None, bool]:

    if texto is None:
        return None, False

    chave = _simples(texto)

    if chave in SEGMENTOS:
        return SEGMENTOS[chave], True

    return titulo(texto), False


def padronizar_servicos(
    texto: str | None
) -> list[str]:

    if texto is None:
        return []

    vistos: list[str] = []

    for parte in texto.split(";"):

        parte = limpar_texto(parte)

        if not parte:
            continue

        nome = SERVICOS.get(
            _simples(parte)
        ) or titulo(parte)

        if nome not in vistos:
            vistos.append(nome)

    return vistos


# ============================================================================
# CONVERSÃO SEGURA DE NÚMEROS
# ============================================================================

def parse_numero(v) -> float | None:
    """Converte formatos brasileiros e internacionais válidos."""

    if _vazio(v) or isinstance(v, bool):
        return None

    if isinstance(v, (int, float)):

        try:
            numero = float(v)

            return numero if math.isfinite(numero) else None

        except (ValueError, TypeError, OverflowError):
            return None

    if not isinstance(v, str):
        return None

    texto = v.strip()

    # Remove o símbolo monetário somente do início.
    if texto.startswith("R$"):
        texto = texto[2:].strip()

    # Formato brasileiro agrupado:
    # 1.850.000,50 ou 1.850.000
    if re.fullmatch(
        r"-?\d{1,3}(?:\.\d{3})+(?:,\d+)?",
        texto
    ):
        texto = texto.replace(".", "").replace(",", ".")

    # Formato internacional agrupado:
    # 1,850,000.50 ou 1,850,000
    elif re.fullmatch(
        r"-?\d{1,3}(?:,\d{3})+(?:\.\d+)?",
        texto
    ) and ("." in texto or texto.count(",") > 1):

        texto = texto.replace(",", "")

    # Número simples, inteiro ou decimal.
    elif re.fullmatch(
        r"-?\d+(?:[.,]\d+)?",
        texto
    ):
        texto = texto.replace(",", ".")

    else:
        return None

    try:
        numero = float(texto)

        if not math.isfinite(numero):
            return None

        return numero

    except (ValueError, TypeError, OverflowError):
        return None


# ============================================================================
# CONVERSÃO SEGURA DE DATAS
# ============================================================================

def parse_data(v) -> date | None:
    """Aceita datas brasileiras e ISO, sem corrigir datas inválidas."""

    if _vazio(v):
        return None

    try:

        if isinstance(v, (datetime, pd.Timestamp)):
            resultado = v.date()

        elif isinstance(v, date):
            resultado = v

        else:
            texto = str(v).strip()

            if re.fullmatch(
                r"\d{4}-\d{2}-\d{2}",
                texto
            ):
                resultado = date.fromisoformat(texto)

            elif re.fullmatch(
                r"\d{1,2}/\d{1,2}/\d{4}",
                texto
            ):
                resultado = datetime.strptime(
                    texto,
                    "%d/%m/%Y"
                ).date()

            elif re.match(
                r"^\d{4}-\d{2}-\d{2}[T ]",
                texto
            ):
                resultado = datetime.fromisoformat(
                    texto
                ).date()

            else:
                return None

        if resultado.year < ANO_MINIMO:
            return None

        return resultado

    except (ValueError, TypeError, OverflowError):
        return None


# ============================================================================
# RESULTADO DA TRANSFORMAÇÃO
# ============================================================================

@dataclass
class ResultadoTransformacao:

    tratado: pd.DataFrame

    rejeitadas: pd.DataFrame

    padronizacoes: dict[str, int] = field(
        default_factory=dict
    )

    segmentos_originais: list[dict] = field(
        default_factory=list
    )

    avisos: list[str] = field(
        default_factory=list
    )


# ============================================================================
# PROCESSAMENTO PRINCIPAL
# ============================================================================

def tratar(bruto: pd.DataFrame) -> ResultadoTransformacao:
    """Limpa, padroniza e valida os registros recebidos."""

    df = bruto.copy().reset_index(drop=True)

    # Normaliza nomes de colunas camelCase para snake_case.
    df.columns = [
        re.sub(
            r"(?<!^)(?=[A-Z])",
            "_",
            str(c)
        ).lower()
        for c in df.columns
    ]

    if df.columns.duplicated().any():
        raise ValueError(
            "Existem colunas duplicadas após a normalização."
        )

    # Garante a existência das colunas esperadas.
    for coluna in COLUNAS:

        if coluna not in df.columns:
            df[coluna] = None

    # Preserva a numeração enviada pelo Java.
    if "linha" not in df.columns:

        if "numero_linha" in df.columns:
            df["linha"] = df["numero_linha"]

        else:
            df["linha"] = df.index + 2

    df = df[["linha"] + COLUNAS].astype(object)

    # Preenche somente números de linha ausentes.
    for i in df.index:

        if _vazio(df.at[i, "linha"]):
            df.at[i, "linha"] = i + 2

    brutos = {
        c: df[c].copy()
        for c in COLUNAS
    }

    # Limpeza inicial dos campos de texto.
    for coluna in COLUNAS:

        if coluna not in (
            "faturamento_anual",
            "data_contratacao"
        ):
            df[coluna] = _aplicar(
                df[coluna],
                limpar_texto
            )

    # Guarda os textos antes das padronizações para conferir limites e formatos.
    textos_limpos = df.copy()

    # Preserva o segmento original para os indicadores.
    df["segmento_original"] = df["segmento"]

    padrao = [
        padronizar_segmento(v)
        for v in df["segmento"]
    ]

    df["segmento"] = pd.Series(
        [p[0] for p in padrao],
        index=df.index,
        dtype=object
    )

    desconhecidos_idx = {
        i
        for i, (v, (_, ok)) in zip(
            df.index,
            zip(df["segmento_original"], padrao)
        )
        if v is not None and not ok
    }

    # Padronização dos campos.
    df["codigo_cliente"] = _aplicar(
        df["codigo_cliente"],
        lambda x: x.upper() if x else x
    )

    df["consultor"] = _aplicar(
        df["consultor"],
        titulo
    )

    df["nivel_cliente"] = _aplicar(
        df["nivel_cliente"],
        lambda x: x.upper() if x else x
    )

    # Preserva a UF original para identificar valores inválidos.
    uf_original = df["uf"].copy()

    df["uf"] = _aplicar(
        df["uf"],
        lambda x: x.upper()
        if x and RE_UF.fullmatch(x)
        else None
    )

    df["servicos"] = _aplicar(
        df["servicos_contratados"],
        padronizar_servicos
    )

    df["faturamento_anual"] = _aplicar(
        df["faturamento_anual"],
        parse_numero
    )

    df["data_contratacao"] = _aplicar(
        df["data_contratacao"],
        parse_data
    )

    # ========================================================================
    # VALIDAÇÃO DOS REGISTROS
    # ========================================================================

    motivos: list[list[str]] = [
        [] for _ in range(len(df))
    ]

    for i, row in df.iterrows():

        # Campos obrigatórios.
        for coluna in OBRIGATORIAS:

            vazio = (
                not row["servicos"]
                if coluna == "servicos_contratados"
                else _vazio(row[coluna])
            )

            if vazio:
                motivos[i].append(
                    f"{coluna}: vazio ou inválido"
                )

        # Limites de entrada alinhados ao Java e ao armazenamento.
        limites = {"codigo_cliente": 60, "nome_cliente": 255,
                   "consultor": 120, "segmento": 80, "nivel_cliente": 20,
                   "servicos_contratados": 400, "cidade": 120, "uf": 10}
        for campo, limite in limites.items():
            valor = textos_limpos.at[i, campo]
            if isinstance(valor, str) and len(valor) > limite:
                motivos[i].append(f"{campo}: excede {limite} caracteres")
        for campo in ("cidade", "uf"):
            original = brutos[campo].loc[i]
            if isinstance(original, (bool, dict, list, tuple, set)):
                motivos[i].append(f"{campo}: tipo inválido")
        if any(len(s) > 120 for s in row["servicos"]):
            motivos[i].append("servicos_contratados: serviço excede 120 caracteres")
        if isinstance(row["consultor"], str) and len(row["consultor"]) > 120:
            motivos[i].append("consultor: nome padronizado excede 120 caracteres")

        # Formato do código.
        codigo = row["codigo_cliente"]

        if not _vazio(codigo):

            if not RE_CODIGO.fullmatch(textos_limpos.at[i, "codigo_cliente"]) or not RE_CODIGO.fullmatch(codigo):
                motivos[i].append(
                    "codigo_cliente: formato inválido"
                )

        # Segmento reconhecido.
        if i in desconhecidos_idx:

            motivos[i].append(
                "segmento: não reconhecido"
            )

        # Níveis de A até Z.
        nivel = row["nivel_cliente"]

        if not _vazio(nivel) and nivel not in NIVEIS:

            motivos[i].append(
                "nivel_cliente: fora de A-Z"
            )

        # Faturamento.
        faturamento = row["faturamento_anual"]

        if not _vazio(faturamento):

            if faturamento < 0:
                motivos[i].append(
                    "faturamento_anual: negativo"
                )

            elif (faturamento >= LIMITE_FATURAMENTO or
                  Decimal(str(faturamento)).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP) >= LIMITE_FATURAMENTO):
                motivos[i].append(
                    "faturamento_anual: valor acima do permitido"
                )

        # UF opcional, mas válida quando informada.
        uf = uf_original.loc[i]

        if not _vazio(uf) and not RE_UF.fullmatch(uf):

            motivos[i].append(
                "uf: utilize duas letras"
            )

    # Identifica códigos duplicados.
    duplicado = (
        df["codigo_cliente"].notna()
        & df["codigo_cliente"].duplicated(keep="first")
    )

    for i in df.index[duplicado]:

        motivos[i].append(
            "codigo_cliente: duplicado"
        )

    # dtype bool explícito permite processar DataFrames vazios.
    recusada = pd.Series(
        [bool(m) for m in motivos],
        index=df.index,
        dtype=bool
    )

    rejeitadas = df.loc[
        recusada,
        ["linha", "codigo_cliente", "nome_cliente"]
    ].copy()

    rejeitadas["motivo"] = [
        " | ".join(motivos[i])
        for i in df.index[recusada]
    ]

    # ========================================================================
    # CONTAGEM DAS PADRONIZAÇÕES
    # ========================================================================

    def mudou(
        coluna: str,
        original: pd.Series
    ) -> int:

        pares = zip(original, df[coluna])

        return sum(
            1
            for a, b in pares
            if not _vazio(a)
            and str(a) != (
                "" if _vazio(b) else str(b)
            )
        )

    padronizacoes = {
        "segmento": mudou(
            "segmento",
            brutos["segmento"]
        ),
        "consultor": mudou(
            "consultor",
            brutos["consultor"]
        ),
        "nivel_cliente": mudou(
            "nivel_cliente",
            brutos["nivel_cliente"]
        ),
    }

    contagem = (
        df[~recusada][
            ["segmento_original", "segmento"]
        ]
        .dropna()
        .value_counts()
        .reset_index(name="ocorrencias")
    )

    segmentos_originais = [
        {
            "original": str(r.segmento_original),
            "padronizado": str(r.segmento),
            "ocorrencias": int(r.ocorrencias)
        }
        for r in contagem.sort_values(
            ["segmento", "ocorrencias"],
            ascending=[True, False]
        ).itertuples()
    ]

    avisos: list[str] = []

    # ========================================================================
    # PREPARAÇÃO DOS REGISTROS VÁLIDOS
    # ========================================================================

    tratado = df[~recusada].copy()

    tratado["faturamento_anual"] = tratado["faturamento_anual"].map(
        lambda v: float(Decimal(str(v)).quantize(Decimal("0.01"), rounding=ROUND_HALF_UP))
    ).astype(float)

    tratado["qtd_servicos"] = (
        tratado["servicos"].map(len).astype(int)
    )

    # Evita o limite de datas do datetime64[ns].
    tratado["data_contratacao"] = pd.to_datetime(
        tratado["data_contratacao"],
        errors="raise"
    )

    tratado["mes"] = (
        tratado["data_contratacao"]
        .dt.strftime("%Y-%m")
    )

    tratado = tratado.reset_index(drop=True)[[
        "linha",
        "codigo_cliente",
        "nome_cliente",
        "consultor",
        "segmento",
        "segmento_original",
        "nivel_cliente",
        "faturamento_anual",
        "servicos",
        "qtd_servicos",
        "data_contratacao",
        "mes",
        "cidade",
        "uf",
    ]]

    return ResultadoTransformacao(
        tratado=tratado,
        rejeitadas=rejeitadas.reset_index(drop=True),
        padronizacoes=padronizacoes,
        segmentos_originais=segmentos_originais,
        avisos=avisos
    )