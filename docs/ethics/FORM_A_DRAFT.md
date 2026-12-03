# Form A draft: Segue

*Draft. Copy onto the official SRMIST Form A after checking every field. Fields marked `[Keshav: …]` need your input.*

| Field | Proposed entry |
|---|---|
| 1. Title of the project | Measuring playback handoff between Android phones sharing multipoint Bluetooth earbuds (Segue) |
| 2. Investigator (name, department, course) | [Keshav: full name, department, B.Tech programme and year, register number] |
| 3. Guide / co-guide / co-investigators (designation, department) | [Keshav: guide's name and designation] |
| 4. Date of approval by SRM Scientific Committee | [Keshav: obtain first] |
| 5. Sources of funding | [Keshav: none / department / other]. No commercial sponsor; no conflict of interest [confirm]. |
| 6. Primary and secondary objectives | Primary: measure how often, and for how long, two phones play audio at the same time or neither plays, when Segue hands playback between them on real devices. Secondary: measure handoff latency and the effect of device model and Android version. |
| 7. Background and justification | Multipoint earbuds connect to two phones at once, but nothing coordinates which phone plays. Segue is an Android app (written by the investigator) that coordinates playback across the user's own phones. Simulation results exist; the paper needs measurements on real devices, which vary by model and Android version. Using volunteers' phones gives the device diversity a single person's devices cannot. |
| 8. Study hypothesis / research question | On unmodified Android phones, Segue keeps at most one phone playing in at least [Keshav: pre-registered threshold from the analysis plan] of handoffs; the remaining overlaps are explained by the fault classes defined in the paper. |
| 9a. Study design | Prospective engineering measurement study. Each participant installs Segue on two of their own Android phones, pairs them with multipoint earbuds (their own or lent by the investigator), and runs the app's built-in automated test campaign while the investigator is present. No questionnaire or interview. |
| 9b. Sample size with justification | [Keshav: number of participants and phones from the pre-registered analysis plan.] The unit of analysis is the handoff trial, not the person: each session gives [Keshav: N] trials per phone pair. Participants are added only until the planned device/Android-version diversity is reached. |
| 9c. Number of groups | One group. |
| 9d. Inclusion criteria | Adults (18+) who own two Android phones running Android [Keshav: minimum version] or later and are willing to install a test app for the session. |
| 9e. Exclusion criteria | Under 18; phones used for work that forbid sideloaded apps; anyone in a dependent relationship with the investigator or guide (for example, students they teach or assess). |
| 9f. Intervention | Installing and running the Segue app in test mode for one session of about [Keshav: duration] minutes. |
| 9g. Control | None. A within-device comparison against the documented fault model and the simulator. |
| 9h. Dosages of drug | Not applicable (no drug or medical procedure). |
| 9i. Investigations / procedures | The app logs handoff events (timestamps, which phone played, the outcome code), the phone model, the Android version and the Segue version. It does NOT log contacts, messages, location or listening history. The participant exports the log ZIP and gives it to the investigator. The app is then uninstalled. |
| 9j. Randomisation | Not applicable (fixed test presets in a fixed order). |
| 9k. Allocation concealment | Not applicable. |
| 9l. Blinding | Not applicable. |
| 9m. Brief procedure | Consent → install Segue on both phones → pair the earbuds → run the 'Everything' test preset → export the log → uninstall. The investigator is present throughout to help and to stop if the participant wishes. |
| 10. Setting of recruitment | Adult volunteers from SRMIST (students/staff) who respond to a notice; no one in a dependent relationship with the investigator or guide is approached directly; [Keshav: confirm]. |
| 11. Period of recruitment | [Keshav: e.g. 4 weeks starting after approval] |
| 12. Potential risks | Minimal. Brief audio interruptions and some battery use during the session; the app requests Bluetooth and media permissions only for the session. Privacy risk: Bluetooth addresses and device names in logs, reduced by pseudonymising them at export and keeping raw logs encrypted and off public repositories. |
| 13. Expected benefits to the participant | No direct benefit. Participants contribute to research on Bluetooth audio reliability. |
| 14. Exemption from informed consent? | No. Written informed consent from every participant. |
| 15. Consent forms Part 1 and 2 in English and Tamil enclosed? | English drafts enclosed; Tamil translation [Keshav: by a fluent Tamil speaker]. |
| 16. Children's assent | Not applicable: participants under 18 are excluded. |
| 17. Case report (data collection) form enclosed? | Yes: DATA_COLLECTION_FORM.md. |

## Data protection (attach as an annex)
- **Collected:** handoff event logs, phone model, Android version, Segue version, and a participant code. Bluetooth addresses and device names are replaced by a random per-session code at export.
- **Storage:** an encrypted drive held by the investigator; never committed to GitHub. Only aggregate, pseudonymised results are published.
- **Retention:** raw logs are deleted [Keshav: e.g. 12 months after publication]; the anonymised aggregate data may be shared with the paper.
- **Law:** designed to meet the DPDP Act s.17(2)(b) research exemption and the Second Schedule standards (lawful, purpose-limited, minimal, accurate, time-limited, secured, accountable). No decision is taken about any participant. See paper/LEGAL_NOTES.md.
