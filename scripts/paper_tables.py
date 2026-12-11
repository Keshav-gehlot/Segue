"""Recompute the paper's simulation and security tables from results/*.csv and check them
against the numbers printed in paper/segue_tmc.tex.

Usage:
    python3 scripts/paper_tables.py            # print every recomputed row
    python3 scripts/paper_tables.py --check    # exit 1 if any printed number disagrees
    python3 scripts/paper_tables.py --check --results DIR --tex FILE   (other inputs)

A printed number agrees when it equals the recomputed value rounded to the printed number of
decimals. Tables covered: tab:default, tab:pooled, tab:crash, tab:silence, tab:sec, tab:desync.
The timing sentence after tab:desync is machine-dependent and is not checked.
"""
import argparse, csv, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
VARIANTS = {"A0": "NAIVE", "A1": "EXPIRY", "A2": "LEASE_RESUME", "A3": "LEASE_SAFE", "A2-": "LEASE_NOFRESH"}
NUM = re.compile(r"^-?\d+(\.\d+)?$")


def load(path):
    with open(path, newline="") as f:
        return list(csv.DictReader(f))


def pick(rows, **want):
    hit = [r for r in rows if all(r[k] == v for k, v in want.items())]
    if len(hit) != 1:
        raise SystemExit(f"expected one CSV row for {want}, found {len(hit)}")
    return hit[0]


def f(r, k):
    return float(r[k])


def pct(r, k):
    return 100 * f(r, k) / f(r, "attempts")


def sim_tables(sim):
    t = {}
    # Default fault setting = the loss_sweep cell at the base loss of 5%.
    rows = []
    for name, v in (("A0 naive", "A0"), ("A1 expiry", "A1"), ("A2 lease, rollback", "A2"), ("A3 lease, safe-pause", "A3")):
        r = pick(sim, experiment="loss_sweep", loss="0.05", variant=VARIANTS[v])
        rows.append((name, [pct(r, "handed"), pct(r, "source_kept"), pct(r, "silent"),
                            pct(r, "dual_at_checkpoint"), pct(r, "attempts_with_dual"), f(r, "owner_conflicts")]))
    t["tab:default"] = rows

    rows = []
    for name, v in (("A0 naive", "A0"), ("A1 expiry", "A1"), ("A2 lease, rollback", "A2"),
                    ("A2$^-$ without freshness", "A2-"), ("A3 lease, safe-pause", "A3")):
        rs = [r for r in sim if r["variant"] == VARIANTS[v] and r["experiment"] != "fault_free"]
        if len(rs) != 23:
            raise SystemExit(f"tab:pooled: expected 23 fault settings for {v}, found {len(rs)}")
        att = sum(f(r, "attempts") for r in rs)
        dual = sum(f(r, "attempts_with_dual") for r in rs)
        rows.append((name, [att, dual, 100 * dual / att, sum(f(r, "trials_with_dual") for r in rs)]))
    t["tab:pooled"] = rows

    rows = []
    for name, exp, p in (("0\\%", "crash_sweep", "0.0"), ("2\\%", "crash_sweep", "0.02"), ("5\\%", "crash_sweep", "0.05"),
                         ("10\\%", "crash_sweep", "0.1"), ("10\\%, source only", "crash_source_only", "0.1"),
                         ("10\\%, target only", "crash_target_only", "0.1")):
        rows.append((name, [pct(pick(sim, experiment=exp, p_crash=p, variant=VARIANTS[v]), "attempts_with_dual")
                            for v in ("A0", "A1", "A2", "A3")]))
    t["tab:crash"] = rows

    rows = []
    for name, q in (("0\\%", "0.0"), ("5\\%", "0.05"), ("10\\%", "0.1"), ("20\\%", "0.2")):
        a2 = pick(sim, experiment="partition_sweep", p_partition=q, variant="LEASE_RESUME")
        a3 = pick(sim, experiment="partition_sweep", p_partition=q, variant="LEASE_SAFE")
        rows.append((name, [f(a2, "silence_p95") / 1000, f(a3, "silence_p95") / 1000,
                            f(a2, "silence_p99") / 1000, f(a3, "silence_p99") / 1000]))
    t["tab:silence"] = rows
    return t


