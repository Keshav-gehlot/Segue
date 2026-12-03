# Segue (research paper) — project brief

## In one line
IEEE paper on Android playback handoff across phones on multipoint earbuds, based on the Segue app (Kotlin).

## Existing material in this repo
- `paper/segue.tex` (IEEEtran), `paper/REVISION_NOTES.md`, `paper/history/`
- `scripts/analyze_handoffs.py`, `scripts/make_figures.py`, `scripts/measure_audio.py`
- `results/` (simulation CSVs, figures, self-test output)

## Research work
- Improve `scripts/analyze_handoffs.py`, the fault-injection simulator and the paper text.
- Keep **TBM** placeholders until real device logs arrive.
- Document the known limit: **Segue can't tell Spotify audio apart from other apps.**

## App work (separate, done by the app build run)
Segue v0.4.0: no new UI features; reliability, a browser-based Spotify auth fallback, an https redirect option, showing the user-set device name, QR pairing, and campaign logging and export.

## Blocked on Keshav
- The real-device measurement campaign (physical phones and earbuds).
- Spotify allowlisting; adding the Spotify test account under User Management in the Spotify Developer Dashboard.
- Rotating the Segue Spotify client secret.

## Status (2 Dec 2026)
- Target venue: IEEE Transactions on Mobile Computing (TMC, Q1); alternative IEEE Internet of Things Journal. Keshav decided 4 Dec 2026: all papers go to IEEE. segue.tex is in IEEEtran conference mode and must move to the Computer Society journal template: 12 pages incl. references and bios (≤18 with US$220/page charges), abstract 100–200 words, AI-use statement in Acknowledgments. Rules in paper/IEEE_AUTHOR_GUIDELINES.md (read 4 Dec 2026).
- Length (Keshav, 4 Dec 2026): full paper ≤11 pages, with a condensed 7–8-page version built from the same source – see PAPER_LENGTH_PLAN.md in the paper folder.
- Ethics and publication practice (Keshav, 4 Dec 2026): follow ETHICS_AND_INTEGRITY.md in the paper folder (FFP, ICMJE authorship, AI disclosure, COI, IEC approval and consent where people take part, coordinated disclosure, pre-registered hypotheses, statistics and artifact practice).

## Publication standard
Written to the standard of a Q1/Q2 venue reviewer. Acceptance can never be guaranteed; the aim is that nothing a careful reviewer could reject it for is left unfixed.
- Keep a submission checklist for the target venue: template and page limit; anonymisation if double-blind; novelty against the closest prior work; complete related work; threat model and assumptions; reproducible methodology; baselines; statistics (95% CIs, effect sizes, repeated runs); threats to validity and limitations; ethics and legal statement; data and code availability; publication-quality figures; verified references.
- Never invent or embellish results, numbers, citations or novelty. Unmeasured results stay as marked placeholders; unverified citations become [CITATION NEEDED].
- A paper is not "submission-ready" while any placeholder, unverified citation, unrun experiment or synthetic-only result presented as final remains.
- Never commit secrets, credentials or raw/private datasets.

## Source of this brief
Compiled on 2 Dec 2026 (IST) from the project briefs Keshav gave the nightly build agents and from the repository state checked that night. Update this file when the plan changes.

## References, base paper and gap
See [REFERENCES.md](REFERENCES.md): checked references, the base paper(s), and the research gap this work targets.
