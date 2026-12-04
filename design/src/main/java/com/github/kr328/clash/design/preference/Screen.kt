package com.github.kr328.clash.design.preference

import android.content.Context
import android.view.View
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.util.resolveThemedColor
import com.google.android.material.card.MaterialCardView
import kotlin.math.roundToInt
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.LinearLayout.LayoutParams.MATCH_PARENT
import android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
import kotlinx.coroutines.CoroutineScope

interface PreferenceScreen : CoroutineScope {
    val context: Context
    val root: ViewGroup
}

fun CoroutineScope.preferenceScreen(
    context: Context,
    configure: PreferenceScreen.() -> Unit
): PreferenceScreen {
    return GlassPreferenceScreen(context, this).apply(configure)
}

private class GlassPreferenceScreen(
    override val context: Context,
    scope: CoroutineScope,
) : PreferenceScreen, CoroutineScope by scope {
    override val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(0, dp(4), 0, dp(16))
    }
    private var group: LinearLayout? = null
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()

    fun add(preference: Preference) {
        if (preference.isCategory) {
            group = null
            root.addView(preference.view, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            return
        }
        val rows = group ?: LinearLayout(context).apply rows@ {
            orientation = LinearLayout.VERTICAL
            val card = MaterialCardView(context).apply {
                radius = dp(18).toFloat()
                cardElevation = 0f
                useCompatPadding = false
                preventCornerOverlap = false
                setCardBackgroundColor(context.resolveThemedColor(com.google.android.material.R.attr.colorSurface))
                strokeColor = ColorUtils.setAlphaComponent(context.resolveThemedColor(androidx.appcompat.R.attr.colorControlNormal), 25)
                strokeWidth = dp(1).coerceAtLeast(1)
                addView(this@rows, ViewGroup.LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            }
            root.addView(card, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply {
                setMargins(dp(16), dp(2), dp(16), dp(8))
            })
            group = this
        }
        if (rows.childCount > 0) {
            rows.addView(View(context).apply {
                setBackgroundColor(ColorUtils.setAlphaComponent(context.resolveThemedColor(androidx.appcompat.R.attr.colorControlNormal), 20))
            }, LayoutParams(MATCH_PARENT, 1).apply { marginStart = dp(14); marginEnd = dp(14) })
        }
        val row = preference.view
        if (row.findViewById<View>(R.id.icon_view)?.visibility == View.GONE) {
            row.setPaddingRelative(dp(14), row.paddingTop, row.paddingEnd, row.paddingBottom)
        }
        rows.addView(row, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }
}

fun PreferenceScreen.addElement(preference: Preference) {
    if (this is GlassPreferenceScreen) add(preference)
    else root.addView(preference.view, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
}