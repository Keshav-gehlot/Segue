# Segue implementation log

## 2026-12-12 — hardening branch

Branch: `work/segue-hardening-2026-12-12`  
Base revision: `a8e10a2679956d669899b0bb5a283943b366ef09`

### Implemented

1. **Safer production policy default.** `EngineConfig` now defaults to `Rollback.SAFE_PAUSE`. The platform-independent coordinator default and explicit simulation variants are unchanged.
2. **QR-assisted SAS pairing.** Google Code Scanner scans the existing six-digit SAS. The QR contains only `segue-sas-v1:<six-digit-SAS>`; identity keys, commitments, nonces and session keys are not encoded. Manual comparison and the authenticated transport-token-bound handshake remain available.
3. **Buds Air 8 sound-quality choice.** When firmware reports both LHDC and Spatial Audio support, the Earbuds tab offers Standard, LHDC or Spatial Audio, disables the opposite mode before enabling the selected one, and refreshes reported state.
4. **Staged log export.** ZIP creation occurs in a temporary file; every entry is read to validate CRCs before bytes are copied to the caller. Engine tests cover entries and ensure a duplicate-entry archive-construction failure writes no bytes to the destination. A generic SAF stream can still fail during final copy; arbitrary provider streams are not atomically replaceable.
5. **Device labels.** Engine regression coverage verifies that peer labels are exchanged during enrolment and shown on the other device.
6. **Finite-state SAFE_PAUSE exploration.** `SafePauseModelCheck` is wired into `:core:selfTest`. It exhaustively explores a finite two-phone abstraction with delayed/lost messages, coordinator crash/restart while external player state persists, abort acknowledgement and late commit. It is not the full R1–R7 model and does not verify cryptography, Android APIs, exact player callbacks or implementation correspondence.
7. **Removal semantics.** The Devices dialog explains that `unpair()` is local to the current phone. Group-wide revocation/key rotation and offline-member recovery remain unimplemented.
8. **Research claim wording and adjacent-work comparison.** Unsupported “first” wording was removed. The full text of Khotunov et al. (2025), “Real-Time Audio Stream Aggregation in Bluetooth Personal Networks,” pp. 181–184, was reviewed. It describes an ESP32 scatternet aggregator that mixes concurrent audio streams; it does not describe exclusive handoff between ordinary Android phones. The comparison is recorded in `paper/NOVELTY.md`. This is a scoped comparison, not a systematic novelty review.

### Regression checks added

- Core self-test: valid SAS QR payload round-trip; malformed prefix and non-decimal payload rejected.
- Engine self-test: production `EngineConfig` defaults to `SAFE_PAUSE`.
- Engine self-test: enrolled device labels are exchanged and surfaced.
- Engine self-test: duplicate archive entry fails before any bytes reach the destination stream.
- CI: protocol and engine tests, finite-state exploration, simulation reproduction, security experiments, paper-table checks, Android APK build and artifact upload.

### Validation status

- **GitHub Actions passed:** run [48971672749](https://github.com/Keshav-gehlot/Segue/actions/runs/48971672749), code-bearing commit `146409e2961b146d4c8bca36e5bcc0b6ce0afd61`.
- **Latest pre-novelty documentation-head CI passed:** run [48971943567](https://github.com/Keshav-gehlot/Segue/actions/runs/48971943567), commit `ca92fedac833fba6fc83487688e7b13019bf96b7`. All tests, simulation, security/table checks, Android APK build and artifact upload succeeded. Release publishing was correctly skipped for a pull-request event.
- Two later commits update only `paper/NOVELTY.md` and `AUTOPILOT.md`; their new head is `61a0dfd2904e9e005e554dac934d909f7293d146`. A CI result for this exact latest head has not yet been confirmed.
- PR #1 remains a draft and is not merged into `main`.

### Not physically validated

- Google Code Scanner runtime on the target Android phones.
- LHDC/Spatial selection against real Buds Air 8 firmware.
- ZIP export through real Android document providers.
- Playback handoff, timing, acoustic overlap, position error, battery use or the earbuds' `0x06` device-list notification.

### Still blocked or not honestly automatable here

- Physical-device handoff campaign and genuine microphone/engine logs; device-measurement placeholders remain placeholders until data exists.
- Freeze the experiment pre-registration (date and commit) before analysing new device data.
- SRMIST ethics approval before involving anyone other than the author, plus committee/supervisor confirmation.
- Author list, affiliations, funding, COI, complete AI-tool disclosure, legal confirmation and supervisor response.
- Independent publisher/reference audit and specialist protocol review. The scoped 2025 aggregation-paper comparison does not replace these.
- Full R1–R7 model and formal verification of the handshake. Existing tests and the finite-state abstraction are not a formal proof.
- HTTPS Spotify redirect requires a domain under the author's control and matching Spotify developer-dashboard registration.
- Decoding the earbuds' `0x06` device-list event as playback-source ground truth requires a genuine capture while playback moves between devices.
- Group-wide revocation/key rotation, especially safe recovery for offline members, requires a designed and reviewed protocol before implementation.
- Tagged release and archival DOI require maintainer/account actions.

No physical measurement, ethics approval, external review or formal proof is claimed by this log. See `AUTOPILOT.md`, `paper/SUBMISSION_CHECKLIST.md`, `paper/EXPERIMENT_PLAN.md` and `TESTING.md` for the remaining gates.
