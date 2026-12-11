# CTI Insights — Frontend

**Sistema de Upload, Tratamento, Validação e Visualização de Dados de Clientes**

Projeto desenvolvido na disciplina de **Desenvolvimento Front-end**, do SENAI Roberto Mange, como parte das atividades do projeto CTI Insights.

## 1. Objetivo

O CTI Insights é uma aplicação web desenvolvida com Vue 3 que permite importar planilhas de clientes, tratar e padronizar informações, identificar inconsistências e visualizar os resultados por meio de dashboards, relatórios e gráficos interativos.

A aplicação realiza o processamento inicial dos registros no navegador, utilizando Web Workers, SheetJS e Pinia.

Os registros aprovados podem ser encaminhados ao backend Spring Boot para uma nova validação, processamento analítico em Python e persistência no Azure PostgreSQL.

O objetivo é transformar dados provenientes de planilhas em informações organizadas, facilitando a análise e a tomada de decisões.

## 2. Tecnologias utilizadas

- **Vue 3:** construção da interface.
- **Vite:** ambiente de desenvolvimento e compilação.
- **Pinia:** gerenciamento do estado global.
- **SheetJS (XLSX):** leitura de planilhas Excel e CSV.
- **Vue Router:** gerenciamento de rotas e navegação.
- **Tailwind CSS:** estilização e responsividade.
- **Chart.js:** construção dos gráficos interativos.
- **Font Awesome:** ícones da interface.
- **Axios:** comunicação HTTP com o backend.
- **Web Workers:** processamento de planilhas em segundo plano.
- **JavaScript:** implementação das funcionalidades e regras de validação.
- **GeoJSON:** representação geográfica dos estados brasileiros.

## 3. Funcionalidades

### Página inicial

A página inicial apresenta:

- Informações institucionais sobre o CTI Insights.
- Objetivos e benefícios da plataforma.
- Apresentação dos recursos disponíveis.
- Acesso às telas de autenticação.

### Autenticação e cadastro

O sistema permite:

- Cadastro de novos usuários.
- Autenticação por e-mail e senha.
- Gerenciamento do estado de autenticação.
- Controle de acesso às páginas protegidas.
- Identificação do perfil do usuário.
- Encerramento da sessão.

### Dashboard

O Dashboard apresenta uma visão geral dos dados, incluindo:

- Total de registros.
- Registros válidos e inválidos.
- Taxa de aprovação.
- Faturamento total.
- Indicadores financeiros.
- Distribuição dos clientes por segmento.
- Distribuição dos clientes por nível.
- Distribuição geográfica por estado.
- Resumo dos registros.
- Gráficos e indicadores interativos.

### Upload de planilhas

A tela de Upload permite:

- Selecionar ou arrastar arquivos `.xlsx`, `.xls` e `.csv`.
- Verificar o formato e o tamanho dos arquivos.
- Processar planilhas utilizando Web Workers.
- Converter os registros em objetos JavaScript.
- Realizar tratamento e validação.
- Exibir indicadores e uma prévia dos registros.
- Identificar problemas encontrados durante a validação.
- Encaminhar os registros aprovados ao backend.

O limite de tamanho dos arquivos é de 50 MB.

O limite atual de processamento é de 5000 registros por planilha.

### Tratamento e validação dos dados

O sistema realiza:

- Remoção de espaços desnecessários.
- Padronização dos campos de texto.
- Padronização dos segmentos.
- Normalização dos níveis de clientes de A até Z.
- Verificação dos campos obrigatórios.
- Validação dos códigos dos clientes.
- Identificação de registros duplicados.
- Verificação dos limites de caracteres.
- Validação do faturamento numérico e não negativo.
- Verificação da validade das datas.
- Validação do formato da UF.
- Verificação dos serviços contratados.

Os registros são classificados como válidos ou inválidos de acordo com as inconsistências encontradas.

### Clientes

A tela de Clientes permite:

- Consultar os registros da planilha processada.
- Pesquisar clientes.
- Aplicar filtros.
- Consultar informações individuais.
- Visualizar os dados de maneira organizada.
- Navegar entre os registros utilizando paginação.

### Relatórios

A tela de Relatórios apresenta:

