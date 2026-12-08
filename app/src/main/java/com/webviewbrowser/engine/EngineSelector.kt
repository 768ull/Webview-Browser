package com.webviewbrowser.engine

import android.content.Context
import androidx.webkit.WebViewCompat

enum class EngineType { SYSTEM, CHROMIUM }

object EngineSelector {
    // O motor Chromium permanece indisponível até existir uma integração real do AwContents.
    fun systemWebViewVersion(context: Context): String? =
        WebViewCompat.getCurrentWebViewPackage(context)?.versionName

    fun choose(context: Context, savedChoice: EngineType?): EngineType =
        when (savedChoice) {
            EngineType.SYSTEM, null -> EngineType.SYSTEM
            EngineType.CHROMIUM -> EngineType.SYSTEM // fallback seguro enquanto o motor B não está integrado.
        }
}
