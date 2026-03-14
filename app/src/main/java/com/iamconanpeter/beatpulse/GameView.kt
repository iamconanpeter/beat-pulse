package com.iamconanpeter.beatpulse

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.Choreographer
import android.view.MotionEvent
import android.view.View
import androidx.appcompat.content.res.AppCompatResources
import com.iamconanpeter.beatpulse.audio.AudioSyncManager
import com.iamconanpeter.beatpulse.engine.EngineScreen
import com.iamconanpeter.beatpulse.engine.GameEngine
import com.iamconanpeter.beatpulse.engine.HitResult
import com.iamconanpeter.beatpulse.engine.PlayerProgress
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

class GameView(
    context: Context,
    private val prefs: SharedPreferences
) : View(context), Choreographer.FrameCallback {

    private val audioSyncManager = AudioSyncManager(context)
    private val ringDrawable = AppCompatResources.getDrawable(context, R.drawable.pulse_ring)
    private var engine = GameEngine(System.currentTimeMillis(), loadProgress())

    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        color = Color.parseColor("#55FFFFFF")
    }
    private val targetPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 18f
        color = Color.parseColor("#FF7ED957")
        strokeCap = Paint.Cap.ROUND
    }
    private val pulsePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.parseColor("#FFFFD166")
    }
    private val hudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textSize = 48f
        color = Color.WHITE
    }
    private val subHudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textSize = 32f
        color = Color.parseColor("#CCFFFFFF")
    }
    private val centerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        textSize = 54f
        textAlign = Paint.Align.CENTER
        color = Color.WHITE
    }
    private val targetRect = RectF()

    private var running = false
    private var lastFrameNanos = 0L
    private var lastAudioSerial = -1L
    private var persistedThisRun = false
    private val sfxEnabled = prefs.getBoolean(KEY_SFX_ENABLED, true)

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        resume()
    }

    override fun onDetachedFromWindow() {
        pause()
        audioSyncManager.release()
        super.onDetachedFromWindow()
    }

    fun resume() {
        if (running) return
        running = true
        lastFrameNanos = 0L
        Choreographer.getInstance().postFrameCallback(this)
        engine.resume()
    }

    fun pause() {
        if (!running) return
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
        engine.pause()
        if (sfxEnabled) {
            audioSyncManager.stopBeatLoop()
        }
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return

        if (lastFrameNanos == 0L) {
            lastFrameNanos = frameTimeNanos
        }
        val deltaMs = ((frameTimeNanos - lastFrameNanos) / 1_000_000L).coerceAtLeast(0L)
        lastFrameNanos = frameTimeNanos

        engine.update(deltaMs)
        val snapshot = engine.render()

        if (sfxEnabled && snapshot.judgementSerial != lastAudioSerial) {
            if (snapshot.lastHit == HitResult.PERFECT || snapshot.lastHit == HitResult.GOOD) {
                audioSyncManager.playHit(snapshot.lastHit)
            }
            lastAudioSerial = snapshot.judgementSerial
        }

        if (snapshot.screen == EngineScreen.GameOver) {
            if (!persistedThisRun) {
                saveProgress(snapshot.bestScore, snapshot.streak, snapshot.undoTokens)
                persistedThisRun = true
            }
            if (sfxEnabled) {
                audioSyncManager.stopBeatLoop()
            }
        }

        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked != MotionEvent.ACTION_DOWN) return super.onTouchEvent(event)
        performClick()

        val before = engine.render().screen
        engine.handlePrimaryTap()
        val after = engine.render().screen

        if (before != EngineScreen.Playing && after == EngineScreen.Playing) {
            persistedThisRun = false
            lastAudioSerial = -1L
            if (sfxEnabled) {
                audioSyncManager.startBeatLoop()
            }
        }

        return true
    }

    override fun performClick(): Boolean {
        return super.performClick()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val snapshot = engine.render()

        canvas.drawColor(Color.parseColor("#0B1020"))
        val cx = width / 2f
        val cy = height / 2f
        val radius = min(width, height) * 0.34f

        val left = (cx - radius).toInt()
        val top = (cy - radius).toInt()
        val right = (cx + radius).toInt()
        val bottom = (cy + radius).toInt()

        if (ringDrawable != null) {
            ringDrawable.setBounds(left, top, right, bottom)
            ringDrawable.draw(canvas)
        } else {
            canvas.drawCircle(cx, cy, radius, trackPaint)
        }

        targetRect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        canvas.drawArc(
            targetRect,
            snapshot.targetStartDeg,
            snapshot.targetSweepDeg,
            false,
            targetPaint
        )

        val pulseAngleRad = Math.toRadians(snapshot.pulseAngleDeg.toDouble())
        val px = cx + cos(pulseAngleRad).toFloat() * radius
        val py = cy + sin(pulseAngleRad).toFloat() * radius
        canvas.drawCircle(px, py, radius * 0.08f, pulsePaint)

        canvas.drawText("Score ${snapshot.score}", 40f, 70f, hudPaint)
        canvas.drawText("Combo x${snapshot.combo}", 40f, 120f, subHudPaint)
        canvas.drawText("Best ${snapshot.bestScore}", 40f, 165f, subHudPaint)
        canvas.drawText("Miss ${snapshot.misses}/${snapshot.missLimit}", 40f, 210f, subHudPaint)
        canvas.drawText("Streak ${snapshot.streak}", 40f, 255f, subHudPaint)
        canvas.drawText("Undo ${snapshot.undoTokens}", 40f, 300f, subHudPaint)
        canvas.drawText(
            "Phase ${snapshot.phase.name.removePrefix("PHASE")}",
            40f,
            345f,
            subHudPaint
        )
        canvas.drawText("Drift ${snapshot.driftLean.name}", 40f, 390f, subHudPaint)
        canvas.drawText(snapshot.dailyChallenge, 40f, height - 60f, subHudPaint)

        when (snapshot.screen) {
            EngineScreen.Menu -> {
                canvas.drawText("Beat Pulse", cx, cy - 40f, centerTextPaint)
                canvas.drawText("Tap to Start", cx, cy + 40f, centerTextPaint)
            }
            EngineScreen.Paused -> {
                canvas.drawText("Paused", cx, cy, centerTextPaint)
                canvas.drawText("Tap to Resume", cx, cy + 65f, centerTextPaint)
            }
            EngineScreen.GameOver -> {
                canvas.drawText("Game Over", cx, cy - 40f, centerTextPaint)
                canvas.drawText("Max Combo ${snapshot.maxCombo}", cx, cy + 20f, centerTextPaint)
                canvas.drawText("Tap to Retry", cx, cy + 85f, centerTextPaint)
            }
            EngineScreen.Playing -> Unit
        }
    }

    private fun loadProgress(): PlayerProgress {
        return PlayerProgress(
            bestScore = prefs.getInt(KEY_BEST_SCORE, 0),
            streak = prefs.getInt(KEY_STREAK, 0),
            undoTokens = prefs.getInt(KEY_UNDO_TOKENS, 1)
        )
    }

    private fun saveProgress(bestScore: Int, streak: Int, undoTokens: Int) {
        prefs.edit()
            .putInt(KEY_BEST_SCORE, bestScore)
            .putInt(KEY_STREAK, streak)
            .putInt(KEY_UNDO_TOKENS, undoTokens)
            .apply()
    }

    companion object {
        private const val KEY_BEST_SCORE = "best_score"
        private const val KEY_STREAK = "streak"
        private const val KEY_UNDO_TOKENS = "undo_tokens"
        private const val KEY_SFX_ENABLED = "settings_sfx_enabled"
    }
}