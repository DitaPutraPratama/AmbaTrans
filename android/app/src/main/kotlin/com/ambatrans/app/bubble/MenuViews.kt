package com.ambatrans.app.bubble

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toDrawable
import com.ambatrans.app.R

/** Building blocks of the bubble menu: cards on the main page, rows in a picker list. */
class MenuViews(private val context: Context) {
    private val density = context.resources.displayMetrics.density
    private val accent = ContextCompat.getColor(context, R.color.menu_selected)

    fun dp(value: Float): Int = (value * density).toInt()

    /** A white card; [caption] (small, grey) above [label] for settings cards; the active one is outlined. */
    fun card(
        themed: Context,
        label: String,
        icon: Int,
        selected: Boolean = false,
        caption: String? = null,
        onClick: () -> Unit,
    ): View = LinearLayout(themed).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(CARD_PAD_H_DP), dp(CARD_PAD_V_DP), dp(CARD_PAD_H_DP * 2), dp(CARD_PAD_V_DP))
        background = RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), cardShape(selected), null)
        elevation = ELEVATION_DP * density
        isSelected = selected
        contentDescription = listOfNotNull(caption, label).joinToString(": ")
        setOnClickListener { onClick() }
        addView(
            ImageView(themed).apply {
                setImageResource(icon)
                imageTintList = ColorStateList.valueOf(if (selected) accent else TEXT_COLOR)
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            },
            LinearLayout.LayoutParams(dp(ICON_DP), dp(ICON_DP)),
        )
        val texts = LinearLayout(themed).apply {
            orientation = LinearLayout.VERTICAL
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            caption?.let { addView(text(themed, it, CAPTION_SP, CAPTION_COLOR, bold = false)) }
            addView(text(themed, label, LABEL_SP, if (selected) accent else TEXT_COLOR, bold = selected))
        }
        addView(texts, wrap().apply { marginStart = dp(CARD_PAD_H_DP) })
    }

    /** One choice in a picker list; the current one is blue and bold. */
    fun row(themed: Context, label: String, selected: Boolean, onClick: () -> Unit): View =
        text(themed, label, LABEL_SP, if (selected) accent else TEXT_COLOR, bold = selected).apply {
            setPadding(dp(CARD_PAD_H_DP), dp(ROW_PAD_V_DP), dp(CARD_PAD_H_DP * 2), dp(ROW_PAD_V_DP))
            background = RippleDrawable(ColorStateList.valueOf(RIPPLE_COLOR), null, Color.WHITE.toDrawable())
            isSelected = selected
            setOnClickListener { onClick() }
        }

    /** The white rounded panel that holds a picker's header and list. */
    fun panel(themed: Context): LinearLayout = LinearLayout(themed).apply {
        orientation = LinearLayout.VERTICAL
        background = cardShape(selected = false)
        elevation = ELEVATION_DP * density
        clipToOutline = true
    }

    fun wrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.WRAP_CONTENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
    )

    fun fullWidth(topMargin: Int = 0) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT,
    ).apply { this.topMargin = topMargin }

    private fun text(themed: Context, value: String, sp: Float, color: Int, bold: Boolean) = TextView(themed).apply {
        text = value
        textSize = sp
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }

    private fun cardShape(selected: Boolean) = GradientDrawable().apply {
        setColor(Color.WHITE)
        cornerRadius = CORNER_DP * density
        if (selected) {
            setStroke(dp(SELECTED_STROKE_DP), accent)
        } else {
            setStroke(density.toInt().coerceAtLeast(1), BORDER_COLOR)
        }
    }

    private companion object {
        const val CORNER_DP = 16f
        const val SELECTED_STROKE_DP = 2f
        const val CARD_PAD_H_DP = 14f
        const val CARD_PAD_V_DP = 12f
        const val ROW_PAD_V_DP = 11f
        const val ELEVATION_DP = 3f
        const val ICON_DP = 22f
        const val LABEL_SP = 15f
        const val CAPTION_SP = 12f
        val BORDER_COLOR = Color.rgb(0xDD, 0xDD, 0xDD)
        val TEXT_COLOR = Color.rgb(0x1F, 0x1F, 0x1F)
        val CAPTION_COLOR = Color.rgb(0x5F, 0x63, 0x68)
        val RIPPLE_COLOR = Color.argb(0x33, 0x00, 0x47, 0xBB)
    }
}
