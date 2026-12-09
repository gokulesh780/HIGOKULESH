package com.gokulesh.greeting

import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import java.util.Locale

class GreetingActivity : Activity(), TextToSpeech.OnInitListener {

    private val handler = Handler(Looper.getMainLooper())
    private var tts: TextToSpeech? = null
    private var closing = false
    private var pulse: ValueAnimator? = null

    private val glow = Color.parseColor("#4FC3F7")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)

        val root = FrameLayout(this)
        root.background = GradientDrawable().apply {
            gradientType = GradientDrawable.RADIAL_GRADIENT
            gradientRadius = 1100f
            colors = intArrayOf(Color.parseColor("#0B1B2B"), Color.parseColor("#000000"))
            setGradientCenter(0.5f, 0.5f)
        }

        val title = TextView(this).apply {
            text = "HI GOKULESH!"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 72f)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            setShadowLayer(12f, 0f, 0f, glow)
            alpha = 0f
            scaleX = 0.9f
            scaleY = 0.9f
        }
        root.addView(title, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        setContentView(root)

        // Fade and scale in
        title.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(1400).setInterpolator(DecelerateInterpolator()).start()

        // Soft glow pulse
        pulse = ValueAnimator.ofFloat(12f, 44f).apply {
            duration = 1300
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener { title.setShadowLayer(it.animatedValue as Float, 0f, 0f, glow) }
            start()
        }

        // Voice (uses the TTS engine already installed on the TV)
        tts = TextToSpeech(this, this)

        // Leave after about 4.5 seconds
        handler.postDelayed({ exit(title) }, 4500)
    }

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS || closing) return
        tts?.language = Locale.ENGLISH
        tts?.setSpeechRate(0.9f)
        handler.postDelayed({
            if (!closing) tts?.speak("Hi Gokulesh", TextToSpeech.QUEUE_FLUSH, null, "greet")
        }, 500)
    }

    private fun exit(title: View?) {
        if (closing) return
        closing = true
        handler.removeCallbacksAndMessages(null)
        if (title != null) {
            title.animate().alpha(0f).setDuration(500).withEndAction { finishNow() }.start()
        } else {
            finishNow()
        }
    }

    private fun finishNow() {
        finish()
        overridePendingTransition(0, 0)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        // Any remote button skips the greeting
        exit(null)
        return true
    }

    override fun onDestroy() {
        pulse?.cancel()
        handler.removeCallbacksAndMessages(null)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