- Nome do arquivo analisado.
- Total de registros processados.
- Quantidade de registros válidos e inválidos.
- Percentual de registros válidos.
- Indicadores de validação.
- Quantidade de erros por categoria.
- Detalhamento dos erros por linha, campo e descrição.
- Relação dos registros com inconsistências.
- Histórico de importações disponibilizado pelo backend.

### Gráficos

A tela de Gráficos apresenta visualizações interativas de:

- Clientes por segmento.
- Clientes por nível.
- Evolução mensal das contratações.
- Registros válidos e inválidos.
- Erros por categoria.
- Indicadores relacionados aos dados processados.

### Administração de usuários

A área administrativa permite:

- Consultar os usuários cadastrados.
- Aprovar novas contas.
- Bloquear usuários.
- Gerenciar o status das contas.
- Restringir o acesso administrativo ao perfil ADMIN.

### Perfil do usuário

A tela de Perfil permite consultar as informações da conta e os dados relacionados ao usuário autenticado.

## 4. Organização do projeto

Os principais diretórios são:

- `src/assets/` — recursos visuais da aplicação.
- `src/components/` — componentes reutilizáveis.
- `src/layouts/` — estrutura das páginas internas.
- `src/router/` — configuração das rotas.
- `src/stores/` — gerenciamento do estado global.
- `src/views/` — páginas da aplicação.
- `src/utils/` — funções utilitárias.
- `src/workers/` — processamento em segundo plano.

### Principais arquivos

- `src/utils/datas.js` — formatação de datas e horários.
- `src/main.js` — inicialização da aplicação.
- `src/App.vue` — componente principal.
- `src/style.css` — estilos globais e identidade visual.
- `src/stores/uploadStore.js` — gerenciamento das planilhas e dos registros.
- `src/workers/planilha.worker.js` — leitura, tratamento e validação das planilhas.
- `src/components/Header.vue` — cabeçalho da aplicação.
- `src/components/Sidebar.vue` — menu lateral.
- `src/views/HomeView.vue` — página inicial.
- `src/views/LoginView.vue` — autenticação.
- `src/views/CadastroView.vue` — cadastro de usuários.
- `src/views/DashboardView.vue` — indicadores gerais.
- `src/views/UploadView.vue` — importação de planilhas.
- `src/views/ClientesView.vue` — consulta dos registros.
- `src/views/RelatoriosView.vue` — relatórios de validação.
- `src/views/GraficosView.vue` — gráficos e indicadores.
- `src/views/AdminUsuariosView.vue` — administração de usuários.
- `src/views/PerfilView.vue` — informações da conta.
- `package.json` — dependências e comandos do projeto.
- `.env.example` — modelo das configurações de ambiente.

## 5. Gerenciamento de estado com Pinia

O Pinia é utilizado para compartilhar informações entre as diferentes páginas da aplicação.

O arquivo `uploadStore.js` utiliza os três conceitos principais do gerenciamento de estado.

**State:** armazena o arquivo selecionado, os dados originais, tratados, válidos e inválidos, os erros encontrados e o estado do processamento.

**Getters:** calculam informações como total de clientes, quantidade de erros, total de registros válidos e inválidos e percentual de validação.

**Actions:** executam operações como seleção do arquivo, verificação do formato, processamento da planilha, gerenciamento dos resultados e envio dos registros ao backend.

O gerenciamento de estado também auxilia no controle da autenticação e das preferências da interface.

## 6. Processamento com Web Workers

A aplicação utiliza Web Workers para executar operações de processamento fora da thread principal do navegador.

O arquivo `planilha.worker.js` é responsável por:

- Leitura das planilhas.
- Conversão dos registros.
- Tratamento dos campos.
- Padronização das informações.
- Validação dos registros.
- Identificação de inconsistências.
- Retorno dos resultados ao Pinia.

Essa arquitetura reduz o bloqueio da interface durante o processamento das planilhas e contribui para uma melhor experiência do usuário.

## 7. Identidade visual e experiência do usuário

A interface foi desenvolvida com foco na organização, consistência visual e facilidade de utilização.

Os principais recursos incluem:

- Tema claro e escuro.
- Menu lateral de navegação.
- Cabeçalho integrado.
- Cards de indicadores.
- Gráficos interativos.
- Animações e transições.
- Estados de carregamento.
- Mensagens de validação.
- Tabelas com paginação.
- Barras de rolagem personalizadas.
- Layout responsivo.
- Identidade visual própria do CTI Insights.

