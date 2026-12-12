package com.segue.sim

import java.util.ArrayDeque

/**
 * Finite-state abstraction of a two-device SAFE_PAUSE transfer.
 *
 * A message is delivered only when its corresponding transition is taken; leaving it untaken
 * represents arbitrary delay or loss. Process crashes preserve the external players' states.
 * The abstraction collapses player completion into an atomic callback and omits numeric timers.
 *
 * This is an executable model check of the central safe-pause ordering, not a model of all R1-R7,
 * the Nearby transport, cryptography, simultaneous user claims, or Android lifecycle details.
 */
internal object SafePauseModelCheck {
    private enum class Decision { OPEN, COMMITTED, ABORTED }

    private data class State(
        val sourcePlaying: Boolean = true,
        val targetPlaying: Boolean = false,
        val ready: Boolean = false,
        val transferSent: Boolean = false,
        val transferDelivered: Boolean = false,
        val targetStarted: Boolean = false,
        val targetStopped: Boolean = false,
        val playingReportDelivered: Boolean = false,
        val recoveryQuerySent: Boolean = false,
        val recoveryQueryDelivered: Boolean = false,
        val abortRequestDelivered: Boolean = false,
        val abortedAckDelivered: Boolean = false,
        val commitDelivered: Boolean = false,
        val sourceAlive: Boolean = true,
        val targetAlive: Boolean = true,
        val decision: Decision = Decision.OPEN
    )

    data class Result(
        val exploredStates: Int,
        val noDualPlayback: Boolean,
        val sawOrphanedTargetWhileSourcePaused: Boolean,
        val sawSafeAbortCompletion: Boolean,
        val sawLateCommitAfterTargetStop: Boolean
    )

    fun explore(maxStates: Int = 250_000): Result {
        val initial = State()
        val seen = HashSet<State>()
        val queue = ArrayDeque<State>()
        seen.add(initial)
        queue.addLast(initial)

        var sawOrphan = false
        var sawAbort = false
        var sawLateCommit = false

        while (queue.isNotEmpty()) {
            val state = queue.removeFirst()

            check(!(state.sourcePlaying && state.targetPlaying)) {
                "dual playback in abstract state: $state"
            }
            check(state.decision != Decision.COMMITTED || !state.sourcePlaying) {
                "source resumed after an irreversible commit: $state"
            }
            check(state.decision != Decision.ABORTED || !state.targetPlaying) {
                "target played after the source's irreversible abort: $state"
            }

            if (state.targetPlaying && !state.targetAlive && !state.sourcePlaying) sawOrphan = true
            if (state.decision == Decision.ABORTED && state.sourcePlaying && !state.targetPlaying) sawAbort = true

            for ((next, lateCommit) in successors(state)) {
                if (lateCommit) sawLateCommit = true
                if (seen.add(next)) {
                    check(seen.size <= maxStates) {
                        "state-space limit $maxStates exceeded; increase only with a documented reason"
                    }
                    queue.addLast(next)
                }
            }
        }

        return Result(
            exploredStates = seen.size,
            noDualPlayback = true,
            sawOrphanedTargetWhileSourcePaused = sawOrphan,
            sawSafeAbortCompletion = sawAbort,
            sawLateCommitAfterTargetStop = sawLateCommit
        )
    }

    private fun successors(s: State): List<Pair<State, Boolean>> = buildList {
        // Target readiness and the source's confirmed pause happen before transfer.
        if (s.targetAlive && !s.ready && !s.targetStopped) add(s.copy(ready = true) to false)
        if (s.sourceAlive && s.sourcePlaying && s.ready && s.decision == Decision.OPEN && !s.transferSent) {
            add(s.copy(sourcePlaying = false, transferSent = true) to false)
        }

        // Delaying this transition models a lost or delayed STATE_TRANSFER.
        if (s.targetAlive && s.transferSent && !s.transferDelivered && !s.targetStopped) {
            add(s.copy(transferDelivered = true) to false)
        }

        if (s.targetAlive && s.transferDelivered && !s.targetStarted && !s.targetStopped &&
            s.decision != Decision.ABORTED
        ) {
            add(s.copy(targetPlaying = true, targetStarted = true) to false)
        }

        // A target that did not start, or whose provisional window ended, stops before querying A.
        if (s.targetAlive && s.ready && !s.targetStarted && !s.targetStopped) {
            add(s.copy(targetStopped = true, recoveryQuerySent = true) to false)
        }
        if (s.targetAlive && s.targetPlaying && !s.commitDelivered) {
            add(s.copy(targetPlaying = false, targetStopped = true, recoveryQuerySent = true) to false)
        }

        // TARGET_PLAYING can be lost; a later RECOVERY_QUERY carries the same "started" fact.
        if (s.targetAlive && s.targetStarted && s.sourceAlive &&
            !s.playingReportDelivered && s.decision == Decision.OPEN
        ) {
            add(s.copy(playingReportDelivered = true, decision = Decision.COMMITTED) to false)
        }
        if (s.targetAlive && s.targetStopped && s.recoveryQuerySent &&
            !s.recoveryQueryDelivered && s.sourceAlive
        ) {
            add(s.copy(recoveryQueryDelivered = true) to false)
        }
        if (s.sourceAlive && s.recoveryQueryDelivered && s.decision == Decision.OPEN) {
            if (s.targetStarted) {
                add(s.copy(decision = Decision.COMMITTED) to false)
            } else {
                add(s.copy(decision = Decision.ABORTED) to false)
            }
        }

        // The source's abort is not complete until the stopped target acknowledges it.
        if (s.targetAlive && s.targetStopped && s.decision == Decision.ABORTED &&
            !s.abortRequestDelivered
        ) {
            add(s.copy(abortRequestDelivered = true) to false)
        }
        if (s.sourceAlive && s.targetAlive && s.abortRequestDelivered &&
            s.targetStopped && !s.abortedAckDelivered
        ) {
            add(s.copy(abortedAckDelivered = true) to false)
        }
        if (s.sourceAlive && s.decision == Decision.ABORTED && s.abortedAckDelivered &&
            !s.sourcePlaying && !s.targetPlaying
        ) {
            add(s.copy(sourcePlaying = true) to false)
        }

        // A final commit may arrive after B has stopped; only B resumes because A never does.
        if (s.targetAlive && s.targetStarted && s.decision == Decision.COMMITTED &&
            !s.commitDelivered
        ) {
            add(
                s.copy(targetPlaying = true, targetStopped = false, commitDelivered = true) to s.targetStopped
            )
        }

        // Coordinator crashes do not stop either external player; restart preserves protocol state.
        if (s.sourceAlive) add(s.copy(sourceAlive = false) to false)
        if (!s.sourceAlive) add(s.copy(sourceAlive = true) to false)
        if (s.targetAlive) add(s.copy(targetAlive = false) to false)
        if (!s.targetAlive) add(s.copy(targetAlive = true) to false)
    }
}
