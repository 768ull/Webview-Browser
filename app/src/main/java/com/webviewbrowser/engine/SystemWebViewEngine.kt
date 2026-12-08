package com.webviewbrowser.engine

import android.content.Context
import android.view.View
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebStorage
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.WebSettings
import androidx.webkit.WebViewCompat

class SystemWebViewEngine(
    context: Context,
    private val incognito: Boolean = false
) : BrowserEngine {
    private val webView = WebView(context)
    private var listener: EngineListener? = null
    private val defaultUserAgent = webView.settings.userAgentString

    override val name = "WebView do sistema"
    override val view: View get() = webView

    init {
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = !incognito
        webView.settings.loadsImagesAutomatically = true
        webView.settings.cacheMode = if (incognito) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
        webView.settings.saveFormData = !incognito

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

        // Consulta a implementação instalada sem presumir uma versão fixa.
        WebViewCompat.getCurrentWebViewPackage(context)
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

    override fun findAllAsync(query: String) {
        webView.findAllAsync(query)
    }

    override fun setDesktopMode(enabled: Boolean) {
        webView.settings.userAgentString = if (enabled) {
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
        } else {
            defaultUserAgent
        }
        webView.settings.useWideViewPort = enabled
        webView.settings.loadWithOverviewMode = enabled
    }

    override fun setJavaScriptEnabled(enabled: Boolean) {
        webView.settings.javaScriptEnabled = enabled
    }

    override fun clearBrowsingData() {
        webView.clearHistory()
        webView.clearCache(true)
        webView.clearFormData()
        CookieManager.getInstance().removeAllCookies(null)
        CookieManager.getInstance().flush()
        WebStorage.getInstance().deleteAllData()
    }

    override fun setListener(listener: EngineListener) {
        this.listener = listener
    }

    override fun destroy() {
        listener = null
        webView.stopLoading()
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        webView.destroy()
    }
}