SEC = [("Handshake, honest enrolled phones", "honest members"),
       ("Outsider impersonates initiator", "outsider impersonates initiator"),
       ("Outsider impersonates responder", "outsider impersonates responder"),
       ("Relay across two transport connections", "relay across two transport sessions"),
       ("One flipped bit in any handshake message", "single-bit flip in M1/M2/M3"),
       ("Random forged frames", "random forged frames"),
       ("Single-bit tamper of valid frames", "single-bit tamper (header or body)"),
       ("Replay of every earlier frame", "replay of every earlier frame"),
       ("Reflection to sender", "reflection to sender"),
       ("Replay into a new session", "cross-session replay"),
       ("Near-maximum sequence-number forgeries", "SG2 channel: max-counter forgeries"),
       ("Legitimate frames after that flood", "SG2 channel: legit delivery after flood"),
       ("Legitimate frames reordered in window", "reordered within 64-frame window")]


def sec_tables(sec):
    t = {"tab:sec": [(name, [f(pick(sec, case=case), "attempts"), f(pick(sec, case=case), "accepted")]) for name, case in SEC]}
    rows = []
    for bits in (8, 12, 16, 20):
        r = pick(sec, case=f"higher-only counter + {bits}-bit tag")
        d = dict(kv.split("=", 1) for kv in r["detail"].replace(";", "").split() if "=" in kv)
        got, total = d["legit_delivered_after"].split("/")
        rows.append((f"{bits} bit", [f(r, "attempts"), float(d["forgeries_to_desync_mean"]), float(d["max"]),
                                     float(got), float(total)]))
    t["tab:desync"] = rows
    return t


def tex_rows(tex, label):
    """Data rows of the tabular after \\label{label}: first cell -> numbers in the other cells."""
    start = tex.find("\\label{%s}" % label)
    if start < 0:
        raise SystemExit(f"{label} not found in the paper")
    body = tex[start:tex.find("\\end{tabular}", start)]
    body = body[body.find("\\midrule") + len("\\midrule"):]
    out = {}
    for line in body.split("\\\\"):
        cells = [c.strip() for c in line.strip().split("&")]
        if len(cells) < 2:
            continue
        nums = []
        for c in cells[1:]:
            for tok in c.replace("{,}", "").replace("(", " ").replace(")", " ").replace("/", " ").split():
                if NUM.match(tok):
                    nums.append(tok)
        out[cells[0]] = nums
    return out


def agrees(printed, value):
    d = len(printed.split(".")[1]) if "." in printed else 0
    return round(value, d) == float(printed)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--results", default=os.path.join(ROOT, "results"))
    ap.add_argument("--tex", default=os.path.join(ROOT, "paper", "segue_tmc.tex"))
    a = ap.parse_args()
    tables = sim_tables(load(os.path.join(a.results, "handoff_sim.csv")))
    tables.update(sec_tables(load(os.path.join(a.results, "security.csv"))))
    tex = open(a.tex, encoding="utf-8").read()
    bad = checked = 0
    for label, rows in tables.items():
        printed = tex_rows(tex, label) if a.check else {}
        print(label)
        for name, vals in rows:
            print("  %-42s %s" % (name, "  ".join(("%d" % v) if v == int(v) else ("%.4g" % v) for v in vals)))
            if not a.check:
                continue
            p = printed.get(name)
            if p is None or len(p) != len(vals):
                print(f"    MISMATCH {label} / {name}: row missing or has {len(p or [])} numbers, expected {len(vals)}")
                bad += 1
                continue
            for pv, v in zip(p, vals):
                checked += 1
                if not agrees(pv, v):
                    print(f"    MISMATCH {label} / {name}: paper {pv}, results {v:g}")
                    bad += 1
    if a.check:
        print(f"{checked} printed numbers checked, {bad} mismatches")
        if bad:
            sys.exit(1)
        print("TABLES MATCH RESULTS")


if __name__ == "__main__":
    main()
