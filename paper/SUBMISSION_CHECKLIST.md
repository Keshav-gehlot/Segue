# Submission checklist — IEEE TMC (rules: IEEE_AUTHOR_GUIDELINES.md)

Status 12 Dec 2026.

## Venue and format
- ✅ Target venue: IEEE Transactions on Mobile Computing (alt. IEEE IoT Journal)
- ✅ IEEE Computer Society journal template (`IEEEtran[10pt,journal,compsoc]`). The optional author-biography block was removed rather than leaving an unfilled placeholder or consuming space; author list/order is a separate author decision.
- ✅ Page counts (Paper CI run 48977734464): master 11/12; TMC submission 11/11; condensed 8/8; supplement 3/4. The latest-head static-check rerun is the final gate; no page limits were relaxed.
- ✅ Abstract 177 words after the 12 Dec 2026 revision; within TMC's 100–200-word range, no maths or citations.
- ❌ Device campaign (real phones and earbuds) — BLOCKED: needs Keshav (and ethics approval if other people take part; draft in docs/ethics/)
- ✅ Symbolic SG2 three-message handshake model: Tamarin 1.12.0 CI run `48975187768` verified five all-traces properties plus an honest exists-trace execution. The model assumptions and exclusions are recorded in `formal/README.md`; this does not prove the Android/Nearby implementation or full R1–R7 correspondence.
- ⏳ 36 measurement placeholders (\\tbm), 9 draft notes (\\draftnote), and 6 author-confirmation notes (\\KG) remain; they must be resolved only with real measurements or author decisions.

## Integrity, ethics, legal (ETHICS_AND_INTEGRITY.md, LEGAL_NOTES.md)
- ⏳ AI-use statement now names Claude (Anthropic) and ChatGPT (OpenAI) and summarizes their known roles in both full and condensed versions. Keshav must confirm the project-wide tool list, exact sections/code touched, any AI-based external assessment, and the disclosure before submission.
- ❌ Author list, order, affiliations and COI agreed in writing (ICMJE) — Keshav's decision; draft COI line ("no conflict of interest") in Acknowledgments awaits confirmation
- ❌ *Ethical considerations* section complete; ethics committee record cited where people or third-party data are involved — section drafted 6 Dec 2026 (no participants so far; IEC before any pilot; no vendor vulnerability); Keshav to confirm at the \KG notes
- ❌ Coordinated disclosure done (dates recorded) for any vulnerability or blind spot, or N/A stated
- ⏳ Experiment plan updated 12 Dec 2026 with route-loss and Spotify continuity hypotheses, device/fault matrix, acoustic measures and analysis rules. It is still a draft, not a preregistration; Keshav must approve and freeze date/commit/ethics status before confirmatory device data are collected or analysed.
- ⏳ ≥3 independent runs, 95 % CIs, effect sizes, no benchmarking crimes — waits on experiments
- ❌ Legal points confirmed in writing (Keshav)
- ❌ Supervisor reply recorded in SUPERVISOR_REVIEW.md (Keshav)
- ❌ Similarity check on the final PDF (SRMIST)

## Content
- ⏳ Closest identified adjacent work read in full and now cited in the main paper and supplement — Khotunov et al. (2025), ESP32 Bluetooth scatternet stream aggregation vs. exclusive phone handoff; the full systematic search, backward/forward citation chase and independent novelty audit remain open.
- ⏳ Automated source consistency check (`scripts/check_paper_refs.py`) now runs in Paper CI: 43 citation keys, 43 bibliography entries, 0 missing keys, 0 unused entries, 0 unresolved refs and no duplicate keys; the only duplicate labels are two documented mutually exclusive long/short section variants. Every reference still requires publisher-level metadata and retraction verification by the independent audit.
- ❌ Related work complete (backward/forward citation chase done by the audit)
- ❌ Threat model / assumptions stated precisely and challenged by a specialist reviewer
- ❌ Method a reader could reproduce; baselines named and justified
- ⏳ Results: every TBM/draft placeholder replaced by measured numbers
- ❌ Threats to validity (internal, external, construct, conclusion) and limitations — all four drafted in Discussion 6 Dec 2026 (full version; condensed points to it); needs a reader outside the drafting team
- ❌ Data and code availability. Done 12 Dec 2026: one-command reproduction (`scripts/reproduce.sh`), figure/table → script map (README), pinned Python packages (`scripts/requirements.txt`), table numbers checked against `results/` by `scripts/paper_tables.py` in CI. Still open: tagged release and archived DOI checked after download (needs Keshav's release rights and Zenodo account; task 11); device results not yet measured
- ✅ Figures ≥300 dpi (12 Dec 2026: `make_figures.py` writes 300 dpi; `paper/fig_ablation.png` is 4050×1230 px at 300 dpi). Device figures, if any, come later
- ❌ Independent audit report received. In-project static audit is recorded in `paper/INTERNAL_AUDIT_2026-12-12.md`; it does not count as an independent human/specialist audit.
