# Paper length plan (Keshav, 4 Dec 2026)

**Target: 11 pages for the full working paper and TMC submission, with an 8-page condensed version.** The TMC regular-paper limit is 12 pages including references and author biographies. Pages are IEEE double-column. The paper is written so that the condensed version can be cut from the full one without changing the core claims.

**TMC rule:** 12 pages including references and bios are included in the price. At **11 pages there are no overlength charges** and 1 page of headroom. TMC has no short-paper category, so the 7–8-page version is for an IEEE conference (most allow 6–8 pages in IEEEtran conference mode; check the CFP).

## Page budget

| Section | Full (11 pp) | Condensed (8 pp) | Condensed (7 pp) | What is cut for the condensed version |
|---|---|---|---|---|
| Title, abstract, introduction, contributions | 1.25 | 1.0 | 0.75 | Motivation example shortened; contribution list kept word for word |
| Background, threat model, assumptions | 1.0 | 0.75 | 0.75 | Background cut to what the method needs; threat model and assumptions kept whole |
| Design / method (incl. formal statements) | 2.5 | 1.75 | 1.75 | Proofs and secondary variants move to supplementary material; main definitions and theorem statements stay |
| Implementation | 0.5 | 0.25 | 0 | One paragraph or none; details go to the artifact README |
| Evaluation | 2.75 | 2.0 | 1.75 | Keep the headline RQs, the main results table and the 2 key figures; ablations and extra baselines move to supplementary material |
| Discussion, limitations, threats to validity | 0.75 | 0.5 | 0.5 | Limitations kept in full; discussion shortened |
| Related work | 0.75 | 0.5 | 0.5 | Closest work (from NOVELTY.md) kept; broad survey cut |
| Conclusion + AI-use acknowledgment | 0.25 | 0.25 | 0.25 | Kept |
| References | 1.25 | 1.0 | 0.75 | About 35–45 refs in full; about 25–30 in condensed (closest work and every cited method kept) |
| **Total** | **11** | **8** | **7** | |

## Writing rules so condensing stays easy
1. **Core first:** every section opens with the paragraph that must survive in the 7-page version. Elaboration follows.
2. **Mark long-only material** in LaTeX so one switch builds either version:
   ```latex
   \newif\ifshortversion  % \shortversiontrue for the 7–8 page build
   \newcommand{\longonly}[1]{\ifshortversion\else #1\fi}
   \newcommand{\shortonly}[1]{\ifshortversion #1\fi}
   ```
   Wrap whole paragraphs, figures and tables in `\longonly{...}`. Use `\shortonly{...}` for the one-sentence summaries that replace them, e.g. "details in the supplementary material".
3. **Figures and tables:** mark at most **4 figures and 2 tables** as core; the rest are `\longonly`. Core figures must make sense on their own.
4. **Nothing essential lives only in long-only material:** every claim in the abstract and contributions must be supported by material in the condensed version too.
5. **Supplementary material** (separate file; doesn't count toward the page limit) receives proofs, extra experiments and implementation details, for both versions.
6. **Check both builds whenever the paper changes:** compile both and record their page counts in SUBMISSION_CHECKLIST.md. Full must be ≤11; condensed must be ≤8 (aim for 7).

## Latest reproducible build (12 Dec 2026)

GitHub Actions paper run [48978295929](https://github.com/Keshav-gehlot/Segue/actions/runs/48978295929) passed all four builds and page-limit checks on the integrated head: master 11/12, TMC submission 11/11, condensed 8/8, supplement 3/4. The page checks run in `.github/workflows/paper.yml`; `scripts/check_paper_refs.py` runs before compilation and passed with 43 citation keys, 43 bibliography entries, no missing citations or refs, no unreferenced bibliography entries and only the two intentional long/short label variants.

## Builds (decided by Keshav, 4 Dec 2026)
| Build | Command | Pages | Use |
|---|---|---|---|
| Master (full technical version) | `pdflatex segue_tmc` | 11 | Working master; all content except the theme-by-theme survey moved to Supplementary Table S1 |
| 11-page submission version | `pdflatex -jobname=segue_tmc-11 "\def\ELEVEN{}\input{segue_tmc}"` | 11 | TMC target; survey table and full search method moved to the supplement, a 7-row closest-work table and a short search-method summary stay in the paper |
| Condensed | `pdflatex -jobname=segue_tmc-short "\def\SHORT{}\input{segue_tmc}"` | 8 | Separate conference version |
| Supplement | `pdflatex segue_supplement` | 3 | Table S1 (full comparison) and S2 (search method); reference numbers match the paper (shared `segue_refs.tex`) |

IEEE Computer Society allows 12 pages for regular Transactions papers; check TMC's current instructions before submission. Protocol correctness and evaluation method are never cut to save space.
