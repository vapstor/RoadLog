# RoadLog

RoadLog é um aplicativo Android offline-first para acompanhar uma road trip por cidades e eventos. O projeto usa Jetpack Compose, Hilt, Room, Retrofit, Kotlin Serialization e WorkManager.

## Stack

- Kotlin + Jetpack Compose + Material 3
- MVVM e StateFlow
- Hilt para injeção de dependência
- Room como fonte única de verdade
- Retrofit com Kotlin Serialization
- WorkManager para sincronização em background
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

Para instalar, iniciar e configurar o backend, consulte o [README do backend](../backend/README.md).

## Executar o app

No Android Studio:

1. Abra o diretório `frontend`.
2. Sincronize o Gradle.
3. Execute a configuração `app` em um emulador ou dispositivo conectado.

### Localmente (HTTP)

1. Inicie o backend conforme o [README do backend](../backend/README.md).
2. Permita tráfego HTTP com `android:usesCleartextTraffic="true"` no elemento `<application>` do manifest.
3. Com o emulador ou dispositivo conectado ao ADB, execute:
   ```powershell
   adb reverse tcp:3000 tcp:3000
   ```
4. Em `frontend/app/build.gradle.kts`, altere `ROADTRIP_BASE_URL` do build type utilizado para `http://localhost:3000/api/`, mantendo `/api/` no final. Por exemplo, no `debug`:
   ```kotlin
   buildConfigField("String", "ROADTRIP_BASE_URL", "\"http://localhost:3000/api/\"")
   ```

### Via Cloudflare Tunnel (HTTPS)

1. Inicie o backend conforme o [README do backend](../backend/README.md).
2. Execute:
   ```powershell
   cloudflared tunnel --url http://localhost:3000
   ```
3. Em `frontend/app/build.gradle.kts`, configure `ROADTRIP_BASE_URL` para a URL HTTPS exibida pelo comando, acrescentando `/api/` ao final:
   ```kotlin
   buildConfigField("String", "ROADTRIP_BASE_URL", "\"https://seu-host.trycloudflare.com/api/\"")
   ```

## Release/R8

O build release ativa:

- `isMinifyEnabled = true`
- `isShrinkResources = true`
- `proguard-rules.pro`

As regras preservam DTOs kotlinx.serialization, implementações Room, Hilt e o worker. Roteamento com navigation type-safe depende das classes de destino; o build release deve ser validado em emulator real antes da demo.

## Verificações

Na pasta `frontend`, execute:

```powershell
./gradlew ktlintCheck
./gradlew testDebugUnitTest
./gradlew assembleRelease
```
