# Webview-Browser

Projeto Android WebView Browser.

## APK de lançamento

O repositório inclui um workflow do GitHub Actions para compilar e assinar o APK de lançamento usando uma chave privada armazenada com segurança nos GitHub Actions Secrets.

Consulte [docs/ANDROID_RELEASE_SIGNING.md](docs/ANDROID_RELEASE_SIGNING.md) para criar o keystore, cadastrar os secrets e gerar uma versão assinada.

O workflow é [android-release.yml](.github/workflows/android-release.yml). Ele gera assinaturas APK v1, v2 e v3, além do arquivo auxiliar de assinatura v4 (.idsig).

**Importante:** não envie o keystore nem senhas para este repositório. O projeto Android/Gradle ainda precisa ser adicionado antes que o workflow possa compilar um APK.

## Recursos

- [Pacote de ícones Android](Webview_Browser_Icones_Android.zip)
