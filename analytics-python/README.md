# CTI Insights — Python / ETL

**Sistema de Tratamento, Transformação, Análise Estatística e Persistência de Dados**

Projeto desenvolvido como parte das atividades de **Ciência de Dados**, do SENAI Roberto Mange, integrando a plataforma CTI Insights.

## 1. Objetivo

O módulo Python do CTI Insights é responsável pelo processamento analítico dos dados de clientes recebidos do backend.

A aplicação utiliza Python, FastAPI, Pandas e outras bibliotecas de ciência de dados para realizar a limpeza, padronização, transformação, análise estatística e persistência das informações no PostgreSQL.

O objetivo é transformar registros provenientes de planilhas em informações estruturadas, indicadores e insights que auxiliem na análise dos dados e na tomada de decisões.

## 2. Tecnologias utilizadas

- **Python 3.13:** linguagem principal de desenvolvimento.
- **FastAPI:** desenvolvimento da API de processamento ETL.
- **Uvicorn:** servidor responsável pela execução da API.
- **Pandas:** manipulação, limpeza e transformação dos dados.
- **NumPy:** operações e cálculos numéricos.
- **SciPy:** cálculos e análises estatísticas.
- **SQLAlchemy:** gerenciamento das conexões e operações SQL.
- **Psycopg:** driver de comunicação com o PostgreSQL.
- **Python-dotenv:** gerenciamento das variáveis de ambiente.
- **PostgreSQL:** armazenamento dos dados processados.
- **Microsoft Azure:** infraestrutura de banco de dados em nuvem.

## 3. Funcionalidades

### Recebimento dos dados

O serviço recebe os registros previamente validados pelo Spring Boot.

As operações incluem:

- Recebimento de dados no formato JSON.
- Autenticação das requisições.
- Verificação das contagens dos registros.
- Validação dos limites de processamento.
- Identificação de estruturas inconsistentes.
- Conversão dos registros em DataFrames.

### Limpeza e transformação

O sistema realiza:

- Remoção de espaços desnecessários.
- Normalização dos campos de texto.
- Padronização dos nomes dos consultores.
- Padronização dos segmentos.
- Normalização dos níveis de clientes de A até Z.
- Padronização dos serviços contratados.
- Conversão dos valores monetários.
- Conversão das datas.
- Normalização do formato da UF.
- Identificação de registros duplicados.
- Validação defensiva dos dados.

### Análise estatística

O módulo calcula indicadores como:

- Total de clientes.
- Faturamento total.
- Média de faturamento.
- Mediana.
- Moda das categorias.
- Desvio padrão.
- Valores mínimos e máximos.
- Primeiro e terceiro quartis.
- Coeficiente de variação.
- Média de serviços por cliente.
- Quantidade de consultores.
- Correlação de Pearson.
- Correlação de Spearman.

### Agrupamento dos dados

Os registros são organizados por:

- Segmento.
- Nível de cliente.
- Consultor.
- Serviço contratado.
- Período de contratação.

Esses agrupamentos permitem identificar padrões e comparar diferentes características da carteira de clientes.

### Geração de insights

O sistema transforma os resultados estatísticos em informações textuais.

Os insights podem apresentar:

- Segmentos com maior concentração de clientes.
- Níveis com maior participação no faturamento.
- Consultores com maior faturamento sob gestão.
- Serviços mais contratados.
- Períodos com maior quantidade de contratações.
- Relação entre quantidade de serviços e faturamento.
- Diferenças entre média e mediana.

Os insights são gerados a partir dos dados processados, sem depender exclusivamente de um nível específico de cliente.

### Persistência dos resultados

O módulo é responsável por:

- Criar os lotes de importação.
- Registrar os clientes.
- Identificar ou cadastrar consultores.
- Identificar ou cadastrar segmentos.
- Identificar ou cadastrar serviços.
- Registrar os contratos.
- Armazenar os resultados estatísticos.
- Atualizar o status do processamento.

A gravação dos clientes, contratos e estatísticas utiliza transações para evitar resultados parcialmente persistidos.

