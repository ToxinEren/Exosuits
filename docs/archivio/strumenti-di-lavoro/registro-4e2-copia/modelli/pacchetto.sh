#!/usr/bin/env bash
# uso: pacchetto.sh <checkout> <BASE> <HEAD> [design]: il pacchetto di revisione di un task, senza i commit di chi coordina
# (docs/memoria, docs/superpowers) e senza il grafo. Stampa il file scritto.
set -euo pipefail
W=$(cd "$(dirname "$0")/.." && pwd)
cd "$1"; base=$2 head=$3
paths=(. ':(exclude)docs/memoria' ':(exclude)docs/superpowers' ':(exclude)graphify-out')
# quarto argomento `design`: nel clone di un task che tocca anche il design, dove i commit sono solo i suoi
[ "${4:-}" != design ] || paths=(. ':(exclude)docs/memoria' ':(exclude)graphify-out')
# FUORI="percorso …" davanti: file generati, che a leggerli non si capiscono; il pacchetto lo dice, con le loro misure
dif=("${paths[@]}"); for f in ${FUORI:-}; do dif+=(":(exclude)$f"); done
git merge-base --is-ancestor "$base" "$head"
out="$W/review-$(git rev-parse --short "$base")..$(git rev-parse --short "$head").diff"
{
  echo "# Review package: ${base}..${head}"
  [ "${4:-}" = design ] || echo "# (the coordinator's commits, docs/memoria and docs/superpowers only, and the code graph are left out)"
  echo; echo "## Commits"
  git log --format=medium "${base}..${head}" -- "${paths[@]}"
  echo; echo "## Files changed"
  git diff --stat "${base}..${head}" -- "${paths[@]}"
  echo; echo "## Diff"
  [ -z "${FUORI:-}" ] || echo "(left out of the diff, generated files: ${FUORI}; read them in the checkout)"
  git diff -U10 "${base}..${head}" -- "${dif[@]}"
} > "$out"
echo "wrote ${out}: $(git log --oneline "${base}..${head}" -- "${paths[@]}" | wc -l) commit(s), $(wc -c < "$out") bytes"
