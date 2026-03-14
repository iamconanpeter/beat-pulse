package com.iamconanpeter.beatpulse.engine

import kotlin.math.abs

enum class HitResult {
    PERFECT,
    GOOD,
    MISS
}

enum class DriftLean {
    EARLY,
    CENTERED,
    LATE
}

class JudgementSystem(
    perfectWindowMs: Long = 30L,
    goodWindowMs: Long = 80L,
    private val pulseDriftMs: Long = 0L
) {
    val perfectWindowMs: Long = perfectWindowMs.coerceAtLeast(10L)
    val goodWindowMs: Long = goodWindowMs.coerceAtLeast(this.perfectWindowMs)

    fun judge(tapTimeMs: Long, expectedTimeMs: Long): HitResult {
        val delta = offsetMs(tapTimeMs, expectedTimeMs)
        val absDelta = abs(delta)
        return when {
            absDelta <= perfectWindowMs -> HitResult.PERFECT
            absDelta <= goodWindowMs -> HitResult.GOOD
            else -> HitResult.MISS
        }
    }

    fun offsetMs(tapTimeMs: Long, expectedTimeMs: Long): Long {
        return tapTimeMs - (expectedTimeMs + pulseDriftMs)
    }

    fun leanFromAverage(averageOffsetMs: Float): DriftLean {
        return when {
            averageOffsetMs <= -10f -> DriftLean.EARLY
            averageOffsetMs >= 10f -> DriftLean.LATE
            else -> DriftLean.CENTERED
        }
    }
}