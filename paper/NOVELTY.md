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
**Claim.** Segue is the first coordinator that guarantees **at most one phone plays to shared multipoint earbuds** while running as an ordinary app on **unmodified Android, across different Google accounts and vendors**. It controls neither the music app nor the headset, and the guarantee holds under message loss, delay and duplication **without assuming the phones' clocks agree**.

The contribution is a **stated safety property, a lease protocol adapted to this setting, an argument that it holds, and fault-injection evidence**, plus the app-level fixes to the two base papers' gaps (authenticated enrolment, session binding, rotating identifiers, route evidence instead of signal strength).

**Why this is more than integration:** the vendor features don't state or guarantee any safety property under failures, and they require one account and one ecosystem. Segue's property and its failure model are the paper.

## Must address before claiming
- Turn the informal safety argument into a precise statement. Use a model check (e.g. TLA+ or a small exhaustive simulator) if possible, so reviewers don't dismiss it as "just leases".
- State the known limit plainly: Segue can't tell Spotify audio apart from other apps.
- The device campaign is still blocked on Keshav. All result tables stay as TBM placeholders until then.

## Searches (4 Dec 2026)
- **OpenAlex:** Bluetooth multipoint audio handoff smartphones (nothing relevant).
- **Web:** exclusive playback across phones with multipoint earbuds (only vendor features and news).

## Kill criterion
If a paper or a shipped feature already guarantees single-player safety across accounts on unmodified phones under loss and clock skew, Segue narrows to the security fixes plus the measured campaign.
