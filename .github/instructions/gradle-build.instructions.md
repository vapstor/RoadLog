applyTo: ".gradle.kts,/.gradle.kts,gradle//*.toml,gradle.properties,gradlew,gradlew.bat"

Gradle, dependências e configuração Android — RoadLog

Inspecione settings.gradle.kts, scripts de build do módulo/raiz, catálogo gradle/libs.versions.toml, wrapper e propriedades relevantes antes de editar. Use a configuração e versões existentes como fonte de verdade.

Preserve AGP, Gradle Wrapper, JDK/toolchain, compileSdk, targetSdk, minSdk, namespace, applicationId, pacotes, módulos e repositórios, salvo justificativa concreta e autorização apropriada.

Não faça migração ou atualização geral, não adicione plugins/dependências redundantes (incluindo bibliotecas de ícones extras sem necessidade), nem introduza bibliotecas sem explicar o problema específico e avaliar manutenção/compatibilidade.

Em AGP 9 ou superior, verifique suporte Kotlin embutido antes de adicionar plugin Kotlin Android; não duplique suporte integrado. Habilite Compose e configure o compilador de forma compatível com o Kotlin/AGP efetivamente usado, sem presumir versões.

Não adicione repositório Maven privado, módulos ou infraestrutura externa não solicitada; mantenha a stack do projeto (Compose, Material 3, Hilt, Room, Retrofit e backend Node.js/Express local).

Após uma mudança de build, execute a menor validação Gradle pertinente com o wrapper do projeto; para alterações de app, prefira build debug e testes unitários relevantes. Informe o comando real e o resultado, inclusive bloqueios de SDK, rede ou dependências.