package com.iamconanpeter.beatpulse.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.iamconanpeter.beatpulse.engine.HitResult

class AudioSyncManager(private val context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(4)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private var perfectId = 0
    private var goodId = 0
    private var beatLoopId = 0
    private var beatLoopStreamId = 0

    init {
        loadDefaultSamples()
    }

    fun playHit(result: HitResult?) {
        val soundId = when (result) {
            HitResult.PERFECT -> perfectId
            HitResult.GOOD -> goodId
            else -> 0
        }
        if (soundId != 0) {
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
        }
    }

    fun startBeatLoop() {
        if (beatLoopId == 0 || beatLoopStreamId != 0) return
        beatLoopStreamId = soundPool.play(beatLoopId, 0.45f, 0.45f, 1, -1, 1f)
    }

    fun stopBeatLoop() {
        if (beatLoopStreamId != 0) {
            soundPool.stop(beatLoopStreamId)
            beatLoopStreamId = 0
        }
    }

    fun release() {
        stopBeatLoop()
        soundPool.release()
    }

    private fun loadDefaultSamples() {
        perfectId = loadRawByName("perfect")
        goodId = loadRawByName("good")
        beatLoopId = loadRawByName("beat_loop")
    }

    private fun loadRawByName(name: String): Int {
        val resId = context.resources.getIdentifier(name, "raw", context.packageName)
        return if (resId != 0) {
            soundPool.load(context, resId, 1)
        } else {
            0
        }
    }
}