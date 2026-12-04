# ============================================================================
# CTI Insights - API de processamento ETL
#
# Responsabilidades:
# - Receber os dados validados pelo Spring Boot.
# - Autenticar as requisições utilizando a chave ETL.
# - Validar os limites e as contagens dos registros.
# - Limpar, processar e calcular os indicadores.
# - Persistir os resultados no Azure PostgreSQL.
#
# Inicialização:
# python -m uvicorn api:app --host 127.0.0.1 --port 8000
# ============================================================================

import hmac
import logging
import os

from threading import Lock
from typing import Annotated, Any

import pandas as pd

from fastapi import Depends, FastAPI, Header, HTTPException, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from pydantic import BaseModel, Field, model_validator

# Carrega as variáveis de ambiente do arquivo .env.
import config

from analise import calcular
from limpeza import tratar
from main import processar_lote

# ============================================================================
# CONFIGURAÇÕES DA API
# ============================================================================

log = logging.getLogger("analytics")

app = FastAPI(
    title="CTI Insights — ETL em Python"
)

# Limite máximo de registros por processamento.
try:
    MAX_LINHAS = int(
        os.getenv("UPLOAD_MAX_LINHAS", "5000")
    )

    if MAX_LINHAS <= 0:
        raise ValueError

except ValueError:
    raise RuntimeError(
        "UPLOAD_MAX_LINHAS deve ser um inteiro positivo."
    ) from None

# Engine compartilhada para conexão com o PostgreSQL.
_engine = None

# Evita a criação simultânea de múltiplas engines.
_engine_lock = Lock()

# ============================================================================
# MODELO DE RECEBIMENTO DOS DADOS
# ============================================================================

class Pedido(BaseModel):

    arquivoNome: str = Field(
        default="planilha",
        min_length=1,
        max_length=255
    )

    recebidas: int = Field(
        ge=1,
        le=MAX_LINHAS
    )

    invalidas: int = Field(
        default=0,
        ge=0,
        le=MAX_LINHAS
    )

    comAviso: int = Field(
        default=0,
        ge=0,
        le=MAX_LINHAS
    )

    linhas: list[dict[str, Any]] = Field(
        min_length=1,
        max_length=MAX_LINHAS
    )

    @model_validator(mode="after")
    def validar_contagens(self):

        # O total recebido deve corresponder à soma
        # dos registros válidos e inválidos.
        if self.recebidas != len(self.linhas) + self.invalidas:
            raise ValueError(
                "Contagens de registros inconsistentes."
            )

        # Somente registros válidos podem possuir avisos.
        if self.comAviso > len(self.linhas):
            raise ValueError(
                "Quantidade de avisos inválida."
            )

        return self

# ============================================================================
# TRATAMENTO SEGURO DE ERROS DE VALIDAÇÃO
# ============================================================================

@app.exception_handler(RequestValidationError)
async def tratar_erro_validacao(
    request: Request,
    exc: RequestValidationError
):

    # Não devolve o conteúdo original da requisição,
    # evitando exposição desnecessária dos dados.
    return JSONResponse(
        status_code=422,
        content={
            "detail": (
                "Dados inválidos ou limites de "
                "processamento excedidos."
            )
        }
    )

# ============================================================================
# AUTENTICAÇÃO DO ETL
# ============================================================================

def verificar_chave(
    x_etl_key: str | None = Header(default=None)
) -> None:

    chave = os.getenv("ETL_API_KEY", "").strip()

    # Impede o funcionamento dos endpoints protegidos
    # quando a chave não estiver configurada.
    if not chave:

        log.error(
            "ETL_API_KEY não configurada."
        )

        raise HTTPException(
            status_code=503,
            detail="Serviço ETL indisponível."
        )

    # Comparação segura da chave recebida.
    if not x_etl_key or not hmac.compare_digest(
        x_etl_key.encode("utf-8"),
        chave.encode("utf-8")
    ):

        raise HTTPException(
            status_code=401,
            detail="Chave do ETL inválida."
        )

# ============================================================================
# CONEXÃO COM AZURE POSTGRESQL
# ============================================================================

def _engine_azure():

    global _engine

    # Cria a engine somente quando necessário.
    with _engine_lock:

        if _engine is None:

            import banco

            _engine = banco.criar_engine()

        return _engine

# ============================================================================
# ENDPOINT DE SAÚDE
# ============================================================================

@app.get("/saude")
def saude() -> dict:

    # Verifica se a API está disponível.
    # Não expõe informações internas do banco.
    return {
        "status": "ok"
    }

# ============================================================================
# ENDPOINT PRINCIPAL DO ETL
# ============================================================================

@app.post(
    "/etl",
    dependencies=[Depends(verificar_chave)]
)
def etl(pedido: Pedido) -> dict:

    try:

        # Executa o processamento completo:
        # criação do lote, limpeza, cálculos e persistência.
        processar_lote(
            _engine_azure(),
            pedido.arquivoNome,
            pedido.linhas,
            pedido.recebidas,
            pedido.invalidas,
            pedido.comAviso
        )

    except Exception as erro:

        # Registra somente a categoria da falha,
        # sem expor credenciais ou informações dos clientes.
        log.error(
            "Falha no processamento ETL. Tipo: %s",
            type(erro).__name__
        )

        raise HTTPException(
            status_code=500,
            detail="Não foi possível processar o lote."
        ) from None

    # Mantém o contrato de resposta utilizado pelo Java.
    return {
        "ok": True
    }

# ============================================================================
# ENDPOINT DE TESTES
# ============================================================================

@app.post(
    "/testar",
    dependencies=[Depends(verificar_chave)]
)
def testar(
    linhas: Annotated[
        list[dict[str, Any]],
        Field(
            min_length=1,
            max_length=MAX_LINHAS
        )
    ]
) -> dict:

    try:

        # Converte os registros em um DataFrame.
        bruto = pd.DataFrame(linhas).astype(object)

        # Executa a limpeza e a padronização.
        resultado = tratar(bruto)

        # Calcula os indicadores sem gravar no PostgreSQL.
        return calcular(
            resultado,
            len(linhas)
        )

    except Exception as erro:

        log.error(
            "Falha no teste ETL. Tipo: %s",
            type(erro).__name__
        )

        raise HTTPException(
            status_code=500,
            detail="Não foi possível processar os dados."
        ) from None