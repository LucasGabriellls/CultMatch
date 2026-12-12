# CultMatch

Plataforma full-stack de fomento cultural que cruza o perfil jurídico, territorial e artístico de agentes culturais (*Proponentes*) com os requisitos técnicos de editais publicados por gestores (*Curadores*), entregando diagnósticos auditáveis de elegibilidade.

## Sumário

1. [Arquitetura e Padrões de Projeto](#arquitetura-e-padrões-de-projeto)
2. [Tecnologias Utilizadas](#tecnologias-utilizadas)
3. [Estrutura do Repositório](#estrutura-do-repositório)
4. [Como Executar o Projeto](#como-executar-o-projeto)
5. [Guia de Utilização da Aplicação](#guia-de-utilização-da-aplicação)
6. [Referência Rápida da API](#referência-rápida-da-api)

---

## Arquitetura e Padrões de Projeto

O sistema segue uma arquitetura desacoplada **Cliente-Servidor (RESTful API + SPA)** orientada a domínio e princípios **SOLID**:

### Backend (`cultmatch-api`)
* **Arquitetura em Camadas:** Separação estrita entre `Controller` (contratos HTTP e validação Bean Validation), `Service` (regras de negócio e transações), `Mapper` (conversão DTO/Entidade em tempo de compilação com MapStruct) e `Repository` (persistência JPA com consultas dinâmicas JPQL).
* **Padrão Strategy (Motor de Elegibilidade):** Cada critério legal de edital é isolado em um `@Component` independente implementando `EligibilityStrategy` (`LocationStrategy`, `LegalNatureStrategy`, `ExperienceStrategy`, `CnaeStrategy`, `DeadlineStrategy`). O `MatchService` recebe todas as estratégias via injeção de dependência (`List<EligibilityStrategy>`) e as executa sem *short-circuit*, garantindo diagnósticos completos e aderência ao **Princípio Aberto/Fechado (OCP)**.
* **Determinismo Temporal (`java.time.Clock`):** Injeção de `Clock` configurado no fuso `America/Maceio` para avaliação precisa de vigência de editais e testabilidade unitária.
* **Segurança Stateless (RBAC + JWT):** Autenticação via tokens JWT e controle de acesso baseado em papéis (`PROPONENT` e `CURATOR`) através da cadeia de filtros do Spring Security, com suporte a *seed* inicial configurável de curador via variáveis de ambiente.

### Frontend (`app/web`)
* **Single Page Application (SPA):** Desenvolvida em React com separação entre camada de serviços HTTP (`services/`), gerenciamento global de sessão (`AuthContext`), proteção de rotas (`ProtectedRoute`) e componentes visuais reativos.

---

## Tecnologias Utilizadas

| Camada | Tecnologias |
| :--- | :--- |
| **Backend** | Java 25, Spring Boot 4.2.0, Spring Security (JWT), Spring Data JPA, MapStruct, Lombok, Flyway |
| **Frontend** | React, Vite, JavaScript (ES6+), CSS Modules / Tailwind |
| **Banco de Dados** | PostgreSQL e H2 em memória (testes) |
| **Infraestrutura & Testes** | Docker, Docker Compose, JUnit 5, Mockito, MockMvc |

---

## Estrutura do Repositório

```text
CultMatch/
├── cultmatch-api/                 # API REST em Java 25 + Spring Boot
│   ├── src/main/java/.../
│   │   ├── config/                # SecurityConfig, CORS, ClockConfig, CuratorSeed
│   │   ├── controller/            # Endpoints REST (/api/v1/...)
│   │   ├── dto/                   # Contratos imutáveis (Java Records)
│   │   ├── entity/                # Entidades JPA e Enums de domínio
│   │   ├── exception/             # Tratamento global (@RestControllerAdvice)
│   │   ├── mapper/                # Interfaces MapStruct
│   │   ├── repository/            # Repositórios Spring Data JPA
│   │   └── service/               # Regras de negócio e Motor Strategy
│   ├── src/main/resources/
│   │   └── db/migration/          # Scripts versionados Flyway
│   └── src/test/                  # Testes unitários e de integração
├── app/web/                       # Aplicação Frontend em React
│   └── src/
│       ├── components/            # Componentes reutilizáveis de UI
│       ├── context/               # AuthContext (sessão e permissões)
│       ├── pages/                 # Vitrine, Detalhes, Matches, Curadoria
│       └── services/              # Cliente HTTP e integração com a API
└── docker-compose.yml             # Orquestração completa (DB + API + Web)
```

---

## Como Executar o Projeto

### Configuração de Variáveis de Ambiente (`.env`)

Antes de subir a aplicação, crie um arquivo `.env` na raiz do repositório contendo todas as chaves obrigatórias abaixo:

```env
# Banco de Dados Local (Docker)
POSTGRES_DB=cultmatch
POSTGRES_USER=cultmatch
POSTGRES_PASSWORD=cultmatch
POSTGRES_PORT=5433

# Perfil e Conexão Spring Boot
SPRING_PROFILES_ACTIVE=prod
DB_SCHEMA=prod
DB_URL=jdbc:postgresql://localhost:5433/cultmatch?currentSchema=prod
DB_USERNAME=cultmatch
DB_PASSWORD=cultmatch

# API e Autenticação JWT
API_PORT=8080
JWT_SECRET=cultmatch-dev-super-secret-key-with-at-least-32-bytes-2026
JWT_EXPIRATION_MS=86400000

# Seed Inicial do Curador
CULTMATCH_CURATOR_SEED_ENABLED=true
CULTMATCH_CURATOR_EMAIL=curador@cultmatch.al.gov.br
CULTMATCH_CURATOR_PASSWORD=Curador@2026

# Frontend Web
VITE_API_URL=http://localhost:8080
WEB_PORT=3000
```

> **Nota:** Caso utilize um banco PostgreSQL externo gerenciado, substitua `DB_URL`, `DB_USERNAME` e `DB_PASSWORD` pela string JDBC correspondente mantendo o parâmetro `currentSchema=prod`.

---

### Opção 1: Via Docker Compose (Recomendado)

Certifique-se de ter o **Docker** e o **Docker Compose** instalados.

1. Clone o repositório e configure o `.env`:
   ```bash
   git clone https://github.com/LucasGabriellls/CultMatch.git
   cd CultMatch
   ```

2. Suba os containers:
   ```bash
   docker compose up --build -d
   ```

3. Acesse os serviços:
   * **Frontend (Aplicação Web):** `http://localhost:3000`
   * **Backend (API REST):** `http://localhost:8080`

---

### Opção 2: Execução Manual (Desenvolvimento Local)

#### 1. Backend (`cultmatch-api`)
* **Pré-requisitos:** JDK 25+ e Maven 3.9+ (ou `./mvnw`).

```bash
cd cultmatch-api
./mvnw spring-boot:run
```
*(O Flyway executará automaticamente as migrations no schema configurado e criará o usuário curador caso `CULTMATCH_CURATOR_SEED_ENABLED=true`.)*

#### 2. Frontend (`app/web`)
* **Pré-requisitos:** Node.js 20+ e npm.

```bash
cd app/web
npm install
npm run dev
```

---

## Guia de Utilização da Aplicação

### Fluxo 1: Visitante (Consulta Pública)
1. Acesse a página inicial (**Vitrine de Editais**) em `http://localhost:3000`.
2. Utilize a barra de filtros combinados para buscar oportunidades por **Esfera** (`Municipal`, `Estadual`, `Federal`), **UF**, **Município**, **Área Artística** ou **Status** (`Aberto` / `Encerrado`).
3. Clique em qualquer edital para visualizar teto financeiro, prazo limite, link oficial e requisitos exigidos.

### Fluxo 2: Proponente Cultural (Agente Artístico)
1. Clique em **Criar Conta** e selecione o perfil de **Proponente**.
2. Preencha seus dados de atuação:
   * **Natureza Jurídica:** Pessoa Física, MEI, Associação, Cooperativa, etc.
   * **Localização:** Estado (UF) e Município de atuação.
   * **Área Artística:** Ex.: `Música`, `Teatro`, `Multilinguagem`.
   * **Experiência (anos)** e **CNAEs** (caso possua CNPJ/MEI, separados por vírgula).
3. Após fazer login, acesse a aba **Meus Matches** (ou clique em **Verificar Elegibilidade** dentro de um edital).
4. Analise o diagnóstico gerado pelo motor:
   * **Badge Verde (`Elegível - 100%`):** Você atende a todos os critérios do edital e pode prosseguir para o link oficial de inscrição.
   * **Badge de Alerta (`Inelegível`):** Confira a lista detalhada abaixo do título para identificar exatamente qual critério bloqueou a candidatura (ex.: *tempo de experiência insuficiente* ou *natureza jurídica não aceita*).
5. Caso atualize seu CNPJ, endereço ou tempo de atuação na tela de **Perfil**, os matches são recalculados instantaneamente.

### Fluxo 3: Curador (Gestor de Editais)
1. Faça login utilizando as credenciais configuradas no `.env` (`CULTMATCH_CURATOR_EMAIL` / `CULTMATCH_CURATOR_PASSWORD`).
2. Acesse o painel **Curadoria / Cadastrar Edital**.
3. Preencha os metadados do chamamento público:
   * Título, Esfera, UF, Município, Área Artística, Teto Financeiro e Link Oficial.
   * **Prazo de Inscrição:** Data limite para submissões.
   * **Naturezas Jurídicas Aceitas:** Marque quais enquadramentos podem concorrer.
   * **Experiência Mínima** e **CNAEs Permitidos** (opcional, separados por vírgula).
4. Clique em **Criar Edital** para publicá-lo imediatamente na vitrine e no motor de match.
5. Caso um edital seja suspenso ou finalizado antecipadamente, utilize a ação **Encerrar Edital** no painel administrativo.

---

## Referência Rápida da API

| Método | Endpoint | Acesso | Descrição |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Público | Autentica usuário e retorna token JWT |
| `POST` | `/api/v1/users/register` | Público | Cadastra novo proponente cultural |
| `GET` | `/api/v1/funding-calls` | Público | Lista editais com suporte a filtros via query params |
| `GET` | `/api/v1/funding-calls/{id}` | Público | Detalha um edital específico |
| `POST` | `/api/v1/funding-calls` | `CURATOR` | Cadastra um novo edital no sistema |
| `PATCH` | `/api/v1/funding-calls/{id}/close` | `CURATOR` | Encerra manualmente um edital ativo |
| `GET` | `/api/v1/matches` | `PROPONENT` | Executa o motor Strategy e retorna diagnósticos |
| `PUT` | `/api/v1/proponents/me` | `PROPONENT` | Atualiza os dados cadastrais do proponente logado |
