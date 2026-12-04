package com.github.kr328.clash.design.adapter

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.graphics.ColorUtils
import com.github.kr328.clash.design.util.resolveThemedColor
import kotlin.math.roundToInt

class PopupListAdapter(
    private val context: Context,
    private val texts: List<CharSequence>,
    private val selected: Int,
) : BaseAdapter() {
    private val colorPrimary = context.resolveThemedColor(com.google.android.material.R.attr.colorPrimary)
    private val colorControlNormal = context.resolveThemedColor(androidx.appcompat.R.attr.colorControlNormal)
    private fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()

    override fun getCount(): Int = texts.size
    override fun getItem(position: Int): Any = texts[position]
    override fun getItemId(position: Int): Long = texts[position].hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val text = (convertView as? TextView) ?: AppCompatTextView(context).apply {
            id = android.R.id.text1
            layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            minHeight = dp(48)
            gravity = android.view.Gravity.CENTER_VERTICAL
            textSize = 14f
            setPaddingRelative(dp(14), dp(10), dp(14), dp(10))
        }
        val checked = position == selected
        text.text = texts[position]
        text.isSelected = checked
        text.typeface = if (checked) Typeface.create("sans-serif-medium", Typeface.NORMAL) else Typeface.DEFAULT
        text.setTextColor(if (checked) colorPrimary else colorControlNormal)
        text.background = GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(if (checked) ColorUtils.setAlphaComponent(colorPrimary, 28) else Color.TRANSPARENT)
        }
        return text
    }
}
