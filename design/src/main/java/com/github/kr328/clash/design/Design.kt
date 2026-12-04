package com.github.kr328.clash.design

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import androidx.core.graphics.ColorUtils
import com.github.kr328.clash.design.util.resolveThemedColor
import kotlin.math.roundToInt
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.github.kr328.clash.design.ui.Surface
import com.github.kr328.clash.design.ui.ToastDuration
import com.github.kr328.clash.design.util.setOnInsertsChangedListener
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext

abstract class Design<R>(val context: Context) :
    CoroutineScope by CoroutineScope(Dispatchers.Unconfined) {
    abstract val root: View

    val surface = Surface()
    val requests: Channel<R> = Channel(Channel.UNLIMITED)

    suspend fun showToast(
        resId: Int,
        duration: ToastDuration,
        configure: Snackbar.() -> Unit = {}
    ) {
        return showToast(context.getString(resId), duration, configure)
    }

    suspend fun showToast(
        message: CharSequence,
        duration: ToastDuration,
        configure: Snackbar.() -> Unit = {}
    ) {
        withContext(Dispatchers.Main) {
            Snackbar.make(
                root,
                message,
                when (duration) {
                    ToastDuration.Short -> Snackbar.LENGTH_SHORT
                    ToastDuration.Long -> Snackbar.LENGTH_LONG
                    ToastDuration.Indefinite -> Snackbar.LENGTH_INDEFINITE
                }
            ).apply {
                val density = context.resources.displayMetrics.density
                val fill = context.resolveThemedColor(com.google.android.material.R.attr.colorSurface)
                val text = context.resolveThemedColor(androidx.appcompat.R.attr.colorControlNormal)
                setBackgroundTint(fill)
                setTextColor(text)
                setActionTextColor(context.resolveThemedColor(com.google.android.material.R.attr.colorPrimary))
                view.background = GradientDrawable().apply {
                    cornerRadius = 18 * density
                    setColor(fill)
                    setStroke(density.roundToInt().coerceAtLeast(1), ColorUtils.setAlphaComponent(text, 28))
                }
                (view.layoutParams as? ViewGroup.MarginLayoutParams)?.let { params ->
                    val edge = (16 * density).roundToInt()
                    params.marginStart = maxOf(params.marginStart, edge)
                    params.marginEnd = maxOf(params.marginEnd, edge)
                    params.bottomMargin = maxOf(params.bottomMargin, (12 * density).roundToInt())
                    view.layoutParams = params
                }
            }.apply(configure).show()
        }
    }

    init {
        when (context) {
            is AppCompatActivity -> {
                context.window.decorView.setOnInsertsChangedListener {
                    if (surface.insets != it) {
                        surface.insets = it
                    }
                }
            }
        }
    }
}