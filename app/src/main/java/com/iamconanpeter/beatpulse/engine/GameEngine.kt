package com.iamconanpeter.beatpulse.engine

data class PlayerProgress(
    var bestScore: Int = 0,
    var streak: Int = 0,
    var undoTokens: Int = 1
)

enum class EngineScreen {
    Menu,
    Playing,
    Paused,
    GameOver
}

data class RenderState(
    val screen: EngineScreen,
    val score: Int,
    val combo: Int,
    val maxCombo: Int,
    val misses: Int,
    val missLimit: Int,
    val pulseAngleDeg: Float,
    val targetStartDeg: Float,
    val targetSweepDeg: Float,
    val phase: BeatClock.Phase,
    val lastHit: HitResult?,
    val judgementSerial: Long,
    val driftLean: DriftLean,
    val dailyChallenge: String,
    val streak: Int,
    val undoTokens: Int,
    val bestScore: Int,
    val graceUsed: Boolean
)

class GameEngine(
    startEpochMs: Long,
    initialProgress: PlayerProgress = PlayerProgress(),
    modifierOverride: ActiveModifiers? = null
) {
    companion object {
        const val MISS_LIMIT = 3
    }

    private val modifierSystem = ModifierSystem(startEpochMs, modifierOverride)
    private val modifiers = modifierSystem.active

    private val judgementSystem = JudgementSystem(
        perfectWindowMs = (30 + modifiers.perfectWindowAdjustMs).coerceAtLeast(12).toLong(),
        goodWindowMs = (80 + modifiers.goodWindowAdjustMs).coerceAtLeast(30).toLong(),
        pulseDriftMs = modifiers.pulseDriftMs.toLong()
    )

    private var beatClock = BeatClock(
        baseBpm = 100f,
        tempoMultiplier = modifiers.tempoMultiplier
    )

    private val scoreSystem = ScoreSystem()
    private val tapBuffer = ArrayDeque<Long>()
    private val judgedBeats = HashSet<Int>()
    private val recentOffsets = ArrayDeque<Long>()
    private val progressInternal = initialProgress.copy()

    private var screenInternal = EngineScreen.Menu
    private var runTimeMsInternal = 0L
    private var misses = 0
    private var nextAutoMissBeat = 1
    private var graceUsed = false
    private var lastHit: HitResult? = null
    private var judgementSerial = 0L
    private var averageOffsetMs = 0f

    val screen: EngineScreen
        get() = screenInternal

    val currentRunTimeMs: Long
        get() = runTimeMsInternal

    val progress: PlayerProgress
        get() = progressInternal.copy()

    fun startRun() {
        scoreSystem.reset()
        tapBuffer.clear()
        judgedBeats.clear()
        recentOffsets.clear()
        runTimeMsInternal = 0L
        misses = 0
        nextAutoMissBeat = 1
        graceUsed = false
        lastHit = null
        judgementSerial = 0L
        averageOffsetMs = 0f
        beatClock = BeatClock(
            baseBpm = 100f,
            tempoMultiplier = modifiers.tempoMultiplier
        )
        screenInternal = EngineScreen.Playing
    }

    fun pause() {
        if (screenInternal == EngineScreen.Playing) {
            screenInternal = EngineScreen.Paused
        }
    }

    fun resume() {
        if (screenInternal == EngineScreen.Paused) {
            screenInternal = EngineScreen.Playing
        }
    }

    fun handlePrimaryTap() {
        when (screenInternal) {
            EngineScreen.Menu -> startRun()
            EngineScreen.Playing -> queueTap()
            EngineScreen.Paused -> resume()
            EngineScreen.GameOver -> startRun()
        }
    }

    fun queueTap() {
        if (screenInternal == EngineScreen.Playing) {
            tapBuffer.addLast(runTimeMsInternal)
        }
    }

    fun queueTapAt(tapTimeMs: Long) {
        if (screenInternal == EngineScreen.Playing) {
            tapBuffer.addLast(tapTimeMs.coerceAtLeast(0L))
        }
    }

    fun update(deltaTime: Long) {
        if (screenInternal != EngineScreen.Playing) return
        if (deltaTime <= 0L) return

        runTimeMsInternal += deltaTime
        beatClock.update(deltaTime)

        processTapBuffer()
        processAutoMisses()
    }

    fun render(): RenderState {
        val pulseAngle = beatClock.currentBeatFraction * 360f - 90f
        val driftLean = judgementSystem.leanFromAverage(averageOffsetMs)

        return RenderState(
            screen = screenInternal,
            score = scoreSystem.score,
            combo = scoreSystem.combo,
            maxCombo = scoreSystem.maxCombo,
            misses = misses,
            missLimit = MISS_LIMIT,
            pulseAngleDeg = pulseAngle,
            targetStartDeg = -110f,
            targetSweepDeg = 40f,
            phase = beatClock.phase,
            lastHit = lastHit,
            judgementSerial = judgementSerial,
            driftLean = driftLean,
            dailyChallenge = modifiers.dailyChallengeLabel,
            streak = progressInternal.streak,
            undoTokens = progressInternal.undoTokens,
            bestScore = progressInternal.bestScore,
            graceUsed = graceUsed
        )
    }

    private fun processTapBuffer() {
        while (tapBuffer.isNotEmpty() && screenInternal == EngineScreen.Playing) {
            val tapTime = tapBuffer.removeFirst()
            val beatIndex = beatClock.nearestBeatIndex(tapTime)
            if (beatIndex < 1) continue
            if (judgedBeats.contains(beatIndex)) continue
            if (modifiers.ghostBeats && beatIndex % 4 == 0) continue

            judgedBeats.add(beatIndex)

            val expectedTime = beatClock.beatTimeMs(beatIndex)
            val result = judgementSystem.judge(tapTime, expectedTime)
            if (result == HitResult.MISS) {
                applyMiss()
            } else {
                scoreSystem.onHit(result)
                lastHit = result
                judgementSerial += 1
                recordOffset(judgementSystem.offsetMs(tapTime, expectedTime))
                if (beatIndex >= nextAutoMissBeat) {
                    nextAutoMissBeat = beatIndex + 1
                }
            }
        }
    }

    private fun processAutoMisses() {
        while (screenInternal == EngineScreen.Playing) {
            val beatTime = beatClock.beatTimeMs(nextAutoMissBeat)
            val missDeadline = beatTime + judgementSystem.goodWindowMs
            if (runTimeMsInternal <= missDeadline) {
                break
            }

            if (!judgedBeats.contains(nextAutoMissBeat) &&
                !(modifiers.ghostBeats && nextAutoMissBeat % 4 == 0)
            ) {
                judgedBeats.add(nextAutoMissBeat)
                applyMiss()
            }

            nextAutoMissBeat += 1
        }
    }

    private fun applyMiss() {
        scoreSystem.onHit(HitResult.MISS)
        lastHit = HitResult.MISS
        judgementSerial += 1

        if (modifiers.graceMissEnabled && !graceUsed) {
            graceUsed = true
            return
        }

        misses += 1
        if (misses >= MISS_LIMIT) {
            if (progressInternal.undoTokens > 0) {
                progressInternal.undoTokens -= 1
                misses = MISS_LIMIT - 1
            } else {
                endRun()
            }
        }
    }

    private fun endRun() {
        screenInternal = EngineScreen.GameOver
        if (scoreSystem.score > progressInternal.bestScore) {
            progressInternal.bestScore = scoreSystem.score
        }
        progressInternal.streak = if (scoreSystem.score > 0) {
            progressInternal.streak + 1
        } else {
            0
        }
    }

    private fun recordOffset(offsetMs: Long) {
        recentOffsets.addLast(offsetMs)
        if (recentOffsets.size > 20) {
            recentOffsets.removeFirst()
        }
        val sum = recentOffsets.sum()
        averageOffsetMs = if (recentOffsets.isEmpty()) 0f else sum.toFloat() / recentOffsets.size
    }
}