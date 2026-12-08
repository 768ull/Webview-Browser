# Atualização do Webview Browser

## Ambiente de compilação atual

- Android SDK Platform / API 37 (Android 17)
- `compileSdk = 37` e `targetSdk = 37`
- Android Gradle Plugin 9.6.0
- Gradle 9.9.3
- JDK 27 no GitHub Actions
- Android SDK Build Tools 37.0.0
- Kotlin integrado ao AGP 9.6, com KGP 2.4.20 padrão
- Bytecode Java/Kotlin direcionado a Java 17

O JDK 27 executa o Gradle no computador/runner de build. O bytecode do app continua direcionado a Java 17; isso não exige JDK 27 no dispositivo Android.

A plataforma Android 17/API 37.0 é distribuída pelo pacote `platforms;android-37.0`. Confira o estado do SDK e teste o aplicativo em dispositivos reais antes de publicar, pois `targetSdk = 37` ativa as mudanças de comportamento dessa API.

## Rotina de atualização

1. Atualize o WebView do sistema por meio das atualizações do Android/Google Play.
2. Para atualizar o AndroidX WebKit, altere a versão em `app/build.gradle.kts` e compile/teste em aparelhos com versões diferentes do WebView.
3. Para atualizar o Chromium embutido, fixe uma versão estável do Chromium, consulte `android_webview/docs`, confirme o alvo de build disponível nessa revisão, compile, assine os binários e execute a matriz de testes antes de publicar.
4. Nunca publique keystore, senha, chave privada ou Base64 de assinatura.
5. Aumente `versionCode` e `versionName` a cada lançamento.

O alvo `webview_instrumentation_apk` ainda precisa ser confirmado para a revisão do Chromium escolhida. Não se deve presumir que o alvo de instrumentação produza uma biblioteca incorporável em um app de terceiros.

## Lançamento APK

O workflow `.github/workflows/android-release.yml` usa JDK 27, Gradle 9.9.3 e Android SDK Platform 37 / Build Tools 37.0.0. Ele compila o APK release, aplica zipalign, assina v1/v2/v3/v4, verifica a assinatura e publica o APK e o arquivo auxiliar `.idsig`.
