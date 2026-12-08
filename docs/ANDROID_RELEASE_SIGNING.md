# Assinatura segura do APK Android

O projeto compila no GitHub Actions com Android SDK/API 37, Android Gradle Plugin 9.5.3, Gradle 9.9.3 (compatible; AGP 9.5.3 requires at least Gradle 9.6.0) e JDK 27.

O JDK 27 é usado para executar o Gradle no ambiente de build. O bytecode do aplicativo continua configurado para Java 17, que é a versão de destino das classes Android; isso não exige JDK 27 no telefone.

## Segredos da assinatura

A chave privada fica fora do Git: o arquivo keystore e as senhas são armazenados como GitHub Actions Secrets.

Crie os quatro secrets em Settings > Secrets and variables > Actions:

| Nome | Valor |
| --- | --- |
| KEYSTORE_BASE64 | Conteúdo Base64 do arquivo JKS |
| KEYSTORE_PASSWORD | Senha do keystore |
| KEY_ALIAS | Alias da chave, por exemplo webview-browser |
| KEY_PASSWORD | Senha da chave privada |

Não publique o keystore, Base64 ou senhas. Mantenha backup seguro e use a mesma chave nas atualizações do aplicativo.

## Gerar o keystore uma única vez

Em um computador com JDK instalado:

    keytool -genkeypair -v -keystore webview-browser-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias webview-browser

Guarde o arquivo e senhas offline. Não gere uma nova chave para cada versão.

## Converter o keystore em Base64

Windows PowerShell:

    [Convert]::ToBase64String([IO.File]::ReadAllBytes(".\webview-browser-release.jks")) | Set-Clipboard

Linux/macOS:

    base64 webview-browser-release.jks | tr -d '\n'

Cadastre o valor no secret KEYSTORE_BASE64.

## Workflow

Arquivo: .github/workflows/android-release.yml

O workflow compila assembleRelease, aplica zipalign, assina com os esquemas v1, v2, v3 e v4, verifica a assinatura e publica os artefatos. A assinatura v4 produz um arquivo .apk.idsig separado.

Para executar manualmente: Actions > Android release APK > Run workflow.

Para publicar por tag:

    git tag v1.0.0
    git push origin v1.0.0

## Configuração de build atual

- compileSdk = 37
- targetSdk = 37
- minSdk = 24
- Android Gradle Plugin = 9.6.0
- Gradle = 9.9.3
- JDK do CI = 27
- SDK Build Tools = 37.0.0
- Java/Kotlin bytecode target = 17
- AGP 9.5 usa Kotlin integrado, com KGP 2.2.10 como padrão.

A plataforma Android 17/API 37 pode exigir instalação do pacote SDK correspondente e deve ser testada nos dispositivos-alvo. O targetSdk 37 ativa os comportamentos de runtime dessa API; faça testes de compatibilidade antes de publicar.

## Segurança

O GitHub não permite recuperar o valor original de um secret depois que ele foi salvo. Mantenha uma cópia offline segura do JKS e das senhas. Se a chave for perdida, atualizações normais com a mesma identidade de assinatura podem ficar inviáveis.