## 4. Organização do projeto

Os principais arquivos são:

- `api.py` — implementação dos endpoints e autenticação do serviço.
- `main.py` — coordenação do processamento ETL.
- `limpeza.py` — limpeza, padronização e validação dos dados.
- `analise.py` — cálculos e análises estatísticas.
- `insights.py` — geração de informações textuais.
- `banco.py` — conexão e persistência no PostgreSQL.
- `config.py` — gerenciamento das configurações de ambiente.
- `testar_conexao.py` — verificação da conexão com o banco.
- `requirements.txt` — dependências do projeto.
- `.env.example` — modelo das configurações de ambiente.
- `amostras/` — arquivos utilizados como exemplos de processamento.

## 5. Processo ETL

O processamento utiliza o conceito de ETL, dividido em três etapas.

### Extract — Extração

Os registros são recebidos do Spring Boot por meio de requisições HTTP no formato JSON.

Os dados são convertidos em DataFrames para permitir sua manipulação.

### Transform — Transformação

Os registros passam por:

- Limpeza.
- Padronização.
- Conversão de tipos.
- Validação defensiva.
- Agrupamento.
- Cálculos estatísticos.
- Geração de indicadores.
- Geração de insights.

### Load — Carga

Os dados tratados são persistidos no PostgreSQL.

Os resultados são organizados em tabelas relacionais e as estatísticas são armazenadas em formato JSON.

Essa arquitetura permite transformar dados brutos em informações estruturadas e disponíveis para análise.

## 6. Banco de dados

O serviço utiliza PostgreSQL hospedado no Microsoft Azure.

As tabelas relacionadas ao processamento ETL são:

| Tabela | Responsabilidade |
|---|---|
| upload_lote | Controle das importações |
| cliente_importado | Registros importados por lote |
| estatistica_lote | Indicadores e resultados estatísticos |

### Controle de processamento

Cada lote possui um status que representa sua situação:

- **PROCESSANDO:** processamento em andamento.
- **PROCESSADO:** processamento e persistência concluídos.
- **ERRO:** falha durante o processamento.

O serviço verifica a consistência das contagens antes de confirmar a gravação dos resultados.

## 7. Segurança e integridade dos dados

O módulo utiliza mecanismos de proteção como:

- Autenticação por chave ETL.
- Comparação segura das chaves de autenticação.
- Validação das requisições.
- Limitação da quantidade de registros.
- Conferência das contagens recebidas.
- Validação dos campos.
- Consultas SQL parametrizadas.
- Conexão PostgreSQL com SSL.
- Controle transacional da persistência.
- Tratamento seguro de exceções.
- Proteção das informações nos logs.
- Armazenamento de credenciais em variáveis de ambiente.

O limite padrão de processamento é de 5000 registros por lote.

As configurações de limite devem permanecer compatíveis com o backend e o frontend.

## 8. Endpoints da API

| Método | Endpoint | Responsabilidade |
|---|---|---|
| GET | /saude | Verificar a disponibilidade do serviço |
| POST | /testar | Processar dados sem persistência |
| POST | /etl | Executar o processamento ETL completo |

Os endpoints `/testar` e `/etl` exigem autenticação por meio do cabeçalho HTTP:

```text
X-ETL-Key
```

O endpoint `/saude` verifica a disponibilidade da API sem expor informações internas do banco de dados.

### Processamento de teste

O endpoint `/testar` permite verificar o tratamento e os cálculos estatísticos sem gravar registros no PostgreSQL.

### Processamento definitivo

O endpoint `/etl` recebe os registros validados pelo backend, executa o processamento completo e realiza a persistência.

Após o processamento bem-sucedido, retorna:

```json
{
  "ok": true
}
```

## 9. Como executar o projeto

É necessário ter instalado:

- Python 3.13.
- Pip.
- Git.
- Acesso ao PostgreSQL.

Clone o repositório:

```bash
git clone https://github.com/maikezzk7-spec/CTI.git
```

Entre na pasta do módulo Python:

