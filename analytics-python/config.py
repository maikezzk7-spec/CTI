"""Configuração segura da conexão PostgreSQL do CTI Insights."""

import os
from pathlib import Path

from dotenv import load_dotenv
from sqlalchemy.engine import URL

# Carrega o .env da pasta analytics-python.
CAMINHO_ENV = Path(__file__).resolve().parent / ".env"
load_dotenv(CAMINHO_ENV)


def variavel_obrigatoria(nome: str) -> str:
    """Lê uma variável obrigatória sem expor seu valor."""
    valor = os.getenv(nome, "").strip()

    if not valor:
        raise RuntimeError(
            f"Configuração ausente: {nome}. "
            "Verifique o arquivo analytics-python/.env."
        )

    return valor


def database_url() -> URL:
    """Monta a conexão PostgreSQL usando somente variáveis de ambiente."""

    host = variavel_obrigatoria("DB_HOST")
    usuario = variavel_obrigatoria("DB_USER")
    senha = variavel_obrigatoria("DB_PASSWORD")
    banco = variavel_obrigatoria("DB_NAME")

    porta_texto = os.getenv("DB_PORT", "5432").strip()

    try:
        porta = int(porta_texto)
    except ValueError as erro:
        raise RuntimeError(
            "DB_PORT deve ser um número inteiro."
        ) from erro

    if not 1 <= porta <= 65535:
        raise RuntimeError(
            "DB_PORT deve estar entre 1 e 65535."
        )

    sslmode = os.getenv("DB_SSLMODE", "require").strip()

    if sslmode not in {"require", "verify-ca", "verify-full"}:
        raise RuntimeError(
            "DB_SSLMODE deve ser require, verify-ca ou verify-full."
        )

    return URL.create(
        drivername="postgresql+psycopg",
        username=usuario,
        password=senha,
        host=host,
        port=porta,
        database=banco,
        query={"sslmode": sslmode},
    )