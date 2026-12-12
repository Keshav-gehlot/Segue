# Segue implementation log

## 2026-12-12 — hardening and continuity work

Branch: `work/segue-hardening-2026-12-12`  
Base revision: `a8e10a2679956d669899b0bb5a283943b366ef09`  
Pull request: [#1](https://github.com/Keshav-gehlot/Segue/pull/1), draft and not merged.

### Playback safety, pairing and diagnostics

1. **Safer production policy default.** `EngineConfig` defaults to `Rollback.SAFE_PAUSE`. Research variants keep explicit policy choices. On uncertainty the source stays silent rather than risk dual playback.
2. **QR-assisted SAS pairing.** Google Code Scanner scans the existing six-digit SAS. The QR contains only `segue-sas-v1:<six-digit-SAS>`; identity keys, commitments, nonces and session keys are not encoded. Manual comparison and the authenticated transport-token-bound handshake remain available.
3. **Buds Air 8 sound-quality choice.** When firmware reports both LHDC and Spatial Audio support, the Earbuds tab offers Standard, LHDC or Spatial Audio, disables the opposite mode before enabling the selected one, and refreshes reported state. Hardware confirmation remains outstanding.
4. **Staged log export.** ZIP creation occurs in a temporary file; every entry is read to validate CRCs before bytes are copied to the caller. Engine tests cover entries and ensure a duplicate-entry archive-construction failure writes no bytes to the destination. The Android export path now also stages the complete ZIP in the app cache before opening the SAF destination, then attempts `DocumentsContract.deleteDocument` if the final provider copy fails. This is best-effort cleanup, not atomic replacement; provider behaviour still needs device testing.
5. **Device labels.** Engine regression coverage verifies that peer labels are exchanged during enrolment and shown on the other device.
6. **Finite-state SAFE_PAUSE exploration.** `SafePauseModelCheck` is wired into `:core:selfTest`. It exhaustively explores a finite two-phone abstraction with delayed/lost messages, coordinator crash/restart while external player state persists, abort acknowledgement and late commit. It is not the full R1–R7 model and does not verify cryptography, Android APIs, exact player callbacks or implementation correspondence.
7. **Removal semantics.** The Devices dialog explains that `unpair()` is local to the current phone. Group-wide revocation/key rotation and offline-member recovery are deliberately still open; a protocol requirements and recovery design is recorded in `docs/GROUP_REVOCATION_DESIGN.md`. No partial one-phone key rotation was introduced.

### Automatic handoff and Spotify controls

8. **Automatic handoff after media-route loss.** The engine observes a ready-to-lost Android media route transition, waits for a configurable debounce (350 ms by default), then selects a connected authenticated peer with a fresh STATUS report, a ready media route and no active playback. It starts the normal SG2 break-before-make transaction; the target re-checks its live route before accepting. The production SAFE_PAUSE policy remains the rollback default.
9. **No blind takeover on peer-link loss.** A vanished Nearby link is ambiguous: it can represent range loss, a transport partition, Android suspension or process restart. Since the remaining phone cannot prove the source has stopped playing, loss of the phone-to-phone link alone does not trigger playback from a stale snapshot. The documented trigger requires the authenticated peer connection to remain available long enough to complete the transaction.
10. **Spotify same-session continuity.** With both phones signed into the same Spotify account, the target asks Spotify Connect to switch the existing session to the target. The engine test asserts that the URI remains the same, no new `play(uri)` command is sent to recreate the track, and source/target simulated audio intervals do not overlap. Different-account handoff still falls back to track URI plus position; it does not transfer the source account's queue or private playback context.
11. **Previous/next controls and track time.** The Listen screen adds Spotify previous/next controls for the connected local owner while the coordinator is idle. It displays elapsed and total track time with a progress indicator. The one-second refresh updates only the local UI and does not broadcast a peer STATUS frame. Controller, fake Spotify and Android App Remote adapter paths are wired.

### Symbolic handshake verification

12. **Tamarin model and CI.** Added `formal/segue_handshake.spthy`, `formal/README.md`, `scripts/verify_handshake.sh` and `.github/workflows/formal.yml`. Tamarin Prover 1.12.0 verifies five all-traces properties (responder authentication and channel-binding agreement, initiator authentication, directional-key/session-ID secrecy, accepted-binding correspondence and nonce uniqueness) plus an honest exists-trace execution.
13. **Verification scope.** The model treats the Nearby channel-binding token as a fresh value shared by the two local endpoints; it abstracts HKDF with domain-separated constructors. It does not prove Nearby's implementation, AndroidKeyStore, Kotlin-to-model correspondence, group-key distribution, SecureChannel replay handling or the full R1–R7 playback protocol. This is a symbolic model result, not a proof of the deployed Android application.

### Research claim wording and adjacent work

14. Removed unsupported “first” wording from the novelty claim.
15. Read the full text of Khotunov et al. (2025), “Real-Time Audio Stream Aggregation in Bluetooth Personal Networks,” pp. 181–184. It describes an ESP32 scatternet aggregator that mixes concurrent audio streams; it does not describe exclusive handoff between ordinary Android phones. The scoped comparison is recorded in `paper/NOVELTY.md`. This is not a systematic novelty review.

### Regression checks and CI

- Core self-test: valid SAS QR payload round-trip; malformed prefix and non-decimal payload rejected.
- Engine self-test: production `EngineConfig` defaults to `SAFE_PAUSE`.
- Engine self-test: enrolled device labels are exchanged and surfaced.
- Engine self-test: duplicate archive entry fails before any bytes reach the destination stream.
- Android export path: validated cache-file staging plus best-effort SAF document deletion after final-copy failure.
- Engine self-test: route-loss handoff selects the ready peer without manual action; simulated source and target playback intervals do not overlap.
- Spotify model test: same-account route-loss transfer preserves the current Spotify URI and uses the existing Connect session rather than issuing `play(uri)` on the target.
- Spotify model tests: previous/next commands and track-duration propagation.
- Formal workflow: pinned Tamarin 1.12.0 verifies the six declared handshake lemmas.

### Validation status

The following three latest-head CI runs all passed on branch head `aeab2e0ee014e6d30e5d26ff41e6462dc8c6b54a`:

- **Build passed:** [run 48978295930](https://github.com/Keshav-gehlot/Segue/actions/runs/48978295930). Protocol and engine tests (including automatic route-loss and same-account Spotify session-continuity model tests), simulation reproduction, security experiments, paper-table checks, Android `:app:assembleDebug` and APK artifact upload all succeeded. Release publishing was correctly skipped because this was a pull-request event.
- **Formal verification passed:** [run 48978295966](https://github.com/Keshav-gehlot/Segue/actions/runs/48978295966). Tamarin Prover 1.12.0 verified the five all-traces handshake properties, the honest exists-trace lemma and the pinned-key uniqueness restriction.
- **Paper build passed:** [run 48978295929](https://github.com/Keshav-gehlot/Segue/actions/runs/48978295929). The automated citation/reference check and all four PDF builds passed. Exact lengths: master 11/12 pages, TMC submission 11/11, condensed 8/8, supplement 3/4. No page limit was relaxed; the full literature survey/search detail is in the supplement.
- **Paper static check:** 43 citation keys, 43 bibliography entries, no missing citation keys, no unused bibliography entries, no unresolved cross-references and no duplicate bibliography keys. The only repeated labels are `sec:impl` and `sec:hw`, intentionally defined once in mutually exclusive long/short variants.
- The implementation/code-bearing work has passed Build CI. Later commits on this branch are documentation, testing instructions, paper and legal-note revisions; the above runs are the gate evidence for the exact tested head.
- PR #1 remains a draft and is not merged into `main`.

### Not physically validated

- Automatic trigger behaviour when the Buds Air 8 changes its active multipoint source; Android must expose the route loss for this trigger to run.
- Continuous same-account Spotify Connect transfer on real devices, including whether the active queue/context remains intact under actual network and account conditions.
- Google Code Scanner runtime on the target Android phones.
- LHDC/Spatial selection against real Buds Air 8 firmware.
- ZIP export through real Android document providers, including whether a provider permits deletion of a partial document after copy failure.
- Playback handoff timing, acoustic overlap, position error, battery use or the earbuds' `0x06` device-list notification.

### Remaining work

- Physical-device handoff campaign and genuine microphone/engine logs; device-measurement placeholders remain placeholders until data exists.
- Freeze the experiment pre-registration (date and commit) before analysing new device data.
- SRMIST ethics approval before involving anyone other than the author, plus committee/supervisor confirmation.
- Author list, affiliations, funding, COI, complete AI-tool disclosure, legal confirmation and supervisor response.
- Independent publisher/reference audit and specialist protocol review. The scoped 2025 aggregation-paper comparison does not replace these.
- Full R1–R7 model and correspondence to all Android implementation behaviours.
- Group-wide revocation/key rotation with offline-member recovery. The design gate is documented in `docs/GROUP_REVOCATION_DESIGN.md`; current unpair remains local-only until a crash-consistent, model-checked implementation exists.
- HTTPS Spotify redirect requires a domain under the author's control and matching Spotify developer-dashboard registration.
- Provider-specific SAF export cleanup behaviour needs device tests.
- Decoding the earbuds' `0x06` device-list event as playback-source ground truth requires a genuine capture while playback moves between devices.
- Tagged release and archival DOI require maintainer/account actions.

No physical measurement, ethics approval, independent human review or implementation-level formal proof is claimed by this log. See `AUTOPILOT.md`, `paper/SUBMISSION_CHECKLIST.md`, `paper/EXPERIMENT_PLAN.md`, `docs/AUTOMATIC_HANDOFF.md` and `TESTING.md` for details.
