package com.iamconanpeter.beatpulse.engine

import java.util.Collections
import kotlin.math.floor
import kotlin.math.roundToLong

class BeatClock(
    private var baseBpm: Float = 100f,
    private var tempoMultiplier: Float = 1f
) {
    enum class Phase {
        PHASE1,
        PHASE2,
        PHASE3
    }

    private val beatTimesMs = mutableListOf(0L)
    private val scheduledEvents = mutableMapOf<Int, MutableList<() -> Unit>>()

    private var elapsedMsInternal: Long = 0L
    private var beatPositionInternal: Float = 0f
    private var phaseInternal: Phase = Phase.PHASE1
    private var lastDispatchedBeat = 0

    val elapsedMs: Long
        get() = elapsedMsInternal

    val currentBeatPosition: Float
        get() = beatPositionInternal

    val currentBeat: Int
        get() = floor(beatPositionInternal).toInt()

    val currentBeatFraction: Float
        get() = beatPositionInternal - floor(beatPositionInternal)

    val phase: Phase
        get() = phaseInternal

    val currentBpm: Float
        get() = bpmAt(elapsedMsInternal)

    fun reset() {
        beatTimesMs.clear()
        beatTimesMs.add(0L)
        scheduledEvents.clear()
        elapsedMsInternal = 0L
        beatPositionInternal = 0f
        phaseInternal = Phase.PHASE1
        lastDispatchedBeat = 0
    }

    fun update(deltaMs: Long) {
        if (deltaMs <= 0L) return
        elapsedMsInternal += deltaMs
        phaseInternal = phaseForTime(elapsedMsInternal)
        ensureGeneratedUntil(elapsedMsInternal + 2_000L)
        beatPositionInternal = beatPositionAt(elapsedMsInternal)
        dispatchScheduledEvents()
    }

    fun setTempo(bpm: Float) {
        baseBpm = bpm.coerceAtLeast(30f)
        ensureGeneratedUntil(elapsedMsInternal + 2_000L)
    }

    fun setTempoMultiplier(multiplier: Float) {
        tempoMultiplier = multiplier.coerceAtLeast(0.25f)
        ensureGeneratedUntil(elapsedMsInternal + 2_000L)
    }

    fun advancePhase() {
        elapsedMsInternal = when (phaseInternal) {
            Phase.PHASE1 -> 30_000L
            Phase.PHASE2 -> 60_000L
            Phase.PHASE3 -> elapsedMsInternal
        }
        phaseInternal = phaseForTime(elapsedMsInternal)
        ensureGeneratedUntil(elapsedMsInternal + 2_000L)
        beatPositionInternal = beatPositionAt(elapsedMsInternal)
    }

    fun beatTimeMs(beatIndex: Int): Long {
        if (beatIndex <= 0) return 0L
        ensureGeneratedBeat(beatIndex)
        return beatTimesMs[beatIndex]
    }

    fun nearestBeatIndex(timeMs: Long): Int {
        ensureGeneratedUntil(timeMs + 2_000L)
        val search = Collections.binarySearch(beatTimesMs, timeMs)
        if (search >= 0) return search

        val insertion = -search - 1
        val prevIndex = (insertion - 1).coerceAtLeast(0)
        val nextIndex = insertion.coerceAtMost(beatTimesMs.lastIndex)

        val prevDist = kotlin.math.abs(timeMs - beatTimesMs[prevIndex])
        val nextDist = kotlin.math.abs(beatTimesMs[nextIndex] - timeMs)
        return if (prevDist <= nextDist) prevIndex else nextIndex
    }

    fun scheduleEvent(beatIndex: Int, event: () -> Unit) {
        if (beatIndex < 0) return
        scheduledEvents.getOrPut(beatIndex) { mutableListOf() }.add(event)
    }

    private fun dispatchScheduledEvents() {
        val upToBeat = currentBeat
        if (upToBeat <= lastDispatchedBeat) return

        for (beat in (lastDispatchedBeat + 1)..upToBeat) {
            scheduledEvents.remove(beat)?.forEach { it.invoke() }
        }
        lastDispatchedBeat = upToBeat
    }

    private fun ensureGeneratedBeat(beatIndex: Int) {
        while (beatTimesMs.size <= beatIndex) {
            val start = beatTimesMs.last()
            val step = beatDurationMsAt(start)
            beatTimesMs.add(start + step)
        }
    }

    private fun ensureGeneratedUntil(targetMs: Long) {
        while (beatTimesMs.last() < targetMs) {
            val start = beatTimesMs.last()
            val step = beatDurationMsAt(start)
            beatTimesMs.add(start + step)
        }
    }

    private fun beatDurationMsAt(timeMs: Long): Long {
        val bpm = bpmAt(timeMs)
        return (60_000f / bpm).roundToLong().coerceAtLeast(1L)
    }

    private fun bpmAt(timeMs: Long): Float {
        val phaseMultiplier = when (phaseForTime(timeMs)) {
            Phase.PHASE1 -> 1f
            Phase.PHASE2 -> 1.2f
            Phase.PHASE3 -> 1.4f
        }
        return baseBpm * phaseMultiplier * tempoMultiplier
    }

    private fun phaseForTime(timeMs: Long): Phase {
        return when {
            timeMs < 30_000L -> Phase.PHASE1
            timeMs < 60_000L -> Phase.PHASE2
            else -> Phase.PHASE3
        }
    }

    private fun beatPositionAt(timeMs: Long): Float {
        if (timeMs <= 0L) return 0f
        ensureGeneratedUntil(timeMs + 1L)

        val search = Collections.binarySearch(beatTimesMs, timeMs)
        if (search >= 0) return search.toFloat()

        val insertion = -search - 1
        val prevIndex = (insertion - 1).coerceAtLeast(0)
        val nextIndex = insertion.coerceAtMost(beatTimesMs.lastIndex)

        if (prevIndex == nextIndex) return prevIndex.toFloat()

        val t0 = beatTimesMs[prevIndex]
        val t1 = beatTimesMs[nextIndex]
        val span = (t1 - t0).coerceAtLeast(1L)
        val frac = ((timeMs - t0).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        return prevIndex + frac
    }
}