Os estilos globais são centralizados para manter a consistência entre as páginas.

## 8. Segurança

O frontend utiliza mecanismos de proteção integrados ao backend.

Entre os principais recursos estão:

- Proteção das rotas privadas.
- Controle de acesso por perfil.
- Autenticação baseada em JWT.
- Utilização de cookies HttpOnly gerenciados pelo backend.
- Integração com a proteção CSRF.
- Tratamento de sessões expiradas.
- Restrição da área administrativa.
- Validação inicial dos arquivos.
- Validação dos dados importados.
- Tratamento de mensagens de erro.
- Medidas de prevenção contra XSS.
- Utilização de variáveis de ambiente.

As validações realizadas no navegador não substituem as verificações de segurança e integridade realizadas pelo backend.

## 9. Desempenho e otimização

O projeto utiliza estratégias para melhorar o desempenho da aplicação:

- Processamento de planilhas com Web Workers.
- Carregamento de páginas sob demanda.
- Paginação dos registros.
- Limitação do tamanho dos arquivos.
- Limitação da quantidade de registros.
- Otimização dos arquivos GeoJSON.
- Reutilização de componentes.
- Compilação e otimização com Vite.

O arquivo GeoJSON dos estados brasileiros foi reduzido de aproximadamente 3,3 MB para 121 KB, preservando as 27 unidades federativas.

### Validação de desempenho

O processamento de uma planilha CSV com 5000 registros foi
testado no navegador, sem travamentos observados.

O histórico de importações apresenta data e hora em
colunas separadas, utilizando o fuso America/Sao_Paulo.

A integração com o backend e a consulta dos indicadores
persistidos no PostgreSQL foram verificadas.

## 10. Como executar o projeto

É necessário ter instalado:

- Node.js em versão compatível com o Vite.
- npm.
- Git.

Clone o repositório:

```bash
git clone https://github.com/maikezzk7-spec/CTI.git
```

Entre na pasta do frontend:

```bash
cd CTI/frontend
```

Instale as dependências:

```bash
npm ci
```

Configure o arquivo `.env` utilizando o `.env.example` como referência.

Para execução local, configure:

```env
VITE_API_URL=http://localhost:8080/api
```

Inicie o servidor de desenvolvimento:

```bash
npm run dev
```

Endereço padrão:

http://localhost:5173

Para utilizar as funcionalidades integradas, o backend e o serviço Python também devem estar configurados e em execução.

## 11. Compilação e verificações

Para gerar a versão de produção:

```bash
npm run build
```

Os arquivos compilados são disponibilizados na pasta `dist/`.

Para visualizar localmente a versão compilada:

```bash
npm run preview
```

Para verificar vulnerabilidades conhecidas nas dependências:

```bash
npm audit
```

As verificações do projeto incluem:

- Compilação da aplicação.
- Integridade das dependências.
- Navegação entre as páginas.
- Autenticação e controle de acesso.
- Processamento de planilhas.
- Validação dos registros.
- Funcionamento dos gráficos.
- Responsividade.
- Tema claro e escuro.
- Comunicação com o backend.

## 12. Fluxo de funcionamento

**Planilha → Vue → Web Worker → Pinia → Axios → Spring Boot → Python ETL → PostgreSQL**

O usuário seleciona uma planilha e a aplicação verifica o formato do arquivo.

O Web Worker realiza a leitura, o tratamento e a validação inicial dos registros.

Os resultados são armazenados no Pinia e disponibilizados nas páginas da aplicação.

Ao solicitar o envio ao servidor, os registros aprovados são encaminhados ao Spring Boot por meio do Axios.

O backend realiza uma nova validação e encaminha os registros aprovados ao serviço Python.

O Python executa o processamento analítico e a persistência no PostgreSQL.

O backend disponibiliza os resultados persistidos para consulta pelo frontend.

## 13. Integração com os demais módulos

O frontend faz parte de uma arquitetura integrada composta por:

- **Frontend:** Vue 3, Pinia, Axios, SheetJS e Web Workers.
- **Backend:** Java, Spring Boot e Spring Security.
- **Ciência de Dados:** Python, FastAPI, Pandas e SciPy.
- **Banco de Dados:** Azure PostgreSQL.

Essa arquitetura separa as responsabilidades da interface, da segurança, das regras de negócio, do processamento analítico e do armazenamento das informações.

## 14. Repositório

