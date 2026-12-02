package com.itcancun.mjdzul.taskmaster

import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView

/** S27: presentación breve del ícono S25; no carga datos ni crea otra Activity. */
object S27Animaciones {
    fun mostrarInicio(activity: Activity) {
        if (!ValueAnimator.areAnimatorsEnabled()) return
        val container = activity.findViewById<FrameLayout>(android.R.id.content) ?: return
        val icon = activity.resources.getIdentifier("s26_icon_symbol", "drawable", activity.packageName)
        if (icon == 0) return
        val density = activity.resources.displayMetrics.density
        val dp = { value: Int -> (value * density).toInt() }
        val primary = EstiloS24.primario(activity)
        val cover = FrameLayout(activity).apply {
            setBackgroundColor(primary)
            isClickable = false
            importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
        }
        val image = ImageView(activity).apply {
            setImageResource(icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            alpha = 0f
            scaleX = 0.80f
            scaleY = 0.80f
        }
        cover.addView(image, FrameLayout.LayoutParams(dp(150), dp(150), Gravity.CENTER))
        container.addView(cover, FrameLayout.LayoutParams(-1, -1))
        image.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(220L)
            .withEndAction {
                cover.animate().alpha(0f).setStartDelay(100L).setDuration(230L)
                    .withEndAction { (cover.parent as? ViewGroup)?.removeView(cover) }.start()
            }.start()
    }
}
