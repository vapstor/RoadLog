applyTo: "/src/test//.kt,/src/androidTest//.kt"

Testes Android — RoadLog

Teste comportamento significativo com dados determinísticos e fakes/mocks apropriados; não dependa de APIs de produção ao vivo nem de backend externo rodando para testes unitários isolados.

Priorize repositórios, mapeamentos DTO/Entity/Domain (Remote / Local <-> Domain), UseCases, transições de UiState nas ViewModels (RoadtripHomeViewModel, RoadtripDetailViewModel), lógica de cidade atual/progresso, erros e retries.

Prefira JUnit e bibliotecas Android de teste apropriadas. Para Room, verifique insert/update/query, operações atômicas como replaceAllRoadtrips, identificadores estáveis (Roadtrip, City, Event), persistência após recriação do banco pelo processo e transações quando relevantes.

Valide o comportamento Offline-First com Room como SSOT: cache emitido sem rede, refreshRoadtrips falho preservando dados locais e expondo erro recuperável, refreshRoadtrips válido persistido reemitindo no Flow, repetição sem duplicatas e distinção entre cache vazio, carregamento e falha de rede.

Execute testes relevantes após alterações de comportamento e informe exatamente os comandos executados e seus resultados. Não declare testes aprovados sem executá-los.