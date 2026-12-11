# CTI Insights

Plataforma acadêmica de importação, validação e análise de dados de clientes — SENAI Roberto Mange, 2026.

## Arquitetura e responsabilidades

| Pasta | Responsabilidade |
|---|---|
| [frontend/](frontend/README.md) | Interface Vue, autenticação, planilhas, dashboards e gestão de contas |
| [backend/](backend/README.md) | API Java, segurança, validação definitiva e consultas |
| [analytics-python/](analytics-python/README.md) | ETL, estatísticas, insights e persistência analítica |

```mermaid
flowchart TD
 U[Usuário] -->|HTTPS| F[Vue e Nginx]
 F -->|/api| J[Spring Boot]
 J -->|HTTPS e X-ETL-Key| P[FastAPI]
 J -->|JDBC| D[(Azure PostgreSQL)]
 P -->|SQLAlchemy| D
```

O frontend não acessa o banco. O Java gerencia usuários e revogação de tokens, valida dados e consulta resultados. O Python grava registros analíticos e lotes. O banco utilizado é Azure PostgreSQL, não Neon; a hospedagem é Render, não Vercel.

## Produção

- Aplicação: https://cti-insights-0jjk.onrender.com
- Java: https://cti-insights-api-3uke.onrender.com/api/health
- Python: https://cti-insights-python-mdny.onrender.com/saude
- Repositório: https://github.com/maikezzk7-spec/CTI

Os três serviços utilizam o plano gratuito do Render. Após inatividade, a inicialização pode demorar. O Nginx encaminha `/api` ao Java por HTTPS. O firewall do Azure restringe o acesso aos intervalos autorizados e IPs administrativos. Não publicar credenciais.

## Execução local

Pré-requisitos: Git, Node.js 24, Java 21, Maven, Python 3.13 e acesso a PostgreSQL. Configure o banco e seu firewall primeiro. Clone o repositório e copie os `.env.example` para `.env` em cada módulo, preenchendo os valores conforme os READMEs. Java e Python devem apontar ao mesmo banco e usar a mesma chave ETL.

```powershell
git clone https://github.com/maikezzk7-spec/CTI.git
cd CTI
```

Em três terminais separados, partindo da raiz, nesta ordem:

```powershell
cd analytics-python
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn api:app --host 127.0.0.1 --port 8000
```

```powershell
cd backend
mvn spring-boot:run
```

```powershell
cd frontend
npm ci
npm run dev
```

Acesse http://localhost:5173. Health checks locais: http://127.0.0.1:8000/saude e http://localhost:8080/api/health. Em produção não é necessário executar servidores locais.

## Validação e manutenção

Registros anteriores: 122 testes Java aprovados, quatro verificações HTTP de produção aprovadas, auditoria npm sem vulnerabilidades detectadas. Em 11/12/2026, revisão responsiva de 17 arquivos compilada com 714 módulos; login visualmente conferido em 360 × 800. A validação das demais telas e publicação dessa revisão ainda devem ser confirmadas. Build não equivale a teste funcional ou auditoria de segurança.

Para manutenção, consulte o README do módulo correspondente. Execute `mvn clean test`, `npm run build`, `npm audit` e `python -m pip check` nos ambientes respectivos. Não envie `.env` ou `.venv` ao GitHub.