```bash
cd CTI/analytics-python
```

Crie o ambiente virtual:

```powershell
python -m venv .venv
```

Instale as dependências:

```powershell
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
```

As versões das dependências principais estão definidas no arquivo `requirements.txt`.

Verifique a integridade das dependências:

```powershell
.\.venv\Scripts\python.exe -m pip check
```

## 10. Configuração do ambiente

Configure o arquivo `.env` utilizando o `.env.example` como referência.

As principais variáveis são:

| Variável | Responsabilidade |
|---|---|
| DB_HOST | Endereço do PostgreSQL |
| DB_PORT | Porta do banco |
| DB_NAME | Nome do banco |
| DB_USER | Usuário do banco |
| DB_PASSWORD | Senha do banco |
| DB_SSLMODE | Configuração SSL |
| ETL_API_KEY | Chave de autenticação |
| UPLOAD_MAX_LINHAS | Limite de processamento |

A variável ETL_API_KEY deve corresponder à ETL_KEY configurada no backend.

O Python e o Spring Boot devem utilizar o mesmo banco de dados para garantir a consistência das informações.

O arquivo `.env` e o ambiente virtual `.venv` não devem ser publicados no repositório.

## 11. Inicialização do serviço

Execute o comando dentro da pasta `analytics-python`:

```powershell
.\.venv\Scripts\python.exe -m uvicorn api:app --host 127.0.0.1 --port 8000
```

Não é necessário ativar manualmente o ambiente virtual.

Endereço padrão:

http://127.0.0.1:8000

Verificação de disponibilidade:

http://127.0.0.1:8000/saude

Resposta esperada:

```json
{
  "status": "ok"
}
```

Documentação interativa da API:

http://127.0.0.1:8000/docs

## 12. Testes e verificações

O módulo pode ser verificado por meio de testes de:

- Integridade das dependências.
- Sintaxe dos arquivos Python.
- Conexão com o PostgreSQL.
- Autenticação dos endpoints.
- Limites de processamento.
- Validação de registros.
- Padronização dos dados.
- Cálculos estatísticos.
- Geração de insights.
- Serialização JSON.
- Comunicação com o Spring Boot.
- Persistência dos resultados.

Para verificar a sintaxe dos principais arquivos:

```powershell
.\.venv\Scripts\python.exe -m py_compile api.py main.py limpeza.py analise.py insights.py banco.py config.py
```

O endpoint `/testar` pode ser utilizado para verificar o processamento sem modificar o banco de dados.

### Validação da persistência

Foi realizado um teste transacional de gravação,
conferência dos dados e rollback.

Também foi concluído um teste integrado com uma planilha
de 10 registros, contendo:

- 6 registros válidos.
- 4 registros inválidos.
- 1 registro com aviso.
- 6 clientes persistidos.
- R$ 1.000.000,00 de faturamento total.
- 1 resultado estatístico persistido.
- Status final PROCESSADO.

Os horários de processamento são armazenados em UTC.

## 13. Fluxo de funcionamento

**Spring Boot → FastAPI → Pandas → Transformação → Análise Estatística → PostgreSQL**

O Spring Boot encaminha os registros aprovados ao serviço Python.

A FastAPI autentica e valida a requisição.

Os dados são convertidos em DataFrames e passam pelo processo de limpeza e transformação.

Após o tratamento, são calculados os indicadores estatísticos e gerados os insights.

Por fim, os resultados são persistidos no PostgreSQL e disponibilizados para consulta pelo backend.

## 14. Integração com os demais módulos

O módulo Python integra uma arquitetura composta por:

- **Frontend:** Vue 3, Pinia, SheetJS e Web Worker.
- **Backend:** Java, Spring Boot e Spring Security.
- **Ciência de Dados:** Python, FastAPI, Pandas e SciPy.
- **Banco de Dados:** Azure PostgreSQL.

A separação do processamento analítico em um serviço próprio facilita a manutenção, a organização e a evolução das funcionalidades de ciência de dados.

## 15. Repositório

