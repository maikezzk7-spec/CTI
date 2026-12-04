
"""CTI Insights - Persistência dos dados no Azure PostgreSQL."""

from __future__ import annotations

import json
import logging

from datetime import datetime, timezone
from decimal import Decimal, ROUND_HALF_UP

import pandas as pd

from sqlalchemy import create_engine, text
from sqlalchemy.engine import Engine

from config import database_url


# ============================================================================
# CONFIGURAÇÃO
# ============================================================================

log = logging.getLogger("analytics")


# ============================================================================
# CONEXÃO COM O POSTGRESQL
# ============================================================================

def criar_engine() -> Engine:

    return create_engine(
        database_url(),
        pool_pre_ping=True,
        connect_args={"connect_timeout": 10},
        hide_parameters=True
    )


def agora_utc() -> datetime:

    """Retorna a data e hora atual em UTC, sem informação de fuso."""

    return datetime.now(timezone.utc).replace(tzinfo=None)


# ============================================================================
# CRIAÇÃO DO LOTE DE IMPORTAÇÃO
# ============================================================================

def criar_lote(
    engine: Engine,
    arquivo_nome: str,
    recebidas: int,
    invalidas: int,
    validas: int,
    com_aviso: int
) -> int:

    """Registra o início do processamento ETL."""

    if (
        not isinstance(arquivo_nome, str)
        or not arquivo_nome.strip()
        or len(arquivo_nome) > 255
    ):
        raise ValueError("Nome de arquivo inválido.")

    contagens = (
        recebidas,
        invalidas,
        validas,
        com_aviso
    )

    if any(
        type(valor) is not int or valor < 0
        for valor in contagens
    ):
        raise ValueError("Contagens inválidas.")

    if recebidas != validas + invalidas:
        raise ValueError("Contagens inconsistentes.")

    if validas == 0 or com_aviso > validas:
        raise ValueError("Quantidade de registros inválida.")

    with engine.begin() as conn:

        lote_id = conn.execute(
            text("""
                INSERT INTO public.upload_lote (
                    arquivo_nome,
                    enviado_em,
                    status,
                    total_linhas,
                    linhas_validas,
                    linhas_invalidas,
                    linhas_com_aviso,
                    mensagem
                )
                VALUES (
                    :arquivo,
                    :enviado,
                    'PROCESSANDO',
                    :total,
                    :validas,
                    :invalidas,
                    :avisos,
                    'ETL em andamento...'
                )
                RETURNING id
            """),
            {
                "arquivo": arquivo_nome.strip(),
                "enviado": agora_utc(),
                "total": recebidas,
                "validas": validas,
                "invalidas": invalidas,
                "avisos": com_aviso
            }
        ).scalar_one()

    return lote_id


# ============================================================================
# REGISTRO DE ERROS
# ============================================================================

def marcar_erro(
    engine: Engine,
    lote_id: int,
    mensagem: str
) -> None:

    """Registra uma falha sem expor informações sensíveis."""

    with engine.begin() as conn:

        conn.execute(
            text("""
                UPDATE public.upload_lote
                SET
                    status = 'ERRO',
                    mensagem = :mensagem
                WHERE id = :id
                  AND status = 'PROCESSANDO'
            """),
            {
                "id": lote_id,
                "mensagem": str(mensagem)[:480]
            }
        )


# ============================================================================
# VALIDAÇÃO DOS CAMPOS
# ============================================================================

def texto_obrigatorio(
    valor,
    limite: int
) -> str:

    if not isinstance(valor, str):
        raise ValueError("Campo obrigatório inválido.")

    valor = valor.strip()

    if not valor or len(valor) > limite:
        raise ValueError("Campo fora do limite permitido.")

    return valor


def texto_opcional(
    valor,
    limite: int
) -> str | None:

    if valor is None or pd.isna(valor):
        return None

    if not isinstance(valor, str):
        raise ValueError("Campo opcional inválido.")

    valor = valor.strip()

    if not valor:
        return None

    if len(valor) > limite:
        raise ValueError("Campo opcional excede o limite.")

    return valor


