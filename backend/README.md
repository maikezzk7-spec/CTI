# CTI Insights — Backend

**API REST para Autenticação, Validação, Segurança e Integração de Dados**

Projeto desenvolvido como parte das atividades de **Desenvolvimento Back-end**, do SENAI Roberto Mange, integrando a plataforma CTI Insights.

## 1. Objetivo

O backend do CTI Insights é uma API REST desenvolvida com Java e Spring Boot, responsável pela autenticação dos usuários, controle de acesso, aplicação das regras de negócio, validação dos registros importados e integração com o serviço de processamento de dados em Python.

A aplicação também realiza consultas ao banco de dados PostgreSQL, disponibilizando informações para os dashboards, relatórios e gráficos do frontend.

Sua arquitetura busca garantir segurança, integridade dos dados, organização do código e separação de responsabilidades.

## 2. Tecnologias utilizadas

- **Java 21:** linguagem principal de desenvolvimento.
- **Spring Boot 3.5:** desenvolvimento e configuração da API REST.
- **Spring Web:** implementação dos endpoints HTTP.
- **Spring Security:** autenticação, autorização e proteção dos endpoints.
- **JWT:** gerenciamento dos tokens de autenticação.
- **BCrypt:** proteção das senhas por meio de hashing.
- **Spring Data JPA:** gerenciamento das entidades e persistência dos usuários.
- **JDBC:** execução de consultas ao banco de dados.
- **PostgreSQL:** armazenamento das informações.
- **Microsoft Azure:** infraestrutura de banco de dados em nuvem.
- **Maven:** gerenciamento de dependências e compilação.
- **JUnit 5:** implementação de testes automatizados.
- **Python / FastAPI:** integração com o serviço de processamento ETL.

## 3. Funcionalidades

### Autenticação e gerenciamento de usuários

O sistema permite:

- Cadastro de novos usuários.
- Autenticação por e-mail e senha.
- Gerenciamento de sessões utilizando JWT.
- Armazenamento seguro do token em cookie HttpOnly.
- Encerramento de sessões.
- Revogação de tokens.
- Controle de acesso por perfil.
- Gerenciamento do status dos usuários.

### Administração de usuários

A área administrativa permite:

- Consultar os usuários cadastrados.
- Aprovar novas contas.
- Bloquear usuários.
- Controlar o acesso ao sistema.
- Restringir operações administrativas ao perfil ADMIN.

### Validação de planilhas

O backend recebe os registros previamente validados pelo frontend e realiza uma segunda etapa de validação.

As verificações incluem:

- Conferência dos campos obrigatórios.
- Validação do formato dos códigos de clientes.
- Identificação de registros duplicados.
- Verificação dos limites de caracteres.
- Padronização dos segmentos.
- Validação dos níveis de clientes de A até Z.
- Validação do faturamento.
- Verificação de datas.
- Validação do formato da UF.
- Conferência dos limites de processamento.

Somente os registros aprovados são encaminhados ao serviço Python.

### Integração com Python

A comunicação com o serviço ETL é realizada por meio de requisições HTTP autenticadas.

O backend realiza:

- Preparação dos registros validados.
- Organização dos dados no formato JSON.
- Conferência das quantidades de registros.
- Envio ao endpoint de processamento.
- Autenticação por chave ETL.
- Tratamento de falhas de comunicação.
- Verificação da resposta do processamento.

### Dashboard e indicadores

A API disponibiliza informações para:

- Indicadores gerais.
- Distribuição de clientes por segmento.
- Distribuição de clientes por nível.
- Distribuição geográfica por UF.
- Resumo de clientes.
- Histórico de importações.
- Resumo dos registros persistidos.

## 4. Organização do projeto

A aplicação utiliza uma arquitetura organizada em camadas.

Os principais diretórios estão localizados em:

`src/main/java/com/cti/provedor/`

- `controller/` — recebimento e tratamento das requisições HTTP.
- `service/` — regras de negócio, validação e integração.
- `repository/` — comunicação com o banco de dados por meio do JPA.
- `model/` — entidades e modelos de domínio.
- `dto/` — estruturas de transferência de dados.
- `config/` — configurações de segurança e da aplicação.

### Principais arquivos

