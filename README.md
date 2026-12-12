# Segue

[![Build](https://github.com/Keshav-gehlot/Segue/actions/workflows/build.yml/badge.svg)](https://github.com/Keshav-gehlot/Segue/actions/workflows/build.yml)
[![Formal protocol verification](https://github.com/Keshav-gehlot/Segue/actions/workflows/formal.yml/badge.svg)](https://github.com/Keshav-gehlot/Segue/actions/workflows/formal.yml)
[![Paper builds](https://github.com/Keshav-gehlot/Segue/actions/workflows/paper.yml/badge.svg)](https://github.com/Keshav-gehlot/Segue/actions/workflows/paper.yml)

Segue moves music playback between Android devices that share multipoint Bluetooth earbuds.
It uses break-before-make: the source pauses before the target starts, and the target resumes
at the source's exact position. At most one device's player plays at a time, even when messages
are lost, clocks disagree or the app's process dies.

This repository holds the protocol core, the engine that runs it on real links, the Android app,
the fault-injection simulator and its results, and the paper.

**Paper (draft):** [`paper/segue.pdf`](paper/segue.pdf), titled *Segue: Authenticated Playback Handoff Without
Synchronized Clocks Between Android Phones Sharing Multipoint Earbuds*. It does not yet include
device measurements; [`TESTING.md`](TESTING.md) is the plan for collecting them.

```
core/     protocol: HandoffCoordinator, handshake, SecureChannel, codecs (pure Kotlin)
          core/src/test: fault-injection simulator, security experiments, self-tests
engine/   links, SAS pairing, write-ahead persistence, ownership sync, route-loss automation,
          Spotify session controls, test campaign, log export (pure Kotlin)
buds/     realme Buds control protocol from RealBuds (GPL-3.0; see buds/README.md)
app/      Android: foreground service, Nearby Connections, audio-route check, Spotify binding,
          AudioTrack reference player, Keystore identity, Compose UI (Listen, Devices, Earbuds, Lab tabs),
          fault injection
results/  outputs of the simulation and security runs reported in the paper, and figures
scripts/  analyze_handoffs.py (device logs), measure_audio.py (microphone recordings),
          make_figures.py (paper figures from results/)
paper/    LaTeX source (IEEEtran), PDF, revision notes; history/ has the pre-review version
formal/   Tamarin symbolic model of the SG2 handshake and its proof assumptions
tools/compile-check/  offline type-check of the app code (used before CI existed); tools/ci/ helps CI report errors
TESTING.md  device test plan (vivo X80, iQOO 7, OnePlus Pad 3, realme Buds Air 8)
docs/IMPLEMENTATION_LOG.md  dated implementation record, checks and remaining blockers
```

## What has been verified, and how

| Part | Status |
|---|---|
| `:core` | Protocol self-tests include SAS QR validation and an explicit-state exploration of the two-device SAFE_PAUSE abstraction. The exploration covers delayed/lost message transitions, coordinator crashes and restarts while external players persist; it is not a full R1–R7 proof. Since the simulation was first reported: state export/import, `allowHandoffHere()`, and one fix found by the automated campaign (a target that crashed after stopping but before starting resumed a stale position instead of the transferred snapshot). The simulation was re-run with the fix: 24 of 120 rows moved by one or two attempts; pooled dual playback and the paper's tables are unchanged. `results/` holds the re-run. |
| `:engine` | End-to-end checks cover simulated pairing, labelled peers, handoff, pull, ownership, fault injection, persistence, Spotify models, reconnection and automatic route-loss handoff. The route-loss path uses fresh authenticated peer status and the existing break-before-make transaction; no blind takeover occurs on phone-link loss. The production `EngineConfig` defaults to `SAFE_PAUSE`; research harnesses select policies explicitly. Log export is staged and ZIP-validated before bytes are copied to the caller. |
| Android app (`:app`, including the Compose UI and the Nearby Connections binding) | **Builds.** The Listen screen adds Spotify previous/next controls and a live elapsed/total-time bar. Progress refresh is local to the UI and does not flood peer STATUS messages. GitHub Actions compiles against the real libraries and produces a debug APK. |
| Earbuds tab (`:buds`, realme Buds control from RealBuds) | **Builds** in CI. The UI now offers Standard / LHDC / Spatial audio as mutually exclusive choices when both features are reported. Still not physically validated from Segue; see `buds/README.md`. |
| Automated device tests | The in-app campaign (Lab tab) and log export are built and pass in simulation; see `TESTING.md`. |
| Spotify | The adapter exposes previous/next controls and current track duration. Same-account route-loss handoff is model-tested to switch the existing Spotify Connect session rather than create a new `play(uri)` instance. Different-account fallback restores URI and position only, not the original queue/context. **It has not yet run against the real Spotify app.** |
| Running on devices | Installed and paired on the test devices. **No measurements yet**; `TESTING.md` is the plan. |
| `scripts/analyze_handoffs.py` | Checked on the engine-test logs: it recovers handoff timing exactly and classifies every campaign case and overlap with 0 mismatches against ground truth. Accepts exported ZIPs. |
| `scripts/measure_audio.py` | Checked on synthetic recordings with known gaps (250–410 ms), position errors (−40 to +100 ms) and a 6 dB level change between phones. All edges were within ±2 ms. |

## Build and install

Requirements: a current Android Studio with SDK Platform 37 installed (AGP 9.1.1 needs Gradle ≥ 9.3.1; the wrapper downloads 9.3.1). You also need two phones on Android 12+ with Google Play services, and multipoint Bluetooth earbuds.

```
./gradlew :core:selfTest :engine:selfTest      # JVM tests, no device needed
./gradlew :app:assembleDebug
adb -s <phoneA> install app/build/outputs/apk/debug/app-debug.apk
adb -s <phoneB> install app/build/outputs/apk/debug/app-debug.apk
```

**Ready-made APK.** Every push is built by GitHub Actions. Open the latest green run under
[Actions › Build](https://github.com/Keshav-gehlot/Segue/actions/workflows/build.yml), download the
`segue-debug-apk` artifact (you must be signed in to GitHub), unzip it and install `app-debug.apk`.
It is a debug build signed with a throwaway key, so install the same file on every device.

The Build workflow runs protocol and engine tests, the explicit-state SAFE_PAUSE exploration,
the automatic route-loss and Spotify continuity model tests, simulation reproduction, security/table
checks and the Android APK build. The separate Formal workflow installs pinned Tamarin Prover 1.12.0
and verifies the symbolic SG2 handshake model; see `formal/README.md`. The production engine
configuration defaults to `SAFE_PAUSE`; research variants remain explicitly configured.

## Reproducing the paper's results

The simulation and security results in the paper come from `core/src/test`. They need only a JDK,
not the Android SDK. One command rebuilds and checks everything that does not need phones:

```
scripts/reproduce.sh        # JDK 17+, Python 3, pdflatex, pdfinfo; SKIP_PAPER=1 skips the LaTeX builds
```

It runs the core protocol self-tests and SAFE_PAUSE model exploration, the handoff simulation (5 variants x 24 settings x 50,000 trials,
about 1 min on 2 cores) and the security tests, compares their output with `results/`, checks every
number in the paper's simulation and security tables against those files
(`scripts/paper_tables.py --check`), redraws the figures at 300 dpi and builds the four PDFs.
Python packages are pinned in `scripts/requirements.txt`. CI runs the same checks on every push.

| In the paper | Made by | From |
|---|---|---|
| Fig. `fig:ablation` (ablation, three panels) | `scripts/make_figures.py` | `results/handoff_sim.csv` (partition and skew sweeps) |
| `results/figures/fig_crash.png` (not in the paper) | `scripts/make_figures.py` | `results/handoff_sim.csv` (crash sweep) |
| Tables `tab:default`, `tab:pooled`, `tab:crash`, `tab:silence` | `./gradlew :core:experiments`; numbers checked by `scripts/paper_tables.py` | `results/handoff_sim.csv` |
| Tables `tab:sec`, `tab:desync` | `./gradlew :core:securityExperiments`; numbers checked by `scripts/paper_tables.py` | `results/security.csv` |
| Cost sentence after `tab:desync` (µs per seal, ms per handshake) | `./gradlew :core:securityExperiments` | `cost` rows of `results/security.csv`; machine-dependent, not checked |
| Table `tab:runs` (simulation settings) | written by hand | `core/src/test/kotlin/com/segue/sim/Experiments.kt` |
| Table `tab:hw` (device measurements) | `scripts/analyze_handoffs.py`, `scripts/measure_audio.py` | phone campaign logs; not yet measured (TBM) |
| Tables `tab:closest`, `tab:survey`, `tab:gaps`, `tab:msgs`, supplement `tab:s1` | written by hand | literature and protocol design; no data |

To run the steps one at a time:

```
./gradlew :core:selfTest                      # protocol checks + SAFE_PAUSE state exploration
./gradlew :core:experiments                   # writes core/build/results/handoff_sim.csv
cmp core/build/results/handoff_sim.csv results/handoff_sim.csv   # should be identical (fixed seeds)
./gradlew :core:securityExperiments           # writes core/build/results/security.csv
python3 scripts/paper_tables.py --check       # every table number against results/
python3 scripts/make_figures.py               # rebuilds results/figures/ and paper/fig_ablation.png (matplotlib)
```

Without Gradle, with `kotlinc` (checked with Kotlin 2.1.21 and OpenJDK 21):

```
kotlinc core/src/main/kotlin core/src/test/kotlin -include-runtime -d segue-core.jar
java -cp segue-core.jar com.segue.sim.SelfTestKt
java -cp segue-core.jar com.segue.sim.SecurityExperimentsKt results
java -Xmx3g -cp segue-core.jar com.segue.sim.ExperimentsKt 50000 results
```

The security run's timing columns (microseconds per seal, milliseconds per handshake) depend on
the machine. Its counts, and every number in `handoff_sim.csv`, are deterministic.

To rebuild only the TMC paper, run `cd paper && pdflatex segue_tmc.tex` (twice); the older conference version is `segue.tex`. If you add citations, run
`python3 sort_refs.py segue.tex` first: it orders references by first citation, as IEEE requires.

## First run

1. **Start it.** Open Segue on both phones and grant *Nearby devices*. Notifications are optional, and location is asked for only on Android 12.
2. **Pair.** On both phones open **Devices** and tap **Add**. Each shows a 6-digit code and a QR representation of the same SAS. Compare the digits or scan the other phone's Segue QR, then confirm on both. The QR carries no keys or extra trust material: commit-then-reveal and the authenticated handshake are unchanged. Nothing is saved until both phones have confirmed and the handshake succeeds.
3. **Play.** Connect the earbuds to both phones (multipoint) and tap **Play test track** on phone A.
4. **Move playback.** You have three options:
   - **Send to phone B** on phone A (push).
   - **Move playback here** on phone B (pull). Both keep the position.
   - **Play here now** on phone B. This is an instant claim: phone A pauses, and B resumes its own position.
5. **Earbud button.** The earbud play/pause tap goes to the phone that is currently the audio source. Segue receives it through a MediaSession.
6. **Automatic route-loss handoff.** When the active phone's media route to the earbuds disappears, Segue waits for a short debounce, then attempts a normal authenticated handoff to a connected peer whose route is freshly reported ready. No manual tap is needed when that route-loss event and peer link remain observable.

Before measuring anything, do the plan's **Phase 0** by hand. Pause on A, then play on B, and confirm that your earbuds really switch source and how long that takes. Segue coordinates the phones but cannot force the earbuds to switch.

## Download the APK

The newest build of `main` is always on the [Releases page](https://github.com/Keshav-gehlot/Segue/releases/tag/apk-latest)
as `segue-<version>-debug.apk`, with its SHA-256. Each `versionName` also gets its own release (`v0.2.0`, …).
CI publishes them after the tests and the simulation check pass. All builds share one debug signing key
(`app/debug.keystore`, public on purpose), so updates install over each other.

## Measuring on devices (for the paper's device table)

**Automated runs.** Turn on **Test mode** in the Lab tab on both devices, then start a preset
(*Quick check*, *Timing*, *Faults*, *Everything*) from one of them. That device conducts: it arms faults on
both sides, triggers each handoff, and logs the expected and observed outcome. Then tap **Export logs** on
each device and analyze the ZIPs:

```
python3 scripts/analyze_handoffs.py segue-logs-a-*.zip segue-logs-b-*.zip [segue-logs-c-*.zip] --out results-dev/
```

The engine pings its peer every 5 s and logs a clock-offset sample. The analyzer maps each event using the lowest-RTT sample within 120 s, so its error is at most RTT/2. It reports request-to-audible time and source-pause-to-target-start gap for normal handoffs, a per-case pass/fail table, and each overlap classified as unexpected, known hazard, or both users pressing play. Full steps are in `TESTING.md`.

**Audible gap.** This includes the earbuds' own source switch. Record one earbud with a microphone during handoffs, for example with the earbud held against a laptop mic in a quiet room. Save a 16-bit WAV and run:

```
python3 scripts/measure_audio.py recording.wav          # needs numpy
```

The test track has a chirp each second whose pitch encodes the second. The script reports each silent gap and the position error across it: positive means content was skipped, negative means it was repeated.

**Fault runs by hand.** **Lab → Diagnostics** offers one-off faults on the next handoff (drop READY or STATE_TRANSFER, kill the app in PROVISIONAL or TRANSFERRING).

## Engine design decisions beyond the paper's protocol description

These are implementation choices the paper's implementation section should mention.

1. **Write-ahead effects.** Messages and player commands emitted by the coordinator are held until its state has been stored with fsync. A crash therefore never leaves an effect that the stored state doesn't account for, which is what `onRestart()` assumes.
2. **Reboot detection.** The persisted state carries the boot count. After a reboot, `elapsedRealtime` restarts, so the lease anchor is rebased to "expired". Tested: without this, a source rebooted in TRANSFERRING would wait about 500,000 s.
3. **Sender bound to the link.** The coordinator trusts `Msg.sender`, so the engine drops any message whose sender is not the authenticated identity of the link it arrived on. Tested: phone C cannot speak for phone A.
4. **Ownership re-announcement.** A claim sent while a peer was disconnected would be lost. So each phone sends its (owner, epoch) in an authenticated status message on every link. A peer that owns at a newer epoch is treated exactly as an OWNER_CLAIM. If two phones both claimed the same epoch while partitioned, the playing phone (or the higher id) claims again.
5. **Pull.** "Move playback here" asks the owner to start a normal handoff. `allowHandoffHere()` lifts the suspension that a manual pause on the target had set.
6. **Per-device rotating names.** Advertised names are HMAC(group key, device id, 15-min epoch), not one name per group. A member can tell which phone is advertising; an outsider can link nothing across epochs. The lower device id initiates each connection.
7. **Pairing roster.** During pairing the handshake accepts only the key that was SAS-compared, and both phones apply the same rule to agree on one group key. Merging two existing groups is refused.

## Known limitations

- **Players.** The built-in test track and Spotify (Premium, through Spotify's App Remote SDK; see `TESTING.md`). With Spotify, only the current track and position move when the devices use different accounts; with one account Spotify moves its whole session. Segue cannot tell Spotify's audio from another app's: if a second app plays media on a device while Spotify is playing elsewhere on the same account, Segue may take that as Spotify starting there.
- **Automatic handoff trigger.** Segue reacts to an Android media-route loss, not to phone-to-phone link loss alone. If Nearby itself disconnects first, the remaining device will not start from stale state; this avoids an unsafe blind takeover. Android/earbud firmware must report the route transition for the trigger to fire. See `docs/AUTOMATIC_HANDOFF.md`.
- **Membership revocation.** Removing a peer is local-only until the multi-device revocation and offline recovery protocol is implemented. The safety requirements and proposed protocol are in `docs/GROUP_REVOCATION_DESIGN.md`; do not treat a local removal as a group-wide revocation.
- **Battery.** Nearby advertising and discovery run whenever Segue is on.
- **Restart after process death.** Android's background-start limits may stop the foreground service from coming back on its own. Reopening the app restarts it.
- **Radios.** From late 2026, Nearby Connections no longer turns Bluetooth or Wi-Fi on by itself (Google, July 2026). The app warns when Bluetooth is off.
- **Bluetooth contention.** Nearby may carry the phones' link over Bluetooth/BLE, which shares the radio with the earbuds' audio. Check for audio glitches during handoffs.

## License

- `core/`, `engine/`, `scripts/`, `results/`, `paper/` and the rest of the repository: MIT. See [`LICENSE`](LICENSE).
- `buds/`: the earbud control protocol of [RealBuds](https://github.com/rafsanbasunia/realbuds-oss) by its author,
  GPL-3.0. See [`buds/README.md`](buds/README.md) for what was copied and changed.
- `app/` (the Android app): GPL-3.0, see [`app/LICENSE`](app/LICENSE), because it includes `buds/`.
  The APKs built from this repository are therefore GPL-3.0.
