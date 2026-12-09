# AUTOPILOT — Segue (research)
## Queue
- Target venue: IEEE Transactions on Mobile Computing (Q1; rolling, no fixed deadline; IEEE Computer Society journal template; 12 pages incl. references and bios; single-anonymized, do not anonymise)
- Readiness: draft
- [x] 1. Add Ethical Considerations, Acknowledgments (AI-use + COI) and threats to validity (all four) to paper/segue_tmc.tex; keep 12 / 10 / 8 page counts.
- [ ] 2. Replace the \KG biography placeholder and check the compsoc front matter (keywords, index terms, bios) against paper/IEEE_AUTHOR_GUIDELINES.md.
- [ ] 3. Data and code availability: one-command reproduction script and a README table mapping every figure/table to the script that makes it; pin dependency versions.
- [ ] 4. Model the coordinator rules (R1–R7) in TLA+ or a small explicit-state checker for two devices, matching the paper's "model checking is future work" limitation.
- [ ] 5. Draft the Tamarin/ProVerif model of the SAS enrolment + handshake (paper states formal verification is not yet done).
- [ ] 6. Figures to ≥300 dpi (fig_ablation.png) via the plotting script.
- [ ] 7. BLOCKED: needs Keshav – real phones and earbuds, and SRMIST ethics approval if anyone else takes part — device campaign (Section "Device Evaluation"); replaces the TBM placeholders.
- [ ] 8. BLOCKED: needs Keshav – fill the [Keshav: …] fields and freeze paper/EXPERIMENT_PLAN.md (date + commit) — pre-registration before any experiment.
- [ ] 9. BLOCKED: needs Keshav – confirm the \KG notes in Ethical Considerations and Acknowledgments (other AI tools, sections, COI, funding) — AI-use and COI statements.
- [ ] 10. BLOCKED: needs Keshav – independent audit report (novelty matrix, publisher-level reference check, specialist protocol review) — novelty and reference checklist items.
- [ ] 11. BLOCKED: needs Keshav – author list, legal confirmation and supervisor reply — submission checklist.
- [x] 12. App: browser-based Spotify auth fallback — no code needed. The bundled Spotify Auth 2.1.0 `LoginActivity` (opened by `MainActivity.openSpotifyApproval`) tries the Spotify app, then falls back to its own `BrowserAuthHandler` (Custom Tabs). Checked in the AAR bytecode on 10 Dec 2026; device check added to TESTING.md §4b.
- [ ] 13. App: user-set device name — `Background.kt` already reads `Settings.Global.DEVICE_NAME` (falls back to manufacturer + model). Check that the pairing screen and peer list show it, and add an engine test that the name is carried through enrolment.
- [ ] 14. App: QR pairing as an alternative to reading the SAS code. Design it so the QR carries only what the SAS step already authenticates (the commitment/identity binding stays as in the paper), then implement it with engine tests.
- [ ] 15. App: campaign logging and export reliability — tests that an interrupted export leaves no partial ZIP and that the ZIP lists every log file (LogExport.kt).
- [ ] 16. BLOCKED: needs Keshav – an https redirect needs a domain he controls (assetlinks.json for Android App Links) and the same URI added in the Spotify developer dashboard — https redirect option.
- [ ] 17. BLOCKED: needs Keshav – the build environment can't reach dl.google.com (Android Gradle plugin), and Maven Central rate-limited it on 10 Dec, so `:app` and even `:core`/`:engine` don't compile locally. Allow dl.google.com for the environment, or keep app changes CI-verified only — local builds.
## Run log
- 2026-12-10 (IST) · app · Added the app tasks (12–17) to the queue. Task 12 (browser Spotify auth fallback) needs no code: the bundled Spotify Auth 2.1.0 LoginActivity already falls back from the Spotify app to its BrowserAuthHandler (Custom Tabs) (checked in the AAR bytecode); added a device check to TESTING.md §4b. No code changed: local Kotlin builds were impossible (dl.google.com blocked; Maven Central returned 429), so I didn't write unverifiable app code. · 2d6cc1f · tests: not run locally (build blocked); CI runs on push · skills: anthropic-skills:ponytail · next: 15 (export reliability tests; engine-only, needs a working local or CI build) · blockers: local build access (17), https redirect domain (16), devices (7)
- 2026-12-06 (IST) · research · created AUTOPILOT.md; added Ethical Considerations, Acknowledgments (AI-use + COI drafts with \KG notes) and four-part threats to validity; builds 12 / 10 (11-page) / 8 (condensed) / 3 (supplement) · 1cdf4c8 (main) · tests: n/a (paper only; LaTeX builds clean, no undefined refs) · skills: research-integrity:research-integrity · next: 2 · blockers: device campaign, EXPERIMENT_PLAN freeze, \KG confirmations, independent audit
