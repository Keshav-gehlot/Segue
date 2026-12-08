# Segue (paper) — references, base papers and research gap

Source of truth: the bibliography in `paper/segue.tex` (42 entries). This file summarises it and records how each reference was checked on 2 Dec 2026. `segue.tex` was not changed.

## Base papers (as stated in segue.tex, Section "Base papers")
- **[stute2021]** M. Stute, A. Heinrich, J. Lorenz, M. Hollick. "Disrupting Continuity of Apple's Wireless Ecosystem Security: New Tracking, DoS, and MitM Attacks on iOS and macOS Through Bluetooth Low Energy, AWDL, and Wi-Fi". *USENIX Security*, 2021.
  - *Why:* the most complete public analysis of a deployed handoff protocol (Apple Continuity/Handoff): its IV/tag weaknesses, DoS and tracking.
- **[antonioli2019]** D. Antonioli, N. O. Tippenhauer, K. Rasmussen. "Nearby Threats: Reversing, Analyzing, and Attacking Google's 'Nearby Connections' on Android". *NDSS*, 2019. https://doi.org/10.14722/ndss.2019.23367
  - *Why:* the only peer-reviewed analysis found of the transport Segue uses; peer authentication optional, short token, no proximity enforcement.

## The gap we are trying to fill (from segue.tex)
Vendor features (Apple, Samsung, Google audio switching; Apple Handoff; Android 17 "Continue On") move a headset connection or an app's state **inside one vendor ecosystem, tied to one account, and when the user acts on the second device**. Their documentation does not say which device may play when devices cannot communicate, when clocks disagree, or when a process dies. Session-migration research (SIP session mobility, Flux, Deep Shot) needs control of the stream or a modified system on both devices.

Segue targets a **third-party coordinator on unmodified Android with multipoint earbuds and no shared vendor account** that:
1. keeps **at most one phone playing** although it controls neither the music app nor the headset, under message **loss, delay and duplication**;
2. does so **without assuming the phones' clocks agree** (a lease-based exclusive-ownership transfer adapted from Gray & Cheriton, with an informal safety argument);
3. closes the **gaps identified in the two base papers** that an application can close (authenticated enrolment by short authenticated strings, session binding to the transport token, rotating identifiers, route evidence instead of signal strength for proximity).

Known limit to keep in the paper: Segue can't tell Spotify audio apart from other apps.

## Reference check (2 Dec 2026)
**Confirmed in OpenAlex/arXiv (title, first author, year match) — 19:**
stute2021 · antonioli2019 · bias2020 (doi 10.1109/SP40000.2020.00093) · bluffs2023 (10.1145/3576915.3623066) · blurtooth2020 (ASIA CCS 2022, 10.1145/3488932.3523258) · happymitm2021 (10.1145/3448300.3467822) · stealtooth2025 (arXiv 2507.00847) · martin2019 (PoPETs, 10.2478/popets-2019-0057) · heinze2020 (10.1145/3395351.3399343) · flux2015 (10.1145/2741948.2741955) · deepshot2011 (10.1145/1978942.1979257) · brudy2019 (10.1145/3290605.3300792) · gray1989 (10.1145/74850.74870) · raft2014 · faragher2015 (10.1109/JSAC.2015.2430281) · leith2020 (PLoS ONE 2021, 10.1371/journal.pone.0250826) · vaudenay2005 (10.1007/11535218_19) · sigma2003 (10.1007/978-3-540-45146-4_24) · montagud2012 (10.1007/s00530-012-0278-9)

**Not found in OpenAlex — check by hand — 1:**
- bison2023 — Gasteiger, Boano, Römer, "BISON: Attacking Bluetooth's broadcast isochronous streams", EWSN 2023. Not indexed under that title; confirm against the EWSN 2023 proceedings.

**Not checked this way (standards, patents, vendor documentation, blog posts, talks) — 22:**
- IETF RFCs: rfc5631, rfc7272, rfc5869
- Patents: arora2015, zhang2006, trip2018
- Systems papers not looked up this round: shacham2007 (ACM TOMM 2007), chubby2006 (OSDI 2006)
- Vendor documentation and blogs: applesw, samsungsw, googlesw, android17, continueon, fastpair, nearbydocs, nearbydiscover, androidaudiomanager, androidaudiotrack, spotify2026, spotifysdk, baton2014 (news article)
- Talk (not peer reviewed): quickshell2024 (DEF CON 32)

Web sources carry an "Accessed: Nov. 16, 2026" date in segue.tex; re-check them before submission because vendor pages change.

## IEEE Xplore search (2 Dec 2026)
IEEE Xplore was searched through a web search restricted to ieeexplore.ieee.org (the site and its API are not reachable directly from the build environment).
- Query: "Bluetooth multipoint audio handoff session migration between devices"
- Finding: no relevant IEEE Xplore paper on playback handoff across phones with multipoint earbuds was returned (only unrelated conference programme pages). Two of segue.tex's existing references are IEEE publications (bias2020, IEEE S&P; faragher2015, IEEE JSAC). Repeat the search with other wording (e.g. "audio session transfer", "media continuity Android") before submission.

## Google Scholar and ACM Digital Library search (2 Dec 2026)
- Query: [Google Scholar, since 2018] audio playback handoff between smartphones bluetooth multipoint earbuds — no relevant academic paper on playback handoff across phones with multipoint earbuds (results were general Bluetooth/D2D surveys).
- Query: [ACM DL] cross-device media playback handoff audio session migration smartphones — one related systems paper, confirmed in OpenAlex:
  - J. Oh et al., "Migration of Web Applications with Seamless Execution", ACM VEE 2015. https://doi.org/10.1145/2731186.2731197 — saves and resumes a running web app's state on another device; consider adding next to Flux and Deep Shot in the session-migration row.
- Conclusion: the searches support the paper's claim that third-party playback handoff under faults on multipoint earbuds is not covered in academic literature; re-run before submission.

## 2021+ reference rule (9 Dec 2026)
Keshav's rule: cite work from 2021 or later; an older entry stays only as the original source of an algorithm, technology or standard, or as named closest prior art. Audit of `segue_refs.tex` (identical list in `segue.tex`): 42 entries, 20 from 2021 or undated web/vendor sources, 22 older. All 22 older entries are kept, no paper text changed:
- Algorithms and standards (original sources): gray1989 (leases), chubby2006, raft2014, vaudenay2005 (short authenticated strings), sigma2003, rfc5869 (HKDF), rfc5631 and shacham2007 (SIP session mobility), rfc7272 and montagud2012 (inter-destination media sync).
- Base paper and named prior art in the comparison tables: antonioli2019 (base paper B), martin2019, heinze2020, flux2015, baton2014, deepshot2011, brudy2019, faragher2015.
- Out-of-scope Bluetooth attacks named by name: bias2020, blurtooth2020.
- Patents (prior art by priority date): zhang2006, arora2015, trip2018.
- A 2021 BLE proximity paper (Su et al., IEEE Access 2021) was considered beside faragher2015 and not added: only its metadata was checked, so the table row could not state what it shows.

## Still to do before submission
- [ ] Confirm bison2023 by hand.
- [ ] Look up shacham2007 and chubby2006 the same way.
- [ ] Re-open every vendor/documentation link and update access dates.
