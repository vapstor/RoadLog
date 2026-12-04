# RoadLog — Backend

API local do RoadLog, construída com Node.js e Express. Os dados são armazenados em arquivos JSON; a API não requer banco de dados externo.

## Requisitos

- Node.js
- npm
- Cloudflared (opcional, para expor a API via HTTPS)

## Instalar e iniciar

Na pasta `backend`:

```powershell
npm install
npm start
```

Por padrão, a API escuta na porta `3000`. Para escolher outra porta, defina a variável de ambiente `PORT` antes de iniciar o servidor.

Verifique se o servidor está disponível:

```powershell
Invoke-RestMethod http://localhost:3000/health
```

Uma resposta saudável contém `status: "ok"` e `service: "roadlog-backend"`.

## Endpoints

Todas as rotas da API, exceto `/health`, usam o prefixo `/api`.

| Método | Caminho | Descrição |
| --- | --- | --- |
| `GET` | `/health` | Verifica se o servidor está ativo. |
| `GET` | `/api/roadtrips` | Retorna a lista de road trips. |
| `PATCH` | `/api/roadtrips/:roadtripId/events/:eventId` | Atualiza o status e, opcionalmente, o timestamp de um evento. |
| `POST` | `/api/roadtrips/reset` | Restaura os dados iniciais de `data/seed.json`. |

O corpo do `PATCH` é JSON. `status` aceita `PENDING`, `IN_PROGRESS`, `COMPLETED` ou `SKIPPED`; `updatedAt` é opcional e, quando informado, deve ser uma data ISO-8601 válida.

Exemplo:

```powershell
Invoke-RestMethod `
  -Method Patch `
  -Uri http://localhost:3000/api/roadtrips/sc-serra-vale-2026/events/evt-bnu-2 `
  -ContentType "application/json" `
  -Body '{"status":"COMPLETED","updatedAt":"2026-12-04T12:00:00Z"}'
```

O servidor responde com `400` para status ou timestamp inválido e `404` quando a road trip ou o evento não existe. Atualizações aplicam a regra LWW (Last Write Wins): um timestamp recebido mais antigo que o atual não substitui o evento.

## Persistência e reset

- `data/seed.json` contém os dados iniciais versionados.
- No primeiro acesso, o backend cria `data/db.json` a partir do seed.
- Atualizações são gravadas em `data/db.json`; esse arquivo local é ignorado pelo Git.
- `POST /api/roadtrips/reset` sobrescreve os dados persistidos com o seed.

O arquivo JSON é adequado para desenvolvimento e demonstração local, não para múltiplas instâncias de produção.

## Integração com o frontend Android

Para configurar a URL da API e executar o app em emulador ou dispositivo, consulte a seção [Executar o app no README do frontend](../frontend/README.md#executar-o-app).

