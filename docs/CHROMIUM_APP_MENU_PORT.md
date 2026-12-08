# Menu Chromium: adaptação anterior preservada como referência

Este documento descreve a experiência anterior em que o projeto Kotlin/WebView tentou portar a estrutura visual de `AppMenu` do Chromium.

**Essa implementação deixou de ser usada pelo APK principal.** O novo APK é compilado do navegador Chromium Android completo através de `chrome_public_apk`, portanto o menu, abas e recursos de navegador passam a vir do código-fonte Chromium em vez de `ChromiumAppMenu.kt`.

A classe `app/src/main/java/com/webviewbrowser/ui/appmenu/ChromiumAppMenu.kt` e os vetores correspondentes ficam preservados como referência durante a migração, mas não fazem parte do novo fluxo de compilação.

## Origem do código estudado

- `AppMenu.java`: popup ancorado ao botão, janela flutuante e lista rolável de itens.
  https://chromium.googlesource.com/chromium/src/+/2ed2f59c0b718e434df1a87a5017e4702bfc41a5/chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenu.java
- `AppMenuHandlerImpl.java`: montagem e gerenciamento dos itens, adaptador, exibição e fechamento do menu.
  https://chromium.googlesource.com/chromium/src/+/f25faec60804d43f4d8a5cf826af9d3cbb513246/chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenuHandlerImpl.java
- `AppMenuPropertiesDelegateImpl.java`: estado e disponibilidade dos itens do menu.
  https://chromium.googlesource.com/chromium/src/+/dfd420b7f6d1a329b7fbf8a592af08cccf9f266e/chrome/android/java/src/org/chromium/chrome/browser/app/appmenu/AppMenuPropertiesDelegateImpl.java

O código original depende de módulos internos do Chrome, razão pela qual a adaptação Kotlin não era o menu original completo. A migração para `chrome_public_apk` elimina a necessidade dessa implementação própria.

O código-fonte Chromium é distribuído sob a licença BSD. Consulte o arquivo `LICENSE` do Chromium:
https://chromium.googlesource.com/chromium/src/+/refs/heads/main/LICENSE
