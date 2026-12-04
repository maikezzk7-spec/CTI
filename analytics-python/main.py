"""CTI Insights - Processamento principal do ETL.

O Spring Boot valida os registros e envia os dados ao Python.

O Python realiza:
- Criação do lote.
- Limpeza e padronização.
- Validação defensiva.
- Cálculo dos indicadores.
- Persistência no Azure PostgreSQL.
"""

from __future__ import annotations

import json
import logging

import pandas as pd

from analise import calcular
from limpeza import tratar


# ============================================================================
# CONFIGURAÇÃO
# ============================================================================

log = logging.getLogger("analytics")


# ============================================================================
# PROCESSAMENTO PRINCIPAL DO ETL
# ============================================================================

def processar_lote(
    engine,
    arquivo_nome: str,
    linhas: list[dict],
    recebidas: int,
    invalidas: int,
    com_aviso: int
) -> int:

    """Processa um lote e retorna seu identificador."""

    import banco

    # ========================================================================
    # VALIDAÇÃO INICIAL
    # ========================================================================

    if not isinstance(arquivo_nome, str):
        raise ValueError("Nome de arquivo inválido.")

    arquivo_nome = arquivo_nome.strip()

    if not arquivo_nome or len(arquivo_nome) > 255:
        raise ValueError("Nome de arquivo inválido.")

    if not isinstance(linhas, list) or not linhas:
        raise ValueError(
            "O backend não enviou linhas válidas."
        )

    if not all(
        isinstance(linha, dict)
        for linha in linhas
    ):
        raise ValueError(
            "Formato dos registros inválido."
        )

    contagens = (
        recebidas,
        invalidas,
        com_aviso
    )

    if any(
        type(valor) is not int or valor < 0
        for valor in contagens
    ):
        raise ValueError(
            "Contagens de registros inválidas."
        )

    if recebidas != len(linhas) + invalidas:
        raise ValueError(
            "Contagens de registros inconsistentes."
        )

    if com_aviso > len(linhas):
        raise ValueError(
            "Quantidade de avisos inválida."
        )

    # ========================================================================
    # CRIAÇÃO DO LOTE
    # ========================================================================

    lote_id = banco.criar_lote(
        engine,
        arquivo_nome,
        recebidas,
        invalidas,
        len(linhas),
        com_aviso
    )

    try:

        # ====================================================================
        # LIMPEZA E PADRONIZAÇÃO
        # ====================================================================

        bruto = pd.DataFrame(
            linhas
        ).astype(object)

        resultado = tratar(bruto)

        total_tratado = len(resultado.tratado)

        total_rejeitado = len(resultado.rejeitadas)

        # Garante que nenhum registro desapareceu durante o ETL.
        if total_tratado + total_rejeitado != len(linhas):

            raise RuntimeError(
                "Inconsistência no processamento dos registros."
            )

        if total_tratado == 0:

            raise ValueError(
                "Nenhum registro válido após a transformação."
            )

        # ====================================================================
        # CÁLCULO DOS INDICADORES
        # ====================================================================

        payload = calcular(
            resultado,
            recebidas
        )

        # Valida a serialização antes de gravar no PostgreSQL.
        json.dumps(
            payload,
            ensure_ascii=False,
            allow_nan=False
        )

        # ====================================================================
        # PERSISTÊNCIA NO POSTGRESQL
        # ====================================================================

        banco.gravar_resultado(
            engine,
            lote_id,
            resultado.tratado,
            payload,
            total_rejeitado
        )

        log.info(
            "Lote %s processado. Tratados: %s. Rejeitados: %s.",
            lote_id,
            total_tratado,
            total_rejeitado
        )

        return lote_id

    except Exception as erro:

        # Não registra dados pessoais, credenciais ou SQL.
        log.error(
            "Falha no lote %s. Tipo: %s.",
            lote_id,
            type(erro).__name__
        )

        try:

            # Registra somente uma mensagem segura no banco.
            banco.marcar_erro(
                engine,
                lote_id,
                "Não foi possível concluir o processamento ETL."
            )

        except Exception as erro_status:

            # Uma falha ao atualizar o status não deve ocultar
            # o erro original do processamento.
            log.error(
                "Falha ao atualizar o status do lote %s. Tipo: %s.",
                lote_id,
                type(erro_status).__name__
            )

        # A API devolve uma mensagem genérica ao cliente.
        raise RuntimeError(
            "Falha no processamento ETL."
        ) from None