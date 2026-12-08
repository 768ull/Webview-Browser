package com.webviewbrowser

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.webviewbrowser.data.BrowserDataStore
import com.webviewbrowser.engine.BrowserEngine
import com.webviewbrowser.engine.EngineListener
import com.webviewbrowser.engine.SystemWebViewEngine

class MainActivity : ComponentActivity(), EngineListener {
    private lateinit var store: BrowserDataStore
    private lateinit var engine: BrowserEngine
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var title: TextView
    private lateinit var webContainer: FrameLayoutCompat
    private val tabs = mutableListOf<Tab>()
    private var activeTab = 0

    private data class Tab(var url: String = "https://www.google.com")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = BrowserDataStore(this)
        tabs += Tab()
        buildBrowserUi()
        createEngineForCurrentTab()
        engine.loadUrl(tabs[activeTab].url)
    }

    private fun buildBrowserUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        address = EditText(this).apply {
            hint = "Pesquisar ou digitar endereço"
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            setText("https://www.google.com")
            layoutParams = LinearLayout.LayoutParams(0, dp(52), 1f)
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) { navigate(address.text.toString()); true } else false
            }
        }
        top.addView(address)
        top.addView(makeButton("Ir") { navigate(address.text.toString()) })
        root.addView(top)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        root.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))
        title = TextView(this).apply { text = "Webview Browser"; setPadding(dp(12), dp(5), dp(12), dp(5)) }
        root.addView(title)

        webContainer = FrameLayoutCompat(this)
        root.addView(webContainer, LinearLayout.LayoutParams(-1, 0, 1f))

        val controls = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        controls.addView(makeButton("‹") { if (engine.canGoBack()) engine.goBack() })
        controls.addView(makeButton("›") { if (engine.canGoForward()) engine.goForward() })
        controls.addView(makeButton("↻") { engine.reload() })
        controls.addView(makeButton("☆") {
            val added = store.toggleBookmark(tabs[activeTab].url)
            Toast.makeText(this, if (added) "Favorito salvo" else "Favorito removido", Toast.LENGTH_SHORT).show()
        })
        controls.addView(makeButton("Abas ${tabs.size}") { addTab() })
        controls.addView(makeButton("Motor") {
            Toast.makeText(this, "Motor ativo: ${engine.name}. Chromium ainda em integração.", Toast.LENGTH_LONG).show()
        })
        root.addView(controls)
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit) =
        Button(this).apply { text = label; isAllCaps = false; setOnClickListener { action() } }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun navigate(raw: String) {
        val value = raw.trim()
        if (value.isEmpty()) return
        val url = when {
            value.startsWith("http://") || value.startsWith("https://") -> value
            value.contains(".") && !value.contains(" ") -> "https://$value"
            else -> "https://www.google.com/search?q=" + Uri.encode(value)
        }
        tabs[activeTab].url = url
        engine.loadUrl(url)
    }

    private fun createEngineForCurrentTab() {
        engine = SystemWebViewEngine(this)
        engine.setListener(this)
        webContainer.removeAllViews()
        webContainer.addView(engine.view, ViewGroup.LayoutParams(-1, -1))
    }

    private fun addTab() {
        tabs[activeTab].url = address.text.toString().ifBlank { tabs[activeTab].url }
        engine.destroy()
        tabs += Tab()
        activeTab = tabs.lastIndex
        createEngineForCurrentTab()
        address.setText(tabs[activeTab].url)
        engine.loadUrl(tabs[activeTab].url)
    }

    override fun onUrlChanged(url: String) {
        tabs[activeTab].url = url
        runOnUiThread { address.setText(url); store.addHistory(url) }
    }
    override fun onTitleChanged(titleText: String?) { runOnUiThread { title.text = titleText ?: "Webview Browser" } }
    override fun onProgressChanged(percent: Int) {
        runOnUiThread { progress.progress = percent; progress.visibility = if (percent in 1..99) View.VISIBLE else View.GONE }
    }
    override fun onDownloadRequested(url: String, userAgent: String?, mimeType: String?) {
        try {
            val request = DownloadManager.Request(Uri.parse(url))
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setTitle(Uri.parse(url).lastPathSegment ?: "Download")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(false)
            if (mimeType != null) request.setMimeType(mimeType)
            if (userAgent != null) request.addRequestHeader("User-Agent", userAgent)
            getSystemService(Context.DOWNLOAD_SERVICE).let { (it as DownloadManager).enqueue(request) }
            Toast.makeText(this, "Download iniciado", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível iniciar o download", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onBackPressed() {
        if (::engine.isInitialized && engine.canGoBack()) engine.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::engine.isInitialized) engine.destroy()
        super.onDestroy()
    }
}

/** FrameLayout isolado para manter o motor como uma View substituível. */
private class FrameLayoutCompat(context: Context) : android.widget.FrameLayout(context)
