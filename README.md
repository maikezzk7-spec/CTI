# CTI Insights

**Plataforma de tratamento, validação e análise inteligente de dados.**

![Vue](https://img.shields.io/badge/Vue-3-42b883)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6db33f)
![Python](https://img.shields.io/badge/Python-3.13-3776ab)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Azure-4169e1)
![Docker](https://img.shields.io/badge/Docker-Enabled-2496ed)
![Render](https://img.shields.io/badge/Deploy-Render-46e3b7)

## 1. Sobre o projeto

O CTI Insights é uma plataforma web desenvolvida como parte das atividades acadêmicas do SENAI Roberto Mange, integrando Desenvolvimento Front-end, Desenvolvimento Back-end, Ciência de Dados, DevOps e Computação em Nuvem.

O sistema permite transformar informações provenientes de planilhas em dados estruturados, indicadores financeiros, gráficos interativos e insights estatísticos.

## 2. Acesso ao sistema

**Aplicação publicada:**

https://cti-insights-0jjk.onrender.com

O sistema está hospedado no Render, com persistência dos dados no Azure Database for PostgreSQL.

Não é necessário instalar dependências ou executar servidores locais para acessar a versão publicada.

## 3. Principais funcionalidades

- Cadastro e autenticação de usuários.
- Controle de acesso por perfil.
- Administração e aprovação de contas.
- Importação de arquivos Excel e CSV.
- Processamento de planilhas com Web Workers.
- Tratamento, padronização e validação de registros.
- Identificação de inconsistências.
- Consulta e pesquisa de clientes.
- Relatórios de validação.
- Dashboard com indicadores financeiros.
- Gráficos interativos.
- Distribuição geográfica dos clientes.
- Ranking de clientes por faturamento.
- Insights estatísticos gerados pelo Python.
- Histórico e seleção de lotes de importação.
- Persistência dos resultados no PostgreSQL.

## 4. Arquitetura

```mermaid
flowchart TD
    U[Usuario] -->|HTTPS| F[Vue + Nginx]
    F -->|API HTTPS| J[Java + Spring Boot]
    J -->|HTTPS + ETL Key| P[Python + FastAPI]
    J -->|JDBC| DB[(Azure PostgreSQL)]
    P -->|SQLAlchemy + SSL| DB

    subgraph Render
        F
        J
        P
    end

    subgraph Microsoft Azure
        DB
    end
```

A arquitetura separa a interface, as regras de negócio, a segurança, o processamento analítico e a persistência dos dados.

## 5. Tecnologias utilizadas

| Camada | Tecnologias |
|---|---|
| Frontend | Vue 3, Vite, Pinia, Tailwind CSS |
| Planilhas | SheetJS e Web Workers |
| Visualização | Chart.js e GeoJSON |
| Backend | Java 21, Spring Boot, Maven |
| Segurança | Spring Security, JWT, BCrypt e CSRF |
| Ciência de Dados | Python, Pandas, NumPy e SciPy |
| API ETL | FastAPI e Uvicorn |
| Persistência | PostgreSQL, JDBC, SQLAlchemy e Psycopg |
| Infraestrutura | Render, Microsoft Azure, Docker e Nginx |
| Versionamento | Git e GitHub |
| Testes | JUnit 5, Maven e PowerShell |

## 6. Organização do repositório

```text
CTI/
├── frontend/
├── backend/
├── analytics-python/
├── render.yaml
└── README.md
```

### Documentação dos módulos

- [Frontend](frontend/README.md)
- [Backend](backend/README.md)
- [Python e ETL](analytics-python/README.md)

## 7. Fluxo de processamento

1. O usuário importa uma planilha.
2. O frontend realiza a leitura e validação inicial.
3. Os registros aprovados são enviados ao Spring Boot.
4. O backend realiza uma nova validação.
5. Os dados são encaminhados ao Python por uma requisição autenticada.
6. O Python executa o tratamento e os cálculos estatísticos.
7. Os registros e resultados são persistidos no PostgreSQL.
8. O backend disponibiliza os indicadores armazenados.
9. O frontend apresenta os resultados nos dashboards e gráficos.

## 8. Indicadores e análises

O sistema disponibiliza:

- Total de registros válidos e inválidos.
- Taxa de aprovação.
- Faturamento total e médio.
- Mediana e desvio padrão.
- Distribuição por segmento e nível.
- Faturamento por consultor.
- Serviços mais contratados.
- Evolução mensal.
- Ranking de clientes.
- Correlações estatísticas.
- Insights textuais.

Os resultados são associados aos respectivos lotes de importação.

## 9. Segurança

O projeto utiliza mecanismos de proteção como:

- Autenticação baseada em JWT.
- Cookies HttpOnly.
- Configuração Secure para cookies em produção.
- Proteção CSRF.
- Controle de acesso por perfil.
- Revogação de tokens.
- Hashing de senhas com BCrypt.
- Validação de dados em múltiplas camadas.
- Autenticação entre Java e Python.
- Comunicação HTTPS.
- Consultas SQL parametrizadas.
- Restrições de acesso ao PostgreSQL por firewall.
- Credenciais armazenadas em variáveis de ambiente.

Os arquivos contendo credenciais reais não devem ser publicados no GitHub.

## 10. Infraestrutura em nuvem

| Serviço | Plataforma | Ambiente |
|---|---|---|
| Frontend | Render | Docker e Nginx |
| Backend | Render | Docker e Java 21 |
| Python ETL | Render | Python e FastAPI |
| Banco de dados | Microsoft Azure | PostgreSQL |

Os três serviços de aplicação utilizam o plano gratuito do Render.

O arquivo `render.yaml` define a configuração dos serviços, comandos de execução, variáveis de ambiente e endpoints de disponibilidade.

### Comunicação entre os serviços

O frontend utiliza o caminho relativo `/api`.

O Nginx encaminha as requisições ao backend Spring Boot por HTTPS.

O Spring Boot encaminha os registros ao serviço Python utilizando autenticação por chave ETL.

O Java e o Python utilizam o mesmo banco de dados PostgreSQL.

### Firewall do Azure

A regra de acesso irrestrito AllowAll foi removida.

O acesso ao banco é limitado aos intervalos de saída autorizados do Render e aos endereços administrativos cadastrados.

As regras devem ser revisadas caso os endereços de saída dos serviços sejam alterados.

## 11. Execução local

Clone o repositório:

```bash
git clone https://github.com/maikezzk7-spec/CTI.git
cd CTI
```

Configure os arquivos `.env` dos módulos utilizando os respectivos arquivos `.env.example`.

### Python ETL

```powershell
cd analytics-python
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe -m uvicorn api:app --host 127.0.0.1 --port 8000
```

### Backend

Em outro terminal, a partir da raiz do projeto:

```powershell
cd backend
mvn spring-boot:run
```

### Frontend

Em outro terminal, a partir da raiz do projeto:

```powershell
cd frontend
npm ci
npm run dev
```

| Serviço | Endereço local |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Python | http://127.0.0.1:8000 |

Esses comandos são necessários apenas para execução local.

## 12. Testes e validações

| Verificação | Resultado registrado |
|---|---|
| Testes automatizados Java | 122 aprovados |
| Falhas nos testes Java | 0 |
| Build Maven | Aprovado |
| Build Vite | Aprovado |
| Auditoria npm | 0 vulnerabilidades detectadas |
| Integridade das dependências Python | Aprovada |
| Sintaxe dos módulos Python | Aprovada |
| Processamento local de CSV com 5000 registros | Testado |
| Integração com PostgreSQL | Verificada |
| Disponibilidade em produção | 4 de 4 testes aprovados |

### Disponibilidade em produção

Testes realizados em 09/12/2026:

| Serviço | Resultado |
|---|---|
| Frontend Vue | HTTP 200 |
| Backend Java | HTTP 200 |
| Python ETL | HTTP 200 |
| Frontend para Backend via Nginx | HTTP 200 |

O funcionamento da aplicação publicada também foi confirmado pelo responsável pelo projeto.

Os testes de disponibilidade não substituem testes completos de integração, segurança ou carga.

## 13. Limitações e melhorias futuras

- Os serviços gratuitos do Render podem entrar em suspensão durante períodos de inatividade.
- A primeira requisição após a suspensão pode apresentar maior tempo de resposta.
- A otimização adicional dos arquivos JavaScript compilados permanece como melhoria futura.
- A infraestrutura poderá ser ampliada conforme a necessidade de processamento e disponibilidade.
- As dependências e configurações de segurança devem ser revisadas periodicamente.

## 14. Repositório

https://github.com/maikezzk7-spec/CTI

---

**CTI Insights | SENAI Roberto Mange | 2026**

Projeto acadêmico integrado de desenvolvimento de software, ciência de dados e computação em nuvem.
