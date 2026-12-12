# Legal notes for the paper

**Not legal advice.** These are research notes initially drafted with Claude (Anthropic) on 3 Dec 2026 and updated with ChatGPT (OpenAI) on 12 Dec 2026 from the sources listed in §4. They identify legal issues to confirm; they are not a legal opinion. SRMIST's legal cell, the guide or qualified counsel must verify every conclusion before any experiment or deployment that depends on it.

## 1. Rules that apply to every project

### 1.1 Information Technology Act, 2000: sections 43, 66 and 72A (read directly)
- **Section 43** makes a person liable to pay compensation if, **"without permission of the owner or any other person who is in charge of"** a computer, system or network, they (a) access it, (b) download, copy or extract data from it, (c) introduce a contaminant or virus, (d) damage it, (e) disrupt it, or (f) deny access to it, among other acts.
- **Section 66:** doing any section 43 act **"dishonestly or fraudulently"** is an offence, punishable by up to three years' imprisonment, a fine of up to ₹5 lakh, or both.
- **Section 72A:** a person who, **while providing services under a lawful contract**, obtains personal information and discloses it without consent, intending or knowing it is likely to cause wrongful loss or gain, is liable to a penalty of up to ₹25 lakh. The current text says "penalty", not imprisonment.
- **What this means here (`reasoning`):** every test must run on systems we own, or for which the owner gave written permission. Keep that permission with the experiment log. The permission is what keeps an experiment outside section 43.

### 1.2 Digital Personal Data Protection Act, 2023 and DPDP Rules, 2025

- **Official Act commencement schedule (read from Gazette G.S.R. 843(E), 13 Nov 2025):**
  - The definitions and institutional/administrative provisions listed in paragraph (a) commenced on 13 November 2025.
  - Section 6(9) and section 27(1)(d) commenced one year after Gazette publication, on **13 November 2026**.
  - Sections 3–17 (including the research exemption in section 17(2)(b)), the remaining listed provisions and section 44(2) commence eighteen months after Gazette publication, on **13 May 2027**.
  - The Gazette text is available from the official eGazette: https://egazette.gov.in/WriteReadData/2025/267647.pdf (G.S.R. 843(E)).
- **Official Rules commencement schedule (read from Gazette G.S.R. 846(E), 13 Nov 2025):**
  - Rules 1, 2 and 17–21 commenced on publication.
  - Rule 4 commenced one year later, **13 November 2026**.
  - Rules 3, 5–16, 22 and 23 commence eighteen months after publication, **13 May 2027**.
  - Official Gazette PDF: https://egazette.gov.in/WriteReadData/2025/267650.pdf (G.S.R. 846(E)); MeitY-hosted copy: https://www.meity.gov.in/static/uploads/2025/11/53450e6e5dc0bfa85ebd78686cadad39.pdf.
- **Corrigendum:** G.S.R. 892(E), 10 December 2025, corrected the commencement wording to count from publication in the Official Gazette. It did not move the dates above. The corrected Rules should be read with that corrigendum.
- **Subsequent change:** S.O. 5458(E), published in the Gazette on 6 October 2026, amended wording in sections 9(1) and 10(2)(c)(ii); secondary summaries report that it did not change the phased commencement dates. The amended Act text must be checked before relying on either section. Source pointer: https://www.tcsa.in/learn/dpdp-act-and-rules-official-text.
- **Status on 12 December 2026:** Rule 4 and sections 6(9) / 27(1)(d) are now in force. The main data-processing provisions in sections 3–17, including section 17(2)(b), and Rules 3 and 5–16 are **not yet in force**; their scheduled date is 13 May 2027.
- **Section 44(2)** omits IT Act section 43A on the same 18-month schedule, 13 May 2027. Until that date, section 43A and the SPDI Rules 2011 may remain relevant to a body corporate handling sensitive personal data. **The SPDI Rules were not read for these notes.**
- **Research exemption (section 17(2)(b), not yet commenced as of 12 Dec 2026):** once in force, the Act will not apply to processing necessary for research, archiving or statistical purposes if personal data is not used to take a decision specific to a Data Principal and processing follows prescribed standards. This is a conditional exemption, not a blanket exemption for anything labelled research.
- **Rule 16 and the Second Schedule (also scheduled for 13 May 2027):** the described standards include lawful processing, use only for the research purpose, data minimisation, reasonable efforts at accuracy, retention only as needed, reasonable security safeguards and accountability. Rule 16 is not yet in force on the date of these notes.
- **What this means here (reasoning, not legal advice):** Segue should be designed now around data minimisation, pseudonymisation, access control, retention limits and secure storage. Do not claim that section 17(2)(b) is an available exemption today. Do not rely on it after 13 May 2027 without checking the enacted text, Rule 16 / Second Schedule conditions and institutional interpretation. A lawyer or SRMIST legal cell must confirm which rules apply to the actual study and app deployment.
- **Ethics approval comes in addition to the law, not instead of it.** IEEE policy and SRMIST may require ethics committee approval and consent for studies with people regardless of whether a statutory research exemption is available.

