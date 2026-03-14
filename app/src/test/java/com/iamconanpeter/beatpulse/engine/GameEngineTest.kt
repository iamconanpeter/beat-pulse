package com.iamconanpeter.beatpulse.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GameEngineTest {

    @Test
    fun judgementSystemBoundaries() {
        val judgement = JudgementSystem(perfectWindowMs = 30L, goodWindowMs = 80L, pulseDriftMs = 0L)
        assertEquals(HitResult.PERFECT, judgement.judge(1_030L, 1_000L))
        assertEquals(HitResult.PERFECT, judgement.judge(970L, 1_000L))
        assertEquals(HitResult.GOOD, judgement.judge(1_060L, 1_000L))
        assertEquals(HitResult.MISS, judgement.judge(1_081L, 1_000L))
    }

    @Test
    fun scoreSystemComboAndMultiplier() {
        val score = ScoreSystem()
        score.onHit(HitResult.PERFECT)
        score.onHit(HitResult.GOOD)
        score.onHit(HitResult.PERFECT)

        assertEquals(3, score.combo)
        assertEquals(3, score.maxCombo)
        assertTrue(score.score > 0)

        score.onHit(HitResult.MISS)
        assertEquals(0, score.combo)
    }

    @Test
    fun beatClockRampsPhases() {
        val clock = BeatClock(baseBpm = 100f, tempoMultiplier = 1f)
        clock.update(29_000L)
        assertEquals(BeatClock.Phase.PHASE1, clock.phase)

        clock.update(2_000L)
        assertEquals(BeatClock.Phase.PHASE2, clock.phase)

        clock.update(31_000L)
        assertEquals(BeatClock.Phase.PHASE3, clock.phase)
        assertTrue(clock.currentBpm > 120f)
    }

    @Test
    fun gameEngineEndsAfterMissLimitWithoutUndo() {
        val modifiers = ModifierSystem.neutral().copy(graceMissEnabled = false)
        val engine = GameEngine(
            startEpochMs = 0L,
            initialProgress = PlayerProgress(bestScore = 0, streak = 0, undoTokens = 0),
            modifierOverride = modifiers
        )

        engine.startRun()
        engine.update(2_600L)

        assertEquals(EngineScreen.GameOver, engine.render().screen)
        assertEquals(3, engine.render().misses)
    }

    @Test
    fun gameEngineRegistersTapAndScores() {
        val modifiers = ModifierSystem.neutral().copy(graceMissEnabled = false)
        val engine = GameEngine(
            startEpochMs = 0L,
            initialProgress = PlayerProgress(bestScore = 0, streak = 0, undoTokens = 0),
            modifierOverride = modifiers
        )

        engine.startRun()
        engine.update(600L)
        engine.queueTapAt(engine.currentRunTimeMs)
        engine.update(1L)

        val snapshot = engine.render()
        assertEquals(EngineScreen.Playing, snapshot.screen)
        assertTrue(snapshot.score > 0)
        assertTrue(snapshot.combo > 0)
    }
}