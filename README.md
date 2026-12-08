# Webview Browser

**Webview Browser está migrando para o código-fonte completo do navegador Chromium para Android.**

O APK de destino é construído a partir do alvo upstream `chrome_public_apk`, que compila o navegador Android completo (ChromePublic.apk): interface do navegador, abas, navegação, histórico, favoritos, downloads, configurações, permissões e motor de renderização Chromium. O projeto não usa o Android System WebView como motor principal.

## Base Chromium

- Fonte: repositório oficial [chromium/src](https://chromium.googlesource.com/chromium/src/)
- Versão fixada: `chromium/VERSION`
- Alvo GN/Ninja: `chrome_public_apk`
- Arquitetura inicial: Android ARM64
- Android SDK público: API 37 / targetSdk 37
- Pacote mantido para atualização: `com.webviewbrowser`
- Nome do produto: Webview Browser
- Ícone: pacote oficial `Webview_Browser_Icones_Android.zip`, com título incorporado à arte

O checkout Chromium completo fica fora deste repositório, no computador Linux dedicado que executa o build. O código C++/Java e os recursos do Chromium são compilados em bibliotecas, recursos e código executável dentro do APK; não são copiados como arquivos-fonte brutos.

## Build

O arquivo `scripts/build_chromium_android.sh`:

1. prepara `depot_tools` e faz checkout da versão Chromium fixada;
2. sincroniza dependências e executa os hooks;
3. instala os recursos de ícone oficiais e aplica o nome Webview Browser;
4. gera GN para ARM64 e Android API 37;
5. compila `chrome_public_apk` com Siso/Ninja.

O build completo requer um runner Linux x86-64 dedicado, pelo menos 100 GB livres e pelo menos 8 GB de RAM (16 GB ou mais recomendado). O workflow usa o rótulo `chromium-builder`; runners hospedados comuns do GitHub não são usados para esse trabalho.

Siga [docs/CHROMIUM_BUILD_HOST.md](docs/CHROMIUM_BUILD_HOST.md) para registrar e preparar a máquina.

## Assinatura e publicação

O workflow `.github/workflows/android-release.yml` assina o APK com a chave existente e verifica os esquemas V1, V2, V3 e V4. São necessários os mesmos quatro GitHub Actions Secrets:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_PASSWORD`
- `KEY_ALIAS`

A mesma chave e o mesmo identificador de pacote são obrigatórios para o Android aceitar o novo APK como atualização do app existente.

Execução manual em Actions gera uma Pre-release de teste. Tags `v*` geram Releases normais.

## Estado da migração

O projeto Android Kotlin/AndroidX WebKit anterior, em `app/`, foi mantido como referência temporária, mas **não é usado para compilar o APK Chromium completo**. O novo workflow não chama `gradle assembleRelease`; ele compila o checkout Chromium completo.

O primeiro build completo ainda precisa ser executado em um runner `chromium-builder` online. Não existe APK completo Chromium gerado apenas por esta alteração no repositório.

## Documentação

- [Preparar host de compilação](docs/CHROMIUM_BUILD_HOST.md)
- [Versão e configuração GN do Chromium](chromium/README.md)
- [Arquitetura do menu Chromium portada anteriormente](docs/CHROMIUM_APP_MENU_PORT.md)
- [Atualização e publicação](docs/ATUALIZACAO.md)
- [Ícones adaptativos Android](Webview_Browser_Icones_Android.zip)
