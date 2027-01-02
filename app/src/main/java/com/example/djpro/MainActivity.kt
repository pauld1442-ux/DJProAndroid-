
package com.example.djpro

import android.app.Activity
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private var leftPlayer: MediaPlayer? = null
    private var rightPlayer: MediaPlayer? = null
    private lateinit var leftStatus: TextView
    private lateinit var rightStatus: TextView
    private lateinit var libraryStatus: TextView

    private val pickLeft = 101
    private val pickRight = 102

    private val bg = Color.rgb(5, 8, 19)
    private val panel = Color.rgb(15, 22, 38)
    private val cyan = Color.rgb(25, 217, 255)
    private val purple = Color.rgb(184, 91, 255)
    private val white = Color.rgb(245, 248, 255)
    private val muted = Color.rgb(143, 160, 187)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation =
            android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(5), dp(10), dp(7))
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        header.addView(TextView(this).apply {
            text = "DJ PRO"
            textSize = 25f
            setTextColor(cyan)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            letterSpacing = 0.12f
        }, LinearLayout.LayoutParams(0, dp(39), 1f))

        header.addView(TextView(this).apply {
            text = "NEON SERIES   •   DUAL DECK SYSTEM"
            textSize = 11f
            setTextColor(purple)
            gravity = Gravity.CENTER_VERTICAL
            typeface = Typeface.DEFAULT_BOLD
        })

        root.addView(header)

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        main.addView(
            makeDeck("DECK A", true),
            LinearLayout.LayoutParams(0, -1, 1f).apply {
                marginEnd = dp(7)
            }
        )

        main.addView(
            makeMixer(),
            LinearLayout.LayoutParams(dp(145), -1)
        )

        main.addView(
            makeDeck("DECK B", false),
            LinearLayout.LayoutParams(0, -1, 1f).apply {
                marginStart = dp(7)
            }
        )

        root.addView(main, LinearLayout.LayoutParams(-1, 0, 1f))

        val library = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(10), dp(4), dp(10), dp(4))
            setBackgroundColor(Color.rgb(12, 19, 33))
        }

        val info = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        info.addView(TextView(this).apply {
            text = "MUSIC LIBRARY  /  QUEUE"
            textSize = 12f
            setTextColor(cyan)
            typeface = Typeface.DEFAULT_BOLD
        })

        libraryStatus = TextView(this).apply {
            text = "Load a track to begin mixing"
            textSize = 10f
            setTextColor(muted)
        }

        info.addView(libraryStatus)
        library.addView(info, LinearLayout.LayoutParams(0, -2, 1f))

        library.addView(
            makeButton("LOAD A", cyan, 11f) { pickTrack(true) },
            LinearLayout.LayoutParams(dp(83), dp(39)).apply {
                marginEnd = dp(6)
            }
        )

        library.addView(
            makeButton("LOAD B", purple, 11f) { pickTrack(false) },
            LinearLayout.LayoutParams(dp(83), dp(39))
        )

        root.addView(
            library,
            LinearLayout.LayoutParams(-1, dp(52)).apply {
                topMargin = dp(6)
            }
        )

        setContentView(root)
    }

    private fun makeDeck(name: String, left: Boolean): View {
        val accent = if (left) cyan else purple

        val deck = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(6), dp(8), dp(6))
            setBackgroundColor(panel)
        }

        deck.addView(TextView(this).apply {
            text = "◈   $name"
            textSize = 16f
            setTextColor(accent)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(27)))

        val status = TextView(this).apply {
            text = "NO TRACK LOADED"
            textSize = 10f
            setTextColor(white)
            gravity = Gravity.CENTER
            maxLines = 1
        }

        if (left) leftStatus = status else rightStatus = status

        deck.addView(status, LinearLayout.LayoutParams(-1, dp(24)))

        deck.addView(
            JogWheelView(this, accent, left),
            LinearLayout.LayoutParams(-1, 0, 1f).apply {
                topMargin = dp(3)
                bottomMargin = dp(4)
            }
        )

        deck.addView(TextView(this).apply {
            text = "TRACK POSITION"
            textSize = 9f
            setTextColor(muted)
        })

        val seek = SeekBar(this).apply {
            max = 1000
            progressTintList =
                android.content.res.ColorStateList.valueOf(accent)
            thumbTintList =
                android.content.res.ColorStateList.valueOf(accent)

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        sb: SeekBar?, value: Int, fromUser: Boolean
                    ) {
                        val player = if (left) leftPlayer else rightPlayer
                        if (fromUser && player != null && player.duration > 0) {
                            player.seekTo(player.duration * value / 1000)
                        }
                    }

                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                }
            )
        }

        deck.addView(seek, LinearLayout.LayoutParams(-1, dp(24)))

        val primary = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        primary.addView(
            makeButton("LOAD TRACK", accent, 10f) { pickTrack(left) },
            LinearLayout.LayoutParams(0, dp(39), 1f).apply {
                marginEnd = dp(4)
            }
        )

        primary.addView(
            makeButton("▶ PLAY", accent, 12f) {
                val player = if (left) leftPlayer else rightPlayer
                if (player == null) {
                    toast("Load a track first")
                } else {
                    try {
                        if (player.isPlaying) player.pause() else player.start()
                    } catch (_: Exception) {
                        toast("Unable to play this track")
                    }
                }
            },
            LinearLayout.LayoutParams(0, dp(39), 1f)
        )

        deck.addView(primary)

        val secondary = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        secondary.addView(
            makeButton("CUE", 0xFF26334A.toInt(), 10f) {
                val player = if (left) leftPlayer else rightPlayer
                if (player != null) player.seekTo(0)
                else toast("Load a track first")
            },
            LinearLayout.LayoutParams(0, dp(31), 1f).apply {
                marginEnd = dp(4)
            }
        )

        secondary.addView(
            makeButton("SYNC", 0xFF26334A.toInt(), 10f) {
                toast("Beat sync is coming soon")
            },
            LinearLayout.LayoutParams(0, dp(31), 1f).apply {
                marginEnd = dp(4)
            }
        )

        secondary.addView(
            makeButton("LOOP", 0xFF26334A.toInt(), 10f) {
                toast("Loop control is coming soon")
            },
            LinearLayout.LayoutParams(0, dp(31), 1f)
        )

        deck.addView(
            secondary,
            LinearLayout.LayoutParams(-1, dp(31)).apply {
                topMargin = dp(4)
            }
        )

        return deck
    }

    private fun makeMixer(): View {
        val mixer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(7), dp(8), dp(7), dp(6))
            setBackgroundColor(Color.rgb(25, 20, 43))
        }

        mixer.addView(TextView(this).apply {
            text = "MIXER"
            textSize = 17f
            setTextColor(purple)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(29)))

        mixer.addView(TextView(this).apply {
            text = "MASTER LEVEL"
            textSize = 9f
            setTextColor(muted)
            gravity = Gravity.CENTER
        })

        mixer.addView(SeekBar(this).apply {
            max = 100
            progress = 80
            progressTintList =
                android.content.res.ColorStateList.valueOf(cyan)
            thumbTintList =
                android.content.res.ColorStateList.valueOf(white)
        }, LinearLayout.LayoutParams(-1, dp(28)))

        listOf("HIGH", "MID", "LOW").forEachIndexed { index, label ->
            mixer.addView(TextView(this).apply {
                text = label
                textSize = 9f
                setTextColor(if (index % 2 == 0) cyan else purple)
                gravity = Gravity.CENTER
            })

            mixer.addView(SeekBar(this).apply {
                max = 100
                progress = 50
                progressTintList =
                    android.content.res.ColorStateList.valueOf(
                        if (index % 2 == 0) cyan else purple
                    )
                thumbTintList =
                    android.content.res.ColorStateList.valueOf(white)
                contentDescription = "$label mixer control"
            }, LinearLayout.LayoutParams(-1, dp(30)))
        }

        mixer.addView(TextView(this).apply {
            text = "CROSSFADER"
            textSize = 10f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(7), 0, 0)
        })

        mixer.addView(SeekBar(this).apply {
            max = 100
            progress = 50
            progressTintList =
                android.content.res.ColorStateList.valueOf(purple)
            thumbTintList =
                android.content.res.ColorStateList.valueOf(cyan)

            setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        sb: SeekBar?, value: Int, fromUser: Boolean
                    ) {
                        leftPlayer?.setVolume(
                            (100 - value) / 100f,
                            (100 - value) / 100f
                        )
                        rightPlayer?.setVolume(
                            value / 100f,
                            value / 100f
                        )
                    }

                    override fun onStartTrackingTouch(sb: SeekBar?) {}
                    override fun onStopTrackingTouch(sb: SeekBar?) {}
                }
            )
        }, LinearLayout.LayoutParams(-1, dp(32)))

        mixer.addView(
            makeButton("✦  FX", 0xFF493064.toInt(), 12f) {
                toast("DJ effects are coming soon")
            },
            LinearLayout.LayoutParams(-1, dp(37)).apply {
                topMargin = dp(8)
            }
        )

        mixer.addView(
            makeButton("MASTER PLAY", 0xFF164154.toInt(), 10f) {
                val playing =
                    leftPlayer?.isPlaying == true ||
                    rightPlayer?.isPlaying == true

                if (playing) {
                    leftPlayer?.pause()
                    rightPlayer?.pause()
                } else {
                    try {
                        leftPlayer?.start()
                        rightPlayer?.start()
                    } catch (_: Exception) {
                        toast("Load a track first")
                    }
                }
            },
            LinearLayout.LayoutParams(-1, dp(38)).apply {
                topMargin = dp(5)
            }
        )

        mixer.addView(View(this).apply {
            setBackgroundColor(0xFF392650.toInt())
        }, LinearLayout.LayoutParams(-1, dp(2)).apply {
            topMargin = dp(8)
            bottomMargin = dp(6)
        })

        mixer.addView(TextView(this).apply {
            text = "DECK A  ◉"
            textSize = 10f
            setTextColor(cyan)
            gravity = Gravity.CENTER
        })

        mixer.addView(TextView(this).apply {
            text = "DECK B  ◉"
            textSize = 10f
            setTextColor(purple)
            gravity = Gravity.CENTER
        })

        return mixer
    }

    private class JogWheelView(
        context: android.content.Context,
        private val accent: Int,
        private val left: Boolean
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val cx = width / 2f
            val cy = height / 2f
            val radius = (minOf(width, height) / 2f) - 8f

            if (radius <= 0f) return

            canvas.drawColor(
                if (left) Color.rgb(7, 24, 37)
                else Color.rgb(23, 12, 38)
            )

            // Soft neon halo
            paint.style = Paint.Style.FILL
            paint.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.TRANSPARENT,
                    accent and 0x44FFFFFF,
                    Color.TRANSPARENT
                ),
                floatArrayOf(0.55f, 0.82f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius, paint)
            paint.shader = null

            // Outer metal rim
            paint.color = Color.rgb(100, 115, 137)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 5f
            canvas.drawCircle(cx, cy, radius - 2f, paint)

            // Glowing outer ring
            paint.color = accent
            paint.strokeWidth = 3.5f
            paint.setShadowLayer(9f, 0f, 0f, accent)
            canvas.drawCircle(cx, cy, radius - 7f, paint)
            paint.clearShadowLayer()

            // Brushed-metal platter
            paint.style = Paint.Style.FILL
            paint.shader = RadialGradient(
                cx - radius * 0.2f,
                cy - radius * 0.22f,
                radius * 1.25f,
                intArrayOf(
                    Color.rgb(105, 119, 139),
                    Color.rgb(47, 58, 77),
                    Color.rgb(17, 23, 36)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius - 12f, paint)
            paint.shader = null

            // Fine concentric grooves
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            for (i in 1..9) {
                val r = (radius - 17f) * i / 10f
                paint.color = if (i % 2 == 0) {
                    0x667F91A8
                } else {
                    0x55313E54
                }
                canvas.drawCircle(cx, cy, r, paint)
            }

            // Radial metallic markings
            paint.color = 0x998FA3BD.toInt()
            paint.strokeWidth = 1.5f
            for (i in 0 until 48) {
                val angle = Math.toRadians(i * 7.5)
                val outer = radius - 18f
                val inner = if (i % 4 == 0) outer - 9f else outer - 4f

                val x1 = cx + kotlin.math.cos(angle).toFloat() * inner
                val y1 = cy + kotlin.math.sin(angle).toFloat() * inner
                val x2 = cx + kotlin.math.cos(angle).toFloat() * outer
                val y2 = cy + kotlin.math.sin(angle).toFloat() * outer

                canvas.drawLine(x1, y1, x2, y2, paint)
            }

            // Centre hub
            paint.style = Paint.Style.FILL
            paint.shader = RadialGradient(
                cx - 5f, cy - 5f, radius * 0.28f,
                intArrayOf(
                    Color.rgb(180, 193, 212),
                    Color.rgb(49, 61, 82),
                    Color.rgb(12, 17, 29)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius * 0.28f, paint)
            paint.shader = null

            paint.style = Paint.Style.STROKE
            paint.color = accent
            paint.strokeWidth = 2f
            canvas.drawCircle(cx, cy, radius * 0.28f, paint)

            paint.style = Paint.Style.FILL
            paint.color = accent
            canvas.drawCircle(cx, cy, 4f, paint)

            paint.color = Color.WHITE
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.DEFAULT_BOLD
            paint.textSize = (radius * 0.12f).coerceIn(10f, 16f)
            canvas.drawText(
                if (left) "A" else "B",
                cx,
                cy + radius * 0.48f,
                paint
            )
        }
    }

    private fun pickTrack(left: Boolean) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }

        startActivityForResult(
            intent,
            if (left) pickLeft else pickRight
        )
    }

    private fun makeButton(
        label: String,
        color: Int,
        size: Float,
        action: () -> Unit
    ) = Button(this).apply {
        text = label
        textSize = size
        isAllCaps = false
        setTextColor(white)
        backgroundTintList =
            android.content.res.ColorStateList.valueOf(color)
        minHeight = 0
        minimumHeight = 0
        setPadding(dp(3), 0, dp(3), 0)
        setOnClickListener { action() }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    @Deprecated("Retained for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK || data?.data == null) return

        val uri: Uri = data.data!!
        val left = requestCode == pickLeft

        if (!left && requestCode != pickRight) return

        try {
            val player = MediaPlayer()
            player.setDataSource(this, uri)

            player.setOnPreparedListener {
                if (left) {
                    leftPlayer?.release()
                    leftPlayer = it
                    leftStatus.text = "DECK A  •  TRACK READY"
                } else {
                    rightPlayer?.release()
                    rightPlayer = it
                    rightStatus.text = "DECK B  •  TRACK READY"
                }

                it.setVolume(1f, 1f)

                libraryStatus.text =
                    if (left) "Deck A loaded • Select a track for Deck B"
                    else "Both decks ready to mix"
            }

            player.setOnErrorListener { _, _, _ ->
                toast("Unable to play this audio file")
                true
            }

            player.prepareAsync()
        } catch (_: Exception) {
            toast("Unable to load this audio file")
        }
    }

    private fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        leftPlayer?.release()
        rightPlayer?.release()
        leftPlayer = null
        rightPlayer = null
        super.onDestroy()
    }
}
