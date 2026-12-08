package com.webviewbrowser.engine

import android.content.Context
import android.view.View

/**
 * Ponto de integração futuro. webview_instrumentation_apk é um alvo interno do shell
 * de testes do Chromium, não uma API pública pronta para apps de terceiros.
 * Não simula Chromium: até a integração real existir, o seletor usa SystemWebViewEngine.
 */
class ChromiumEngine(@Suppress("UNUSED_PARAMETER") context: Context) {
    val isIntegrated: Boolean = false
}
