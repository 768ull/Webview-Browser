# Atualização do Webview Browser — Chromium completo

## Motor de navegação

O projeto principal do aplicativo é o código-fonte aberto completo do Chromium para Android. O workflow constrói o alvo `chrome_public_apk`; não constrói `android.webkit.WebView`, `webview_instrumentation_apk` nem Content Shell.

A interface de navegador, abas, histórico, favoritos, downloads, configurações, controles de permissões e renderização são compilados do próprio Chromium.

A pasta `app/` contém a implementação Kotlin/WebView anterior e foi preservada apenas como referência durante a migração. Ela não é usada pelo novo workflow.

## Versão fixada

A versão de origem está em `chromium/VERSION`. O arquivo `chromium/args.gn` configura:

- `target_os = "android"`
- `target_cpu = "arm64"`
- build estável otimizado
- SDK público do Chromium
- `default_target_sdk_version = "37"`
- `chrome_public_manifest_package = "com.webviewbrowser"`

O script `scripts/apply_chromium_branding.py` aplica o nome Webview Browser e instala o PNG oficial do ícone (com o título já incorporado) nos recursos de launcher do Chromium.

## Atualizar o Chromium

1. Confirme a nova versão Stable do Chromium/Chrome para Android.
2. Confira se a tag de origem existe no repositório oficial Chromium.
3. Atualize `chromium/VERSION`.
4. Confira os arquivos GN da mesma revisão, especialmente os argumentos de SDK público e target SDK.
5. Execute o workflow **Webview Browser — Full Chromium Android** num runner Linux `chromium-builder`.
6. Teste o APK num aparelho real antes de publicar uma tag `v*`.

Não misture arquivos de revisões diferentes do Chromium. A API interna e as definições GN podem mudar em cada versão.

## Máquina de compilação

O checkout e a compilação do Chromium completo precisam de Linux x86-64, pelo menos 100 GB livres e no mínimo 8 GB de RAM; 16 GB ou mais é recomendado. Consulte [CHROMIUM_BUILD_HOST.md](CHROMIUM_BUILD_HOST.md) para preparar o runner persistente.

O workflow não usa o runner hospedado comum do GitHub, pois não é uma máquina apropriada para manter o checkout e os caches volumosos do Chromium.

## Chave e pacote

O pacote Android permanece `com.webviewbrowser`. O workflow usa os quatro GitHub Actions Secrets já cadastrados:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_PASSWORD`
- `KEY_ALIAS`

Nunca envie keystore, senha, chave privada ou Base64 de assinatura para o repositório. A mesma chave precisa ser usada para que a nova compilação possa atualizar a instalação existente.

## Assinatura

Após compilar, o workflow:

1. confere o ID de pacote e targetSdk do APK.
2. aplica `zipalign`.
3. assina com V1, V2, V3 e V4.
4. verifica V1/V2/V3 e verifica V4 usando o arquivo `.idsig`.
5. publica APK, `.idsig`, versão Chromium e SHA-256.

## Publicação

- Execução manual: Pre-release de teste.
- Tag `v*`: Release normal.
- O arquivo `.idsig` acompanha o APK como arquivo separado, pois faz parte do esquema V4.
