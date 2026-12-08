package com.webviewbrowser.engine

import android.content.Context
import android.view.View
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature

class SystemWebViewEngine(context: Context) : BrowserEngine {
    private val webView = WebView(context)
    private var listener: EngineListener? = null

    override val name = "WebView do sistema"
    override val view: View get() = webView

    init {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.webViewClient = object : WebViewClient() {
            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                listener?.onUrlChanged(url)
            }
            override fun onPageFinished(view: WebView, url: String) {
                listener?.onUrlChanged(url)
            }
        }
        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, progress: Int) {
                listener?.onProgressChanged(progress)
            }
            override fun onReceivedTitle(view: WebView, title: String?) {
                listener?.onTitleChanged(title)
            }
        }
        webView.setDownloadListener(DownloadListener { url, userAgent, _, mimeType, _ ->
            listener?.onDownloadRequested(url, userAgent, mimeType)
        })

        // As APIs AndroidX só são chamadas quando a implementação informa suporte.
        if (WebViewFeature.isFeatureSupported(WebViewFeature.GET_WEB_CHROME_CLIENT)) {
            WebViewCompat.getCurrentWebViewPackage(context)
        }
    }

    override fun loadUrl(url: String) = webView.loadUrl(url)
    override fun goBack() = webView.goBack()
    override fun goForward() = webView.goForward()
    override fun reload() = webView.reload()
    override fun canGoBack() = webView.canGoBack()
    override fun canGoForward() = webView.canGoForward()
    override fun evaluateJavascript(script: String, callback: ((String?) -> Unit)?) {
        webView.evaluateJavascript(script) { result -> callback?.invoke(result) }
    }
    override fun setListener(listener: EngineListener) { this.listener = listener }
    override fun destroy() {
        listener = null
        webView.stopLoading()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        webView.destroy()
    }
}
