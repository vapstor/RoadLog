applyTo: "app/src/main//*.kt,app/src/main//*.xml"

Android, Kotlin, Compose e recursos

Siga as convenções do projeto RoadLog e a configuração/versionamento Gradle existentes; não adicione plugins ou bibliotecas Android Kotlin/Compose duplicadas nem faça migração geral de Gradle.

Use Jetpack Compose e Material 3 para UI. Aplique MVVM e estado unidirecional (UDF): ViewModels (RoadtripHomeViewModel, RoadtripDetailViewModel) coordenam operações e expõem StateFlow; Composables apresentam estado e eventos. Não acesse Room, Retrofit, WebSocket/SSE ou infraestrutura a partir de Composables, nem coloque regras de negócio na UI, estado global mutável ou service locator.

Garanta duração mínima visual de cerca de 1000ms no refresh() quando acionado pela UI para que o pull-to-refresh seja perceptível mesmo em respostas locais rápidas; mantenha esse delay estritamente na ViewModel, nunca em UseCase ou Repository.

Mantenha a arquitetura Offline-First com o Room como Single Source of Truth (SSOT): a UI observa os fluxos do Room via StateFlow e não deve depender de APIs de nuvem proprietárias como Firestore. Quando o pedido for exclusivamente de presentation, não altere data, domain, di, navegação ou backend.

Organize componentes visuais reutilizáveis em presentation.components (ex.: barra de progresso contínua, ícone semântico de status, container expansível/accordion) e siga a convenção de nomes com prefixo da feature (RoadtripHome..., RoadtripDetail...). Adicione comentários curtos e objetivos nos pontos-chave do Compose e da lógica reativa para facilitar a leitura.

Use componentes e semântica Material 3 quando adequados (Scaffold, LazyColumn, Card, LinearProgressIndicator, PullToRefreshBox). Para uma barra de progresso contínua sem aspecto dividido, configure gapSize = 0.dp e drawStopIndicator = {}. Sem AppBar global nem botões explícitos de "Voltar" ou "Sync" na interface; use gesto/botão nativo do sistema para voltar e PullToRefreshBox para sincronizar, respeitando WindowInsets.

Em Rows com texto e elementos laterais (títulos de roadtrip, cidade ou evento), aplique Modifier.weight(1f) no texto principal e use maxLines / TextOverflow.Ellipsis quando necessário para evitar quebras no meio de palavras ou compressão indevida de ícones/badges.

Na tela de detalhes (Roadtrip -> City -> Event), cada cidade deve ter cabeçalho diferenciado e seta (KeyboardArrowDown) com rotação animada. Considere "COMPLETED" e "SKIPPED" como eventos finalizados; a cidade atual é a primeira por order com ao menos um evento não finalizado (ou a última se todas estiverem finalizadas). Reavalie o estado de expansão de forma reativa quando a cidade atual mudar, sem sobrescrever toques manuais enquanto a cidade atual for a mesma.

Represente o status do evento (PENDING, IN_PROGRESS, COMPLETED, SKIPPED) por ícone vetorial semântico + cor + contentDescription, sem exibir string crua do status e sem usar Checkbox.

Garanta alvos de toque acessíveis (idealmente ao menos 48.dp), descrições significativas para ícones não decorativos, suporte a tema claro/escuro e escala de fonte. Prefira modelos de estado imutáveis, chaves estáveis em listas (key = { ... }) e Composables focados com state hoisting.