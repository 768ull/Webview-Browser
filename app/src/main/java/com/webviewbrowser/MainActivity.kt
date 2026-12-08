package com.webviewbrowser

import android.app.AlertDialog
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.webviewbrowser.data.BrowserDataStore
import com.webviewbrowser.engine.BrowserEngine
import com.webviewbrowser.engine.EngineListener
import com.webviewbrowser.engine.SystemWebViewEngine
import org.json.JSONArray
import java.util.Locale

class MainActivity : ComponentActivity(), EngineListener {
    private lateinit var store: BrowserDataStore
    private lateinit var engine: BrowserEngine
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar
    private lateinit var pageTitle: TextView
    private lateinit var webContainer: FrameLayout
    private lateinit var menuButton: Button
    private lateinit var rootLayout: LinearLayout

    private val tabs = mutableListOf<Tab>()
    private var activeTab = 0
    private var desktopMode = false
    private var javaScriptEnabled = true
    private var textToSpeech: TextToSpeech? = null
    private var textToSpeechReady = false
    private var pendingSpeech: String? = null

    private data class Tab(
        var url: String = "https://www.google.com",
        val incognito: Boolean = false,
        var group: String? = null
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = BrowserDataStore(this)
        val initialUrl = intent.getStringExtra("shortcut_url") ?: "https://www.google.com"
        tabs += Tab(url = initialUrl)
        buildBrowserUi()
        createEngineForCurrentTab()
        engine.loadUrl(tabs[activeTab].url)
    }

