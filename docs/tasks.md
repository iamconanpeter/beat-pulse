# tasks.md

## Beat Pulse - Delivery Tasks

### USP
Beat Pulse is a one-thumb rhythm survival game where players master tempo shifts through Pulse Drift, turning strict timing into expressive skill.

### Differentiators (3)
- Pulse Drift mechanic enables intentional early/late timing control during tempo changes.
- Mobile-first micro-runs (60-90s) with high clarity and low cognitive load.
- Weekly modifier ladder keeps mastery fresh without adding pay-to-win systems.

### Retention Hooks (3)
- Daily seeded challenge + streak rewards.
- Weekly rotating modifier ruleset + leaderboard reset.
- Cosmetic milestone unlocks tied to skill feats (perfect chains, no-miss clears).

### Quality Bars (3)
- Juice/feedback: every successful hit must feel audiovisual and haptic impact within 100ms.
- Readability: player can parse beat target and timing cue instantly at all tempos.
- Smoothness: sustained 60fps in active play on mid-tier Android hardware.

---

### P0 - Core Loop (Must Ship First)
- Implement `GameEngine` state machine and deterministic beat timeline.
- Implement tap judgement (`Perfect/Good/Miss`) and combo/score logic.
- Build `GameView` rendering for lane, hit ring, combo, fail state.
- Integrate baseline audio cues and minimal haptic response.
- Add basic difficulty ramp across 3 phases.
- Dependency: none.
- Gate: playable end-to-end run with scoring and fair fail conditions.

### P1 - UI and Meta Loop
- Main menu, run summary, retry flow, and settings shell.
- Daily challenge seed generation and local streak tracking.
- Weekly modifier selection framework and leaderboard placeholder.
- Onboarding tutorial (interactive, under 60 seconds).
- Dependency: P0 complete.
- Gate: first-time user can install, learn, play 3 runs, and see progression.

### P2 - Tests and Stability
- Unit tests for judgement boundaries, combo math, difficulty ramp.
- Deterministic replay tests for scoring regressions.
- State transition tests for pause/resume/gameover paths.
- Performance instrumentation for frame time and input latency.
- Dependency: P0 logic stable, P1 flows present.
- Gate: regression pack green, perf budget met on target devices.

### P3 - Polish and Retention Depth
- Pulse Drift tuning and advanced feedback polish.
- Expanded VFX/audio layers with quality-tier fallbacks.
- Weekly modifier content pass and reward balancing.
- Cosmetic progression polish and UX refinements.
- Dependency: P1 and P2 complete.
- Gate: launch-candidate quality bars consistently met.

---

### Dependencies Summary
- P1 depends on P0.
- P2 depends on stable P0 and integrated P1 flows.
- P3 depends on P1 + P2 confidence and performance compliance.

### Milestone Gates
1. Milestone A (Core Playable): P0 done, one complete run loop functional.
2. Milestone B (Feature Complete): P1 done, onboarding + daily loop live.
3. Milestone C (Quality Locked): P2 done, tests/perf pass on device matrix.
4. Milestone D (Release Candidate): P3 polish done, retention hooks tuned, no P0/P1 blockers.