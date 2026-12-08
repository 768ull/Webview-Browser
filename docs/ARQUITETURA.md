# Arquitetura dos motores

A interface Android nativa conversa com `BrowserEngine`. O motor A é `SystemWebViewEngine`, baseado em `android.webkit.WebView` e AndroidX WebKit 1.18.0. O `EngineSelector` mantém o sistema como opção segura.

O motor B está reservado em `ChromiumEngine`, mas não é declarado pronto: o alvo de instrumentação do Chromium não é uma API pública estável para terceiros. A integração real exige estudar o shell de testes e adaptar as APIs internas à revisão fixada.

Histórico e favoritos ficam em `BrowserDataStore`, fora da implementação do motor. A versão inicial mantém as URLs das abas e usa uma instância WebView para a aba ativa. O próximo incremento deve preservar instâncias por aba, estado de navegação e sessões independentes ao alternar abas/motores.
