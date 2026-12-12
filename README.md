# CultMatch — Plataforma Inteligente de Fomento Cultural e Elegibilidade

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![React](https://img.shields.io/badge/React-18+-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Neon_DB-316192?style=for-the-badge&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

O **CultMatch** é uma plataforma full-stack desenvolvida para democratizar e automatizar o acesso a políticas públicas de fomento à cultura no Brasil (como a Política Nacional Aldir Blanc — PNAB, Lei Paulo Gustavo e Lei Rouanet). 

Por meio de um **Motor de Elegibilidade baseado no Padrão Strategy**, o sistema cruza o perfil jurídico, territorial e artístico de agentes culturais (*Proponentes*) com os critérios técnicos de editais publicados por gestores (*Curadores*), entregando um diagnóstico transparente e auditável sobre aptidão e eventuais pendências antes da submissão.

---

## Sumário

1. [Problema e Solução](#problema-e-solução)
2. [Arquitetura e Padrões de Projeto](#arquitetura-e-padrões-de-projeto)
3. [Tecnologias Utilizadas](#tecnologias-utilizadas)
4. [Estrutura do Repositório](#estrutura-do-repositório)
5. [Como Executar o Projeto](#como-executar-o-projeto)
6. [Guia de Utilização da Aplicação](#guia-de-utilização-da-aplicação)
7. [Referência Rápida da API](#referência-rápida-da-api)

---

## Problema e Solução

* **O Problema:** Editais culturais possuem dezenas de restrições cruzadas (esfera municipal/estadual/federal, natureza jurídica permitida, tempo mínimo de comprovação cultural, CNAEs específicos e prazos). Artistas e produtores independentes frequentemente perdem tempo elaborando projetos para editais nos quais são inabilitados documentalmente logo na triagem.
* **A Solução:** O CultMatch centraliza os editais em uma vitrine filtrável e realiza uma triagem automática em tempo real, informando a porcentagem de compatibilidade, os requisitos já atendidos (`✓`) e o motivo exato de qualquer bloqueio (`✕`).

---

## Arquitetura e Padrões de Projeto

O sistema segue uma arquitetura desacoplada **Cliente-Servidor (RESTful API + SPA)** orientada a domínio e princípios **SOLID**:

### Backend (`cultmatch-api`)
* **Arquitetura em Camadas:** Separação estrita entre `Controller` (contratos HTTP e validação Bean Validation), `Service` (regras de negócio e transações), `Mapper` (conversão DTO/Entidade em tempo de compilação com MapStruct) e `Repository` (persistência JPA com consultas dinâmicas JPQL).
* **Padrão Strategy (Motor de Elegibilidade):** Cada critério legal de edital é isolado em um `@Component` independente implementando `EligibilityStrategy` (`LocationStrategy`, `LegalNatureStrategy`, `ExperienceStrategy`, `CnaeStrategy`, `DeadlineStrategy`). O `MatchService` recebe todas as estratégias via injeção de dependência (`List<EligibilityStrategy>`) e as executa sem *short-circuit*, garantindo diagnósticos completos e aderência ao **Princípio Aberto/Fechado (OCP)**.
* **Determinismo Temporal (`java.time.Clock`):** Injeção de `Clock` configurado no fuso `America/Maceio` para avaliação precisa de vigência de editais e testabilidade unitária.
* **Segurança Stateless (RBAC + JWT):** Autenticação via tokens JWT e controle de acesso baseado em papéis (`PROPONENT` e `CURATOR`) através da cadeia de filtros do Spring Security.

### Frontend (`app/web`)
* **Single Page Application (SPA):** Desenvolvida em React com separação entre camada de serviços HTTP (`services/`), gerenciamento global de sessão (`AuthContext`), proteção de rotas (`ProtectedRoute`) e componentes visuais reativos.

---

## Tecnologias Utilizadas

| Camada | Tecnologias |
| :--- | :--- |
| **Backend** | Java 25, Spring Boot 4.2.0, Spring Security (JWT), Spring Data JPA, MapStruct, Lombok, Flyway |
| **Frontend** | React, Vite, JavaScript (ES6+), CSS Modules / Tailwind |
| **Banco de Dados** | PostgreSQL (Neon Cloud em produção / H2 em memória para testes) |
| **Infraestrutura & Testes** | Docker, Docker Compose, JUnit 5, Mockito, MockMvc |

---

## Estrutura do Repositório

```text
CultMatch/
├── cultmatch-api/                 # API REST em Java 25 + Spring Boot
│   ├── src/main/java/.../
│   │   ├── config/                # SecurityConfig, CORS, ClockConfig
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

### Opção 1: Via Docker Compose (Recomendado)

Certifique-se de ter o **Docker** e o **Docker Compose** instalados.

1. Clone o repositório:
   ```bash
   git clone https://github.com/LucasGabriellls/CultMatch.git
   cd CultMatch
   ```

2. Configure as variáveis de ambiente (crie um arquivo `.env` na raiz com base no `.env.example`, se aplicável):
   ```env
   DB_URL=jdbc:postgresql://db:5432/cultmatch
   DB_USERNAME=postgres
   DB_PASSWORD=postgres
   JWT_SECRET=sua_chave_secreta_super_segura_com_32_caracteres
   VITE_API_URL=http://localhost:8080
   ```

3. Suba os containers:
   ```bash
   docker compose up --build -d
   ```

4. Acesse os serviços:
   * **Frontend (Aplicação Web):** `http://localhost:5173` (ou `http://localhost:3000`, conforme mapeamento do Compose)
   * **Backend (API REST):** `http://localhost:8080`

---

### Opção 2: Execução Manual (Desenvolvimento Local)

#### 1. Backend (`cultmatch-api`)
* **Pré-requisitos:** JDK 25+ e Maven 3.9+ (ou `./mvnw`).
```bash
cd cultmatch-api
./mvnw spring-boot:run
```
*(Por padrão, o Flyway aplicará automaticamente as migrations de banco na inicialização).*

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
1. Acesse a página inicial (**Vitrine de Editais**).
2. Utilize a barra de filtros combinados para buscar oportunidades por **Esfera** (`Municipal`, `Estadual`, `Federal`), **UF**, **Município**, **Área Artística** ou **Status** (`Aberto` / `Encerrado`).
3. Clique em qualquer edital para visualizar teto financeiro, prazo limite, link oficial e requisitos exigidos.

### Fluxo 2: Proponente Cultural (Agente Artístico)
1. Clique em **Criar Conta** e selecione o perfil de **Proponente**.
2. Preencha seus dados reais de atuação:
   * **Natureza Jurídica:** Pessoa Física, MEI, Associação, Cooperativa, etc.
   * **Localização:** Estado (UF) e Município de atuação.
   * **Área Artística:** Ex.: `Música`, `Teatro`, `Multilinguagem`.
   * **Experiência (anos)** e **CNAEs** (caso possua CNPJ/MEI).
3. Após fazer login, acesse a aba **Meus Matches** (ou clique em **Verificar Elegibilidade** dentro de um edital).
4. Analise o diagnóstico gerado pelo motor:
   * **Badge Verde (`Elegível - 100%`):** Você atende a todos os critérios do edital e pode prosseguir para o link oficial de inscrição.
   * **Badge de Alerta (`Inelegível`):** Confira a lista detalhada abaixo do título para identificar exatamente qual critério bloqueou a candidatura (ex.: *tempo de experiência insuficiente* ou *natureza jurídica não aceita*).
5. Caso atualize seu CNPJ, endereço ou tempo de atuação na tela de **Perfil**, os matches são recalculados instantaneamente.

### Fluxo 3: Curador (Gestor de Editais)
1. Faça login com uma conta com papel `CURATOR`.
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

---

