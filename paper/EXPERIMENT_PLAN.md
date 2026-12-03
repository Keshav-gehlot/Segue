# Experiment plan (pre-registration) — Segue (device campaign)

**Status: DRAFT, NOT YET PRE-REGISTERED.** Written 3 Dec 2026 from the paper's own evaluation section by the drafting session (Claude). It becomes a pre-registration only when Keshav freezes it: record the date and the commit hash under "Freeze" below, before any test data, real backup, real capture or cloud measurement is analysed. After the freeze, every change goes into the deviations log with date and reason; nothing is edited silently. Fields marked [Keshav: …] are decisions for the author.

## Freeze
- Frozen on: [Keshav: date] · commit: [Keshav: hash] · ethics/legal prerequisites met: [Keshav: record reference]

The simulation results already in the paper are not covered by this plan; it pre-registers the device campaign only.

## Questions and hypotheses
- H1 (safety on devices): the safe-pause variant produces no dual playback longer than the 100 ms tolerance on real phones. Primary outcome: the proportion of handoffs with dual playback above tolerance; if zero is observed, report the one-sided 95 % upper bound (rule of three).
- H2 (agreement with simulation): device handoff completion rates fall inside the simulation's 95 % interval for the matching fault setting; disagreements are reported as findings about the simulator.
- RQ3 (latency, no direction): handoff latency from user action to audio on the target, median and 95th percentile, per player class (full, partial, unsupported).

## Design
- Devices: [Keshav: phone models, Android versions, earbuds model and firmware]. Players: [Keshav: which apps, by player class]. Known limit stated: Segue cannot tell Spotify audio apart from other apps.
- Fault settings: a stated subset of the simulator's settings that can be reproduced on devices [Keshav: which, e.g. link outage, coordinator crash].
- Measurement of dual playback: [Keshav: audio capture method and its timing resolution, which must be finer than 100 ms].
- Unit: one handoff attempt within a session; sessions are the replicates (at least 3 sessions per cell).
- People: if anyone other than the author takes part, SRMIST ethics approval first (docs/ethics/).

## Analysis
- Wilson intervals per session and bootstrap over sessions when pooled; latency intervals by bootstrap over sessions.

## Rules common to every analysis
- At least 3 independent runs per cell; 95 % intervals; effect sizes with their intervals; all runs reported, including failed and inconclusive ones.
- No benchmarking crimes (van der Kouwe et al., EuroS&P 2019): same inputs, same hardware class and versions for every system compared; versions and configurations recorded.
- Multiple comparisons: Holm correction across the primary hypotheses of this plan.
- Negative and null results are reported in the paper.

## Deviations log
| Date | Change | Reason | Effect on results |
|---|---|---|---|
