package com.github.kr328.clash.design.preference

import android.graphics.drawable.GradientDrawable
import androidx.core.graphics.ColorUtils
import com.github.kr328.clash.design.util.resolveThemedColor
import kotlin.math.roundToInt
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.widget.ListPopupWindow
import com.github.kr328.clash.design.R
import com.github.kr328.clash.design.adapter.PopupListAdapter
import com.github.kr328.clash.design.util.getPixels
import com.github.kr328.clash.design.util.measureWidth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.reflect.KMutableProperty0

interface SelectableListPreference<T> : ClickablePreference {
    var selected: Int

    var listener: OnChangedListener?
}

fun <T> PreferenceScreen.selectableList(
    value: KMutableProperty0<T>,
    values: Array<T>,
    valuesText: Array<Int>,
    @StringRes title: Int,
    @DrawableRes icon: Int? = null,
    configure: SelectableListPreference<T>.() -> Unit = {},
): SelectableListPreference<T> {
    val impl = object : SelectableListPreference<T>, ClickablePreference by clickable(title, icon) {
        override var selected: Int = 0
            set(value) {
                field = value

                this.summary = context.getText(valuesText[value])
            }
        override var listener: OnChangedListener? = null
    }

    impl.configure()

    launch(Dispatchers.Main) {
        val initial = withContext(Dispatchers.IO) {
            value.get()
        }

        impl.selected = values.indexOf(initial)

        impl.clicked {
            popupSelectMenu(impl, value, valuesText.map { context.getText(it) }, values)
        }
    }

    return impl
}

private fun <T> PreferenceScreen.popupSelectMenu(
    impl: SelectableListPreference<T>,
    value: KMutableProperty0<T>,
    valuesText: List<CharSequence>,
    values: Array<T>,
) {
    ListPopupWindow(context).apply {
        val adapter = PopupListAdapter(
            context,
            valuesText,
            impl.selected,
        )

        setAdapter(adapter)

        anchorView = impl.view

        val density = context.resources.displayMetrics.density
        val edge = (16 * density).roundToInt()
        width = adapter.measureWidth(context)
            .coerceAtLeast(context.getPixels(R.dimen.dialog_menu_min_width))
            .coerceAtMost((context.resources.displayMetrics.widthPixels - edge * 2).coerceAtLeast(1))
        setBackgroundDrawable(GradientDrawable().apply {
            cornerRadius = (18 * density)
            setColor(context.resolveThemedColor(com.google.android.material.R.attr.colorSurface))
            setStroke(density.roundToInt().coerceAtLeast(1), ColorUtils.setAlphaComponent(context.resolveThemedColor(androidx.appcompat.R.attr.colorControlNormal), 28))
        })
        isModal = true
        horizontalOffset = (8 * density).roundToInt()

        setOnItemClickListener { _, _, position, _ ->
            dismiss()

            launch(Dispatchers.Main) {
                withContext(Dispatchers.IO) {
                    value.set(values[position])
                }

                impl.selected = position
                impl.listener?.onChanged()
            }
        }

        show()
    }
}