# Segue implementation log

## 2026-12-12 — hardening branch

Branch: `work/segue-hardening-2026-12-12`  
Base revision: `a8e10a2679956d669899b0bb5a283943b366ef09`

### Implemented

1. **Safer production policy default.** `EngineConfig` now defaults to `Rollback.SAFE_PAUSE`. The platform-independent `CoordinatorConfig` default and the explicit simulation variants are unchanged, so the paper's rollback-vs-safe-pause comparisons retain their original definitions. The trade-off is intentional: when the target coordinator is unavailable and the target player may still be running, the source remains silent rather than risking dual playback.
2. **QR-assisted SAS pairing.** The existing six-digit short authentication string can now be displayed as a QR and scanned using Google Code Scanner. The QR is only `segue-sas-v1:<six-digit-SAS>`; it contains no identity key, commitment, nonce or session key. The original commit/reveal, manual code comparison and authenticated transport-token-bound handshake remain the trust mechanism. Manual comparison is still available.
3. **Buds Air 8 sound-quality choice.** When the firmware reports both LHDC and Spatial Audio support, the Earbuds tab offers Standard, LHDC or Spatial Audio. It disables the opposite mode before enabling the requested one, then refreshes the firmware-reported feature state. The UI reminds the operator to keep the setting fixed across experiments.
4. **Staged log export.** ZIP creation now happens in a temporary file. Every entry is read before any archive bytes are copied to the caller's stream, which forces CRC validation and catches archive-construction errors. The engine tests check that every log is present and that a duplicate-entry failure leaves the destination stream empty. A generic Storage Access Framework destination can still fail during the final copy; an arbitrary provider stream cannot be atomically replaced by this API.
5. **Device labels.** Added an engine regression assertion that the peer label is carried through the pairing/enrolment exchange and appears on the other device.
6. **Finite-state SAFE_PAUSE exploration.** Added `core/src/test/kotlin/com/segue/sim/SafePauseModelCheck.kt` and wired it into `:core:selfTest`. It exhaustively explores a finite two-phone abstraction with arbitrary message delay/loss (delivery transitions may remain untaken), coordinator crash/restart with external player state preserved, stop acknowledgement, abort and late commit. It is deliberately not a full R1–R7 model, does not model wall-clock bounds, and does not verify cryptography or Android APIs. The paper's limitations text now states this narrower scope.
6. **Research claim wording.** Removed the unsupported “first coordinator” wording from the candidate novelty claim. The full-text review of the outstanding 2025 Bluetooth aggregation paper remains open.
7. **Removal semantics.** The Devices dialog now explains that `unpair()` is local to the current phone. A group-wide revocation/key-rotation protocol, including offline-member recovery, is still an open security task and is tracked as AUTOPILOT item 21.

### Regression checks added

- Core self-test: valid six-digit SAS QR payload round-trip; malformed prefix and non-decimal payload rejected.
- Engine self-test: production `EngineConfig` defaults to `SAFE_PAUSE`.
- Engine self-test: enrolled device labels are exchanged and surfaced.
- Engine self-test: duplicate archive entry fails before any bytes reach the destination stream.
- Existing CI workflow remains the full gate for protocol tests, engine tests, reproducible simulation, paper-table checks and Android APK build.

### Validation status

- **GitHub Actions passed:** run [48971672749](https://github.com/Keshav-gehlot/Segue/actions/runs/48971672749), commit `146409e2961b146d4c8bca36e5bcc0b6ce0afd61`. Protocol/engine tests (including the new state exploration), deterministic simulation reproduction, security experiments, paper-table checks, Android `:app:assembleDebug`, and artifact upload all succeeded. Release publishing was skipped because the event was a pull request.
- This green commit contains all application, core and engine code changes. Later commits on the branch only update the paper's unpairing limitation and the PR/validation documentation; the latest-head workflow should still be checked before merge.
- The PR remains a draft and is not merged into `main`.

Not physically validated on devices:

Not yet validated on physical devices:
- Google Code Scanner runtime on the target Android phones.
- LHDC/Spatial selection against the real Buds Air 8 firmware.
- ZIP export through real Android document providers.
- Playback handoff, timing, acoustic overlap, position error, battery use or the `0x06` earbuds device-list notification.

### Still blocked or not honestly automatable here

- Physical-device handoff campaign and genuine microphone/engine logs; all paper device-measurement placeholders remain placeholders until data exists.
- Freeze the experiment pre-registration (date and commit) before analysing new device data.
- SRMIST ethics approval before involving anyone other than the author, plus committee/supervisor confirmation.
- Author list, affiliations, funding, COI, complete AI-tool disclosure, legal confirmation and supervisor response.
- Independent reference/novelty audit and full-text reading of the outstanding related-work paper.
- Formal verification of the handoff protocol and handshake. Existing tests and a draft safety argument are not a formal proof.
- HTTPS Spotify redirect requires a domain under the author's control and matching Spotify developer-dashboard registration.
- Decoding the earbuds' `0x06` device-list event as playback-source ground truth requires a genuine capture while playback moves between devices.
- Tagged release and archival DOI require maintainer/account actions.

These items remain open in `AUTOPILOT.md`, `paper/SUBMISSION_CHECKLIST.md`, `paper/EXPERIMENT_PLAN.md` and `TESTING.md`. No physical measurement, ethical approval, external review or formal proof is claimed by this implementation log.
