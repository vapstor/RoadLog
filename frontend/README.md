# RoadLog

RoadLog é um aplicativo Android offline-first para acompanhar uma road trip por cidades e eventos. O projeto usa Jetpack Compose, Hilt, Room, Retrofit, Kotlin Serialization e WorkManager.

## Stack

- Kotlin + Jetpack Compose + Material 3
- MVVM e StateFlow
- Hilt para injeção de dependência
- Room como fonte única de verdade
- Retrofit com Kotlin Serialization
- WorkManager para sincronização em background
- Express como backend local persistido em JSON
- R8/ProGuard para o APK release

## Arquitetura

```text
UI Compose -> ViewModel -> UseCase -> Repository -> Room/Retrofit
                                  |
                              Flow / SSOT
```

- `domain`: modelos, interfaces de repositório e regras de transição.
- `data`: entidades Room, DAO, DTOs, mapeadores, repositório e sincronização.
- `presentation`: estados, ViewModels, navegação e componentes Compose.
- `di`: ligação entre Hilt, banco, Retrofit e repositório.
- `backend`: API Express e persistência em `data/db.json`.

O Room é a fonte única de verdade. A UI nunca grava diretamente no banco ou chama a API.

## Fluxo offline-first e LWW

1. Uma alternância gera `updatedAt` ISO-8601 UTC e marca `isPendingSync = true`.
2. O dado é gravado imediatamente no Room e a UI reage pelo Flow.
3. `SyncRoadtripsWorker` executa o repositório.
4. Eventos pendentes são enviados por PATCH, um por vez.
5. Cada PATCH só limpa a pendência quando o timestamp continua igual ao enviado.
6. Após os PATCHs, o repositório executa GET e substitui dados consolidados.
7. O merge usa o timestamp: local pendente prevalece; local não pendente mais recente prevalece; servidor mais recente prevalece; empate mantém o local.

Essa ordem evita que um GET apague uma edição local nova feita durante o sync.

## Interface

- Status representado por ícones semânticos PENDING, IN_PROGRESS, COMPLETED e SKIPPED.
- Barra de progresso contínua recalculada pelos eventos observados.
- Acordeão expande a cidade atual e preserva toques manuais até ela mudar.
- Rodapé mostra pendência somente quando o dispositivo está offline e existe pelo menos um evento pendente de sync.
- Erros operacionais são isolados do estado contínuo de conectividade.

## Executar o backend

```powershell
cd C:\Users\acaua\AndroidStudioProjects\RoadLog\backend
npm install
npm start
```

Endpoints:

- `GET /health`
- `GET /api/roadtrips`
- `PATCH /api/roadtrips/:roadtripId/events/:eventId`
- `POST /api/roadtrips/reset`

No Android Emulator, `10.0.2.2:3000` representa `localhost` da máquina host.

## Executar o app

No Android Studio:

1. Abra o diretório `frontend`.
2. Sincronize o Gradle.
3. Execute a configuração `app` em um emulator/API compatível.
4. Para demo offline, desligue a rede do emulator, altere eventos e reative a rede.

URLs configuradas em `build.gradle.kts`:

- Debug: Cloudflare Tunnel atual ou backend local.
- Release: backend local de demo em `http://10.0.2.2:3000/api/`.

Para uma API pública, configure HTTPS e substitua o endereço release.

## Release/R8

O build release ativa:

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- `proguard-rules.pro`

As regras preservam DTOs kotlinx.serialization, implementações Room, Hilt e o worker. Roteamento com navigation type-safe depende das classes de destino; o build release deve ser validado em emulator real antes da demo.

```powershell
cd C:\Users\acaua\AndroidStudioProjects\RoadLog\frontend
./gradlew assembleRelease
```

## Validação

```powershell
./gradlew ktlintCheck
./gradlew testDebugUnitTest
./gradlew assembleRelease
```

Os testes cobrem use cases, progresso, merge LWW, cliques consecutivos, sync sequencial, falhas transitórias e estados de ViewModel.
