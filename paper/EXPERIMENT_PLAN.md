# Experiment plan (pre-registration draft) — Segue device campaign

**Status: DRAFT; NOT FROZEN OR PRE-REGISTERED.** The initial device plan was written 3 Dec 2026. This version clarifies the currently implemented automatic route-loss trigger and Spotify continuity conditions on 12 Dec 2026, before the physical device campaign. The simulator and engine-model results already reported in the paper are not covered by this plan. No physical-device result may be analysed for confirmatory claims until the author records the freeze date, exact commit and applicable ethics/legal status below. Changes after the freeze must be recorded in the deviations log.

## Freeze

- Frozen on: **[author to enter date]**
- Exact commit: **[author to enter commit hash]**
- Ethics/legal prerequisites met: **[author to enter record or N/A rationale]**
- Author approval of protocol and analysis plan: **[author confirmation]**

Until all fields are completed and the commit is frozen, this document remains a planning draft.

## Research questions and hypotheses

- **H1 — playback exclusivity:** Under SAFE_PAUSE, no handoff produces dual playback for more than the paper's 100 ms tolerance. Primary outcome: proportion of attempts with source/target audio overlap greater than 100 ms. Any such event is a safety failure, including known hazards; classify its cause but do not remove it.
- **H2 — simulation agreement:** For device conditions that map to simulator fault settings, observed completion and safety outcomes are compared with the simulator's prediction interval. A mismatch is reported as a simulator-model limitation, not excluded.
- **H3 — automatic route-loss handoff:** When the active phone's Android media route to the earbuds disappears while the authenticated Nearby peer link remains available, Segue attempts the normal break-before-make handoff to a peer with a fresh authenticated status and a ready route. Measure trigger-to-target-audio latency, completion, overlap and failure reason. A route-loss event that Android/earbud firmware does not expose is recorded as a missed trigger, not silently discarded.
- **H4 — link-loss safety:** A Nearby phone-to-phone link loss by itself must not cause the other phone to start from stale state. The expected safety behaviour is no blind target takeover while the authenticated transaction is unavailable; recovery after reconnection is logged separately.
- **H5 — Spotify continuity:** With one Spotify account on both phones, the target should become the active device in the same Spotify Connect session, retaining the track and queue. With separate accounts, the expected fallback is the same track URI and playback position, not preservation of the source account's queue or private session.
- **RQ6 — latency:** Report handoff latency from user/route-loss trigger to target audio, source-pause-to-target-start gap, player pause/start latency and handshake latency, by device pair and player class.

The app cannot distinguish Spotify audio from another application's audio. Any such cross-application interference is recorded as a limitation, not reclassified as a successful Spotify handoff.

## Devices and software matrix

| Role | Device | Platform baseline | Planned use |
|---|---|---|---|
| Phone A | vivo X80 | Funtouch OS, Android 15 | Primary source/target |
| Phone B | iQOO 7 | Funtouch OS, Android 13 (verify actual device build in exported log) | Primary source/target |
| Tablet C | OnePlus Pad 3 | OxygenOS, Android 16 (verify actual device build in exported log) | Secondary pair and third-device bystander |
| Headset | realme Buds Air 8 | Firmware version to be recorded from realme Link before each campaign | Three-device multipoint route |

Exact Android build fingerprints, Segue APK version/commit, Spotify App Remote version, earbud firmware, codec and Bluetooth audio settings must be captured in the exported device metadata or the session worksheet before interpreting results. Firmware and build details are not inferred from product model names.

## Players, conditions and controls

- **Reference player:** Segue's built-in chirp/test signal; used for the primary protocol and acoustic measurements.
- **Spotify App Remote:** test same-account Connect transfer and separate-account URI/position fallback in separate cells. Record the Spotify app version and account condition without committing account identifiers or track history.
- **Codec:** use the same codec on both phones in a measured cell. The device plan defaults to AAC if the devices negotiate different codecs; record any deviation. Keep Spatial Audio off for the primary campaign and keep game/low-latency mode fixed across all runs.
- **Earbud settings:** connect all three devices simultaneously, enable multipoint, disable wear detection if it generates pause events, and disable vendor audio switching where the OS exposes it. Record every setting.
- **Range:** place devices approximately 1 m apart for normal handoffs. For range-loss cells, move only the designated phone/headset relationship and record the route callback and Nearby link state from logs.
- **Third device:** when testing a phone pair, the third device remains connected as a bystander and must not play.

## Fault and route-loss matrix

The in-app fault campaign covers, under both rollback policies where supported:

- Message loss: PREPARE, READY, STATE_TRANSFER, TARGET_PLAYING and OWNER_COMMITTED, individually and in repeated-loss cases.
- Delay and duplication: 300 ms message delay and duplicated protocol messages.
- Target rejections: forced no-route and manual-pause/suspended target.
- Link outages: during state transfer and during the provisional window.
- Coordinator/process crashes: source while preparing/transferring; target while starting/provisional; short and long restarts with external player state preserved.
- Claims: manual claim, simultaneous claims over a live connection, and concurrent claims while partitioned.
- **Earbud route loss:** source phone A playing, target B connected and ready; move A out of headset range while preserving the A–B Nearby link where possible. Repeat in both directions and on the phone–tablet pair.
- **Nearby link loss first:** partition the phone-to-phone link while the source is playing. Confirm the non-owner does not start automatically from stale status. Reconnect and measure authenticated reconnection and ownership convergence separately.
- **Doze/background:** screen-off/Doze interval and manual Bluetooth-off condition as real-world fault cells.

