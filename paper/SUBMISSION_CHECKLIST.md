# Submission checklist — IEEE TMC (rules: IEEE_AUTHOR_GUIDELINES.md)

Status 3 Dec 2026. ✅ done and recorded · ❌ open (task named) · ⏳ waits on experiments. Acceptance cannot be guaranteed; this lists what reviewers reject papers for.

## Venue and format
- ✅ Target venue: IEEE Transactions on Mobile Computing (alt. IEEE IoT Journal)
- ✅ IEEE Computer Society journal template (compsoc)
- ✅ Page counts (12 Dec 2026, rebuilt by `scripts/reproduce.sh`): 12-page master 12; 11-page submission build 10; condensed 8; supplement 3. Limits: submission ≤11 (TMC 12 incl. references and bios), condensed 7–8
- ✅ Abstract 190 words after the 3 Dec 2026 cut (was 271; TMC 100–200), no maths or citations
- ❌ Device campaign (real phones and earbuds) — BLOCKED: needs Keshav (and ethics approval if other people take part; draft in docs/ethics/)
- ✅ Symbolic SG2 three-message handshake model: Tamarin 1.12.0 CI run `48975187768` verified five all-traces properties plus an honest exists-trace execution. The model assumptions and exclusions are recorded in `formal/README.md`; this does not prove the Android/Nearby implementation or full R1–R7 correspondence.
- ⏳ 23 placeholders (\tbm/\draftnote) left in segue_tmc.tex

## Integrity, ethics, legal (ETHICS_AND_INTEGRITY.md, LEGAL_NOTES.md)
- ❌ AI-use statement names every AI tool and what it did (Claude drafting; any external AI assessment) — Acknowledgments drafted 6 Dec 2026 (Claude named); Keshav must list any other AI tool and confirm sections at the \KG note
- ❌ Author list, order, affiliations and COI agreed in writing (ICMJE) — Keshav's decision; draft COI line ("no conflict of interest") in Acknowledgments awaits confirmation
- ❌ *Ethical considerations* section complete; ethics committee record cited where people or third-party data are involved — section drafted 6 Dec 2026 (no participants so far; IEC before any pilot; no vendor vulnerability); Keshav to confirm at the \KG notes
- ❌ Coordinated disclosure done (dates recorded) for any vulnerability or blind spot, or N/A stated
- ❌ Hypotheses and analysis plan pre-registered: EXPERIMENT_PLAN.md drafted 3 Dec 2026; Keshav must fill the [Keshav: …] fields and freeze it (date + commit) before any experiment
- ⏳ ≥3 independent runs, 95 % CIs, effect sizes, no benchmarking crimes — waits on experiments
- ❌ Legal points confirmed in writing (Keshav)
- ❌ Supervisor reply recorded in SUPERVISOR_REVIEW.md (Keshav)
- ❌ Similarity check on the final PDF (SRMIST)

## Content
- ⏳ Closest identified adjacent work read in full — Khotunov et al. (2025), stream aggregation vs. exclusive phone handoff, documented in `paper/NOVELTY.md`. The full systematic search, backward/forward citation chase and independent novelty audit remain open.
- ❌ Every reference verified against its publisher record by the independent audit; no [CITATION NEEDED]; none retracted
- ❌ Related work complete (backward/forward citation chase done by the audit)
- ❌ Threat model / assumptions stated precisely and challenged by a specialist reviewer
- ❌ Method a reader could reproduce; baselines named and justified
- ⏳ Results: every TBM/draft placeholder replaced by measured numbers
- ❌ Threats to validity (internal, external, construct, conclusion) and limitations — all four drafted in Discussion 6 Dec 2026 (full version; condensed points to it); needs a reader outside the drafting team
- ❌ Data and code availability. Done 12 Dec 2026: one-command reproduction (`scripts/reproduce.sh`), figure/table → script map (README), pinned Python packages (`scripts/requirements.txt`), table numbers checked against `results/` by `scripts/paper_tables.py` in CI. Still open: tagged release and archived DOI checked after download (needs Keshav's release rights and Zenodo account; task 11); device results not yet measured
- ✅ Figures ≥300 dpi (12 Dec 2026: `make_figures.py` writes 300 dpi; `paper/fig_ablation.png` is 4050×1230 px at 300 dpi). Device figures, if any, come later
- ❌ Independent audit report received and its disagreements recorded (Keshav, 4 Dec 2026)
