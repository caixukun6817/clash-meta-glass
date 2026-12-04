package com.github.kr328.clash.glass

import android.content.Context
import android.content.res.Configuration
import kotlin.math.roundToInt

/** Activity-only density overrides leave application/service resources and VPN state alone. */
object UiScale {
    const val MIN = 80
    const val MAX = 130
    const val STEP = 5
    const val DEFAULT = 100
    private const val PREFERENCES = "glass_appearance"
    private const val KEY = "ui_scale_percent"

    fun normalize(value: Int): Int = (value.coerceIn(MIN, MAX).toFloat() / STEP).roundToInt() * STEP

    fun read(context: Context): Int = normalize(
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getInt(KEY, DEFAULT)
    )

    fun save(context: Context, value: Int) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
            .edit().putInt(KEY, normalize(value)).apply()
    }

    fun wrap(context: Context, value: Int): Context {
        val percent = normalize(value)
        if (percent == DEFAULT) return context
        val factor = percent / 100f
        val base = context.resources.configuration
        val density = base.densityDpi.takeIf { it > 0 } ?: context.resources.displayMetrics.densityDpi
        // Override only density and dp dimensions; inherit locale, system font scale and night mode.
        val override = Configuration().apply {
            fontScale = 0f
            densityDpi = (density * factor).roundToInt()
            if (base.screenWidthDp > 0) screenWidthDp = (base.screenWidthDp / factor).roundToInt()
            if (base.screenHeightDp > 0) screenHeightDp = (base.screenHeightDp / factor).roundToInt()
            if (base.smallestScreenWidthDp > 0) smallestScreenWidthDp = (base.smallestScreenWidthDp / factor).roundToInt()
        }
        return context.createConfigurationContext(override)
    }
}
