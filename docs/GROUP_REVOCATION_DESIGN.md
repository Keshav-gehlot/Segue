# Group-wide membership revocation: protocol design gate

## Current behaviour

The current `unpair(peerId)` operation removes a peer from the local phone's roster and persists
that local change. It does not notify every other enrolled phone, rotate the group discovery key,
or reconcile phones that were offline. The UI says this explicitly. The old device may remain
trusted by another phone that has not removed it.

## Security objective

After a revocation is committed, no non-revoked device may accept the removed identity or accept
messages authenticated under the previous group epoch. A device that has not learned the committed
epoch must be fenced from normal group operation until it catches up. Availability is secondary
to a consistent membership decision.

## Proposed protocol shape

1. **Canonical manifest.** Define a versioned manifest containing the group identifier, base epoch,
   next epoch, prior-manifest hash, sorted member IDs and pinned public keys, labels, and the new
   random 256-bit group discovery key. Sign the canonical encoding with the proposing member's
   long-term identity key. The proposer must be in the currently committed roster.
2. **Prepare over current authenticated links.** Deliver the manifest individually over each
   member's existing SecureChannel. A recipient verifies the proposer signature, prior epoch/hash,
   monotonic next epoch, roster uniqueness, its own inclusion, and the exclusion of the removed
   member. It fsyncs a pending manifest and enters a fenced state before acknowledging PREPARED.
   The new group key must never be broadcast in cleartext.
3. **All-member barrier.** The proposer may commit only after every non-revoked device in the
   current roster has acknowledged the identical manifest hash. If any member is offline or the
   barrier times out, no commit is issued. A timeout is not a reason to silently forget that
   a peer may have persisted PREPARED.
4. **Durable commit certificate.** The proposer signs a commit record that binds the manifest hash,
   base epoch and next epoch. Prepared members persist and verify this record before switching their
   roster/key and restarting discovery. They acknowledge the committed epoch. Retries must be
   idempotent and a device that has staged PREPARED but not received COMMIT remains fenced.
5. **Recovery.** A process restart reads the durable state (committed, prepared or commit-pending)
   before advertising. A prepared-but-uncommitted phone must not resume normal old-epoch
   communications; it needs an authenticated COMMIT or ABORT resolution. A phone that was offline
   before PREPARE must use an explicit recovery path and receive a signed chain of manifests. It may
   rejoin only if it is present in the latest roster. A revoked identity can authenticate its own
   identity for diagnostics, but receives no new group key.
6. **Downgrade protection.** A lower epoch, different manifest hash for the same epoch, unknown
   signer, missing prior-manifest link, duplicated member ID or reuse of a retired group key is
   rejected. The highest committed epoch/hash must survive reboot and app data restore.

## Decisions that must be made before implementation

- **Revocation authority.** The existing group has no owner/admin role. The current-member signature
  policy would let any enrolled device propose a revocation. The product must decide whether this
  is acceptable or whether a separately enrolled admin role is required.
- **Offline members.** A safe implementation cannot tell an offline phone that it has been revoked.
  The design therefore fences prepared devices and requires explicit authenticated catch-up for
  offline members. The UX must make clear that an offline member cannot be guaranteed revoked
  until the remaining group commits a new epoch and the member's stale trust state is fenced by
  the other devices.
- **Discovery recovery.** Rotating the group key changes per-device rotating advertisements.
  The recovery channel must not reintroduce a long-lived trackable device identifier. A QR-assisted
  or short-lived invite may be preferable to a permanent stable advertisement.
- **Crash consistency.** Tests must kill the proposer and each recipient after every durable write,
  after every outbound commit, and before each acknowledgment. Restart must either complete the
  same manifest or remain fenced; it must never roll back to accepting the removed identity.
- **Model checking.** The prepare/commit/fence/recovery state machine needs an explicit-state or
  Tamarin model with message loss, duplication, delayed commit delivery, process crashes and
  offline-member re-entry before the code is implemented.

## Why this is not implemented as a one-phone key rotation

Replacing the local `group.key` and filtering `members` only on the requesting phone does not
revoke the identity on the other phones. A partially delivered key rotation can split the group
across epochs, and a prepared phone that later restarts can re-advertise an old roster unless its
state is journalled and fenced. The implementation is therefore intentionally still marked open
in `AUTOPILOT.md`; this document is a protocol design gate, not a claim that group revocation
already works.
