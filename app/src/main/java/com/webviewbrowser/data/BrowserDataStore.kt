package com.webviewbrowser.data

import android.content.Context
import org.json.JSONArray

/** Dados do navegador ficam fora dos motores para sobreviver à troca de engine. */
class BrowserDataStore(context: Context) {
    private val prefs = context.getSharedPreferences("browser_data", Context.MODE_PRIVATE)

    fun addHistory(url: String) {
        val items = JSONArray(prefs.getString("history", "[]"))
        if (items.length() == 0 || items.optString(items.length() - 1) != url) items.put(url)
        while (items.length() > 500) items.remove(0)
        prefs.edit().putString("history", items.toString()).apply()
    }

    fun history(): List<String> {
        val items = JSONArray(prefs.getString("history", "[]"))
        return (0 until items.length()).map { items.optString(it) }
    }

    fun clearHistory() {
        prefs.edit().putString("history", "[]").apply()
    }

    fun bookmarks(): List<String> {
        val items = JSONArray(prefs.getString("bookmarks", "[]"))
        return (0 until items.length()).map { items.optString(it) }
    }

    fun toggleBookmark(url: String): Boolean {
        val items = JSONArray(prefs.getString("bookmarks", "[]"))
        val values = (0 until items.length()).map { items.optString(it) }.toMutableList()
        val added = if (values.contains(url)) { values.remove(url); false } else { values.add(url); true }
        val result = JSONArray()
        values.forEach(result::put)
        prefs.edit().putString("bookmarks", result.toString()).apply()
        return added
    }
}