- `CtiProvedorApplication.java` — inicialização do backend.
- `AuthController.java` — endpoints de autenticação.
- `AuthService.java` — regras de autenticação.
- `AdminUsuarioController.java` — operações administrativas.
- `UsuarioService.java` — gerenciamento de usuários.
- `UsuarioRepository.java` — persistência dos usuários.
- `UploadController.java` — recebimento dos registros importados.
- `UploadService.java` — processamento das solicitações de upload.
- `ClienteValidacaoService.java` — validação dos registros.
- `PythonEtlService.java` — comunicação com o Python.
- `DashboardController.java` — endpoints de indicadores.
- `DashboardService.java` — consultas e informações do dashboard.
- `Colunas.java` — definição das colunas e limites.
- `Padronizacao.java` — normalização dos dados.
- `SecurityConfig.java` — configuração da segurança.
- `JwtService.java` — gerenciamento dos tokens JWT.
- `JwtAuthenticationFilter.java` — autenticação das requisições.
- `AppProperties.java` — propriedades da aplicação.
- `AdminInicial.java` — configuração do administrador inicial.
- `application.properties` — configurações do Spring Boot.
- `schema.sql` — estrutura das tabelas.
- `pom.xml` — dependências e configuração do Maven.

## 5. Arquitetura da aplicação

O backend utiliza a separação de responsabilidades entre suas camadas.

**Controller:** recebe as requisições HTTP e encaminha as operações aos serviços.

**Service:** executa as regras de negócio, validações e integrações.

**Repository:** realiza operações de persistência das entidades.

**Model:** representa as entidades e estruturas de domínio.

**DTO:** define os formatos de entrada e saída dos dados.

**Config:** centraliza as configurações da aplicação e os mecanismos de segurança.

Essa organização facilita a manutenção, os testes e a evolução do sistema.

## 6. Banco de dados

O sistema utiliza PostgreSQL hospedado no Microsoft Azure.

As principais tabelas são:

| Tabela | Responsabilidade |
|---|---|
| usuario | Cadastro e gerenciamento de usuários |
| token_revogado | Controle de tokens revogados |
| upload_lote | Histórico e status das importações |
| cliente_importado | Registros importados por lote |
| estatistica_lote | Resultados das análises estatísticas |

O backend gerencia a autenticação, os usuários e as consultas necessárias para o frontend.

A persistência dos registros importados e das estatísticas é realizada pelo serviço Python.

## 7. Segurança

A aplicação utiliza mecanismos de proteção como:

- Autenticação baseada em JWT.
- Cookies HttpOnly.
- Proteção contra CSRF.
- Controle de acesso por perfil.
- Revogação de tokens.
- Controle de sessões.
- Hashing de senhas com BCrypt.
- Configuração de origens permitidas por CORS.
- Limitação de requisições.
- Validação dos dados recebidos.
- Consultas SQL parametrizadas.
- Tratamento seguro de exceções.
- Autenticação entre Java e Python.
- Armazenamento de credenciais em variáveis de ambiente.

Os arquivos contendo credenciais não devem ser publicados no repositório.

Em ambientes de produção, a aplicação deve utilizar HTTPS e configurações de cookies adequadas ao ambiente.

## 8. Principais endpoints

### Autenticação e administração

| Método | Endpoint | Acesso |
|---|---|---|
| GET | /api/health | Público |
| POST | /api/auth/register | Público |
| POST | /api/auth/login | Público |
| GET | /api/admin/usuarios | ADMIN |
| PATCH | /api/admin/usuarios/{id}/status | ADMIN |

### Upload

| Método | Endpoint | Acesso |
|---|---|---|
| POST | /api/uploads/validadas | Autenticado |

### Dashboard

| Método | Endpoint |
|---|---|
| GET | /api/dashboard/status |
| GET | /api/dashboard/indicadores |
| GET | /api/dashboard/clientes/niveis |
| GET | /api/dashboard/clientes/segmentos |
| GET | /api/dashboard/clientes/ufs |
| GET | /api/dashboard/clientes/resumo |
| GET | /api/dashboard/historico |
| GET | /api/dashboard/resumo-geral |

Os endpoints protegidos exigem autenticação e as permissões correspondentes.

