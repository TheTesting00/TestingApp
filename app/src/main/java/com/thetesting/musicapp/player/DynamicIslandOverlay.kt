package com.thetesting.musicapp.player

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.text.TextUtils
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.thetesting.musicapp.MainActivity
import com.thetesting.musicapp.R
import com.thetesting.musicapp.model.Song

class DynamicIslandOverlay(
    private val context: Context,
    private val onPlayPause: () -> Unit,
    private val onPrevious: () -> Unit,
    private val onNext: () -> Unit,
    private val onDismissTemp: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var rootView: LinearLayout? = null
    private var layoutParams: WindowManager.LayoutParams? = null
    private var isExpanded = false
    private var lastSong: Song? = null
    private var lastIsPlaying = false
    private var lastCover: Bitmap? = null

    fun canDrawOverlay(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun showOrUpdate(song: Song, isPlaying: Boolean, coverBitmap: Bitmap?) {
        if (!canDrawOverlay()) {
            hide()
            return
        }
        lastSong = song
        lastIsPlaying = isPlaying
        lastCover = coverBitmap

        if (rootView == null) {
            createAndAttach()
        } else {
            refreshViews()
        }
    }

    fun hide() {
        rootView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
        }
        rootView = null
        layoutParams = null
        isExpanded = false
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createAndAttach() {
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            x = 0
            y = dp(10)
        }

        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            elevation = dp(12).toFloat()
        }

        var initialX = 0
        var initialY = 0
        var initialTouchX = 0f
        var initialTouchY = 0f
        var moved = false

        container.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    initialTouchX = event.rawX
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - initialTouchX).toInt()
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (kotlin.math.abs(dx) > 10 || kotlin.math.abs(dy) > 10) {
                        moved = true
                        params.x = initialX + dx
                        params.y = (initialY + dy).coerceAtLeast(0)
                        try {
                            windowManager.updateViewLayout(container, params)
                        } catch (_: Exception) {
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        isExpanded = !isExpanded
                        refreshViews()
                    }
                    true
                }
                else -> false
            }
        }

        rootView = container
        layoutParams = params
        refreshViews()

        try {
            windowManager.addView(container, params)
        } catch (_: Exception) {
            rootView = null
        }
    }

    private fun refreshViews() {
        val container = rootView ?: return
        val song = lastSong ?: return
        container.removeAllViews()

        val bgDrawable = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = dp(if (isExpanded) 24 else 50).toFloat()
            setColor(Color.parseColor("#F00E1220"))
            setStroke(dp(1), Color.parseColor("#88A78BFA"))
        }
        container.background = bgDrawable

        if (!isExpanded) {
            container.setPadding(dp(10), dp(6), dp(10), dp(6))
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val coverView = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(26), dp(26))
                scaleType = ImageView.ScaleType.CENTER_CROP
                if (lastCover != null) setImageBitmap(lastCover)
                else setImageResource(R.drawable.default_music_cover)
                clipToOutline = true
                outlineProvider = object : android.view.ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: android.graphics.Outline) {
                        outline.setOval(0, 0, view.width, view.height)
                    }
                }
            }

            val titleView = TextView(context).apply {
                val lp = LinearLayout.LayoutParams(dp(124), LinearLayout.LayoutParams.WRAP_CONTENT)
                lp.marginStart = dp(8)
                lp.marginEnd = dp(8)
                layoutParams = lp
                text = song.title
                setTextColor(Color.WHITE)
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }

            val dotView = View(context).apply {
                val lp = LinearLayout.LayoutParams(dp(7), dp(7))
                lp.marginEnd = dp(8)
                layoutParams = lp
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(if (lastIsPlaying) Color.parseColor("#34D399") else Color.parseColor("#F472B6"))
                }
            }

            val playBtn = ImageButton(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28))
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.WHITE)
                }
                setImageResource(if (lastIsPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(5), dp(5), dp(5), dp(5))
                setOnClickListener { onPlayPause() }
            }

            row.addView(coverView)
            row.addView(titleView)
            row.addView(dotView)
            row.addView(playBtn)
            container.addView(row)
        } else {
            container.setPadding(dp(14), dp(12), dp(14), dp(12))
            val wrapper = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(dp(288), LinearLayout.LayoutParams.WRAP_CONTENT)
            }

            val topRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val coverView = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
                scaleType = ImageView.ScaleType.CENTER_CROP
                if (lastCover != null) setImageBitmap(lastCover)
                else setImageResource(R.drawable.default_music_cover)
                clipToOutline = true
                outlineProvider = object : android.view.ViewOutlineProvider() {
                    override fun getOutline(view: View, outline: android.graphics.Outline) {
                        outline.setRoundRect(0, 0, view.width, view.height, dp(12).toFloat())
                    }
                }
            }

            val infoCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.marginStart = dp(10)
                lp.marginEnd = dp(6)
                layoutParams = lp
            }

            val titleView = TextView(context).apply {
                text = song.title
                setTextColor(Color.WHITE)
                textSize = 14f
                typeface = Typeface.DEFAULT_BOLD
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            val artistView = TextView(context).apply {
                text = song.artist
                setTextColor(Color.parseColor("#B3FFFFFF"))
                textSize = 12f
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
            }
            infoCol.addView(titleView)
            infoCol.addView(artistView)

            val closeView = TextView(context).apply {
                text = "✕"
                setTextColor(Color.parseColor("#AAFFFFFF"))
                textSize = 15f
                setPadding(dp(8), dp(4), dp(8), dp(4))
                setOnClickListener { onDismissTemp() }
            }

            topRow.addView(coverView)
            topRow.addView(infoCol)
            topRow.addView(closeView)

            val controlsRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.topMargin = dp(10)
                layoutParams = lp
            }

            val prevBtn = ImageButton(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
                setBackgroundColor(Color.TRANSPARENT)
                setImageResource(R.drawable.ic_widget_prev)
                setOnClickListener { onPrevious() }
            }

            val playBtn = ImageButton(context).apply {
                val lp = LinearLayout.LayoutParams(dp(42), dp(42))
                lp.marginStart = dp(16)
                lp.marginEnd = dp(16)
                layoutParams = lp
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.WHITE)
                }
                setImageResource(if (lastIsPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play)
                scaleType = ImageView.ScaleType.CENTER_INSIDE
                setPadding(dp(8), dp(8), dp(8), dp(8))
                setOnClickListener { onPlayPause() }
            }

            val nextBtn = ImageButton(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(38))
                setBackgroundColor(Color.TRANSPARENT)
                setImageResource(R.drawable.ic_widget_next)
                setOnClickListener { onNext() }
            }

            val openBtn = TextView(context).apply {
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginStart = dp(12)
                layoutParams = lp
                text = "Buka"
                setTextColor(Color.WHITE)
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(14).toFloat()
                    setColor(Color.parseColor("#6D5DF6"))
                }
                setPadding(dp(12), dp(6), dp(12), dp(6))
                setOnClickListener {
                    isExpanded = false
                    val intent = Intent(context, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    context.startActivity(intent)
                }
            }

            controlsRow.addView(prevBtn)
            controlsRow.addView(playBtn)
            controlsRow.addView(nextBtn)
            controlsRow.addView(openBtn)

            wrapper.addView(topRow)
            wrapper.addView(controlsRow)
            container.addView(wrapper)
        }
    }

    private fun dp(value: Int): Int {
        return (value * context.resources.displayMetrics.density).toInt()
    }
}
