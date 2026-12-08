# Menu de aplicativo baseado no Chromium para Android

## Origem

Esta camada reutiliza a arquitetura visual e de apresentação do menu Android do Chromium:

- `AppMenu.java`: popup ancorado ao botão, janela flutuante e lista rolável de itens.
  https://chromium.googlesource.com/chromium/src/+/2ed2f59c0b718e434df1a87a5017e4702bfc41a5/chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenu.java
- `AppMenuHandlerImpl.java`: montagem e gerenciamento dos itens, adaptador, exibição e fechamento do menu.
  https://chromium.googlesource.com/chromium/src/+/f25faec60804d43f4d8a5cf826af9d3cbb513246/chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenuHandlerImpl.java
- `AppMenuPropertiesDelegateImpl.java`: estado e disponibilidade dos itens do menu.
  https://chromium.googlesource.com/chromium/src/+/dfd420b7f6d1a329b7fbf8a592af08cccf9f266e/chrome/android/java/src/org/chromium/chrome/browser/appmenu/AppMenuPropertiesDelegateImpl.java

## Como foi adaptado

Os arquivos originais pertencem ao aplicativo Chrome completo e usam APIs que não são bibliotecas Android independentes, incluindo `org.chromium.base`, `ui.modelutil`, componentes de estilo do Chromium, lifecycle dispatchers, modelos de abas e serviços do Chrome. Copiar esses arquivos sem o restante do Chromium não compilaria neste projeto Android nativo.

Por isso, `ChromiumAppMenu.kt` é uma adaptação Kotlin independente da estrutura de apresentação do Chromium: `PopupWindow` ancorado, barra de ações rápidas, `ListView`, adaptador, itens de ação e divisórias. As ações são conectadas separadamente pela `MainActivity` às funções reais do Webview Browser.

Os vetores em `app/src/main/res/drawable/ic_chromium_menu_*.xml` são recursos do aplicativo para manter ícones consistentes sem depender de emojis ou de recursos internos do Chrome.

## Limites

Esta adaptação não é a classe original `AppMenu` compilada dentro do aplicativo e não traz consigo os serviços internos do Chrome. É uma portabilidade da camada de interface e do padrão de apresentação, mantendo as ações específicas do Webview Browser no aplicativo.

O código-fonte Chromium é distribuído sob a licença BSD. Consulte o arquivo `LICENSE` do Chromium:
https://chromium.googlesource.com/chromium/src/+/refs/heads/main/LICENSE