### 1.3 SRMIST ethics committee (read directly from srmist.edu.in)
- B.Tech projects go to the **SRM MCH&RC Institute Ethics Sub-Committee (Human Studies)** using **Form A**.
- **Submission:** 10 copies of the proforma and consent forms, each in 2 parts, in **English and Tamil**, sent to the **Member Secretary, Ethics (Human) Committee, Dept of Pharmacology, SRM MCH&RC**.
- **Prerequisite:** Form A asks for the **date of approval by the SRM Scientific Committee**, which has to come first.
- **Search limit:** the search found no separate ethics committee for the College of Engineering and Technology. Ask your guide whether one exists.

## 2. Segue
- **Personal data:** Bluetooth MAC addresses, device names, Google account identifiers and Spotify listening activity are personal data of whoever owns the phone.
- **Under DPDP (`reasoning`):** the device campaign meets section 17(2)(b) and the Second Schedule if it:
  - logs only what the analysis needs;
  - pseudonymises identifiers when the log is created;
  - keeps raw logs encrypted and off GitHub;
  - deletes them after the paper;
  - never uses them to decide anything about a participant.
- **Simplest path:** run the campaign only on devices and accounts owned by Keshav. Then nobody else's data is involved and no ethics committee review is needed (confirm with the guide).
- **If volunteers take part:** use the ethics application in `docs/ethics/` and do not start before approval.
- **Spotify:** use Spotify's Developer Terms for the test account. **Those terms have not been read for these notes.**

## 3. What Keshav must still confirm (only a person can)
1. Ask SRMIST's legal cell or your guide to confirm §1–§2. Get the answer in writing and keep it with the paper's ethics records.
2. Ask your guide whether studies by CET students use the SRM MCH&RC ethics sub-committee or a separate committee.
3. Re-check the official Gazette for any further amendment before starting the device campaign or submitting the paper; the principal provisions are currently scheduled to commence on 13 May 2027.

## 4. Sources (3 Dec 2026)
| Source | Access | Notes |
|---|---|---|
| AWS Penetration Testing policy, aws.amazon.com/security/penetration-testing/ | read-directly | page updated 17 Nov 2026 |
| Microsoft Security Testing Rules of Engagement, microsoft.com/en-us/msrc/pentest-rules-of-engagement | read-directly | |
| IT Act 2000 ss. 43, 66, 72A: indiacode.ecourtsindia.com (republishes India Code; text as on 2 Dec 2026) | read-directly (secondary) | official indiacode.nic.in PDF blocked from this container |
| DPDP Act commencement G.S.R. 843(E), 13 Nov 2025: https://egazette.gov.in/WriteReadData/2025/267647.pdf | Gazette source, text verified from official search excerpt | staggered commencement dates recorded above |
| DPDP Rules G.S.R. 846(E), 13 Nov 2025: https://egazette.gov.in/WriteReadData/2025/267650.pdf and MeitY copy | Gazette source, text verified from official search excerpt | Rule 1 phased commencement |
| Rules corrigendum G.S.R. 892(E), 10 Dec 2025: https://egazette.gov.in/WriteReadData/2025/268455.pdf | official Gazette URL identified; contents not fully reviewed in this pass | no commencement-date change indicated |
| S.O. 5458(E), Gazette dated 6 Oct 2026 | secondary gazette summary at tcsa.in | section 9/10 wording; re-check current official consolidated Act |
| DPDP Rules Second Schedule | not independently read directly from official Gazette for these notes | standards summarised; legal cell should verify |
| SRMIST IEC page, Form A, consent template (srmist.edu.in, webstor.srmist.edu.in) | read-directly | |
| **Not read:** SPDI Rules 2011, DPDP s. 7, Spotify Developer Terms, WhatsApp Terms of Service, the dataset licence (NTP) | — | |
