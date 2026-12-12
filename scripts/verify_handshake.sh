#!/usr/bin/env bash
set -euo pipefail

MODEL="${1:-formal/segue_handshake.spthy}"
PROVER="${TAMARIN_PROVER:-tamarin-prover}"
TIMEOUT_SECONDS="${TAMARIN_TIMEOUT_SECONDS:-300}"

if ! command -v "$PROVER" >/dev/null 2>&1; then
  echo "tamarin-prover not found; install the pinned Tamarin 1.12.0 release." >&2
  exit 127
fi
if [[ ! -f "$MODEL" ]]; then
  echo "Model not found: $MODEL" >&2
  exit 2
fi

set +e
output="$(timeout "${TIMEOUT_SECONDS}s" "$PROVER" --prove "$MODEL" 2>&1)"
status=$?
set -e
printf '%s\n' "$output"

if [[ $status -ne 0 ]]; then
  echo "Tamarin exited with status $status." >&2
  exit "$status"
fi

expected=(
  responder_authentication_and_binding
  initiator_authentication
  session_key_secrecy
  accepted_binding_has_matching_responder
  initiator_nonce_uniqueness
  executable
)
for lemma in "${expected[@]}"; do
  if ! grep -Eq "^[[:space:]]*$lemma[[:space:]]+\\(all-traces|exists-trace\\):[[:space:]]+verified" <<<"$output"; then
    echo "Expected lemma was not reported as verified: $lemma" >&2
    exit 1
  fi
done

echo "All expected Segue handshake lemmas verified."
