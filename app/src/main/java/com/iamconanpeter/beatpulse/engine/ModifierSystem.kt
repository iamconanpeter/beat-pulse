package com.iamconanpeter.beatpulse.engine

import kotlin.math.abs
import kotlin.random.Random

data class ActiveModifiers(
    val dailySeed: Int,
    val weeklySeed: Int,
    val tempoMultiplier: Float,
    val pulseDriftMs: Int,
    val perfectWindowAdjustMs: Int,
    val goodWindowAdjustMs: Int,
    val ghostBeats: Boolean,
    val graceMissEnabled: Boolean,
    val dailyChallengeLabel: String
)

class ModifierSystem(
    nowEpochMs: Long,
    overrideModifiers: ActiveModifiers? = null
) {
    val active: ActiveModifiers = overrideModifiers ?: buildFromTime(nowEpochMs)

    companion object {
        private const val DAY_MS = 86_400_000L

        fun neutral(label: String = "Practice"): ActiveModifiers = ActiveModifiers(
            dailySeed = 0,
            weeklySeed = 0,
            tempoMultiplier = 1f,
            pulseDriftMs = 0,
            perfectWindowAdjustMs = 0,
            goodWindowAdjustMs = 0,
            ghostBeats = false,
            graceMissEnabled = true,
            dailyChallengeLabel = label
        )

        private fun buildFromTime(nowEpochMs: Long): ActiveModifiers {
            val daySeed = (nowEpochMs / DAY_MS).toInt()
            val weekSeed = daySeed / 7
            val dailyRandom = Random(daySeed)
            val pulseDrift = dailyRandom.nextInt(-18, 19)

            val weeklyType = abs(weekSeed) % 4
            val tempoMultiplier = if (weeklyType == 1) 1.15f else 1f
            val ghostBeats = weeklyType == 2
            val perfectAdjust = if (weeklyType == 3) -8 else 0
            val goodAdjust = if (weeklyType == 3) -15 else 0

            val weeklyLabel = when (weeklyType) {
                1 -> "Tempo Push"
                2 -> "Ghost Beats"
                3 -> "Tight Windows"
                else -> "Classic"
            }

            return ActiveModifiers(
                dailySeed = daySeed,
                weeklySeed = weekSeed,
                tempoMultiplier = tempoMultiplier,
                pulseDriftMs = pulseDrift,
                perfectWindowAdjustMs = perfectAdjust,
                goodWindowAdjustMs = goodAdjust,
                ghostBeats = ghostBeats,
                graceMissEnabled = true,
                dailyChallengeLabel = "Daily $weeklyLabel | Drift ${if (pulseDrift >= 0) "+" else ""}$pulseDrift ms"
            )
        }
    }
}