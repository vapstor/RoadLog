# RoadLog — GitHub Copilot Instructions

## Visão Geral do Projeto
O **RoadLog** é um aplicativo Android **Offline-First** construído com **Jetpack Compose (Material 3)**, **Hilt**, **Room** e **Retrofit**, acompanhado de um backend **Node.js/Express** com persistência em arquivo JSON (`seed.json` / `db.json`).

- **Single Source of Truth (SSOT):** O banco local **Room** é a fonte única de verdade. A UI observa fluxos reativos (`Flow` -> `StateFlow`) e **não** deve acessar diretamente a camada de rede ou o banco.
- **Hierarquia de domínio:** `Roadtrip` -> `City` (ordenada por `order`) -> `Event` (`PENDING`, `IN_PROGRESS`, `COMPLETED`, `SKIPPED`).
- **API REST atual:**
  - `GET /health`
  - `GET /api/roadtrips`
  - `PATCH /api/roadtrips/:roadtripId/events/:eventId`
  - `POST /api/roadtrips/reset`

---

## Arquitetura e Organização de Pacotes
Respeite rigorosamente a separação de camadas e o escopo de cada tarefa:

- **`domain`**: Modelos de domínio, interfaces de repositório e UseCases. Não deve depender de frameworks Android/Compose nem conter `delay` artificial de UI.
- **`data`**: Room (`Entity`, `DAO`, `Database`), Retrofit (`DTO`, `ApiService`), mappers (`Remote` / `Local` <-> `Domain`) e implementação do repositório (`replaceAllRoadtrips` e sincronização).
- **`di`**: Módulos Hilt.
- **`presentation`**: ViewModels, `UiState`s, telas/rotas, navegação (`NavHost` tipado) e componentes de UI.
  - **`presentation.components`**: Componentes visuais reutilizáveis e genéricos da UI (ex.: barra de progresso contínua, ícone semântico de status, container expansível/accordion).
  - **Convenção de nomes de tela/estado:** Use o prefixo do fluxo/feature quando aplicável (ex.: `RoadtripHomeUiState`, `RoadtripHomeViewModel`, `RoadtripDetailUiState`, `RoadtripDetailViewModel`).

### Regra de Escopo em Refatorações e Ajustes de UI
- Quando o pedido for exclusivamente de **UI / `presentation`**, **não altere** `data`, `domain`, `di`, rotas de navegação ou regras de negócio, a menos que seja explicitamente solicitado.
- Não quebre assinaturas públicas de `ViewModel`s ou composables existentes sem avisar claramente.

---

## Padrões de UI/UX (Jetpack Compose & Material 3)

1. **Sem AppBar Global:**
   - Mantenha o design limpo sem `TopAppBar` tradicional nem botões explícitos de `"Voltar"` ou `"Sync"` no topo.
   - Respeite `WindowInsets` (`statusBarsPadding()` / `innerPadding`) para que o conteúdo não fique sob a barra de status.
   - Use cabeçalho tipográfico direto no conteúdo da tela de detalhes (título da roadtrip, resumo de progresso e barra de progresso).

2. **Barra de Progresso Contínua:**
   - No `LinearProgressIndicator`, evite aspecto de barra dividida configurando `gapSize = 0.dp` e `drawStopIndicator = {}` quando o objetivo for uma barra contínua.

3. **Pull-to-Refresh com Feedback Perceptível (~1s):**
   - Utilize `PullToRefreshBox` conectado a `isRefreshing` e `viewModel.refresh()`.
   - Na camada de `ViewModel` (nunca em `UseCase` ou `Repository`), garanta duração mínima visual de cerca de `1000ms` ao acionar `refresh()` pela UI para que a sincronização seja perceptível mesmo com resposta local instantânea.

4. **Prevenção de Quebras de Linha Ruins:**
   - Em `Row`s com texto e elementos laterais (títulos de roadtrip, cidade ou evento), aplique `Modifier.weight(1f)` no texto principal e use `maxLines` / `TextOverflow.Ellipsis` quando necessário para evitar quebras no meio de palavras ou compressão indevida de badges/ícones.

5. **Status de Eventos via Ícones Semânticos (Não Checkbox):**
   - Represente o status do evento por **ícone + cor semântica + `contentDescription`**, sem exibir a string crua do status e sem usar `Checkbox` (já que há 4 estados e atualização externa):
     - `COMPLETED`: ícone de concluído com cor verde semântica.
     - `IN_PROGRESS`: ícone de em andamento com cor de destaque.
     - `PENDING`: ícone pendente com cor neutra (`onSurfaceVariant`).
     - `SKIPPED`: ícone ignorado/cancelado com cor discreta (`outline`).

6. **Accordion de Cidades e "Cidade Atual" Reativa:**
   - Cada cidade deve ter cabeçalho visualmente distinto do corpo de eventos e seta indicadora (`KeyboardArrowDown`) rotacionando conforme o estado expandido/colapsado.
   - Considere eventos finalizados como `"COMPLETED"` ou `"SKIPPED"`.
   - A **cidade atual** é a primeira cidade (ordenada por `city.order`) com ao menos um evento não finalizado (ou a última cidade caso todas estejam finalizadas).
   - Quando a cidade atual mudar de forma reativa (ex.: após `refresh()`), expanda automaticamente apenas a nova cidade atual e colapse as demais, preservando interações manuais do usuário enquanto a cidade atual não mudar.

---

## Estilo de Código e Didática
- Escreva Kotlin idiomático, limpo e modular, dividindo telas longas em composables menores e funções auxiliares bem nomeadas.
- Prefira *state hoisting* (passar dados e callbacks simples para componentes visuais) sempre que fizer sentido.
- Inclua **comentários curtos e objetivos** em trechos-chave do Compose e da lógica reativa (ex.: uso de `remember`, `LaunchedEffect`, `weight(1f)`, `gapSize = 0.dp`) para facilitar a leitura e o aprendizado de quem está evoluindo no Compose.
- Responda sempre em **português**, de forma direta e prática.