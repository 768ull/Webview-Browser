# Webview Browser

Navegador Android nativo em Kotlin. A interface é nativa; as páginas são renderizadas por motores intercambiáveis.

## Estado do projeto

- **Motor A:** WebView do sistema, implementado com `android.webkit.WebView` e AndroidX WebKit.
- **Camada comum:** interface `BrowserEngine` e seletor de motor.
- **Dados:** histórico e favoritos fora do motor.
- **Motor B:** ponto de integração reservado. O Chromium ainda não está incorporado; depende de investigação e adaptação do shell de testes e dos alvos disponíveis na revisão escolhida.

A versão atual é a base das Fases 1 e 2. A aba inicial usa o WebView do sistema; abas e recursos adicionais serão amadurecidos em etapas seguintes.

## Build

O GitHub Actions compila `assembleRelease`, assina o APK com esquemas v1, v2, v3 e v4 e publica o artefato da execução. Configure os quatro secrets de assinatura descritos em [docs/ANDROID_RELEASE_SIGNING.md](docs/ANDROID_RELEASE_SIGNING.md).

## Documentação

- [Arquitetura dos motores](docs/ARQUITETURA.md)
- [Rotina de atualização](docs/ATUALIZACAO.md)
- [Assinatura do APK](docs/ANDROID_RELEASE_SIGNING.md)
- [Pacote de ícones adaptativos](Webview_Browser_Icones_Android.zip)
