# technical-plan.md

## Beat Pulse - Technical Plan

### Architecture
- Platform: Android app in Kotlin.
- Rendering: custom `View` (`GameView`) using `Canvas` draw loop.
- Core runtime: `GameEngine` owns game state, timing, scoring, difficulty.
- Timing model: deterministic beat timeline (`BeatClock`) decoupled from rendering.
- Input model: tap events buffered with timestamps, judged against beat windows.
- Loop: frame tick via `Choreographer` (or `postInvalidateOnAnimation`) at vsync cadence.
- Data flow:
1. `GameView` receives input + frame callback.
2. Input passed to `GameEngine`.
3. `GameEngine` updates simulation based on `deltaTime`.
4. `GameView` renders immutable frame snapshot.

### Proposed Components
- `MainActivity`: lifecycle + navigation.
- `GameView`: render + touch handling.
- `GameEngine`: state machine (`Menu`, `Playing`, `Paused`, `GameOver`).
- `BeatClock`: beat scheduling, tempo ramps, phase control.
- `JudgementSystem`: timing windows (`Perfect`, `Good`, `Miss`).
- `ScoreSystem`: combo, multipliers, rewards.
- `ModifierSystem`: daily/weekly mutators.
- `AudioSyncManager`: cue playback and latency calibration.
- `Persistence`: local best score, settings, streaks, cached challenge seeds.

### Tech Choices
- Kotlin + Android SDK (no heavy game engine dependency).
- Custom `View` for tighter control and smaller runtime overhead.
- Object pooling for transient FX objects to reduce GC spikes.
- `Room` or lightweight local storage for progression/state.
- Optional `Media3`/SoundPool split for music vs short hit SFX.

### Performance Budgets
- Frame rate: 60 FPS target.
- Frame time: <=16.6ms average, <=24ms p95.
- Input latency: <100ms tap-to-feedback.
- Memory: <=180MB peak on mid-tier devices.
- GC: avoid major GC during active run.
- Draw complexity: bounded particle/VFX counts by device tier.

### Testing Strategy
- Unit tests (P2 minimum):
- `JudgementSystem` timing window boundaries.
- Combo/multiplier transitions and reset logic.
- Difficulty ramp progression per elapsed time.
- Daily/weekly seed determinism.
- Engine state transitions (`Playing` -> `GameOver`, pause/resume).
- Logic verification:
- Deterministic replay tests from recorded input streams.
- Regression fixtures for score and fail fairness rules.
- Manual/perf validation:
- Frame timing traces on low/mid/high Android devices.
- Latency spot checks with haptic/audio enabled.

### Scalability Considerations
- Content scalability: beat maps/modifiers driven by data files, not hardcoded logic.
- Feature scalability: modular systems (modifiers, events, cosmetics) behind interfaces.
- Device scalability: quality tiers for FX intensity and animation density.
- Live-ops readiness: challenge seed rotation and seasonal cosmetic tables separated from core engine.
- Test scalability: replay-based regression pack grows with each release.

### Risks and Mitigations
- Audio/input drift risk: add calibration setting and runtime drift correction.
- Performance drop risk on low-end devices: clamp FX counts + pre-allocated objects.
- Readability risk at high tempo: enforce contrast rules and adaptive visual simplification.