Código-fonte disponível em:

https://github.com/maikezzk7-spec/CTI

---

**Projeto CTI Insights — Ciência de Dados | SENAI Roberto Mange — 2026.**

## Atualizacao - Insights e Dashboard

Os resultados estatisticos sao persistidos por lote
e disponibilizados ao frontend por meio do Spring Boot.

### Resultados disponibilizados

- Indicadores financeiros e estatisticos.
- Distribuicao por segmento e nivel.
- Faturamento por consultor.
- Quantidade de contratos por servico.
- Evolucao mensal.
- Ranking de clientes.
- Correlacoes estatisticas.
- Insights textuais.

### Melhorias nos insights

O arquivo `insights.py` recebeu melhorias para:

- Identificar empates entre segmentos.
- Identificar empates entre niveis.
- Identificar empates entre consultores.
- Identificar empates entre servicos.
- Ajustar mensagens no singular e plural.
- Tratar conjuntos de dados vazios.

As melhorias sao aplicadas aos novos processamentos.
Resultados historicos permanecem associados aos seus lotes.

### Validacao tecnica

- Dependencias verificadas com `pip check`.
- Sintaxe dos modulos verificada com `py_compile`.
- Nenhuma falha identificada nessas verificacoes.


## Produção no Render

https://cti-insights-python-mdny.onrender.com

Plano gratuito; pode haver demora após inatividade. Branch `master`.

Health: https://cti-insights-python-mdny.onrender.com/saude. Documentação FastAPI: https://cti-insights-python-mdny.onrender.com/docs e https://cti-insights-python-mdny.onrender.com/redoc (rotas padrão configuradas no código; disponibilidade online não verificada). `ETL_API_KEY` deve corresponder a `ETL_KEY` do Java.

## Referência técnica complementar — pipeline e medidas

FastAPI, Uvicorn, Pydantic, pandas, NumPy, SciPy, SQLAlchemy, psycopg e python-dotenv.

```mermaid
flowchart TD
 A[api.py: autenticação e contrato] --> M[main.py: orquestração do lote]
 M --> L[limpeza.py: normalização e validação]
 L --> N[analise.py: estatísticas]
 N --> I[insights.py: interpretação]
 I --> B[banco.py: persistência]
 B --> D[(PostgreSQL)]
```

O lote registra contagens e estado do processamento; resultados analíticos são vinculados ao lote. Em falha, o processamento deve sinalizar erro, sem apresentar resultados incompletos como concluídos.

### Exemplos de limpeza

| Entrada ilustrativa | Saída ou decisão |
|---|---|
| `  maria   de souza ` | `Maria de Souza` |
| `ind` | `Indústria` |
| `ti` | `Tecnologia` |
| `mpls` | `MPLS` |
| `31/02/2026` | Data inválida, rejeição |
| Faturamento negativo | Rejeição |
| Faturamento zero | Válido com aviso |
| Nível `z` | `Z` |

A comparação de sinônimos ignora acentos e diferenças de caixa; partículas de nomes permanecem em minúsculo. Datas devem ser válidas e valores monetários finitos, não negativos e dentro dos limites. Campos obrigatórios ausentes e códigos duplicados são tratados pelas regras de validação. Os exemplos são ilustrativos, não novos resultados de testes.

### Estatísticas

| Medida | Definição |
|---|---|
| Média | Soma dividida pela quantidade |
| Mediana | Valor central dos dados ordenados |
| Desvio padrão amostral | Raiz de soma dos desvios quadráticos dividida por n−1; requer pelo menos dois valores |
| Amplitude | Máximo menos mínimo, derivável dos extremos retornados |
| Coeficiente de variação | Desvio padrão dividido pela média, quando definido; percentual ao multiplicar por 100 |
| Quartis | Q1 = quantil 0,25; Q2 = mediana; Q3 = quantil 0,75 |

Os agrupamentos por segmento, nível, consultor, serviço e mês alimentam gráficos. Insights consideram empates; resultados antigos persistidos não são recalculados automaticamente.
