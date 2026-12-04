# RoadLog

RoadLog é um aplicativo Android offline-first para acompanhar viagens por cidades e eventos. O repositório reúne o frontend Android e uma API local para sincronização dos dados.

## Componentes

- **Frontend Android**: Kotlin, Jetpack Compose, Room e Retrofit. O Room é a fonte local de verdade; o app continua utilizável offline e sincroniza com a API quando conectado.
- **Backend**: API Node.js/Express com persistência local em arquivos JSON.

## Começar

Inicie o backend na pasta `backend`
Depois, abra a pasta `frontend` no Android Studio e execute o app em um emulador ou dispositivo conectado.

## Documentação

- [Frontend Android](frontend/README.md): arquitetura, execução do app, configuração da URL da API, conexão local por HTTP e uso de Cloudflare Tunnel via HTTPS.
- [Backend](backend/README.md): instalação, endpoints, persistência e integração com o frontend.