The route-loss campaign must log whether Android actually emitted a media-route change. A missing callback is a feature-detection limitation, not proof that the phone remained in range.

## Measurement procedures

### Player overlap, gaps and position

- Record one earbud during handoffs with a laptop microphone in a quiet room, following TESTING.md. Save uncompressed 48 kHz, 16-bit PCM WAV. Keep microphone placement and recording gain fixed within each comparison block.
- The reference signal is a quiet 220 Hz bed with a 60 ms chirp at the start of every content second; chirp pitch identifies content time.
- Run scripts/measure_audio.py without changing thresholds. Its 20 ms analysis window and 2 ms hop provide an algorithmic edge grid finer than the 100 ms primary tolerance. Synthetic validation only (known 250–410 ms gaps, −40 to +100 ms position errors, 6 dB level difference) was within ±2 ms; this is not a claim of ±2 ms accuracy on physical recordings.
- Compute audible gap, content-position error, and the occurrence/duration of any audible overlap. Keep all recordings, including poor-quality and inconclusive captures, in the raw-data archive; do not commit recordings containing unrelated private audio.

### Device-side protocol timing

- Export logs from every participating phone/tablet after each session.
- Use the analyzer's clock-offset samples; report clock-mapping error bound from the lowest-RTT sample. Do not use wall-clock time as a cross-device ordering source.
- Report source pause and target start from player callbacks separately from acoustic gap. They are not interchangeable.

### Session and battery measurements

- Run at least three independent sessions per device-pair/player/fault cell, with alternating handoff direction and randomized order within each session.
- The timing cell contains 200 handoffs per direction across the planned repeated sessions; the exact number completed and all excluded attempts must be stated.
- Battery: on the primary pair, measure four hours of listening with Segue active and a matched four-hour control with Segue stopped. Record initial/final adb shell dumpsys battery, screen state, codec, volume and workload. No battery claim is made from a partial run.

## Units and sample handling

- Primary unit: one handoff attempt within a session.
- Replicate unit for pooled inference: independent session, not each repeated attempt. Repeated attempts in one session are not treated as independent devices or independent experimental sessions.
- Planned minimum: three sessions per cell. Stop and report a cell as incomplete if the required repetitions cannot be obtained.
- Include successful, failed, inconclusive and missing measurements with reason codes. Never remove an overlap or failed transfer because it is unexpected.

## Analysis plan

- H1: report the number of attempts and number of sessions, proportion with overlap greater than 100 ms, session-wise Wilson 95% intervals and pooled bootstrap intervals over sessions. If zero events occur, report a one-sided 95% upper bound (rule of three) and state the denominator to which it applies.
- H2: compare only matching fault settings and player contracts. Show observed and simulated completion/safety side by side; do not tune the simulation after seeing the device outcomes and then present the tuned output as confirmatory.
- H3: report route-callback presence, peer-link availability, trigger-to-audio latency, handoff completion, and overlap. Separate missed route callbacks from rejected/failed protocol transactions.
- H4: report every link-loss case, the time until reconnection, whether any target started before an authenticated decision, and convergence after reconnection.
- H5: separate same-account Connect session behaviour from different-account URI/position restoration. Queue/session continuity is evaluated only for the same-account condition.
- Latency: median, P95 and 95% confidence intervals per cell; bootstrap by session.
- Multiple primary hypotheses: Holm correction across H1, H3 and H5 confirmatory comparisons.
- Negative, null and inconclusive outcomes are included. Any deviation from the plan is entered below before the revised analysis is interpreted.

## Ethics, privacy and security

Only devices owned by the author are planned. If any other person participates or their device/account/listening data is collected, stop and obtain SRMIST Institutional Ethics Committee approval and informed consent before the activity. Do not collect Spotify credentials, account email addresses or unrelated listening history. Pseudonymize device labels in paper datasets, keep raw logs off the public repository until reviewed, and commit only sanitized data. Do not test vendor systems or accounts without authorization.

## Rules common to all analyses

- No data fabrication, falsification, selective deletion, post-hoc hypothesis rewriting or silent threshold changes.
- Use identical settings and workload for compared variants; record versions and configuration.
- Keep the fault schedule and run order in the session record.
- Rebuild tables from named raw log/result fields. Archive the scripts, software versions and analysis command.
- Report all failures and all deviations.

## Deviations log

| Date | Change | Reason | Effect on results |
|---|---|---|---|
| 2026-12-12 | Added H3/H4 route-loss conditions and H5 Spotify continuity conditions; detailed route-loss matrix | The Android implementation gained an automatic route-loss trigger and same-account Connect continuity tests after the original draft. No physical device data had been collected at amendment time. | New device conditions will be reported separately; existing simulation results are unchanged. |
