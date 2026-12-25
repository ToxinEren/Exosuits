#!/usr/bin/env bash
# uso: posto.sh <comando> [argomenti…]: il posto pesante, uno alla volta su questa macchina (una build di Gradle, un client
# vero o un server dedicato). Aspetta il suo turno, poi che per venti secondi non giri nessun altro lavoro pesante, anche di chi
# non passa da qui; esegue il comando e ne rende l'uscita. Scrive su stderr quando prende il posto e quando lo lascia.
set -uo pipefail
[ $# -gt 0 ] || { echo "uso: posto.sh <comando> [argomenti…]" >&2; exit 2; }
L="${POSTO_LOCK:-@BLOCCO@/m4b2/posto.lock}"
P='exo.shot.tag|GradleWrapperMain|gradle-wrapper'
exec 9>"$L"
flock 9
free=0
while [ "$free" -lt "${POSTO_QUIETE:-2}" ]; do
  if pgrep -f "$P" > /dev/null; then free=0; else free=$((free + 1)); fi
  sleep "${POSTO_PASSO:-10}"
done
echo "posto preso $(date -u +%H:%M:%S) UTC: $*" >&2
"$@" 9>&-   # senza il lucchetto: il demone di Gradle resta vivo e lo terrebbe per sempre
c=$?
echo "posto lasciato $(date -u +%H:%M:%S) UTC, uscita $c" >&2
exit $c
