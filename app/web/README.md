# CultMatch Web

Frontend do CultMatch, desenvolvido com React e Vite.

## Configuração

Instale as dependências na pasta `app/web`:

```sh
npm install
```

O Vite lê as variáveis do arquivo `.env` na raiz do monorepo. Configure a URL
da API nesse arquivo, sem criar um `.env` dentro de `app/web`:

```dotenv
VITE_API_URL=http://localhost:8080
```

Inicie também a API na URL configurada antes de testar as funcionalidades que
dependem do backend.

## Scripts

Execute os comandos abaixo dentro de `app/web`:

```sh
npm run dev
npm run build
npm run lint
```

O build de produção é gerado em `app/web/dist/`.

## Rotas

| Acesso | Rotas |
| --- | --- |
| Público | `/`, `/editais/:id`, `/login`, `/register` |
| `PROPONENT` | `/perfil`, `/meus-matches` |
| `CURATOR` | `/curadoria` |