# ============================================================================
# PERSISTÊNCIA DOS RESULTADOS
# ============================================================================

def gravar_resultado(
    engine: Engine,
    lote_id: int,
    tratado: pd.DataFrame,
    payload: dict,
    rejeitadas_etl: int
) -> None:

    """
    Persiste os clientes importados e os indicadores estatísticos.

    Todas as operações são realizadas em uma única transação.
    Caso ocorra uma falha, nenhuma gravação parcial é confirmada.
    """

    # ========================================================================
    # VALIDAÇÃO DO RESULTADO ETL
    # ========================================================================

    if rejeitadas_etl != 0 or tratado.empty:

        raise ValueError(
            "Divergência entre a validação Java e o ETL."
        )

    qualidade = payload.get("qualidade", {})
    resumo = payload.get("resumo", {})

    total_tratado = len(tratado)

    if (
        qualidade.get("linhasValidas") != total_tratado
        or resumo.get("totalClientes") != total_tratado
    ):
        raise ValueError(
            "Indicadores incompatíveis com os registros tratados."
        )

    resultado_json = json.dumps(
        payload,
        ensure_ascii=False,
        allow_nan=False
    )

    registros = []
    codigos = set()

    # ========================================================================
    # PREPARAÇÃO DOS REGISTROS
    # ========================================================================

    for r in tratado.itertuples(index=False):

        codigo = texto_obrigatorio(
            r.codigo_cliente,
            60
        )

        nome = texto_obrigatorio(
            r.nome_cliente,
            255
        )

        consultor = texto_obrigatorio(
            r.consultor,
            120
        )

        segmento = texto_obrigatorio(
            r.segmento,
            80
        )

        nivel = texto_obrigatorio(
            r.nivel_cliente,
            1
        )

        if nivel not in "ABCDEFGHIJKLMNOPQRSTUVWXYZ":
            raise ValueError("Nível de cliente inválido.")

        if codigo in codigos:
            raise ValueError("Código de cliente duplicado.")

        codigos.add(codigo)

        # Validação do faturamento.
        faturamento = Decimal(
            str(r.faturamento_anual)
        )

        if not faturamento.is_finite():
            raise ValueError("Faturamento inválido.")

        faturamento = faturamento.quantize(
            Decimal("0.01"),
            rounding=ROUND_HALF_UP
        )

        if not (
            Decimal("0")
            <= faturamento
            < Decimal("1000000000000")
        ):
            raise ValueError("Faturamento fora do limite.")

        # Serviços contratados.
        if not isinstance(r.servicos, (list, tuple)):
            raise ValueError("Formato dos serviços inválido.")

        servicos = [
            texto_obrigatorio(servico, 120)
            for servico in r.servicos
        ]

        if not servicos:
            raise ValueError("Nenhum serviço contratado.")

        servicos_texto = "; ".join(servicos)

        # Data da contratação.
        data_contratacao = pd.Timestamp(
            r.data_contratacao
        )

        if pd.isna(data_contratacao):
            raise ValueError("Data de contratação inválida.")

        if data_contratacao.year < 1990:
            raise ValueError("Ano de contratação inválido.")

        cidade = texto_opcional(
            r.cidade,
            120
        )

        uf = texto_opcional(
            r.uf,
            2
        )

        if uf is not None:

            uf = uf.upper()

            if (
                len(uf) != 2
                or not uf.isascii()
                or not uf.isalpha()
            ):
                raise ValueError("UF inválida.")

        registros.append({
            "lote": lote_id,
            "codigo": codigo,
            "nome": nome,
            "consultor": consultor,
            "segmento": segmento,
            "nivel": nivel,
            "faturamento": faturamento,
            "servicos": servicos_texto,
            "data": data_contratacao.date(),
            "cidade": cidade,
            "uf": uf,
            "criado": agora_utc()
        })

    # ========================================================================
    # TRANSAÇÃO POSTGRESQL
    # ========================================================================

    with engine.begin() as conn:

        # Bloqueia o lote durante a gravação.
        lote = conn.execute(
            text("""
                SELECT
                    status,
                    total_linhas,
                    linhas_validas,
                    linhas_invalidas,
                    linhas_com_aviso
                FROM public.upload_lote
                WHERE id = :id
                FOR UPDATE
            """),
            {
                "id": lote_id
            }
        ).mappings().one()

        # Confere as contagens antes da persistência.
        if (
            lote["status"] != "PROCESSANDO"
            or lote["linhas_validas"] != total_tratado
            or lote["total_linhas"]
                != total_tratado + lote["linhas_invalidas"]
            or qualidade.get("linhasRecebidas")
                != lote["total_linhas"]
            or qualidade.get("linhasInvalidas")
                != lote["linhas_invalidas"]
            or not (
                0 <= lote["linhas_com_aviso"] <= total_tratado
            )
        ):
            raise ValueError(
                "Contagens do lote inconsistentes."
            )

        # Impede a duplicação de resultados no mesmo lote.
        existentes = conn.execute(
            text("""
                SELECT COUNT(*)
                FROM public.cliente_importado
                WHERE lote_id = :id
            """),
            {
                "id": lote_id
            }
        ).scalar_one()

        if existentes != 0:
            raise ValueError(
                "O lote já possui clientes persistidos."
            )

        # ====================================================================
        # GRAVAÇÃO DOS CLIENTES IMPORTADOS
        # ====================================================================

        conn.execute(
            text("""
                INSERT INTO public.cliente_importado (
                    lote_id,
                    codigo_cti,
                    nome,
                    consultor,
                    segmento,
                    nivel,
                    faturamento_anual,
                    servicos_contratados,
                    data_contratacao,
                    cidade,
                    uf,
                    criado_em
                )
                VALUES (
                    :lote,
                    :codigo,
                    :nome,
                    :consultor,
                    :segmento,
                    :nivel,
                    :faturamento,
                    :servicos,
                    :data,
                    :cidade,
                    :uf,
                    :criado
                )
            """),
            registros
        )

        # Confere a quantidade efetivamente persistida.
        total_persistido = conn.execute(
            text("""
                SELECT COUNT(*)
                FROM public.cliente_importado
                WHERE lote_id = :id
            """),
            {
                "id": lote_id
            }
        ).scalar_one()

        if total_persistido != total_tratado:
            raise RuntimeError(
                "Quantidade de clientes persistidos inconsistente."
            )

        # ====================================================================
        # GRAVAÇÃO DOS INDICADORES ESTATÍSTICOS
        # ====================================================================

        conn.execute(
            text("""
                INSERT INTO public.estatistica_lote (
                    lote_id,
                    gerado_em,
                    resultado
                )
                VALUES (
                    :lote,
                    :gerado,
                    :resultado
                )
            """),
            {
                "lote": lote_id,
                "gerado": agora_utc(),
                "resultado": resultado_json
            }
        )

        # ====================================================================
        # FINALIZAÇÃO DO LOTE
        # ====================================================================

        atualizacao = conn.execute(
            text("""
                UPDATE public.upload_lote
                SET
                    status = 'PROCESSADO',
                    mensagem = :mensagem
                WHERE id = :id
                  AND status = 'PROCESSANDO'
            """),
            {
                "id": lote_id,
                "mensagem": (
                    f"ETL concluído: "
                    f"{total_tratado} clientes tratados."
                )
            }
        )

        if atualizacao.rowcount != 1:
            raise RuntimeError(
                "Não foi possível finalizar o lote."
            )

    log.info(
        "Lote %s gravado com sucesso. Clientes: %s.",
        lote_id,
        total_tratado
    )