## 9. Como executar o projeto

É necessário ter instalado:

- Java 21 ou versão compatível.
- Apache Maven.
- Git.
- Acesso ao PostgreSQL.
- Serviço Python configurado para o processamento ETL.

Clone o repositório:

```bash
git clone https://github.com/maikezzk7-spec/CTI.git
```

Entre na pasta do backend:

```bash
cd CTI/backend
```

Configure o arquivo `.env` utilizando o `.env.example` como referência.

As principais variáveis são:

| Variável | Responsabilidade |
|---|---|
| SERVER_PORT | Porta da aplicação |
| DB_URL | Endereço JDBC do PostgreSQL |
| DB_USER | Usuário do banco |
| DB_PASSWORD | Senha do banco |
| JWT_SECRET | Chave de assinatura JWT |
| JWT_EXPIRATION_MINUTES | Expiração do token |
| CORS_ORIGINS | Origens permitidas |
| ADMIN_NOME | Nome do administrador inicial |
| ADMIN_EMAIL | E-mail do administrador inicial |
| ADMIN_PASSWORD | Senha do administrador inicial |
| UPLOAD_MAX_LINHAS | Limite de registros |
| ETL_URL | Endereço do serviço Python |
| ETL_KEY | Chave de autenticação do ETL |

A chave ETL_KEY deve corresponder à ETL_API_KEY configurada no Python.

Inicie a aplicação:

```bash
mvn spring-boot:run
```

Endereço padrão:

http://localhost:8080

Verifique a disponibilidade da API:

http://localhost:8080/api/health

## 10. Testes e compilação

Execute os testes automatizados:

```bash
mvn test
```

Para gerar o arquivo executável:

```bash
mvn clean package
```

Execute o arquivo JAR:

```bash
java -jar target/cti-provedor-api.jar
```

Os testes auxiliam na verificação das regras de negócio, autenticação e gerenciamento de usuários.

Os testes de integração completa também devem verificar a comunicação com o Python e a persistência no PostgreSQL.

### Validações realizadas

- Testes automatizados de gerenciamento de usuários.
- Testes de revogação de tokens.
- Testes das regras de validação de clientes.
- Testes da comunicação com o serviço Python.
- Integração com o PostgreSQL.
- Consulta dos indicadores e histórico de importações.
- Retorno dos horários de importação explicitamente em UTC.

## 11. Fluxo de funcionamento

**Frontend → Spring Boot → Validação → Python ETL → PostgreSQL**

O frontend envia os registros previamente validados ao backend.

O Spring Boot realiza uma nova validação, verifica as regras de negócio e encaminha os registros aprovados ao Python.

O Python executa o tratamento, os cálculos estatísticos e a persistência dos resultados.

Posteriormente, o backend consulta o PostgreSQL e disponibiliza as informações para o frontend.

## 12. Integração com os demais módulos

O backend faz parte de uma arquitetura integrada composta por:

- **Frontend:** Vue 3, Pinia, Axios e Web Worker.
- **Backend:** Java, Spring Boot e Spring Security.
- **Ciência de Dados:** Python, FastAPI, Pandas e SciPy.
- **Banco de Dados:** Azure PostgreSQL.

Essa integração permite separar a interface, as regras de negócio, a segurança e o processamento analítico.

## 13. Repositório

Código-fonte disponível em:

https://github.com/maikezzk7-spec/CTI

---

**Projeto CTI Insights — Desenvolvimento Back-end | SENAI Roberto Mange — 2026.**

## Atualizacao - Dashboard integrado

O backend disponibiliza os resultados estatisticos
processados pelo Python e armazenados no PostgreSQL.

### Novos endpoints

| Metodo | Endpoint | Finalidade |
|---|---|---|
| GET | /api/dashboard/lotes | Listar importacoes |
| GET | /api/dashboard/estatisticas | Consultar resultados estatisticos |

### Consulta por lote

Os seguintes endpoints aceitam o parametro opcional `loteId`:

- `/api/dashboard/indicadores`
- `/api/dashboard/estatisticas`
- `/api/dashboard/clientes/niveis`
- `/api/dashboard/clientes/segmentos`
- `/api/dashboard/clientes/ufs`
- `/api/dashboard/clientes/resumo`

