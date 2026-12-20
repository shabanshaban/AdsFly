package dev.adsfly.examples

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.farad.xadsfly.NativeAdLayout
import com.farad.xadsfly.NativeAdViews
import kotlin.math.roundToInt

/** App-side example: a new, unattached native card is created for each request. */
fun customMediaLayout(): NativeAdLayout = NativeAdLayout.Custom { _, parent ->
    val context = parent.context
    fun dp(value: Int) = (value * context.resources.displayMetrics.density).roundToInt()

    val root = FrameLayout(context).apply {
        layoutParams = ViewGroup.LayoutParams(-1, -2)
        background = GradientDrawable().apply {
            setColor(Color.rgb(246, 248, 252))
            cornerRadius = dp(12).toFloat()
            setStroke(dp(1), Color.rgb(216, 223, 233))
        }
    }
    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(12), dp(12), dp(12), dp(12))
    }
    val attribution = TextView(context).apply {
        text = "Ad"
        textSize = 12f
    }
    // Leave the top-end corner clear for the SDK's AdChoices/disclosure controls.
    content.addView(attribution, LinearLayout.LayoutParams(-1, -2).apply {
        marginEnd = dp(36)
    })
    val icon = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_INSIDE }
    content.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
    val title = TextView(context).apply {
        textSize = 18f
        setTypeface(typeface, Typeface.BOLD)
    }
    content.addView(title, LinearLayout.LayoutParams(-1, -2))
    val body = TextView(context).apply { textSize = 14f }
    content.addView(body, LinearLayout.LayoutParams(-1, -2))
    // Keep this empty. Provider SDKs insert their own image/video media view.
    // Its measured width must be >= 300 dp for Yandex video; height here is 180 dp.
    val media = FrameLayout(context)
    content.addView(media, LinearLayout.LayoutParams(-1, dp(180)).apply {
        topMargin = dp(8)
    })
    // A real Android Button also satisfies Tapsell's CTA view requirement.
    val cta = Button(context)
    content.addView(cta, LinearLayout.LayoutParams(-1, -2))
    root.addView(content, FrameLayout.LayoutParams(-1, -2))

    NativeAdViews(
        root = root,
        title = title,
        sponsored = attribution,
        body = body,
        icon = icon,
        mediaContainer = media,
        callToAction = cta,
    )
}