    private fun buildBrowserUi() {
        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(6), dp(4), dp(6), dp(4))
            setBackgroundColor(Color.rgb(30, 30, 30))
        }

        address = EditText(this).apply {
            hint = "Pesquisar ou digitar endereço"
            setSingleLine(true)
            imeOptions = EditorInfo.IME_ACTION_GO
            setText(tabs[activeTab].url)
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.LTGRAY)
            setPadding(dp(12), 0, dp(8), 0)
            background = roundedBackground(Color.rgb(65, 65, 65), dp(28).toFloat())
            layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                marginStart = dp(4)
                marginEnd = dp(5)
            }
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) {
                    navigate(address.text.toString())
                    true
                } else false
            }
        }
        top.addView(address)
        top.addView(makeToolbarButton("Ir", 44) { navigate(address.text.toString()) })
        menuButton = makeToolbarButton("⋮", 48) { showBrowserMenu() }.apply {
            textSize = 27f
            contentDescription = "Mais opções"
        }
        top.addView(menuButton)
        rootLayout.addView(top)

        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
        }
        rootLayout.addView(progress, LinearLayout.LayoutParams(-1, dp(3)))

        pageTitle = TextView(this).apply {
            text = "Webview Browser"
            setTextColor(Color.DKGRAY)
            textSize = 14f
            setPadding(dp(12), dp(5), dp(12), dp(5))
            maxLines = 1
        }
        rootLayout.addView(pageTitle)

        webContainer = FrameLayout(this)
        rootLayout.addView(webContainer, LinearLayout.LayoutParams(-1, 0, 1f))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.rgb(245, 245, 245))
        }
        controls.addView(makeToolbarButton("‹", 0) {
            if (engine.canGoBack()) engine.goBack()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(makeToolbarButton("›", 0) {
            if (engine.canGoForward()) engine.goForward()
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(makeToolbarButton("↻", 0) { engine.reload() },
            LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(makeToolbarButton("☆", 0) { toggleCurrentBookmark() },
            LinearLayout.LayoutParams(0, dp(48), 1f))
        controls.addView(makeToolbarButton("Abas ${tabs.size}", 0) { showRecentTabs() },
            LinearLayout.LayoutParams(0, dp(48), 1.4f))
        rootLayout.addView(controls)
        setContentView(rootLayout)
    }

    private fun makeToolbarButton(label: String, fixedWidthDp: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 15f
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(dp(5), 0, dp(5), 0)
            if (fixedWidthDp > 0) {
                layoutParams = LinearLayout.LayoutParams(dp(fixedWidthDp), dp(48))
            }
            setOnClickListener { action() }
        }

    private fun roundedBackground(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = radius
        }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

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

    private fun currentUrl(): String =
        tabs.getOrNull(activeTab)?.url?.ifBlank { "https://www.google.com" } ?: "https://www.google.com"

    private fun createEngineForCurrentTab() {
        engine = SystemWebViewEngine(this, tabs[activeTab].incognito)
        engine.setListener(this)
        engine.setDesktopMode(desktopMode)
        engine.setJavaScriptEnabled(javaScriptEnabled)
        webContainer.removeAllViews()
        webContainer.addView(engine.view, ViewGroup.LayoutParams(-1, -1))
    }

    private fun addTab(incognito: Boolean = false) {
        if (::engine.isInitialized) {
            tabs[activeTab].url = address.text.toString().ifBlank { tabs[activeTab].url }
            engine.destroy()
        }
        tabs += Tab(incognito = incognito)
        activeTab = tabs.lastIndex
        createEngineForCurrentTab()
        address.setText(tabs[activeTab].url)
        pageTitle.text = if (incognito) "Nova guia anônima" else "Nova guia"
        engine.loadUrl(tabs[activeTab].url)
    }

    private fun toggleCurrentBookmark() {
        val added = store.toggleBookmark(currentUrl())
        Toast.makeText(this, if (added) "Favorito salvo" else "Favorito removido", Toast.LENGTH_SHORT).show()
    }

    private fun showBrowserMenu() {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(9), dp(9), dp(9), dp(9))
            background = roundedBackground(Color.rgb(52, 52, 52), dp(24).toFloat())
        }
        var popup: PopupWindow? = null

        val quickActions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, dp(8))
        }
        fun quick(symbol: String, description: String, enabled: Boolean = true, action: () -> Unit) {
            val item = TextView(this).apply {
                text = symbol
                contentDescription = description
                textSize = 25f
                gravity = Gravity.CENTER
                setTextColor(if (enabled) Color.WHITE else Color.GRAY)
                alpha = if (enabled) 1f else 0.45f
                background = roundedBackground(
                    if (enabled) Color.rgb(35, 35, 35) else Color.rgb(72, 72, 72),
                    dp(40).toFloat()
                )
                isEnabled = enabled
                layoutParams = LinearLayout.LayoutParams(0, dp(46), 1f).apply {
                    setMargins(dp(4), dp(3), dp(4), dp(3))
                }
                setOnClickListener {
                    popup?.dismiss()
                    action()
                }
            }
            quickActions.addView(item)
        }
        quick("←", "Voltar", engine.canGoBack()) { engine.goBack() }
        quick("→", "Avançar", engine.canGoForward()) { engine.goForward() }
        quick("☆", "Adicionar aos favoritos") { toggleCurrentBookmark() }
        quick("⬇", "Transferências") { showDownloads() }
        quick("↻", "Recarregar") { engine.reload() }
        panel.addView(quickActions)
        addMenuDivider(panel)

        fun row(icon: String, label: String, action: () -> Unit) {
            panel.addView(createMenuRow(icon, label) {
                popup?.dismiss()
                action()
            })
        }

        row("＋", "Nova guia") { addTab(false) }
        row("◉", "Nova guia anônima") { addTab(true) }
        row("▦", "Adicionar guia ao grupo") { addActiveTabToGroup() }
        addMenuDivider(panel)

        row("◷", "Histórico") { showHistory() }
        row("▤", "Excluir dados de navegação") { confirmClearBrowsingData() }
        row("☷", "Controles do site") { showSiteControls() }
        addMenuDivider(panel)

        row("⇩", "Transferências") { showDownloads() }
        row("★", "Favoritos") { showBookmarks() }
        row("▣", "Guias recentes") { showRecentTabs() }
        addMenuDivider(panel)

        row("↗", "Compartilhar...") { shareCurrentPage() }
        row("⌕", "Encontrar na página") { findOnPage() }
        row("文", "Traduzir...") { translateCurrentPage() }
        row("▷", "Ouvir esta página") { speakCurrentPage() }
        row("▤", "Mostrar Modo de Leitura") { showReadingMode() }
        row("⇲", "Instalar e criar atalho") { createPageShortcut() }

        val desktopRow = createMenuRow("▢", "Site para computador") {
            desktopMode = !desktopMode
            engine.setDesktopMode(desktopMode)
            engine.reload()
            popup?.dismiss()
        }
        val desktopCheck = TextView(this).apply {
            text = if (desktopMode) "☑" else "□"
            textSize = 22f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(dp(36), -1)
        }
        desktopRow.addView(desktopCheck)
        addMenuDivider(panel)

        row("⚙", "Configurações") { showSettings() }
        row("ⓘ", "Ajuda e feedback") { openHelpAndFeedback() }

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            isVerticalScrollBarEnabled = false
            addView(panel)
        }
        val screenWidth = resources.displayMetrics.widthPixels
        val screenHeight = resources.displayMetrics.heightPixels
        val popupWidth = minOf(dp(320), screenWidth - dp(20)).coerceAtLeast(dp(220))
        val popupHeight = minOf(dp(720), screenHeight - dp(110)).coerceAtLeast(dp(300))
        popup = PopupWindow(scroll, popupWidth, popupHeight, true).apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            elevation = dp(12).toFloat()
        }
        popup?.showAsDropDown(menuButton, menuButton.width - popupWidth, dp(2))
    }

    private fun createMenuRow(icon: String, label: String, action: () -> Unit): LinearLayout {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(54)
            setPadding(dp(5), 0, dp(3), 0)
            isClickable = true
            isFocusable = true
            background = android.util.TypedValue().let {
                val out = android.util.TypedValue()
                theme.resolveAttribute(android.R.attr.selectableItemBackground, out, true)
                if (out.resourceId != 0) getDrawable(out.resourceId) else null
            }
        }
        val iconView = TextView(this).apply {
            text = icon
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            layoutParams = LinearLayout.LayoutParams(dp(45), dp(52))
        }
        val labelView = TextView(this).apply {
            text = label
            textSize = 16.5f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, dp(54), 1f)
        }
        row.addView(iconView)
        row.addView(labelView)
        row.setOnClickListener { action() }
        return row
    }

    private fun addMenuDivider(parent: LinearLayout) {
        val divider = View(this).apply {
            setBackgroundColor(Color.rgb(83, 83, 83))
            layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply {
                setMargins(dp(5), dp(7), dp(5), dp(7))
            }
        }
        parent.addView(divider)
    }

    private fun showHistory() = showUrlList("Histórico", store.history().asReversed())

    private fun showBookmarks() = showUrlList("Favoritos", store.bookmarks().asReversed())

    private fun showUrlList(title: String, urls: List<String>) {
        if (urls.isEmpty()) {
            AlertDialog.Builder(this).setTitle(title).setMessage("Ainda não há itens salvos.")
                .setPositiveButton("Fechar", null).show()
            return
        }
        AlertDialog.Builder(this).setTitle(title).setItems(urls.toTypedArray()) { _, which ->
            navigate(urls[which])
        }.setNegativeButton("Fechar", null).show()
    }

    private fun showRecentTabs() {
        val labels = tabs.mapIndexed { index, tab ->
            val marker = if (index == activeTab) " • " else ""
            val privacy = if (tab.incognito) "Anônima · " else ""
            val group = tab.group?.let { "[$it] " } ?: ""
            "$marker$privacy$group${tab.url}"
        }.toTypedArray()
        AlertDialog.Builder(this).setTitle("Guias recentes").setItems(labels) { _, which ->
            if (which != activeTab) {
                if (::engine.isInitialized) {
                    tabs[activeTab].url = address.text.toString().ifBlank { tabs[activeTab].url }
                    engine.destroy()
                }
                activeTab = which
                createEngineForCurrentTab()
                address.setText(tabs[activeTab].url)
                engine.loadUrl(tabs[activeTab].url)
            }
        }.setPositiveButton("Nova guia") { _, _ -> addTab(false) }
            .setNegativeButton("Fechar", null).show()
    }

    private fun addActiveTabToGroup() {
        val field = EditText(this).apply {
            hint = "Nome do grupo"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        }
        AlertDialog.Builder(this).setTitle("Adicionar guia ao grupo")
            .setView(field)
            .setPositiveButton("Salvar") { _, _ ->
                val groupName = field.text.toString().trim()
                if (groupName.isNotEmpty()) {
                    tabs[activeTab].group = groupName
                    Toast.makeText(this, "Guia adicionada ao grupo $groupName", Toast.LENGTH_SHORT).show()
                }
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun confirmClearBrowsingData() {
        AlertDialog.Builder(this)
            .setTitle("Excluir dados de navegação")
            .setMessage("Isso apaga o histórico, cache, cookies e dados locais dos sites neste navegador. Os favoritos serão mantidos.")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Excluir") { _, _ ->
                engine.clearBrowsingData()
                store.clearHistory()
                Toast.makeText(this, "Dados de navegação excluídos", Toast.LENGTH_SHORT).show()
            }.show()
    }

    private fun showSiteControls() {
        val host = Uri.parse(currentUrl()).host ?: currentUrl()
        val state = if (javaScriptEnabled) "permitido" else "bloqueado"
        AlertDialog.Builder(this)
            .setTitle("Controles do site")
            .setMessage("Site: $host\nJavaScript está $state neste navegador.")
            .setPositiveButton(if (javaScriptEnabled) "Bloquear JavaScript" else "Permitir JavaScript") { _, _ ->
                javaScriptEnabled = !javaScriptEnabled
                engine.setJavaScriptEnabled(javaScriptEnabled)
                engine.reload()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun showDownloads() {
        val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val cursor = try {
            manager.query(DownloadManager.Query())
        } catch (_: Exception) {
            null
        }
        val entries = mutableListOf<String>()
        cursor?.use {
            val titleIndex = it.getColumnIndex(DownloadManager.COLUMN_TITLE)
            val statusIndex = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
            if (it.moveToFirst()) {
                do {
                    val name = if (titleIndex >= 0) it.getString(titleIndex) ?: "Download" else "Download"
                    val status = if (statusIndex >= 0) it.getInt(statusIndex) else -1
                    val statusLabel = when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> "Concluído"
                        DownloadManager.STATUS_FAILED -> "Falhou"
                        DownloadManager.STATUS_RUNNING -> "Em andamento"
                        DownloadManager.STATUS_PENDING -> "Aguardando"
                        else -> "Status desconhecido"
                    }
                    entries += "$name — $statusLabel"
                } while (it.moveToNext())
            }
        }
        val message = if (entries.isEmpty()) "Nenhum download encontrado." else entries.joinToString("\n")
        AlertDialog.Builder(this).setTitle("Transferências")
            .setMessage(message)
            .setPositiveButton("Fechar", null)
            .show()
    }

    private fun shareCurrentPage() {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, currentUrl())
            putExtra(Intent.EXTRA_TITLE, pageTitle.text.toString())
        }
        startActivity(Intent.createChooser(send, "Compartilhar página"))
    }

    private fun findOnPage() {
        val field = EditText(this).apply {
            hint = "Texto para encontrar"
            inputType = InputType.TYPE_CLASS_TEXT
        }
        AlertDialog.Builder(this).setTitle("Encontrar na página")
            .setView(field)
            .setPositiveButton("Encontrar") { _, _ ->
                val query = field.text.toString().trim()
                if (query.isNotEmpty()) engine.findAllAsync(query)
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun translateCurrentPage() {
        val target = "https://translate.google.com/translate?sl=auto&tl=pt&u=" + Uri.encode(currentUrl())
        navigate(target)
    }

    private fun speakCurrentPage() {
        val script = "document.body ? document.body.innerText : document.title"
        engine.evaluateJavascript(script) { raw ->
            val pageText = try {
                JSONArray("[$raw]").optString(0)
            } catch (_: Exception) {
                pageTitle.text.toString()
            }.take(12000).ifBlank { pageTitle.text.toString() }

            pendingSpeech = pageText
            if (textToSpeech == null) {
                textToSpeech = TextToSpeech(this) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        textToSpeechReady = textToSpeech?.setLanguage(Locale("pt", "BR")) != TextToSpeech.LANG_MISSING_DATA
                        speakPendingText()
                    } else {
                        Toast.makeText(this, "Leitura em voz alta indisponível", Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                speakPendingText()
            }
        }
    }

    private fun speakPendingText() {
        val text = pendingSpeech ?: return
        if (!textToSpeechReady) return
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "webview-page")
        pendingSpeech = null
    }

    private fun showReadingMode() {
        engine.evaluateJavascript("document.body ? document.body.innerText : document.title") { raw ->
            val body = try {
                JSONArray("[$raw]").optString(0)
            } catch (_: Exception) {
                ""
            }.trim()
            if (body.isEmpty()) {
                Toast.makeText(this, "Não foi possível extrair o texto desta página", Toast.LENGTH_SHORT).show()
                return@evaluateJavascript
            }
            val textView = TextView(this).apply {
                text = body
                textSize = 18f
                setTextColor(Color.BLACK)
                setPadding(dp(20), dp(16), dp(20), dp(16))
                setTextIsSelectable(true)
            }
            val scroll = ScrollView(this).apply { addView(textView) }
            AlertDialog.Builder(this).setTitle("Modo de leitura")
                .setView(scroll)
                .setPositiveButton("Fechar", null)
                .show()
        }
    }

    private fun createPageShortcut() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O ||
            !ShortcutManagerCompat.isRequestPinShortcutSupported(this)) {
            Toast.makeText(this, "Este launcher não permite criar atalhos", Toast.LENGTH_SHORT).show()
            return
        }
        val shortcut = ShortcutInfoCompat.Builder(this, "page-${System.currentTimeMillis()}")
            .setShortLabel(pageTitle.text.toString().take(24).ifBlank { "Página" })
            .setLongLabel(currentUrl())
            .setIcon(IconCompat.createWithResource(this, applicationInfo.icon))
            .setIntent(Intent(this, MainActivity::class.java)
                .setAction(Intent.ACTION_VIEW)
                .putExtra("shortcut_url", currentUrl()))
            .build()
        val requested = ShortcutManagerCompat.requestPinShortcut(this, shortcut, null)
        Toast.makeText(
            this,
            if (requested) "Solicitação de atalho enviada" else "Não foi possível criar o atalho",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun showSettings() {
        val details = "Motor ativo: ${engine.name}\nJavaScript: ${if (javaScriptEnabled) "ativado" else "desativado"}\nModo computador: ${if (desktopMode) "ativado" else "desativado"}\n\nO motor Chromium embutido ainda está em integração."
        AlertDialog.Builder(this).setTitle("Configurações")
            .setMessage(details)
            .setPositiveButton(if (javaScriptEnabled) "Desativar JavaScript" else "Ativar JavaScript") { _, _ ->
                javaScriptEnabled = !javaScriptEnabled
                engine.setJavaScriptEnabled(javaScriptEnabled)
            }
            .setNeutralButton(if (desktopMode) "Modo para celular" else "Modo computador") { _, _ ->
                desktopMode = !desktopMode
                engine.setDesktopMode(desktopMode)
                engine.reload()
            }
            .setNegativeButton("Fechar", null)
            .show()
    }

    private fun openHelpAndFeedback() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/768ull/Webview-Browser/issues"))
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Não foi possível abrir a página de suporte", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onUrlChanged(url: String) {
        tabs[activeTab].url = url
        runOnUiThread {
            address.setText(url)
            if (!tabs[activeTab].incognito) store.addHistory(url)
        }
    }

    override fun onTitleChanged(titleText: String?) {
        runOnUiThread { pageTitle.text = titleText ?: "Webview Browser" }
    }

    override fun onProgressChanged(percent: Int) {
        runOnUiThread {
            progress.progress = percent
            progress.visibility = if (percent in 1..99) View.VISIBLE else View.GONE
        }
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
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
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
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        super.onDestroy()
    }
}