Exemplo:

`GET /api/dashboard/estatisticas?loteId=3`

Na ausencia do parametro, a consulta prioriza o lote
processado mais recente.

Identificadores invalidos retornam HTTP 400.
Lotes inexistentes retornam HTTP 404.

As consultas utilizam SQL parametrizado e permanecem
protegidas pelos mecanismos de autenticacao da API.

### Validacao tecnica

| Suite | Testes aprovados |
|---|---:|
| ClienteValidacaoServiceTest | 54 |
| PythonEtlServiceTest | 48 |
| RevogacaoTokenServiceTest | 8 |
| UsuarioServiceTest | 12 |
| Total | 122 |

Resultado: zero falhas, zero erros e zero testes ignorados.

Compilacao Maven e geracao do JAR concluidas com sucesso.


## Produção no Render

https://cti-insights-api-3uke.onrender.com

Plano gratuito; pode haver demora após inatividade. Branch `master`.

Docker Java 21. Health: https://cti-insights-api-3uke.onrender.com/api/health. `CORS_ORIGINS=https://cti-insights-0jjk.onrender.com`; `ETL_URL=https://cti-insights-python-mdny.onrender.com/etl`. Configurar cookies Secure em produção e manter segredos no ambiente.

## Referência técnica complementar — arquitetura Java

Spring Web, Security, Data JPA/Hibernate, Bean Validation, JJWT e driver JDBC PostgreSQL, com Java 21 e Spring Boot 3.5. O princípio **never trust the client** exige validar novamente os registros, mesmo que o Vue os tenha aprovado. Java persiste usuários e tokens revogados; a persistência analítica pertence ao Python.

```mermaid
flowchart TD
 R[Requisição] --> F[Spring Security e filtros]
 F --> C[Controller]
 C --> S[Service]
 S --> V[ClienteValidacaoService]
 V --> E[PythonEtlService]
 E --> P[FastAPI]
 S --> D[Repository ou JdbcTemplate]
 D --> DB[(PostgreSQL)]
 C -. erros .-> H[ErroHandler]
```

DTOs delimitam o contrato HTTP; records são usados nos contratos aplicáveis. Injeção por construtor torna dependências explícitas e facilita testes. ErroHandler centraliza respostas de erro; filtros de segurança tratam rejeições antes do controller.

### Mapa de classes

- `controller`: `AdminUsuarioController`, `AuthController`, `DashboardController`, `ErroHandler`, `UploadController`.
- `service`: `AuthService`, `ClienteValidacaoService`, `Colunas`, `DashboardService`, `Datas`, `Padronizacao`, `PythonEtlService`, `RevogacaoTokenService`, `UploadService`, `UsuarioService`, `ClienteValidacaoServiceTest`, `PythonEtlServiceTest`, `RevogacaoTokenServiceTest`, `UsuarioServiceTest`.
- `repository`: `TokenRevogadoRepository`, `UsuarioRepository`.
- `model`: `PerfilUsuario`, `StatusUsuario`, `TokenRevogado`, `Usuario`.
- `dto`: `AuthDtos`, `ClienteDTO`, `UploadDtos`, `UsuarioDto`.
- `config`: `AdminInicial`, `ApiException`, `AppProperties`, `AuthCookieService`, `JwtAuthenticationFilter`, `JwtService`, `RateLimitFilter`, `SecurityConfig`, `SignedCsrfTokenRepository`, `UsuarioDetailsService`.

### Endpoints adicionais

- `GET /api/dashboard/lotes`: lista de importações.
- `GET /api/dashboard/estatisticas`: estatísticas persistidas; aceita `loteId`.
- `GET /api/dashboard/indicadores` e `/api/dashboard/clientes/{niveis,segmentos,ufs,resumo}`: consultas com seleção opcional de lote.
- `GET /api/auth/csrf`: obtenção do token CSRF antes de operações de escrita.
- `PATCH /api/admin/usuarios/{id}/senha` e `/promover`: operações administrativas protegidas.

Tabelas analíticas: `cliente_importado`, `upload_lote`, `estatistica_lote`. Tabelas de segurança: `usuario`, `token_revogado`.
