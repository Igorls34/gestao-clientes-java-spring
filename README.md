# Sistema de Gestão de Clientes

Estudo comparativo de duas implementações do **mesmo domínio e as mesmas regras de
negócio**, para entender na prática o que o Spring resolve sozinho versus o que se
monta à mão em Java puro — com **três interfaces** de acesso.

> **Convenção do projeto:** domínio e casos de uso em **português**; anotações/termos
> técnicos de framework no idioma do framework (inglês).

---

## Índice

1. [Visão geral](#1-visão-geral)
2. [Stack e versões](#2-stack-e-versões)
3. [Estrutura do projeto](#3-estrutura-do-projeto)
4. [Como rodar](#4-como-rodar)
5. [Domínio e regras de negócio](#5-domínio-e-regras-de-negócio)
6. [Módulo 1 — Java puro](#6-módulo-1--java-puro-cliente-core-java)
7. [Módulo 2 — Spring](#7-módulo-2--spring-cliente-api-spring)
8. [API REST](#8-api-rest)
9. [Interface web Thymeleaf (estudo)](#9-interface-web-thymeleaf-estudo)
10. [Frontend SPA (Netlify)](#10-frontend-spa-netlify)
11. [Tratamento de erros](#11-tratamento-de-erros)
12. [Design patterns](#12-design-patterns)
13. [Comparativo](#13-comparativo)
14. [Testes](#14-testes)
15. [Guia de estudo](#15-guia-de-estudo)

---

## 1. Visão geral

CRUD de clientes com regras reais de gestão: cadastro, edição, busca/filtros,
soft delete (arquivar/reativar), notas de atendimento e exportação (CSV/JSON).

| Módulo | Stack | Interface |
|---|---|---|
| [`cliente-core-java/`](./cliente-core-java) | Java puro (JDBC manual, sem framework web/DI) | CLI + exportação |
| [`cliente-api-spring/`](./cliente-api-spring) | Spring Web + Data JPA + Validation + **Thymeleaf** | API REST + **Thymeleaf (estudo)** |
| [`frontend-spa/`](./frontend-spa) | HTML + CSS + JS puro (estático) | **SPA consumindo a API (Netlify)** |

**Três jeitos de ver o mesmo sistema:**

1. **CLI** (`cliente-core-java`) — terminal, Java puro.
2. **Thymeleaf** (`cliente-api-spring`) — *server-side rendering*, mantido **como estudo** do que o Java renderiza no servidor.
3. **SPA** (`frontend-spa`) — **frontend estático** que consome a API REST via `fetch`, feito para deploy no **Netlify**.

O **coração do sistema é idêntico** nos dois módulos Java (domínio, exceções, DTOs,
estratégias de validação e exportação) — só a infraestrutura muda.

---

## 2. Stack e versões

| Item | Versão / detalhe |
|---|---|
| Java | compila para **bytecode 21** (roda no JDK 26) |
| Build | Maven 3.9+ |
| Java puro | `sqlite-jdbc 3.55.0.0`, JUnit 5 (só isso — JSON/CSV feitos à mão) |
| Spring | **Spring Boot 4.1.4** (Web, Data JPA, Validation, Thymeleaf), H2 |
| SPA | HTML + CSS + JS **puro** (sem framework, sem build) |
| Deploy do SPA | **Netlify** (pasta `frontend-spa/`) |

---

## 3. Estrutura do projeto

```
projeto-dio-java/
├── README.md
├── netlify.toml            # deploy do SPA no Netlify (publish = frontend-spa)
├── run.bat / run.sh        # inicia os projetos (core | spring)
├── launcher.bat            # popup: escolhe Java puro ou Spring
├── stop.bat / stop.sh      # encerra a API (processo na porta 8080)
│
├── cliente-core-java/                  # Java puro (estudo)
│   └── src/main/java/com/dio/cliente/  (dominio, aplicacao, infraestrutura, interfaces/cli)
│
├── cliente-api-spring/                 # Spring (API + Thymeleaf — estudo)
│   └── src/main/java/com/dio/cliente/  (dominio @Entity, aplicacao, infraestrutura, interfaces/web)
│       └── infraestrutura/configuracao/ConfiguracaoCors.java   # libera CORS para o SPA
│
└── frontend-spa/                       # SPA estático (deploy no Netlify)
    ├── index.html
    ├── css/style.css                   # design system (mesma linguagem visual)
    └── js/
        ├── config.js                   # API_BASE (URL da API)
        └── app.js                      # consome a API via fetch (CRUD completo)
```

---

## 4. Como rodar

**Java puro / Spring** (como antes):

| Comando | O que faz |
|---|---|
| `run.bat core [sqlite\|memoria]` | CLI do Java puro |
| `run.bat spring` | API + Thymeleaf em `http://localhost:8080` |
| `launcher.bat` | Popup para escolher |
| `stop.bat` | Encerra a API (porta 8080) |

**SPA (estático):** basta servir a pasta `frontend-spa/` e apontar a API no `js/config.js`.

Localmente, o jeito mais simples é um servidor estático:

```bash
# dentro de frontend-spa/
python -m http.server 5500
# ou: npx serve frontend-spa
```

Depois abra `http://localhost:5500` e edite `frontend-spa/js/config.js` com a URL da API
(por padrão `http://localhost:8080`).

**Deploy no Netlify:** conecte o repositório no Netlify — o `netlify.toml` já define
`publish = "frontend-spa"` (sem build). Só não esqueça de apontar o `API_BASE` para a
**API pública** (o SPA no Netlify não alcança `localhost` nem a sua LAN).

---

## 5. Domínio e regras de negócio

**`Cliente`**: `id`, `nome`, `documento` (CPF/CNPJ), `telefone`, `email`, `origem`,
`status`, `ativo` (soft delete), `criadoEm`, `atualizadoEm`.

**`Nota`**: `id`, `clienteId`, `texto`, `criadoEm`.

**`StatusCliente`** (enum): `LEAD` → `ATIVO` → `PAUSADO` → `ENCERRADO`.

Regras: documento normalizado (só dígitos) e validado por **dígito verificador real**
(CPF=11, CNPJ=14); duplicidade rejeitada; soft delete sem apagar histórico; mudança de
status dispara `EventoStatusClienteAlterado`; transições inválidas lançam exceção.

---

## 6. Módulo 1 — Java puro (`cliente-core-java`)

Sem frameworks: DI manual, JDBC na mão, JSON/CSV na mão. Camadas `dominio → aplicacao
→ infraestrutura → interfaces/cli`. `AplicacaoCli` é o Composition Root; `ServicoClienteLogging`
é o Decorator; `PublicadorEventosDominio` é o Observer manual.

---

## 7. Módulo 2 — Spring (`cliente-api-spring`)

Mesmo domínio, infraestrutura resolvida pelo framework: `@Service`/`@Component`,
`JpaRepository` (derived queries), `@Transactional`, Bean Validation,
`ApplicationEventPublisher` + `@EventListener`, `@RestControllerAdvice`.

---

## 8. API REST

Base: `http://localhost:8080`.

| Método | Rota | Sucesso |
|---|---|---|
| `POST` | `/clientes` | `201` |
| `PUT` | `/clientes/{id}` | `200` |
| `GET` | `/clientes/{id}` | `200` |
| `GET` | `/clientes?termo=&status=&ativo=` | `200` |
| `POST` | `/clientes/{id}/arquivar` / `reativar` | `204` |
| `POST` | `/clientes/{id}/notas` | `201` |
| `GET` | `/clientes/{id}/notas` | `200` |
| `GET` | `/exportacoes/clientes?formato=csv\|json` | `200` |

Exemplo:

```bash
curl -X POST http://localhost:8080/clientes \
  -H "Content-Type: application/json" \
  -d '{"nome":"Maria Silva","documento":"111.444.777-35","email":"maria@exemplo.com"}'
```

---

## 9. Interface web Thymeleaf (estudo)

*Server-side rendering* servida em `http://localhost:8080/` — o Java monta o HTML.
É a versão **didática** (mostra o Spring devolvendo views). Rotas em `/web/clientes/**`.
Templates em `templates/clientes/`, com design system em `static/css` e `static/js`.

> Detalhe didático: records são imutáveis e não servem para `th:field`; o binding dos
> formulários usa o bean mutável `ClienteForm`.

---

## 10. Frontend SPA (Netlify)

**Frontend 100% estático** (HTML + CSS + JS puro, sem framework e sem build) que
**consome a API REST via `fetch`**. É a interface feita para o **Netlify**.

- **`js/config.js`** → define `API_BASE` (URL da API).
- **`js/app.js`** → CRUD completo: listar, buscar/filtrar, paginar, criar, editar,
  arquivar/reativar, notas e exportar — tudo client-side.
- **CORS:** o backend libera qualquer origem em `ConfiguracaoCors` (para estudo). Em
  produção, restrinja a origem do Netlify.

### Deploy no Netlify

1. Faça push deste repositório para o GitHub.
2. No Netlify: **Add new site → Import an existing project**.
3. O `netlify.toml` já define o diretório de publicação (`frontend-spa`), sem build.
4. Edite `frontend-spa/js/config.js` apontando `API_BASE` para a **API pública**.

> ⚠️ **Requisito:** o SPA no Netlify só funciona se a API estiver **publicamente
> acessível** (host de JVM com domínio/HTTPS). Não alcança `localhost` nem IPs de LAN.

---

## 11. Tratamento de erros

| Exceção | HTTP |
|---|---|
| `ClienteNaoEncontradoException` | `404` |
| `DocumentoDuplicadoException` / `OperacaoInvalidaException` | `409` |
| `DocumentoInvalidoException` / `DadosInvalidosException` | `400` |
| Bean Validation | `400` + campos |

Corpo de erro: `{ timestamp, status, erro, mensagem, campos }`.

---

## 12. Design patterns

| Pattern | Java puro | Spring | Justificativa |
|---|---|---|---|
| Repository | `RepositorioCliente` (porta) + EmMemória/JDBC | `JpaRepository` | isola a persistência |
| DTO + Mapper | records + `MapeadorCliente` (static) | idem (`@Component`) | entidade não vaza |
| Strategy | CPF/CNPJ; CSV/JSON | idem | variação real de algoritmo |
| Factory | `FabricaRepositorio` | auto-config | escolha por configuração |
| Builder | `ConstrutorCliente` | idem | defaults + fluente |
| Observer / Event | `PublicadorEventosDominio` | `ApplicationEventPublisher` + `@EventListener` | auditoria de status |
| Decorator | `ServicoClienteLogging` | AOP (`@Around`) | logging sem mexer no serviço |

---

## 13. Comparativo

| Preocupação | Java puro | Spring |
|---|---|---|
| Injeção de dependência | Manual | Container |
| Serialização JSON | Na mão | Jackson |
| Validação | Manual | Bean Validation |
| Transações | JDBC manual | `@Transactional` |
| Persistência | SQL na mão | Spring Data JPA |
| Schemas | `CREATE TABLE` manual | `ddl-auto=update` |
| Eventos | Observer manual | `ApplicationEventPublisher` |
| Erros | `try/catch` no CLI | `@RestControllerAdvice` |

---

## 14. Testes

| Projeto | Quantidade | Cobertura |
|---|---|---|
| `cliente-core-java` | 27 | negócio, duplicidade, status+evento, exportação, JDBC/SQLite |
| `cliente-api-spring` | 11 | API (CRUD/erros/export) + web Thymeleaf |

Rodando: `mvn test` na raiz (agregador) roda os **38 testes**.

---

## 15. Guia de estudo

| Para estudar | Puro | Spring |
|---|---|---|
| Montagem de dependências | `AplicacaoCli.java` | `ClienteApiSpringApplication.java` |
| Casos de uso | `ServicoClienteImpl.java` | `ServicoCliente.java` |
| Persistência | `RepositorioClienteJdbc.java` | `ClienteRepository.java` |
| Eventos | `PublicadorEventosDominio.java` | `OuvinteLogEventos.java` |
| Erros | `MenuCliente.java` (try/catch) | `TratadorExcecoesGlobal.java` |
| **Frontend** | — | `frontend-spa/js/app.js` (SPA) vs `templates/clientes/*.html` (Thymeleaf) |
