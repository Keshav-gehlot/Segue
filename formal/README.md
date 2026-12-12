# Symbolic verification of the SG2 handshake

## Run

Use Tamarin Prover 1.12.0 and Maude 3.5.1, then run:

```sh
scripts/verify_handshake.sh
```

The CI workflow `.github/workflows/formal.yml` installs the pinned versions and runs this command on pushes, pull requests and manual workflow dispatches.

## Model-to-code mapping

| Model | Kotlin implementation |
|---|---|
| `Initiator_M1`: identity id, ephemeral P-256 public key and fresh nonce | `Handshake.initiatorStart` |
| `Responder_M2`: responder ephemeral key, nonce, transcript signature | `Handshake.responderRespond` |
| `Initiator_M3`: initiator transcript signature | `Handshake.initiatorFinish` |
| responder verifies M3 before using the session | `Handshake.responderFinish` |
| transcript includes a hash of the connection binding | `Handshake.transcript` |
| ECDH plus nonce/transcript-bound HKDF | `Handshake.deriveChannel` |

The model checks:

The model also constrains each principal to one pinned long-term identity key
(`IdentityKeyUniqueness`), matching the app's enrolment semantics.

- responder authentication and transcript/channel-binding agreement;
- initiator authentication at the responder;
- secrecy of the two directional keys and the session identifier;
- accepted-binding correspondence and initiator nonce uniqueness;
- existence of an honest three-message execution.

## Assumptions and exclusions

The model treats each direct Nearby connection as supplying the two endpoints with one fresh,
link-specific channel-binding token. It does not prove that Nearby generates or protects this
token as assumed. It abstracts HKDF as domain-separated constructors, and does not model AES-GCM
sequence numbers, AndroidKeyStore, SAS UI interaction, pairing/group-key distribution, Android
lifecycle, or the playback coordinator.

A successful Tamarin run is a symbolic result for this model and its assumptions. It is not a
proof that the Kotlin/Android application implements the model, nor a full R1–R7 proof of the
handoff protocol. The bounded two-device SAFE_PAUSE explorer is a separate check of an abstraction
of the playback state machine. Implementation correspondence and a full multi-device lifecycle
model remain open research work.
