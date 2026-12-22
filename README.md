# CultMatch

Plataforma de tecnologia social que aproxima agentes culturais de oportunidades públicas de fomento.
Transforma requisitos de editais em diagnósticos de elegibilidade explicáveis, determinísticos e auditáveis.

**Produção:** [https://cultmatch.me](https://cultmatch.me)

![Java 25](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot 4.2](https://img.shields.io/badge/Spring_Boot-4.2-6DB33F?logo=springboot&logoColor=white)
![React 19](https://img.shields.io/badge/React-19-149ECA?logo=react&logoColor=white)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)
![Apache License 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)

<a id="cabecalho-e-badges"></a>
## 1. Cabeçalho e Badges

O CultMatch é uma aplicação full-stack de interesse público voltada à descoberta e análise de oportunidades de fomento cultural. O código-fonte está organizado como monorepo com API Java/Spring Boot e aplicação web React.

<a id="sumario-navegavel"></a>
## 2. Sumário Navegável

1. [Cabeçalho e Badges](#cabecalho-e-badges)
2. [Sumário Navegável](#sumario-navegavel)
3. [Visão Geral e Problema Resolvido](#visao-geral-e-problema-resolvido)
4. [Arquitetura e Padrões de Projeto](#arquitetura-e-padroes-de-projeto)
5. [Stack Tecnológica](#stack-tecnologica)
6. [Estrutura do Monorepo](#estrutura-do-monorepo)
7. [Como Executar Localmente](#como-executar-localmente)
8. [Guia de Variáveis de Ambiente](#guia-de-variaveis-de-ambiente)
9. [Referência Rápida da API](#referencia-rapida-da-api)
10. [Roadmap Técnico](#roadmap-tecnico)
11. [Licença e Autoria](#licenca-e-autoria)

<a id="visao-geral-e-problema-resolvido"></a>
## 3. Visão Geral e Problema Resolvido

Agentes culturais frequentemente precisam interpretar regras jurídicas e operacionais distribuídas em editais: natureza jurídica aceita, território de atuação, tempo mínimo de experiência, CNAEs e prazo de inscrição. A complexidade e a diversidade desses critérios podem dificultar a identificação de oportunidades compatíveis, especialmente no contexto da Política Nacional Aldir Blanc (PNAB) e do Marco Regulatório do Fomento à Cultura (Lei nº 14.903/2024).

O CultMatch representa critérios cadastrados nos editais como regras determinísticas e avalia cada proponente individualmente. O resultado identifica critérios atendidos e não atendidos, inclui justificativas e sugestões, e encaminha o usuário ao link oficial do edital. A avaliação apoia a análise do proponente; não substitui a leitura do instrumento oficial nem constitui parecer jurídico.

Hoje, o cadastro contempla proponentes como pessoa física, MEI e associação, além de critérios de natureza jurídica, abrangência geográfica, experiência e CNAE. Outras naturezas e regras previstas no marco legal ainda dependem de implementação e validação.

<a id="arquitetura-e-padroes-de-projeto"></a>
## 4. Arquitetura e Padrões de Projeto

```mermaid
flowchart LR
    client["Navegador / Cliente"]
    edge["Nginx na borda de produção<br/>HTTPS"]
    webNginx["Nginx do container web<br/>HTTP :80"]
    react["Frontend React<br/>SPA"]
    api["API Spring Boot<br/>REST :8080"]
    db[("PostgreSQL 17")]
    acl["ACL / adaptador CultBR<br/>planejado"]
    cultbr["API pública Portal CultBR<br/>back.portal.cultbr.cultura.gov.br"]

    client -->|HTTPS| edge
    edge -->|conteúdo web| webNginx
    webNginx --> react
    edge -->|rotas da API, quando configuradas| api
    client -.->|VITE_API_URL na execução local| api
    api --> db
    api -.-> acl
    acl -.-> cultbr
```

O diagrama representa a visão lógica de produção e desenvolvimento. No repositório, o Compose publica o serviço web Nginx na porta HTTP 3000 e a API diretamente na porta 8080; não há configuração versionada de proxy reverso HTTPS ou Certbot. O `nginx.conf` do frontend serve os arquivos da SPA e encaminha rotas do cliente para `index.html`. A integração com CultBR aparece como evolução planejada, não como fluxo atualmente implementado.

- **Camadas com influência de DDD:** controllers e DTOs formam a interface HTTP; services coordenam casos de uso; entidades e critérios encapsulam estado e regras; repositories e migrations suportam persistência. O código não constitui uma separação estrita de camadas de domínio e infraestrutura.
- **Critérios polimórficos (Strategy):** `EligibilityCriterion` define a avaliação e critérios concretos implementam natureza jurídica, experiência, território e CNAE. `FundingCall` compõe esses critérios e agrega os resultados sem encerrar a avaliação no primeiro impedimento, permitindo explicar cada decisão. É uma aplicação de estratégia por composição de objetos de critério, não um registro de estratégias injetadas pelo Spring.
- **Composição no domínio:** o edital constrói e combina objetos de critério independentes, mantendo cada regra localizada e substituível sem criar hierarquias de herança para as variações.
- **Diagnóstico auditável:** a resposta de matching apresenta resultado geral, critérios aprovados/reprovados, justificativas e sugestões. A avaliação de prazo também considera o estado de vigência do edital.
- **Segurança stateless:** Spring Security não mantém sessão de servidor; o cliente envia JWT nas chamadas autenticadas. Há papéis `PROPONENT` e `CURATOR`, senha armazenada com BCrypt e verificações de titularidade para os dados e matches do proponente.
- **Camada Anticorrupção (ACL):** o adaptador para normalizar dados externos do Portal CultBR ainda não existe no código. Quando implementado, deve isolar o modelo externo do domínio interno.

O motor atual não avalia instrumento jurídico PNAB (como Termo de Execução Cultural, premiação, bolsa ou subsídio), cotas ou faixas de fomento. Esses elementos não devem ser interpretados como cobertos pelo diagnóstico atual.

<a id="stack-tecnologica"></a>
## 5. Stack Tecnológica

| Camada | Tecnologia | Versão declarada | Responsabilidade |
| :--- | :--- | :--- | :--- |
| Backend | Java | 25 | Linguagem e runtime da API |
| Backend | Spring Boot / Spring Web MVC | 4.2.0 | Aplicação e endpoints REST |
| Backend | Spring Security + JJWT | Spring Boot 4.2.0 / JJWT 0.12.6 | Autorização, autenticação e tokens JWT |
| Backend | Spring Data JPA / Hibernate | Gerenciada pelo Spring Boot | Persistência e mapeamento objeto-relacional |
| Backend | Flyway | Gerenciada pelo Spring Boot | Versionamento e aplicação de migrations SQL |
| Backend | MapStruct / Lombok | 1.6.3 / gerenciada pelo Spring Boot | Mapeamento de DTOs e redução de código repetitivo |
| Frontend | React / React DOM | 19.3.1 | Interface da aplicação |
| Frontend | Vite | 8.4.0 | Servidor de desenvolvimento e build da SPA |
| Frontend | React Router DOM | 7.18.7 | Navegação e rotas da aplicação |
| Frontend | Axios | 1.22.0 | Comunicação HTTP com a API |
| Frontend | CSS | Sem versão de pacote | Estilos globais, por página e por componente |
| Banco de Dados | PostgreSQL | 17 (`postgres:17-alpine`) | Persistência relacional |
| Infraestrutura/DevOps | Docker / Docker Compose | Imagens versionadas no projeto | Build multi-stage e execução local dos serviços |
| Infraestrutura/DevOps | Nginx | `alpine`, sem tag de versão fixada | Servir os arquivos de produção do frontend |
| Infraestrutura/DevOps | VM Linux Microsoft Azure / Nginx / Certbot | Ambiente de produção informado; provisionamento e versões não definidos no repositório | Hospedagem e terminação TLS fora do Compose versionado |
| Documentação & Testes | SpringDoc OpenAPI | 3.0.3 | Especificação OpenAPI e Swagger UI |
| Documentação & Testes | JUnit Jupiter / Mockito | Dependências de teste do Spring Boot | Testes unitários e de contexto da API |

<a id="estrutura-do-monorepo"></a>
## 6. Estrutura do Monorepo

```text
CultMatch/
├── app/
│   ├── api/
│   │   ├── .mvn/                       # Maven Wrapper
│   │   ├── src/main/java/com/edu/ifal/cultmatch/
│   │   │   ├── config/                 # Configuração e seed inicial do curador
│   │   │   ├── controller/             # Endpoints REST
│   │   │   ├── dto/                    # Contratos de entrada e saída
│   │   │   ├── entity/                 # Entidades e critérios de elegibilidade
│   │   │   ├── enums/                  # Papéis, natureza jurídica e status
│   │   │   ├── exception/              # Exceções e tratamento global
│   │   │   ├── mapper/                 # Mapeadores MapStruct
│   │   │   ├── repository/             # Acesso a dados e especificações
│   │   │   ├── security/               # JWT e controle de titularidade
│   │   │   └── service/                # Casos de uso e regras de aplicação
│   │   ├── src/main/resources/
│   │   │   └── db/migration/           # Migrations Flyway SQL
│   │   ├── src/test/                   # Testes da API
│   │   ├── Dockerfile                  # Build multi-stage da API
│   │   ├── mvnw, mvnw.cmd              # Maven Wrapper para Unix e Windows
│   │   └── pom.xml
│   └── web/
│       ├── public/                     # Recursos estáticos
│       ├── src/
│       │   ├── components/             # Componentes reutilizáveis
│       │   ├── contexts/               # Contexto de autenticação
│       │   ├── pages/                  # Telas de proponente e curadoria
│       │   ├── routes/                 # Rotas públicas e protegidas
│       │   ├── services/               # Cliente HTTP e serviços da API
│       │   └── styles/                 # Tokens e estilos globais
│       ├── Dockerfile                  # Build multi-stage e imagem Nginx
│       ├── nginx.conf                  # Fallback SPA para index.html
│       └── package.json
├── docker-compose.yml                  # PostgreSQL, API e frontend
├── .env.example                        # Modelo de configuração local
├── LICENSE                             # Apache License 2.0
└── NOTICE                              # Autoria e contexto institucional
```

<a id="como-executar-localmente"></a>
## 7. Como Executar Localmente

### Pré-requisitos

- Docker com Docker Compose.
- JDK 25 para executar a API fora de containers.
- Node.js 22 ou superior e npm para executar o frontend fora de containers.
- Git.

### Modo 1 — Containerizado (recomendado)

Na raiz do repositório:

```bash
git clone https://github.com/LucasGabriellls/CultMatch.git
cd CultMatch
cp .env.example .env
```

Revise o `.env` e substitua os valores de desenvolvimento por credenciais próprias, em especial `POSTGRES_PASSWORD`, `DB_PASSWORD`, `JWT_SECRET` e a senha inicial do curador. Em seguida:

```bash
docker compose up --build -d
```

Com os valores de porta padrão do Compose, os serviços ficam disponíveis em:

| Serviço | URL / Porta local |
| :--- | :--- |
| Frontend (Nginx) | `http://localhost:3000` |
| API Spring Boot | `http://localhost:8080` |
| PostgreSQL | `localhost:5433` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI JSON | `http://localhost:8080/v3/api-docs` |

As portas externas podem ser alteradas por `WEB_PORT`, `API_PORT` e `POSTGRES_PORT`. O Compose configura a API para acessar o banco pelo nome do serviço `db` na rede padrão do projeto; o valor `DB_URL` do `.env` é usado na execução direta da API, não substitui essa URL interna no Compose.

### Modo 2 — Desenvolvimento local (híbrido)

Suba apenas o PostgreSQL em container a partir da raiz:

```bash
docker compose up -d db
```

Execute a API em outro terminal, usando JDK 25. Os defaults do perfil `dev` apontam para `localhost:5433`, banco e usuário `cultmatch`, schema `dev`:

```bash
cd app/api
./mvnw spring-boot:run
```

No Windows, use `.\mvnw.cmd spring-boot:run`. Se alterar usuário, senha ou schema do PostgreSQL, configure `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` e `DB_SCHEMA` no ambiente da API.

Execute o frontend em um terceiro terminal:

```bash
cd app/web
npm ci
npm run dev
```

O Vite disponibiliza a aplicação em `http://localhost:5173`. O `vite.config.js` carrega variáveis do `.env` na raiz do repositório; `VITE_API_URL` deve apontar para a API, cujo padrão é `http://localhost:8080`. A API permite CORS para as origens locais `localhost:5173` e `localhost:3000`.

<a id="guia-de-variaveis-de-ambiente"></a>
## 8. Guia de Variáveis de Ambiente

A tabela cobre todas as chaves de `.env.example`. Os exemplos com marcadores são valores a definir localmente e não segredos para reutilização. No Compose, quase todas as variáveis têm fallback de desenvolvimento; em produção, defina credenciais e chaves seguras explicitamente.

| Variável | Descrição | Exemplo / padrão de desenvolvimento | Obrigatoriedade |
| :--- | :--- | :--- | :--- |
| `POSTGRES_DB` | Nome do banco criado pelo container PostgreSQL. | `cultmatch` | Opcional no Compose; padrão `cultmatch`. |
| `POSTGRES_USER` | Usuário do PostgreSQL. | `cultmatch` | Opcional no Compose; padrão `cultmatch`. |
| `POSTGRES_PASSWORD` | Senha do usuário do PostgreSQL. | `<defina-uma-senha-local>` | Opcional no Compose; há fallback inseguro de desenvolvimento. Obrigatória e forte fora de desenvolvimento. |
| `POSTGRES_PORT` | Porta do host mapeada para a porta 5432 do container. | `5433` | Opcional; padrão `5433`. |
| `SPRING_PROFILES_ACTIVE` | Perfil de configuração Spring usado pela API. | `prod` no `.env.example`; `dev` no fallback da aplicação | Opcional; o Compose usa `prod` como padrão. |
| `DB_SCHEMA` | Schema padrão para Flyway e Hibernate. | `prod` | Opcional; padrão `prod` no Compose e `dev` na aplicação. |
| `DB_URL` | URL JDBC usada pela API executada diretamente no host. | `jdbc:postgresql://localhost:5433/cultmatch?currentSchema=dev` | Opcional se os defaults forem adequados. No Compose é construída a partir do serviço e do banco. |
| `DB_USERNAME` | Usuário JDBC da API executada no host. | `cultmatch` | Opcional; no Compose recebe `POSTGRES_USER`. |
| `DB_PASSWORD` | Senha JDBC da API executada no host. | `<mesma-senha-do-PostgreSQL>` | Opcional; no Compose recebe `POSTGRES_PASSWORD`. |
| `API_PORT` | Porta do host publicada para a API (porta 8080 no container). | `8080` | Opcional; padrão `8080`. |
| `JWT_SECRET` | Chave de assinatura dos tokens JWT. | `<segredo-aleatorio-com-pelo-menos-32-bytes>` | Opcional apenas em desenvolvimento; configure uma chave forte e exclusiva nos demais ambientes. |
| `JWT_EXPIRATION_MS` | Validade do JWT em milissegundos. | `86400000` (24 horas) | Opcional; padrão `86400000`. |
| `CULTMATCH_CURATOR_SEED_ENABLED` | Habilita a criação inicial de usuário `CURATOR` quando ainda não existe. | `true` | Condicional: configure para habilitar ou desabilitar o seed. |
| `CULTMATCH_CURATOR_EMAIL` | E-mail do usuário curador criado pelo seed. | `<email-do-curador>` | Necessária se o seed estiver habilitado; sem valor, o seed é ignorado. |
| `CULTMATCH_CURATOR_PASSWORD` | Senha inicial do usuário curador. | `<senha-forte-do-curador>` | Necessária se o seed estiver habilitado; sem valor, o seed é ignorado. |
| `VITE_API_URL` | URL base da API usada pelo frontend durante build ou desenvolvimento. | `http://localhost:8080` | Opcional; esse é o fallback do frontend. |
| `WEB_PORT` | Porta do host publicada para o Nginx do frontend (porta 80 no container). | `3000` | Opcional; padrão `3000`. |

<a id="referencia-rapida-da-api"></a>
## 9. Referência Rápida da API

O SpringDoc disponibiliza a [documentação interativa](http://localhost:8080/swagger-ui.html) e a especificação [OpenAPI JSON](http://localhost:8080/v3/api-docs) quando a API está em execução. As rotas de documentação são públicas. Nas demais rotas protegidas, envie o token JWT retornado no login usando o esquema de autenticação Bearer.

| Domínio | Método | Rota | Autenticação | Descrição |
| :--- | :--- | :--- | :--- | :--- |
| Auth | `POST` | `/api/v1/auth/register` | Pública | Cadastra conta e perfil de proponente. |
| Auth | `POST` | `/api/v1/auth/login` | Pública | Autentica e retorna token JWT. |
| Auth | `GET` | `/api/v1/auth/me` | JWT válido | Retorna os dados do usuário autenticado. |
| Proponentes | `GET` | `/api/v1/proponents/{id}` | `PROPONENT` proprietário | Consulta o perfil do proponente autenticado. |
| Proponentes | `PUT` | `/api/v1/proponents/{id}` | `PROPONENT` proprietário | Atualiza o perfil cultural. |
| Editais | `GET` | `/api/v1/funding-calls` | Pública | Lista editais; filtros existentes: `sphere`, `city` e `artisticArea`. |
| Editais | `GET` | `/api/v1/funding-calls/{id}` | Pública | Consulta um edital. |
| Curadoria / Editais | `POST` | `/api/v1/funding-calls` | `CURATOR` | Cadastra edital, inicialmente aberto. |
| Curadoria / Editais | `PUT` | `/api/v1/funding-calls/{id}` | `CURATOR` | Atualiza edital ainda não encerrado. |
| Curadoria / Editais | `PATCH` | `/api/v1/funding-calls/{id}/close` | `CURATOR` | Encerra edital. |
| Matching / Elegibilidade | `GET` | `/api/v1/proponents/{proponentId}/matches` | `PROPONENT` proprietário | Avalia o perfil frente aos editais abertos e retorna diagnósticos. |
| Matching / Elegibilidade | `GET` | `/api/v1/proponents/{proponentId}/matches/{fundingCallId}` | `PROPONENT` proprietário | Avalia o perfil frente a um edital específico. |

Os estados de edital implementados são `ABERTO` e `ENCERRADO`; os estados `DRAFT`, `PUBLISHED` e `RECTIFIED` ainda não fazem parte da API.

<a id="roadmap-tecnico"></a>
## 10. Roadmap Técnico

**Concluído**

- [x] API REST para autenticação, perfil de proponente, cadastro/consulta/atualização/encerramento de editais e matching.
- [x] Autenticação JWT stateless com papéis de proponente e curador.
- [x] Avaliação explicável por natureza jurídica, abrangência geográfica, experiência, CNAE e prazo do edital.
- [x] Persistência PostgreSQL com migrations Flyway.
- [x] Frontend SPA para consulta de editais, conta/perfil, matches e curadoria.
- [x] Execução local dos serviços via Docker Compose e builds multi-stage.

**Próximos passos**

- [ ] Implementar a ACL e a sincronização automatizada em lote com a API pública do CultBR (`/v1/public/par/editais`), incluindo mapeamento, deduplicação e rastreabilidade das atualizações.
- [ ] Extrair metadados complementares de anexos em PDF e associá-los aos registros de edital com origem e validação curatorial.
- [ ] Modelar e avaliar instrumentos jurídicos, cotas e faixas de fomento conforme as regras aplicáveis da PNAB e da Lei nº 14.903/2024.
- [ ] Evoluir o fluxo de curadoria para estados de rascunho, publicação e retificação, com registro das alterações.
- [ ] Ampliar a cobertura de naturezas de proponente além das opções atualmente modeladas.
- [ ] Versionar e documentar a configuração de produção para terminação TLS, proxy reverso e renovação de certificados.

<a id="licenca-e-autoria"></a>
## 11. Licença e Autoria

O CultMatch é distribuído sob a [Apache License, Version 2.0](LICENSE). Consulte também o arquivo [NOTICE](NOTICE) para informações de autoria e contexto do projeto.

Idealizado e desenvolvido por **Lucas Gabriel da Silva Souza** no âmbito do Bacharelado em Sistemas de Informação do **Instituto Federal de Alagoas (IFAL)**.
