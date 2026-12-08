# Arquitetura do Webview Browser

## Núcleo do navegador

O produto principal passou a usar o código-fonte aberto completo do Chromium para Android. O APK é construído do alvo upstream `chrome_public_apk`, usando:

- Blink e V8 para renderização e JavaScript;
- Content e os serviços de navegador do Chromium;
- interface Android de navegador, gerenciamento de abas e navegação;
- histórico, favoritos, downloads, configurações e permissões;
- código nativo e recursos compilados dentro do próprio APK.

O APK não depende do Android System WebView para renderizar páginas. A versão inicial do Chromium está fixada em `chromium/VERSION`; a configuração Android ARM64/API 37 está em `chromium/args.gn`.

## Identidade Android e atualizações

O pacote é personalizado como `com.webviewbrowser`. O script `scripts/apply_chromium_branding.py` aplica o nome Webview Browser e o ícone oficial com o título integrado.

O workflow usa os quatro GitHub Actions Secrets de assinatura existentes. A mesma chave de assinatura é necessária para o Android reconhecer o APK recompilado como atualização do aplicativo instalado.

## Máquina de build

O checkout completo do Chromium não fica dentro deste repositório; o runner dedicado o mantém em `$HOME/chromium`. O build é executado com `depot_tools`, GN e Siso/Ninja, em Linux x86-64 com pelo menos 100 GB livres.

Veja [CHROMIUM_BUILD_HOST.md](CHROMIUM_BUILD_HOST.md) para registrar o runner `chromium-builder`.

## Código Kotlin/WebView anterior

A pasta `app/` conserva a implementação Kotlin com AndroidX WebKit criada no início do projeto. Ela é uma referência temporária durante a migração e **não faz parte do APK gerado pelo novo workflow Chromium**. O workflow atual não executa `gradle assembleRelease`.
