# Automatic handoff and Spotify continuity

## Behaviour

Segue can automatically move a playing session when Android reports that the current phone has
lost its media route to the Bluetooth earbuds.

1. The engine observes a transition from a ready media route to no usable media route.
2. It waits for the configurable debounce (\`EngineConfig.routeLossDebounceMs\`, default 350 ms)
   to avoid reacting to short route flaps.
3. It selects a connected, authenticated peer whose last STATUS report is fresh (within two ping
   intervals plus one second), whose media route is ready, and which is not already playing.
4. It starts the ordinary SG2 handoff transaction. The source must pause and transfer the snapshot;
   the target re-checks its current route before accepting and starting.
5. The source commits only after the target reports playback. With the production SAFE_PAUSE
   policy, uncertain rollback prefers silence over resuming a source that might overlap.

This is not a blind takeover. A stale peer report can lead to a rejected PREPARE, but it does not
authorize the target to start independently. Set \`autoHandoffOnRouteLoss=false\` to disable the
feature; set \`routeLossDebounceMs\` to tune its route-flap filter.

## Spotify: same Connect session vs. separate accounts

When both phones are signed into the **same Spotify account**, Spotify Connect exposes one active
session. The target switches that same session to itself; the queue and currently playing track
remain the Spotify session, rather than Segue re-creating the track. This is the intended
same-instance continuity path.

When phones use **different Spotify accounts**, the source's snapshot contains the track URI and
position. The target starts that URI and seeks to the position. This restores the current track
position, not the source account's queue, playback context, or private session. DRM, region,
catalogue, subscription or availability restrictions may prevent the track from starting.

Segue still relies on Spotify App Remote and Spotify's own Connect transfer. It cannot take over
an audio stream directly, and Spotify may reject a command or report that the target did not
become audible. Automatic handoff is limited to the player adapter currently active in Segue.

## Why link loss alone does not trigger takeover

A Nearby connection disappearing is ambiguous: the source may have gone out of radio range, the
transport may be partitioned, Android may have suspended discovery, or the process may be restarting.
The remaining phone cannot prove that the source has stopped producing audio. Starting from a stale
STATUS snapshot on link loss could create dual playback. Therefore an ordinary loss of the
phone-to-phone link does not itself authorize an automatic target start. Route-loss automation
requires the authenticated peer link to remain available long enough to complete the normal
transaction.

If the earbuds' firmware changes its multipoint source without Android reporting a media-route
change, the trigger may not fire. Conversely, a route transition may be transient and is filtered
by the debounce and target's live route check. These behaviours must be measured on the actual
phones, Android versions and Buds Air 8 firmware before making device-level reliability claims.

## Controls and progress

In Spotify mode, the Listen screen shows previous/next track controls when the local phone is the
connected owner and the coordinator is idle. The elapsed time and track duration are shown with a
progress indicator. The time refresh runs locally in the UI; it does not broadcast a protocol
STATUS message every second.

\`Previous\` follows Spotify's player semantics (restart the current track when appropriate, or
go to the previous track); \`Next\` requests the next track. These buttons control Spotify's active
Connect session, so they are only exposed on the phone currently owning Segue playback.

## Verification

The engine test model exercises route-loss handoff with two phones and asserts that the receiving
phone takes over without a manual action and that their simulated audio intervals do not overlap.
A Spotify Connect model test checks same-account continuity: URI remains the same, the target
does not create a new \`play(uri)\` operation, and source/target intervals do not overlap.

These are deterministic software-model checks, not real device, Bluetooth-range, acoustic or
Spotify-service measurements. Follow \`TESTING.md\` for the physical campaign.
