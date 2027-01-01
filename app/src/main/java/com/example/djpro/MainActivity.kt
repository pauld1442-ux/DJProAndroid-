package com.example.djpro

import android.app.Activity
import android.content.Intent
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
    private lateinit var crossfader: SeekBar
    private val pickLeft = 101
    private val pickRight = 102
    private val bg = 0xFF090D18.toInt()
    private val panel = 0xFF121B2B.toInt()
    private val cyan = 0xFF19D9F5.toInt()
    private val purple = 0xFFB56CFF.toInt()
    private val white = 0xFFF4F7FF.toInt()
    private val muted = 0xFF9BAAC2.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        buildUi()
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), dp(7), dp(12), dp(8))
            setBackgroundColor(bg)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), 0, dp(8), dp(5))
        }
        header.addView(TextView(this).apply {
            text = "DJ PRO"
            textSize = 23f
            setTextColor(cyan)
            setTypeface(null, android.graphics.Typeface.BOLD)
        }, LinearLayout.LayoutParams(0, dp(36), 1f))
        header.addView(TextView(this).apply {
            text = "DUAL DECK  •  LIVE MIX"
            textSize = 12f
            setTextColor(muted)
            gravity = Gravity.CENTER_VERTICAL or Gravity.END
        })
        root.addView(header)

        val main = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        main.addView(makeDeck("DECK A", true), LinearLayout.LayoutParams(0, 0, 1f).apply {
            height = LinearLayout.LayoutParams.MATCH_PARENT
            marginEnd = dp(8)
        })
        main.addView(makeMixer(), LinearLayout.LayoutParams(dp(150), -1))
        main.addView(makeDeck("DECK B", false), LinearLayout.LayoutParams(0, 0, 1f).apply {
            height = LinearLayout.LayoutParams.MATCH_PARENT
            marginStart = dp(8)
        })
        root.addView(main, LinearLayout.LayoutParams(-1, 0, 1f))

        val library = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(6), dp(12), dp(6))
            setBackgroundColor(0xFF101827.toInt())
        }
        val libText = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        libText.addView(TextView(this).apply {
            text = "MUSIC LIBRARY  /  QUEUE"
            textSize = 12f
            setTextColor(cyan)
            setTypeface(null, android.graphics.Typeface.BOLD)
        })
        libraryStatus = TextView(this).apply {
            text = "Load a track on either deck to start your session"
            textSize = 11f
            setTextColor(muted)
        }
        libText.addView(libraryStatus)
        library.addView(libText, LinearLayout.LayoutParams(0, -2, 1f))
        library.addView(makeButton("LOAD A", cyan, 12f) { pickTrack(true) }, LinearLayout.LayoutParams(dp(92), dp(42)).apply { marginEnd = dp(6) })
        library.addView(makeButton("LOAD B", purple, 12f) { pickTrack(false) }, LinearLayout.LayoutParams(dp(92), dp(42)))
        root.addView(library, LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(7) })
        setContentView(root)
    }

    private fun makeDeck(name: String, left: Boolean): View {
        val accent = if (left) cyan else purple
        val deck = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(9), dp(10), dp(8))
            setBackgroundColor(panel)
        }
        deck.addView(TextView(this).apply {
            text = name
            textSize = 17f
            setTextColor(accent)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(28)))
        val status = TextView(this).apply {
            text = "No track loaded"
            textSize = 12f
            setTextColor(white)
            gravity = Gravity.CENTER
            maxLines = 2
            setPadding(dp(4), dp(2), dp(4), dp(4))
        }
        if (left) leftStatus = status else rightStatus = status
        deck.addView(status, LinearLayout.LayoutParams(-1, dp(34)))

        val platter = TextView(this).apply {
            text = "◎"
            textSize = 64f
            gravity = Gravity.CENTER
            setTextColor(accent)
            setBackgroundColor(if (left) 0xFF0D2532.toInt() else 0xFF241632.toInt())
        }
        deck.addView(platter, LinearLayout.LayoutParams(-1, 0, 1f).apply {
            topMargin = dp(4); bottomMargin = dp(6)
        })
        val seek = SeekBar(this).apply {
            max = 1000
            progressTintList = android.content.res.ColorStateList.valueOf(accent)
            thumbTintList = android.content.res.ColorStateList.valueOf(accent)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    val p = if (left) leftPlayer else rightPlayer
                    if (fromUser && p != null && p.duration > 0) p.seekTo((p.duration * value) / 1000)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        deck.addView(TextView(this).apply {
            text = "TRACK POSITION"
            textSize = 9f
            setTextColor(muted)
        })
        deck.addView(seek, LinearLayout.LayoutParams(-1, dp(26)))
        val primary = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        primary.addView(makeButton("LOAD TRACK", accent, 11f) { pickTrack(left) }, LinearLayout.LayoutParams(0, dp(44), 1f).apply { marginEnd = dp(5) })
        primary.addView(makeButton("▶  PLAY", accent, 12f) {
            val p = if (left) leftPlayer else rightPlayer
            if (p == null) toast("Load a track first") else if (p.isPlaying) p.pause() else p.start()
        }, LinearLayout.LayoutParams(0, dp(44), 1f))
        deck.addView(primary)
        val secondary = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        secondary.addView(makeButton("CUE", 0xFF27364C.toInt(), 11f) {
            val p = if (left) leftPlayer else rightPlayer
            if (p != null) p.seekTo(0) else toast("Load a track first")
        }, LinearLayout.LayoutParams(0, dp(36), 1f).apply { marginEnd = dp(5) })
        secondary.addView(makeButton("SYNC", 0xFF27364C.toInt(), 11f) { toast("Beat sync is not implemented yet") }, LinearLayout.LayoutParams(0, dp(36), 1f).apply { marginEnd = dp(5) })
        secondary.addView(makeButton("4 BEAT LOOP", 0xFF27364C.toInt(), 10f) { toast("Loop control is a starter placeholder") }, LinearLayout.LayoutParams(0, dp(36), 1f))
        deck.addView(secondary, LinearLayout.LayoutParams(-1, dp(36)).apply { topMargin = dp(5) })
        val eq = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        listOf("LOW", "MID", "HIGH", "GAIN").forEach { label ->
            val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER }
            col.addView(TextView(this).apply { text = label; textSize = 8f; setTextColor(muted); gravity = Gravity.CENTER })
            col.addView(SeekBar(this).apply {
                max = 100; progress = 50
                progressTintList = android.content.res.ColorStateList.valueOf(accent)
                thumbTintList = android.content.res.ColorStateList.valueOf(accent)
                contentDescription = "$name $label"
            }, LinearLayout.LayoutParams(-1, dp(28)))
            eq.addView(col, LinearLayout.LayoutParams(0, dp(42), 1f))
        }
        deck.addView(eq, LinearLayout.LayoutParams(-1, dp(42)).apply { topMargin = dp(3) })
        return deck
    }

    private fun makeMixer(): View {
        val mixer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(8), dp(10), dp(8), dp(8))
            setBackgroundColor(0xFF171627.toInt())
        }
        mixer.addView(TextView(this).apply {
            text = "MIXER"
            textSize = 16f
            setTextColor(0xFFD3A4FF.toInt())
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(30)))
        listOf("MASTER", "LOW", "MID", "HIGH").forEachIndexed { index, name ->
            mixer.addView(TextView(this).apply {
                text = name
                textSize = 10f
                setTextColor(muted)
                gravity = Gravity.CENTER
            })
            mixer.addView(SeekBar(this).apply {
                max = 100; progress = if (index == 0) 75 else 50
                progressTintList = android.content.res.ColorStateList.valueOf(if (index % 2 == 0) cyan else purple)
                thumbTintList = android.content.res.ColorStateList.valueOf(if (index % 2 == 0) cyan else purple)
            }, LinearLayout.LayoutParams(-1, dp(31)))
        }
        mixer.addView(TextView(this).apply {
            text = "CROSSFADER"
            textSize = 10f
            setTextColor(white)
            gravity = Gravity.CENTER
            setPadding(0, dp(6), 0, 0)
        })
        crossfader = SeekBar(this).apply {
            max = 100; progress = 50
            progressTintList = android.content.res.ColorStateList.valueOf(cyan)
            thumbTintList = android.content.res.ColorStateList.valueOf(0xFFFFFFFF.toInt())
            rotation = 0f
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    leftPlayer?.setVolume((100 - value) / 100f, (100 - value) / 100f)
                    rightPlayer?.setVolume(value / 100f, value / 100f)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }
        mixer.addView(crossfader, LinearLayout.LayoutParams(-1, dp(36)))
        mixer.addView(makeButton("FX", 0xFF35224A.toInt(), 12f) { toast("Effects are not implemented yet") }, LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(8) })
        mixer.addView(makeButton("MASTER PLAY", 0xFF233849.toInt(), 10f) {
            val playing = (leftPlayer?.isPlaying == true) || (rightPlayer?.isPlaying == true)
            if (playing) { leftPlayer?.pause(); rightPlayer?.pause() }
            else { leftPlayer?.start(); rightPlayer?.start() }
        }, LinearLayout.LayoutParams(-1, dp(40)).apply { topMargin = dp(5) })
        return mixer
    }

    private fun pickTrack(left: Boolean) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "audio/*"
        }
        startActivityForResult(intent, if (left) pickLeft else pickRight)
    }

    private fun makeButton(text: String, color: Int, size: Float, action: () -> Unit) = Button(this).apply {
        this.text = text
        textSize = size
        isAllCaps = false
        setTextColor(white)
        backgroundTintList = android.content.res.ColorStateList.valueOf(color)
        minHeight = 0
        minimumHeight = 0
        setPadding(dp(4), 0, dp(4), 0)
        setOnClickListener { action() }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in Android, retained for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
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
                    leftPlayer?.release(); leftPlayer = it
                    leftStatus.text = "Track loaded • ready"
                } else {
                    rightPlayer?.release(); rightPlayer = it
                    rightStatus.text = "Track loaded • ready"
                }
                it.setVolume(if (left) 1f else 0f, if (left) 1f else 0f)
                libraryStatus.text = if (left) "Deck A track loaded • load another on Deck B" else "Deck B track loaded • ready to mix"
            }
            player.setOnErrorListener { _, _, _ -> toast("Couldn't play this audio file"); true }
            player.prepareAsync()
        } catch (_: Exception) { toast("Couldn't load this audio file") }
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    override fun onDestroy() {
        leftPlayer?.release(); rightPlayer?.release()
        super.onDestroy()
    }
}
