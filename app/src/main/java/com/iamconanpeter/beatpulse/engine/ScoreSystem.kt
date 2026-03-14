package com.iamconanpeter.beatpulse.engine

import kotlin.math.min
import kotlin.math.roundToInt

data class ScoreSnapshot(
    val score: Int,
    val combo: Int,
    val maxCombo: Int,
    val multiplier: Float
)

class ScoreSystem {
    var score: Int = 0
        private set

    var combo: Int = 0
        private set

    var maxCombo: Int = 0
        private set

    var multiplier: Float = 1f
        private set

    fun reset() {
        score = 0
        combo = 0
        maxCombo = 0
        multiplier = 1f
    }

    fun onHit(result: HitResult) {
        when (result) {
            HitResult.PERFECT,
            HitResult.GOOD -> {
                combo += 1
                if (combo > maxCombo) {
                    maxCombo = combo
                }
                updateMultiplier()
                val base = if (result == HitResult.PERFECT) 100 else 50
                score += (base * multiplier).roundToInt()
            }
            HitResult.MISS -> {
                combo = 0
                updateMultiplier()
            }
        }
    }

    fun snapshot(): ScoreSnapshot {
        return ScoreSnapshot(
            score = score,
            combo = combo,
            maxCombo = maxCombo,
            multiplier = multiplier
        )
    }

    private fun updateMultiplier() {
        val tiers = min(combo / 10, 5)
        multiplier = 1f + tiers * 0.1f
    }
}