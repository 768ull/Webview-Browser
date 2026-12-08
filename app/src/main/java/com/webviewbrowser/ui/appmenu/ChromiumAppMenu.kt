package com.webviewbrowser.ui.appmenu

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.PopupWindow
import android.widget.TextView

/**
 * Standalone Kotlin port of the popup/list-adapter structure used by Chromium's Android AppMenu.
 *
 * Chromium reference:
 * chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenu.java
 * chrome/browser/ui/android/appmenu/internal/java/src/org/chromium/chrome/browser/ui/appmenu/AppMenuHandlerImpl.java
 *
 * The upstream classes rely on Chromium-only base, MVC model, style and lifecycle modules.
 * This port keeps the same Android popup + list + adapter separation and connects to this app's actions.
 */
data class ChromiumMenuAction(
    val title: String,
    val iconRes: Int,
    val onClick: () -> Unit,
    val enabled: Boolean = true
)

sealed class ChromiumMenuEntry {
    data class Item(
        val action: ChromiumMenuAction,
        val trailingText: String? = null
    ) : ChromiumMenuEntry()

    object Divider : ChromiumMenuEntry()
}

class ChromiumAppMenu(
    private val context: Context,
    private val anchor: View
) {
    private var popup: PopupWindow? = null

    fun show(
        quickActions: List<ChromiumMenuAction>,
        entries: List<ChromiumMenuEntry>
    ) {
        dismiss()

        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(8), dp(8), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.rgb(53, 53, 53))
                cornerRadius = dp(22).toFloat()
            }
            clipToOutline = true
        }

        val quickRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(2), 0, dp(8))
        }
        quickActions.forEach { action ->
            val holder = FrameLayout(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    setMargins(dp(4), dp(2), dp(4), dp(2))
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.rgb(35, 35, 35))
                }
                alpha = if (action.enabled) 1f else 0.40f
                isEnabled = action.enabled
                contentDescription = action.title
            }
            val image = ImageView(context).apply {
                setImageResource(action.iconRes)
                setColorFilter(Color.rgb(235, 235, 235))
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(11), dp(11), dp(11), dp(11))
                layoutParams = FrameLayout.LayoutParams(-1, -1)
            }
            holder.addView(image)
            holder.setOnClickListener {
                if (action.enabled) {
                    dismiss()
                    action.onClick()
                }
            }
            quickRow.addView(holder)
        }
        content.addView(quickRow)

        val headerDivider = View(context).apply {
            setBackgroundColor(Color.rgb(83, 83, 83))
            layoutParams = LinearLayout.LayoutParams(-1, dp(1)).apply {
                setMargins(dp(5), 0, dp(5), dp(5))
            }
        }
        content.addView(headerDivider)

        val list = ListView(context).apply {
            this.divider = null
            dividerHeight = 0
            cacheColorHint = Color.TRANSPARENT
            selector = ColorDrawable(Color.TRANSPARENT)
            isVerticalScrollBarEnabled = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(2))
            adapter = MenuAdapter(entries, density)
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
        }
        content.addView(
            list,
            LinearLayout.LayoutParams(-1, 0, 1f)
        )

        val metrics = context.resources.displayMetrics
        val screenWidthDp = (metrics.widthPixels / density).toInt()
        val screenHeightDp = (metrics.heightPixels / density).toInt()
        val width = dp(minOf(360, screenWidthDp - 20).coerceAtLeast(220))
        val availableHeight = (screenHeightDp - 100).coerceAtLeast(280)
        val height = dp(minOf(720, availableHeight))

        popup = PopupWindow(content, width, height, true).apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            isClippingEnabled = true
            elevation = dp(12).toFloat()
            setOnDismissListener { popup = null }
        }

        // Chromium anchors the popup to the menu button and calculates screen bounds.
        // Align this standalone port to the end edge of the app-menu button.
        popup?.showAsDropDown(anchor, anchor.width - width, dp(2), Gravity.NO_GRAVITY)
    }

    fun dismiss() {
        popup?.dismiss()
        popup = null
    }

    private inner class MenuAdapter(
        private val entries: List<ChromiumMenuEntry>,
        private val density: Float
    ) : BaseAdapter() {
        private fun dp(value: Int) = (value * density).toInt()

        override fun getCount(): Int = entries.size
        override fun getItem(position: Int): Any = entries[position]
        override fun getItemId(position: Int): Long = position.toLong()
        override fun getViewTypeCount(): Int = 2
        override fun getItemViewType(position: Int): Int =
            if (entries[position] is ChromiumMenuEntry.Divider) 1 else 0
        override fun isEnabled(position: Int): Boolean =
            entries[position] is ChromiumMenuEntry.Item

        override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
            return when (val entry = entries[position]) {
                is ChromiumMenuEntry.Divider -> convertView ?: FrameLayout(context).apply {
                    layoutParams = AbsListViewLayoutParams(-1, dp(14))
                    addView(View(context).apply {
                        setBackgroundColor(Color.rgb(83, 83, 83))
                        layoutParams = FrameLayout.LayoutParams(-1, dp(1), Gravity.CENTER).apply {
                            leftMargin = dp(7)
                            rightMargin = dp(7)
                        }
                    })
                }
                is ChromiumMenuEntry.Item -> bindItem(entry, convertView)
            }
        }

        private fun bindItem(
            entry: ChromiumMenuEntry.Item,
            recycled: View?
        ): View {
            val row = (recycled as? LinearLayout) ?: LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                minimumHeight = dp(54)
                setPadding(dp(5), 0, dp(5), 0)
                val value = TypedValue()
                if (context.theme.resolveAttribute(android.R.attr.selectableItemBackground, value, true) && value.resourceId != 0) {
                    setBackgroundResource(value.resourceId)
                }
                val icon = ImageView(context).apply {
                    id = android.R.id.icon
                    layoutParams = LinearLayout.LayoutParams(dp(44), dp(52))
                    scaleType = ImageView.ScaleType.CENTER_INSIDE
                    setPadding(dp(8), dp(8), dp(8), dp(8))
                }
                val title = TextView(context).apply {
                    id = android.R.id.text1
                    textSize = 16f
                    isSingleLine = true
                    ellipsize = android.text.TextUtils.TruncateAt.END
                    setTextColor(Color.WHITE)
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, dp(54), 1f)
                }
                val trailing = TextView(context).apply {
                    id = android.R.id.text2
                    textSize = 21f
                    setTextColor(Color.LTGRAY)
                    gravity = Gravity.CENTER
                    layoutParams = LinearLayout.LayoutParams(dp(38), dp(54))
                }
                addView(icon)
                addView(title)
                addView(trailing)
            }

            val icon = row.findViewById<ImageView>(android.R.id.icon)
            val title = row.findViewById<TextView>(android.R.id.text1)
            val trailing = row.findViewById<TextView>(android.R.id.text2)

            icon.setImageResource(entry.action.iconRes)
            icon.setColorFilter(Color.rgb(205, 205, 205))
            title.text = entry.action.title
            trailing.text = entry.trailingText.orEmpty()

            val enabled = entry.action.enabled
            row.alpha = if (enabled) 1f else 0.42f
            row.isEnabled = enabled
            row.setOnClickListener {
                if (enabled) {
                    dismiss()
                    entry.action.onClick()
                }
            }
            return row
        }
    }

    private class AbsListViewLayoutParams(width: Int, height: Int) :
        android.widget.AbsListView.LayoutParams(width, height)
}
