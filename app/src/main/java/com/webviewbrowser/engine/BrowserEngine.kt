package com.webviewbrowser.engine

import android.view.View

interface BrowserEngine {
    val name: String
    val view: View
    fun loadUrl(url: String)
    fun goBack()
    fun goForward()
    fun reload()
    fun canGoBack(): Boolean
    fun canGoForward(): Boolean
    fun evaluateJavascript(script: String, callback: ((String?) -> Unit)? = null)
    fun setListener(listener: EngineListener)
    fun destroy()
}

interface EngineListener {
    fun onUrlChanged(url: String)
    fun onTitleChanged(title: String?)
    fun onProgressChanged(percent: Int)
    fun onDownloadRequested(url: String, userAgent: String?, mimeType: String?)
}
