# Assinatura segura do APK Android

Este repositório usa o GitHub Actions para compilar e assinar o APK de lançamento. A chave privada fica fora do Git: o arquivo keystore e as senhas são armazenados como GitHub Actions Secrets e só são disponibilizados nas etapas que fazem a assinatura.

## Estado atual do repositório

No momento, o repositório contém o README e o pacote de ícones Android, mas ainda não contém o Gradle Wrapper nem os arquivos do projeto Android. O workflow já está preparado, porém vai interromper a execução com uma mensagem clara até que o projeto Android seja adicionado.

## 1. Criar a chave de lançamento uma única vez

Em um computador com o JDK instalado, execute:

    keytool -genkeypair -v -keystore webview-browser-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias webview-browser

Guarde o arquivo webview-browser-release.jks e as senhas em um local seguro, com cópia de segurança offline. Não envie esse arquivo ao GitHub, não o coloque no ZIP do projeto e não o compartilhe em mensagens ou capturas de tela.

A mesma chave deve ser usada em todas as atualizações do mesmo aplicativo. Não gere um keystore novo para cada versão: isso pode impedir que o Android instale a atualização sobre a versão anterior.

## 2. Preparar o valor Base64

No Windows PowerShell, com o arquivo JKS na pasta atual, copie o Base64 para a área de transferência:

    [Convert]::ToBase64String([IO.File]::ReadAllBytes(".\webview-browser-release.jks")) | Set-Clipboard

No Linux ou macOS, use:

    base64 webview-browser-release.jks | tr -d '\n'

O resultado é uma única linha. Ele representa o conteúdo do keystore, não a senha.

## 3. Criar os GitHub Actions Secrets

Abra o repositório no GitHub e entre em:

    Settings > Secrets and variables > Actions > New repository secret

Crie estes quatro secrets, respeitando exatamente os nomes:

| Nome | Valor |
| --- | --- |
| KEYSTORE_BASE64 | Conteúdo Base64 do arquivo JKS |
| KEYSTORE_PASSWORD | Senha do keystore |
| KEY_ALIAS | webview-browser (ou o alias escolhido ao criar a chave) |
| KEY_PASSWORD | Senha da chave privada desse alias |

Não crie arquivos KEYSTORE_BASE64.txt, KEYSTORE_PASSWORD.txt, KEY_PASSWORD.txt ou KEY_ALIAS.txt no repositório. Esses valores devem existir somente nos Secrets do GitHub e no local seguro onde você mantém seu backup.

## 4. Como gerar um lançamento

O workflow fica em .github/workflows/android-release.yml.

Ele pode ser iniciado manualmente em Actions > Android release APK > Run workflow. Também é iniciado automaticamente quando uma tag cujo nome começa com v é enviada ao GitHub.

Exemplo, depois que o projeto Android estiver no repositório:

    git tag v1.0.0
    git push origin v1.0.0

O resultado fica disponível como artefato da execução. Quando a execução vier de uma tag, os arquivos também serão anexados à GitHub Release correspondente.

## 5. O que é gerado

- APK alinhado e assinado com os esquemas v1, v2 e v3.
- Arquivo auxiliar de assinatura v4, com extensão .apk.idsig.
- Arquivo SHA256SUMS.txt para conferir a integridade dos arquivos publicados.

A assinatura v4 é armazenada em um arquivo separado .idsig; ela não é uma quarta chave nem um segundo APK instalável comum. O workflow gera a assinatura v4 junto com as assinaturas v1, v2 e v3, usando o mesmo keystore.

## 6. Requisitos para o projeto Android

Quando o código Android for adicionado:

- O projeto deve incluir gradlew e settings.gradle ou settings.gradle.kts na raiz.
- A variante release deve gerar um APK sem assinatura em build/outputs/apk/release/.
- Deixe a assinatura da variante release para este workflow. Não configure uma segunda chave no Gradle.
- Mantenha o mesmo applicationId e aumente o versionCode a cada atualização.

O workflow usa Java 17 e Android SDK Build Tools 35.0.0. Antes de publicar, ele executa zipalign, assina o APK com apksigner e verifica a assinatura com apksigner verify.

## Segurança e recuperação

O GitHub Actions Secret é criptografado pelo GitHub, mas isso não substitui o backup da chave original. Salve o JKS e as senhas em pelo menos dois locais seguros sob seu controle. O GitHub não permite recuperar o valor original de um secret depois que ele foi salvo.

Nunca publique a chave privada, o Base64 do keystore ou as senhas. Se a chave for perdida, uma atualização normal com a mesma identidade de assinatura poderá ficar inviável.
