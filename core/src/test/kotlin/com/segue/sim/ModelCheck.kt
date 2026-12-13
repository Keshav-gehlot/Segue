package com.segue.sim

import com.segue.core.CoordinatorConfig
import com.segue.core.CoordinatorState
import com.segue.core.Env
import com.segue.core.HandoffCoordinator
import com.segue.core.Msg
import com.segue.core.MsgType
import com.segue.core.Phase
import com.segue.core.PlayerPort
import com.segue.core.Rollback
import com.segue.core.Snapshot
import kotlin.system.exitProcess

/*
 * Bounded explicit-state model check of the coordinator rules R1-R6 for two phones.
 *
 * It drives the real HandoffCoordinator (through exportState/importState), not a re-written model,
 * and explores every interleaving of:
 *   - handoff requests by whichever phone owns and plays (at most `maxTx` transactions in total);
 *   - delivery of any in-flight message, which may be kept for later delivery again (duplication)
 *     or dropped (loss), in any order (reordering); the network is a set of messages;
 *   - any armed timer firing (no durations: under safe-pause any order is allowed; under rollback
 *     only the order the paper's timing condition guarantees, see leaseMayFire);
 *   - STATE_TRANSFER arriving early or after the target's start deadline;
 *   - player commands completing (FIFO per player), a start failing;
 *   - a coordinator crash and its restart from the persisted state, with the player running on.
 * Invariant: the two players never play at the same time.
 * Not covered: R7 and manual claims (user intent), more than two phones, the security layer.
 */

private val SNAP = Snapshot("ref", "c", 0, true)
private const val LATE = 1_000_000L

private data class Player(val playing: Boolean, val queue: List<Boolean>)   // queue: true = play, false = pause

private data class World(
    val cs: List<CoordinatorState>,
    val pl: List<Player>,
    val timers: List<Set<String>>,
    val net: Set<Msg>,
    val down: List<Boolean>,
    val crashesLeft: List<Int>,
    val txLeft: Int,
    val ids: Long,
)

class Check(val name: String, val cfg: CoordinatorConfig, val maxTx: Int, val crashes: List<Int>, val limit: Int = 6_000_000) {
    var states = 0; var violation: List<String>? = null; var maxQueue = 0

    private fun leaseMayFire(w: World, b: Int): Boolean {
        if (cfg.rollback == Rollback.SAFE_PAUSE) return true
        // Rollback timing condition (paper, Section on safety): by the time A's lease expires, B's window
        // timer has fired and any stop it issued has completed. A dead B coordinator gives no such guarantee.
        if (w.down[b]) return true
        return HandoffCoordinator.T_WINDOW !in w.timers[b] && w.pl[b].queue.isEmpty() &&
            w.cs[b].phase !in setOf(Phase.TGT_STARTING, Phase.PROVISIONAL, Phase.TGT_STOPPING)
    }

    /** Runs one event on node n of world w; returns the successor. */
    private fun step(w: World, n: Int, now: Long = 0, restart: Boolean = false, act: (HandoffCoordinator) -> Unit): World {
        val timers = w.timers[n].toMutableSet()
        val net = w.net.toMutableSet()
        var pl = w.pl[n]
        var ids = w.ids
        val env = object : Env {
            override val self = n
            override fun now() = now
            override fun wallNow() = now
            override fun send(msg: Msg) { net.add(msg) }
            override fun setTimer(name: String, delayMs: Long) { timers.add(name) }
            override fun cancelTimer(name: String) { timers.remove(name) }
            override fun player() = object : PlayerPort {
                override fun isPlaying() = pl.playing
                override fun requestPause() { pl = pl.copy(queue = pl.queue + false) }
                override fun requestPlay(snapshot: Snapshot?) { pl = pl.copy(queue = pl.queue + true) }
                override fun snapshot() = SNAP
            }
            override fun routeReady() = true
            override fun randomId(): Long = ++ids
        }
        val c = HandoffCoordinator(env, cfg, 0)
        c.importState(w.cs[n])
        if (restart) timers.clear()
        act(c)
        if (pl.queue.size > maxQueue) maxQueue = pl.queue.size
        // ponytail: staleRejected is a statistic; it would make the state space infinite.
        return w.copy(cs = w.cs.set(n, c.exportState().copy(staleRejected = 0)), pl = w.pl.set(n, pl), timers = w.timers.set(n, timers),
            net = net, ids = ids)
    }

