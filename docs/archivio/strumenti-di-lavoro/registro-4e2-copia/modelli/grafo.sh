#!/usr/bin/env bash
# uso: grafo.sh "<che cosa>": rifa' il grafo, lo committa a parte e lo pusha
set -euo pipefail
cd /home/user/exosuits
[ -z "$(git status --short)" ] || { echo "albero sporco"; git status --short; exit 1; }
nice -n 19 graphify update . >/dev/null 2>&1
n=$( { git ls-files graphify-out | xargs grep -lE "/home/user|/tmp/@N1@|/root/" 2>/dev/null || true; } | wc -l)
[ "$n" = 0 ] || { echo "percorsi personali nel grafo: $n"; exit 1; }
if git diff --quiet -- graphify-out; then echo "grafo gia' aggiornato"; exit 0; fi
git add -u graphify-out
git commit -q -F - -- graphify-out <<MSG
chore: grafo del codice aggiornato ($1)

@FIRMA1@
@FIRMA2@
MSG
echo "$(git rev-parse --short HEAD) gpgsig=$(git cat-file -p HEAD | grep -c ^gpgsig)"
for i in 1 2 3 4; do git push origin m4e-tuta-che-si-apre 2>&1 | tail -1 && break; sleep $((i*2)); done
git status --short | head -3
