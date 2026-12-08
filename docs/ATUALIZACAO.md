# Atualização do Webview Browser

1. Atualize o WebView do sistema por meio das atualizações do Android/Google Play.
2. Para atualizar o AndroidX WebKit, altere a versão em `app/build.gradle.kts` e compile/teste em aparelhos com versões diferentes do WebView.
3. Para atualizar o Chromium embutido, fixe uma versão estável do Chromium, consulte `android_webview/docs`, compile o alvo confirmado para essa revisão, assine os binários e execute a matriz de testes antes de publicar.
4. Nunca publique keystore, senha, chave privada ou Base64 de assinatura.
5. Aumente `versionCode` e `versionName` a cada lançamento.

O alvo `webview_instrumentation_apk` ainda precisa ser confirmado para a revisão do Chromium escolhida. A documentação pública atual consultada descreve alvos como `system_webview_apk`; não se deve presumir que o alvo de instrumentação produza uma biblioteca incorporável em um app de terceiros.
