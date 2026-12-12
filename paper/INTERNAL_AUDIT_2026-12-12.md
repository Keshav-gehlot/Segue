# In-project static audit — 12 December 2026

**Scope:** automated consistency checks and in-project review of the current Segue TMC source and the changes on `work/segue-hardening-2026-12-12`. This is not an independent human review, a publisher-level reference audit, a similarity/plagiarism report, or a device evaluation.

## Static paper consistency checks

The automated `scripts/check_paper_refs.py` now runs in `.github/workflows/paper.yml` before TeX compilation. It checks both the main paper and supplement against the shared bibliography. Its latest completed static-check step passed with:

| Check | Result |
|---|---:|
| Unique citation keys in the main paper | 43 |
| Bibliography entries | 43 |
| Citation keys missing from bibliography | 0 |
| Bibliography items unused by the paper | 0 |
| Duplicate bibliography keys | 0 |
| Label definitions across main paper and supplement | 25 unique |
| Cross-reference uses | 62 |
| Cross-references without a label | 0 |
| Intentional label reuse | `sec:impl`, `sec:hw` (mutually exclusive `longonly` / `shortonly` versions) |
| Literal `[CITATION NEEDED]` markers | 0 |

This check compares keys and labels in the local LaTeX sources. It does **not** verify that each reference's authors, title, venue, pages, DOI or retraction status match the publisher's record.

## Remaining manuscript placeholders

The current source contains:

- 36 `\tbm` measurement placeholders;
- 9 `\draftnote` notes;
- 6 `\KG{...}` author confirmation notes;
- 0 `[CITATION NEEDED]` markers.

The measurement and draft-note markers are concentrated in the real-device evaluation section and cannot be replaced with invented results. The author notes include ethics confirmation, author declarations and the complete AI-use / funding / COI details.

## Engineering evidence checked

- Build workflow run [48976386580](https://github.com/Keshav-gehlot/Segue/actions/runs/48976386580) passed the protocol/engine tests, simulation reproduction, security experiments, paper table checks, Android APK build and artifact upload on commit `e57f345`.
- Tamarin workflow runs verified the SG2 three-message handshake model with five all-traces properties plus an honest exists-trace, including the pinned-key uniqueness restriction. See `formal/README.md`.
- Route-loss handoff and same-account Spotify session-continuity model tests are included in the engine test suite. These are model tests, not device or Spotify-service observations.
- Paper CI run [48977734464](https://github.com/Keshav-gehlot/Segue/actions/runs/48977734464) passed all four builds and page limits: master 11/12, TMC submission 11/11, condensed 8/8, supplement 3/4. The run exposed an extra brace in the condensed acknowledgment, which was corrected before this successful build.
- The latest-head citation/reference consistency check ran successfully before the new build and found 43 citation keys / 43 bibliography entries, with no missing citations or cross-references. The check intentionally allows only the two mutually exclusive full/short section label pairs described above.

## Adversarial findings and limitations

1. **Automatic route handoff is conditional on Android route reporting.** It cannot infer physical distance directly. Android must report a media-route loss; the authenticated peer link must remain usable for the normal transaction. Nearby link loss alone does not trigger an unsafe blind start.
2. **Same Spotify session requires the same Spotify Connect account.** Different-account fallback restores track URI and position only; it does not transfer the original queue or private playback context.
3. **Group-wide revocation is not implemented.** The local unpair action still removes the peer only from this device. `docs/GROUP_REVOCATION_DESIGN.md` records the signed-manifest, prepare/commit, fencing and offline recovery requirements. It is not safe to advertise a one-device key rotation as revocation.
4. **Formal verification is scoped.** Tamarin verifies the symbolic cryptographic handshake model. The finite SAFE_PAUSE explorer covers a two-device abstraction. Neither constitutes full R1–R7 verification or correspondence proof for the complete Android implementation.
5. **Physical evaluation remains necessary.** The real Buds Air 8 route transition, Spotify service, audio continuity, scanner runtime, firmware modes, acoustic measurements, battery and SAF provider behavior have not been validated by this in-project audit.

## Audit disposition

The static citation/reference consistency check passes. The in-project review identifies no missing local citation keys or unresolved cross-reference labels. The independent publisher/reference audit, independent specialist protocol review, human supervisor review and similarity check remain open. Do not claim that this audit replaces them.
