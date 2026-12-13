#!/usr/bin/env bash
# Rebuilds everything the paper reports that does not need phones, then checks it.
# Usage: scripts/reproduce.sh            (from the repository root; needs JDK 17+, Python 3, pdflatex, pdfinfo)
#        SKIP_PAPER=1 scripts/reproduce.sh   to skip the LaTeX builds
# Device results (Table "Device Measurements") come from analyze_handoffs.py and measure_audio.py
# on real campaign logs and are not reproduced here.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== 1/7 protocol self-tests"
./gradlew -q :core:selfTest :engine:selfTest

echo "== 2/7 handoff simulation (5 variants x 24 settings x 50,000 trials)"
./gradlew -q :core:experiments
cmp core/build/results/handoff_sim.csv results/handoff_sim.csv
echo "handoff_sim.csv identical to results/"

echo "== 3/7 security tests"
./gradlew -q :core:securityExperiments
diff <(grep -v '^cost,' core/build/results/security.csv) <(grep -v '^cost,' results/security.csv)
echo "security.csv counts identical to results/ (timings in the cost rows vary by machine)"

echo "== 4/7 bounded model check of the coordinator rules (about 5 min)"
./gradlew -q :core:modelCheck

echo "== 5/7 paper tables against results/"
python3 scripts/paper_tables.py --check

echo "== 6/7 figures"
python3 -m pip install -q -r scripts/requirements.txt
python3 scripts/make_figures.py

if [ "${SKIP_PAPER:-0}" = 1 ]; then echo "== 7/7 paper builds skipped"; exit 0; fi
echo "== 7/7 paper builds (12-page master, 11-page submission, condensed, supplement)"
cd paper
run() { pdflatex -interaction=nonstopmode -halt-on-error "$@" >/dev/null; pdflatex -interaction=nonstopmode -halt-on-error "$@" >/dev/null; }
run segue_tmc.tex
run -jobname=segue_tmc-11 '\def\ELEVEN{}\input{segue_tmc}'
run -jobname=segue_tmc-short '\def\SHORT{}\input{segue_tmc}'
run segue_supplement.tex
for f in segue_tmc segue_tmc-11 segue_tmc-short segue_supplement; do
  printf '%-22s %s pages\n' "$f.pdf" "$(pdfinfo "$f.pdf" | awk '/^Pages:/{print $2}')"
  if grep -qE 'There were undefined|Reference .* undefined|Citation .* undefined' "$f.log"; then echo "undefined references in $f"; exit 1; fi
done
echo "REPRODUCTION OK"