    private fun successors(w: World): List<Pair<() -> String, World>> {
        val out = ArrayList<Pair<() -> String, World>>()
        for (n in 0..1) {
            val up = !w.down[n]
            if (up && w.txLeft > 0 && w.cs[n].phase == Phase.IDLE) {
                val s = step(w, n) { it.requestHandoff(1 - n) }
                if (s.cs[n] != w.cs[n]) out += { "$n requests handoff" } to s.copy(txLeft = w.txLeft - 1)
            }
            if (up) for (t in w.timers[n]) {
                if (t == HandoffCoordinator.T_LEASE && w.cs[n].phase == Phase.TRANSFERRING && !leaseMayFire(w, 1 - n)) continue
                out += { "$n timer $t" } to step(w.copy(timers = w.timers.set(n, w.timers[n] - t)), n) { it.onTimer(t) }
            }
            val q = w.pl[n].queue
            if (q.isNotEmpty()) {
                val rest = w.pl[n].copy(queue = q.drop(1))
                val outcomes = if (q[0]) listOf(true, false) else listOf(false)
                for (ok in outcomes) {
                    val playing = if (q[0]) ok else false
                    val w2 = w.copy(pl = w.pl.set(n, rest.copy(playing = playing)))
                    val label = "$n player " + (if (!q[0]) "paused" else if (ok) "started" else "start failed")
                    out += { label } to (if (!up) w2 else step(w2, n) { if (q[0]) it.onPlayerStarted(ok) else it.onPlayerPaused() })
                }
            }
            if (up && w.crashesLeft[n] > 0)
                out += { "$n coordinator crashes" } to w.copy(down = w.down.set(n, true), timers = w.timers.set(n, emptySet()),
                    crashesLeft = w.crashesLeft.set(n, w.crashesLeft[n] - 1))
            if (!up) out += { "$n coordinator restarts" } to step(w.copy(down = w.down.set(n, false)), n, restart = true) { it.onRestart() }
        }
        for (m in w.net) {
            val r = m.recipient
            out += { "drop $m" } to w.copy(net = w.net - m)
            if (w.down[r]) continue
            val clocks = if (m.type == MsgType.STATE_TRANSFER) listOf(0L, LATE) else listOf(0L)
            for (now in clocks) for (keep in listOf(false, true)) {
                val base = if (keep) w else w.copy(net = w.net - m)
                out += { "deliver${if (keep) " (copy kept)" else ""}${if (now > 0) " late" else ""} $m" } to
                    step(base, r, now) { it.onMessage(m) }
            }
        }
        return out
    }

    fun run(): Check {
        val idle = HandoffCoordinator(object : Env {
            override val self = 0; override fun now() = 0L; override fun wallNow() = 0L; override fun send(msg: Msg) {}
            override fun setTimer(name: String, delayMs: Long) {}; override fun cancelTimer(name: String) {}
            override fun player(): PlayerPort = throw IllegalStateException(); override fun routeReady() = true
            override fun randomId() = 0L
        }, cfg, 0).exportState()
        val init = World(listOf(idle, idle), listOf(Player(true, emptyList()), Player(false, emptyList())),
            listOf(emptySet(), emptySet()), emptySet(), listOf(false, false), crashes, maxTx, 0)
        val parent = HashMap<World, World?>()   // labels are recomputed for the counterexample only
        parent[init] = null
        val frontier = ArrayDeque(listOf(init))
        while (frontier.isNotEmpty()) {
            val w = frontier.removeFirst()
            if (parent.size > limit) { states = parent.size; throw IllegalStateException("$name: more than $limit states") }
            if (w.pl[0].playing && w.pl[1].playing) {
                val trace = ArrayList<String>(); var cur = w
                while (true) { val p = parent[cur] ?: break; trace += successors(p).first { it.second == cur }.first(); cur = p }
                violation = trace.reversed(); break
            }
            for ((_, s) in successors(w)) if (s !in parent) { parent[s] = w; frontier.addLast(s) }
        }
        states = parent.size
        return this
    }
}

private fun <T> List<T>.set(i: Int, v: T) = toMutableList().also { it[i] = v }

fun main() {
    val safe = CoordinatorConfig(rollback = Rollback.SAFE_PAUSE)
    val roll = CoordinatorConfig(rollback = Rollback.RESUME_AFTER_LEASE)
    // name, config, transactions, crashes per phone, expect a violation?
    System.getenv("ONLY")?.let { spec ->   // e.g. ONLY=safe,1,0,0 for exploring bounds
        val (r, tx, c0, c1) = spec.split(",")
        val c = Check(spec, if (r == "safe") safe else roll, tx.toInt(), listOf(c0.toInt(), c1.toInt())).run()
        println("${c.states} states, violation=${c.violation?.size}"); c.violation?.forEach { println("    $it") }; return
    }
    val runs = listOf(
        Triple(Check("safe-pause, 1 transaction, 1 crash per phone", safe, 1, listOf(1, 1)), false, ""),
        Triple(Check("safe-pause, 2 transactions", safe, 2, listOf(0, 0)), false, ""),
        Triple(Check("rollback, 2 transactions", roll, 2, listOf(0, 0)), false, ""),
        Triple(Check("rollback, 1 transaction, source coordinator may crash", roll, 1, listOf(1, 0)), false, ""),
        Triple(Check("rollback, 1 transaction, target coordinator may crash", roll, 1, listOf(0, 1)), true,
            "expected: the orphaned-player hazard"),
        Triple(Check("safe-pause without the R1 nonce and R6 memory, 2 transactions", safe.copy(freshnessBinding = false), 2,
            listOf(0, 0)), true, "expected: freshness ablation"),
    )
    var bad = 0
    for ((c, expectViolation, note) in runs) {
        val t0 = System.nanoTime()
        c.run()
        val ms = (System.nanoTime() - t0) / 1_000_000
        val ok = (c.violation != null) == expectViolation
        if (!ok) bad++
        println("${if (ok) "PASS" else "FAIL"}  ${c.name}: ${c.states} states, " +
            (if (c.violation == null) "no dual playback" else "dual playback after ${c.violation!!.size} steps") +
            ", max queued player commands ${c.maxQueue}, ${ms} ms${if (note.isNotEmpty()) " ($note)" else ""}")
        if (c.violation != null && (!expectViolation || System.getenv("TRACE") != null))
            c.violation!!.forEachIndexed { i, s -> println("    ${i + 1}. $s") }
    }
    if (bad > 0) { println("$bad model-check result(s) differ from the expected ones"); exitProcess(1) }
    println("All model-check results as expected")
}
