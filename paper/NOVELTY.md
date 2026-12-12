# Segue – novelty position (12 Dec 2026)

Status: **candidate claim, not a proven novelty.** A search can show that something *was* done; it cannot establish that nothing was. The claim still needs a systematic literature search and independent adversarial review before submission. This is a targeted scoping audit, not a systematic review.

## Not novel (cite, don't claim)
- **Vendor audio switching inside one ecosystem and account:** Apple automatic switching, Samsung auto-switch, Google Fast Pair switching for devices on the same Google account, Android 16 *Audio Share* / Auracast, and Android 17 *Continue On*.
- **Session migration with control of the stream or a modified OS:** SIP session mobility, Flux, Deep Shot.
- **Lease-based exclusive ownership:** Gray & Cheriton (1989). This is a building block, not the contribution.

## Candidate novelty: at-most-one-player safety without vendor, account or clock agreement
**Candidate claim.** Segue is an application-level coordinator designed to ensure **at most one phone is authorised to play to shared multipoint earbuds** while running as an ordinary app on unmodified Android across vendors and accounts. It does not control the music app or headset. Its safety argument is intended to tolerate message loss, delay and duplication without assuming synchronised phone clocks.

The candidate contribution is the stated safety property, a lease protocol adapted to this setting, an argument for the property, and fault-injection evidence, together with application-layer security mechanisms (authenticated enrolment, session binding, rotating identifiers and route evidence rather than signal strength).

**Qualification:** the current paper's finite-state check is only a two-device SAFE_PAUSE abstraction. Full R1–R7 model checking, cryptographic protocol verification, and implementation correspondence remain open. The simulated results are not a proof or a device evaluation. Segue cannot distinguish Spotify audio from other app audio.

## Closest-work audit: 2025 Bluetooth audio aggregation paper
Reviewed the full four-page paper:
- Khotunov, Vladyslav; Kulyk, Oleg; Burmistrov, Serhii, “Real-Time Audio Stream Aggregation in Bluetooth Personal Networks,” *24th International Scientific Conference: Information Technologies and Management*, Riga, 24–25 April 2025, pp. 181–184. DOI: [10.30525/978-9934-26-597-6-25](https://doi.org/10.30525/978-9934-26-597-6-25). Full proceedings PDF: https://ismaitm.lv/wp-content/uploads/2025/08/ISMA-University-of-Applied-Sciences_ITM_theses_2025.pdf (paper begins at printed p. 181).
- **Problem and architecture:** constructs a Bluetooth scatternet with an intermediary ESP32-LyraT/FreeRTOS aggregator. Multiple source streams are buffered, timestamp-aligned, mixed as PCM, and forwarded as one output stream to a receiver.
- **Reported evaluation:** Wokwi simulation and a physical setup are described; the paper reports timestamp alignment jitter within ±5 ms, sub-100 mW active power in one passage and below 85 mA in another, plus multipoint source mixing use cases. These are the paper's reported figures, not independently reproduced here.
- **Difference from Segue:** aggregation combines concurrent streams into one mixed stream using a purpose-built intermediary node. Segue coordinates exclusive ownership / handoff of a playback session between ordinary Android phones that each remain independent Bluetooth sources; it does not mix audio, create a scatternet, or interpose an ESP32 audio aggregator.
- **Novelty impact:** this paper does **not meet the current kill criterion** for prior work that guarantees single-player safety across independent phones under message faults and clock skew. It is adjacent Bluetooth multi-source audio work and must be cited/discussed to distinguish stream aggregation from source handoff. Its security section explicitly leaves AES and secure pairing as future evaluation, so it does not displace Segue's security-layer candidate contribution either.
- **Limit:** this distinction is based on the full conference paper, not an exhaustive search for other related systems. The proceedings' reported test results have not been independently validated.

## Searches and audit coverage
- **4 Dec 2026:** targeted OpenAlex and web searches for Bluetooth multipoint audio handoff between smartphones and exclusive playback ownership.
- **12 Dec 2026:** OpenAlex title-level searches for multipoint Bluetooth earbuds handoff, exclusive playback ownership, cross-device Android media handoff and Bluetooth audio switching. Google Scholar, IEEE Xplore and ACM DL were not searched in that run.
- **12 Dec 2026:** full-text review of the 2025 Khotunov et al. conference paper above. It is adjacent aggregation work, not a demonstrated exclusive handoff coordinator.

No identified source in this limited audit meets the kill criterion. This is not evidence that no such source exists.

## Kill criterion
If a paper or shipped feature already guarantees single-player safety across accounts on unmodified phones under message loss and clock skew, Segue must narrow its claim to the security mechanisms plus whatever device campaign is actually measured.
