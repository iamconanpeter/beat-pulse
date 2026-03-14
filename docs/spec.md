# spec.md

## Beat Pulse - Game Spec

### Concept Summary
Beat Pulse is a one-thumb rhythm-action score chase for Android: players tap in sync with a live beat, chain combos, and survive rising tempo pressure.

### Core Fantasy
Feel like a human metronome under pressure: every perfect tap makes the world pulse harder, louder, and more rewarding.

### 10-Second Hook
Within 10 seconds, the player hears a driving beat, sees a shrinking hit ring, lands one perfect tap, and immediately gets screen pulse + combo feedback.

### Retention Loops
- Daily loop: daily challenge seed, 3 quick runs, claim streak reward, compare rank.
- Daily loop: "first perfect chain" bonus objective for soft-currency boost.
- Weekly loop: rotating modifier week (double tempo, ghost beats, mirror lane).
- Weekly loop: leaderboard reset + milestone rewards (cosmetics only).

### Session Length Targets
- Micro session: 60-90 seconds.
- Standard session: 2-4 minutes (2-3 runs).
- Extended session: 8-12 minutes when chasing weekly rank.

### Skill vs Luck Balance
- Target: 85% skill, 15% variance.
- Skill: timing accuracy, combo control, recovery after near-miss.
- Luck/variance: modifier patterns and beat-map ordering (never unreadable).

### Fail-State Fairness
- Every fail is telegraphed by visual timing cues and consistent hit windows.
- No hidden fail conditions.
- "One grace miss" in early runs to reduce unfair early churn.

### Difficulty Ramp
- Phase 1 (0-30s): wide hit window, simple quarter beats.
- Phase 2 (30-90s): narrower windows, syncopation introduced.
- Phase 3 (90s+): tempo climbs, alternating accents, light visual noise.
- Adaptive easing after repeated early failures (temporary +10ms window).

### Onboarding
- 45-60 second interactive tutorial with zero long text.
- Teach order: tap on beat -> combo -> miss recovery -> modifier preview.
- First-session success goal: one run over 30 seconds + one reward claim.

### Distinctive Mechanic
Pulse Drift: player can briefly "lean" timing early/late to stay on rhythm through tempo-shift sections; mastery creates expressive high-skill play.

### Art/Animation Scope
- Stylized minimal neon UI on dark gradient stage.
- Core assets: pulse ring, lane markers, combo numerals, 6-8 FX bursts.
- Animation focus: hit flash, lane shockwave, combo growth, fail shatter.
- Keep asset count low for performance and clarity.

### Audio/Feedback Plan
- Audio is primary gameplay signal: kick/snare/hat layers mapped to cue clarity.
- Per-accuracy SFX tiers: good/perfect/overdrive.
- Haptics: light tap on good, stronger pulse on perfect chain milestones.
- Accessibility: independent sliders for music, SFX, haptics, visual intensity.

### Monetization-Safe Design (Optional)
- Cosmetics only: skins, trails, UI themes, seasonal badges.
- No purchasable accuracy boosts, extra lives, or leaderboard power.
- Optional rewarded ad for retry token or cosmetic currency only.

### Technical Constraints / Performance Budgets
- 60 FPS target on mid-tier Android devices.
- Input-to-feedback latency under 100ms end-to-end.
- Main-thread frame time budget: <=16ms average, <=24ms p95.
- APK size target: <=120MB.
- Battery/thermal: stable 10-minute play without severe throttling.

---

## Q&A (Assumption-Driven)

### Q1: What is the core fantasy?
A: Becoming "in the zone" with beat-perfect input while audiovisual intensity escalates.

### Q2: What is the 10-second hook?
A: Immediate beat cue + first perfect tap + visible combo feedback in under 10 seconds.

### Q3: What keeps players returning daily?
A: Daily seeded challenge, streak bonuses, and quick rewardable objectives.

### Q4: What keeps players returning weekly?
A: Weekly mode modifiers and reset leaderboards with cosmetic progression.

### Q5: What session length is intended?
A: 1-4 minute core sessions, with 8-12 minute extension for rank grinding.

### Q6: How much is skill versus luck?
A: Primarily skill-based (about 85%), with controlled pattern variance for freshness.

### Q7: How is failure fair?
A: Consistent timing windows, clear telegraphing, and early-session grace buffering.

### Q8: How does difficulty ramp?
A: Time-based phases + tempo and rhythm complexity increase + adaptive easing.

### Q9: How is onboarding handled?
A: Fast, interactive, low-text onboarding with immediate success criteria.

### Q10: What makes Beat Pulse distinct?
A: Pulse Drift timing-lean mechanic that turns strict rhythm into expressive mastery.

### Q11: What is the content scope for art/animation?
A: Minimal but high-impact VFX and UI states, prioritizing readable gameplay cues.

### Q12: What is the feedback/audio strategy?
A: Audio-first timing clarity, layered hit feedback, and haptic reinforcement.

### Q13: How is monetization kept safe?
A: Cosmetic-only spend paths; no pay-to-win gameplay advantage.

### Q14: What are non-negotiable technical constraints?
A: 60fps rendering and sub-100ms input feedback on typical Android hardware.