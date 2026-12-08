# Webview Browser

Navegador Android nativo em Kotlin. A interface é nativa; as páginas são renderizadas por motores intercambiáveis.

## Ferramentas de build

- Android SDK / API 37 (compileSdk e targetSdk)
- Android Gradle Plugin 9.5.3
- Gradle 9.9.3
- JDK 27 no ambiente de build do GitHub Actions
- Kotlin integrado do AGP 9.6 (KGP padrão 2.2.10)
- Java/Kotlin bytecode target 17

## Estado do projeto

- **Motor A:** WebView do sistema, implementado com android.webkit.WebView e AndroidX WebKit.
- **Camada comum:** interface BrowserEngine e seletor de motor.
- **Dados:** histórico e favoritos fora do motor.
- **Motor B:** ponto de integração reservado. O Chromium ainda não está incorporado; depende de investigação e adaptação do shell de testes e dos alvos disponíveis na revisão escolhida.

A versão atual é a base das Fases 1 e 2. A aba inicial usa o WebView do sistema; abas e recursos adicionais serão amadurecidos em etapas seguintes.

## Build

O GitHub Actions compila assembleRelease, assina o APK com esquemas v1, v2, v3 e v4 e publica o artefato da execução. Configure os quatro secrets de assinatura descritos em docs/ANDROID_RELEASE_SIGNING.md.

## Documentação

- docs/ARQUITETURA.md
- docs/ATUALIZACAO.md
- docs/ANDROID_RELEASE_SIGNING.md
- Pacote de ícones adaptativos: Webview_Browser_Icones_Android.zip


## Publicação das builds

- Envios para a branch `main` geram uma GitHub Pre-release identificada por `webview-build-N`, com APK, arquivo `.idsig` e checksums anexados.
- Tags `v*` geram lançamentos normais (não prerelease), com os mesmos arquivos anexados.
- O artefato da execução também permanece disponível na aba Actions.