Código-fonte disponível em:

https://github.com/maikezzk7-spec/CTI

---

**Projeto CTI Insights — Desenvolvimento Front-end | SENAI Roberto Mange — 2026.**

## Atualizacao - Dashboard integrado

### Selecao de importacoes

- Seletor compartilhado entre Dashboard e Graficos.
- Consulta das importacoes armazenadas no Azure PostgreSQL.
- Identificacao dos lotes pelo ID, arquivo e status.
- Selecao inicial da importacao processada mais recente.
- Atualizacao automatica da lista durante o processamento.
- Separacao dos resultados de cada lote.
- Limpeza da selecao ao encerrar a sessao.
- Ocultacao dos indicadores de lotes com erro.

### Indicadores financeiros

- Faturamento total.
- Faturamento medio.
- Mediana.
- Desvio padrao.

### Analises complementares

- Faturamento por consultor.
- Servicos mais contratados.
- Evolucao mensal.
- Ranking de clientes por faturamento.
- Insights gerados pelo Python.

### Novos arquivos

- `src/stores/dashboardStore.js`
- `src/components/SeletorImportacao.vue`

### Validacao tecnica

- Build de producao aprovado.
- 714 modulos compilados.
- Nenhuma vulnerabilidade detectada pelo npm audit.
- Seletor de importacoes validado no navegador.
- Otimizacao adicional do bundle prevista como melhoria futura.


## Produção no Render

https://cti-insights-0jjk.onrender.com

Plano gratuito; pode haver demora após inatividade. Branch `master`.

Docker Node 24 e Nginx; `VITE_API_URL=/api`, `BACKEND_HOST=cti-insights-api-3uke.onrender.com`.

## Referência técnica complementar — arquitetura e responsividade

Vue 3 (Composition API), Vite, Pinia, Vue Router, Axios, Tailwind CSS, Chart.js, ECharts e SheetJS. O frontend não acessa PostgreSQL: a API controla autorização, validação e persistência. A validação local fornece retorno imediato e reduz requisições desnecessárias; o servidor revalida todos os dados recebidos.

```mermaid
flowchart LR
 V[View] --> S[Pinia Store]
 S --> A[Axios / services/api.js]
 A --> B[Spring Boot API]
 V --> W[Web Worker]
 W --> S
```

A separação de responsabilidades permite reutilizar componentes e manter estado centralizado. O Router carrega telas sob demanda e protege rotas privadas; autorização efetiva é responsabilidade do Java.

```text
src/
  App.vue
  main.js
  style.css
  assets/maps/brazil-states-optimized.geojson
  components/
    DeviceDashboardPreview.vue
    DetalhesClienteModal.vue
    FiltroSelect.vue
    Header.vue
    LoginChart.vue
    PaginacaoTabela.vue
    SeletorImportacao.vue
    Sidebar.vue
  layouts/AppLayout.vue
  router/index.js
  services/api.js
  stores/auth.js
  stores/dashboardStore.js
  stores/uploadStore.js
  utils/datas.js
  utils/validarEstruturaArquivo.js
  workers/planilha.worker.js
  views/
    HomeView.vue
    LoginView.vue
    CadastroView.vue
    DashboardView.vue
    UploadView.vue
    ClientesView.vue
    RelatoriosView.vue
    GraficosView.vue
    AdminUsuariosView.vue
    PerfilView.vue
```

| Domínio | Arquivos principais |
|---|---|
| Sessão | LoginView, CadastroView, auth.js, api.js, router/index.js |
| Importação | UploadView, uploadStore.js, planilha.worker.js, validarEstruturaArquivo.js |
| Análise | DashboardView, GraficosView, RelatoriosView, dashboardStore.js, SeletorImportacao |
| Clientes | ClientesView, FiltroSelect, PaginacaoTabela |
| Conta | AdminUsuariosView, PerfilView, Header, Sidebar |
| Layout | AppLayout, style.css, HomeView, DeviceDashboardPreview |

### Responsividade

A revisão de 11/12/2026 adapta as dez views, layout, navegação e componentes compartilhados, usando classes responsivas e CSS global. Testar 320, 360, 430, 768, 1024, 1366 e 1920 px, verificando navegação, formulários, gráficos e rolagem interna de tabelas. Build aprovado; login conferido em 360 × 800; demais verificações visuais pendentes de confirmação.
