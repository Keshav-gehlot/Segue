# Segue – novelty position (4 Dec 2026)

Status: **candidate claim, not a proven novelty.** A search can show that something *was* done; it can never show that nothing was. This claim has to survive full-text reading of the closest work and an adversarial internal review before it goes into the paper. Written 4 Dec 2026 after targeted searches (OpenAlex title search + web); not a systematic review.

## Not novel (cite, don't claim)
- **Vendor audio switching inside one ecosystem and account:**
  - Apple automatic switching, Samsung auto-switch;
  - Google Fast Pair switching for devices on the same Google account;
  - Android 16 *Audio Share* / Auracast (one phone to many earbuds, the reverse direction);
  - Android 17 *Continue On*.
- **Session migration with control of the stream or a modified OS:** SIP session mobility, Flux, Deep Shot.
- **Lease-based exclusive ownership:** Gray & Cheriton 1989. This is the building block, not the contribution.

## Candidate novelty: at-most-one-player safety without vendor, account or clock agreement
**Candidate claim (within the reach of the searches below).** In the sources we searched, we found no other coordinator that guarantees **at most one phone plays to shared multipoint earbuds** while running as an ordinary app on **unmodified Android, across different Google accounts and vendors**. It controls neither the music app nor the headset, and the guarantee holds under message loss, delay and duplication **without assuming the phones' clocks agree**. This is a statement about what the listed searches found, not a priority claim: do not write "first" in the paper unless an independent, systematic search supports it.

The contribution is a **stated safety property, a lease protocol adapted to this setting, an argument that it holds, and fault-injection evidence**, plus the app-level fixes to the two base papers' gaps (authenticated enrolment, session binding, rotating identifiers, route evidence instead of signal strength).

**Why this is more than integration:** the vendor features don't state or guarantee any safety property under failures, and they require one account and one ecosystem. Segue's property and its failure model are the paper.

## Must address before claiming
- Turn the informal safety argument into a precise statement. Use a model check (e.g. TLA+ or a small exhaustive simulator) if possible, so reviewers don't dismiss it as "just leases". *14 Dec 2026:* a bounded explicit-state check of the real coordinator code for two phones now exists (`./gradlew :core:modelCheck`; see the paper's "Bounded model check"). It is bounded and uses abstract time; the argument in the paper is still informal and has not been reviewed by a specialist.
- State the known limit plainly: Segue can't tell Spotify audio apart from other apps.
- The device campaign is still blocked on Keshav. All result tables stay as TBM placeholders until then.

## Searches (4 Dec 2026)
- **OpenAlex:** Bluetooth multipoint audio handoff smartphones (nothing relevant).
- **Web:** exclusive playback across phones with multipoint earbuds (only vendor features and news).

## Searches (12 Dec 2026, research run)
OpenAlex, works published from 1 Jun 2024, 8 results per query; titles read only (no abstracts or full texts):
- "multipoint bluetooth earbuds audio handoff between phones": 1 result, unrelated (Wi-Fi 8).
- "exclusive audio playback ownership multiple devices lease": nothing on the topic (market reports, copyright, cinema).
- "cross-device media session handoff android": nothing on playback handoff; session-hijacking and Android permission papers only.
- "bluetooth audio switching multiple source devices": A2DP/LE Audio surveys and audio-acquisition platforms. One title to skim before submission: "Real-Time Audio Stream Aggregation in Bluetooth Personal Networks" (2025, doi:10.30525/978-9934-26-597-6-25). *Skimmed 14 Dec 2026 (full 4-page open-access text from the DOI's OpenAlex OA link; Khotunov, Kulyk, Burmistrov, Riga conference, Apr 2025):* an ESP32 aggregator node joins a scatternet, receives A2DP audio from several sources at once, mixes the PCM streams and forwards one stream to a headset. It is simultaneous mixing through extra hardware, the opposite of exclusive playback; it states no ownership or safety property and has no handoff protocol. Does not meet the kill criterion; no need to cite.
Google Scholar, IEEE Xplore and ACM DL were not searched in this run. None of these results meets the kill criterion; that says nothing about sources that were not searched.

## Kill criterion
If a paper or a shipped feature already guarantees single-player safety across accounts on unmodified phones under loss and clock skew, Segue narrows to the security fixes plus the measured campaign.
