#!/usr/bin/env bash
# uso: manda-archivio.sh <sha di main> "<data, es. 24 dicembre 2026>" [spingi]
# Mette i fascicoli ripuliti sul ramo d'archivio, in un worktree a parte. Senza "spingi" prepara e controlla soltanto.
# PARTE e NOME si cambiano qui sotto, per ogni parte nuova.
set -euo pipefail
PARTE=m4e2-esecuzione
NOME="4e-2 (La tuta che si apre)"
W2="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SHA=$1; DATA=$2; SPINGI=${3:-}
R=/home/user/exosuits
WT=@BLOCCO@/archivio-wt
D=$WT/docs/archivio/$PARTE
cd "$R"
git fetch -q origin archivio/m3c-fascicoli:refs/remotes/origin/archivio/m3c-fascicoli
[ -d "$WT" ] || git worktree add -q --detach "$WT" origin/archivio/m3c-fascicoli
[ -z "$(git -C "$WT" ls-tree -r --name-only HEAD -- docs/archivio/$PARTE | head -1)" ] || { echo "la cartella c'e' gia' sul ramo"; exit 1; }
rm -rf "$D"
python3 -I "$W2/modelli/archivia.py" "$D" | tail -1
sed -e "s|@DATA@|$DATA|" -e "s|@SHA@|$SHA|" "$W2/modelli/archivio-leggimi-bozza.md" > "$D/LEGGIMI.md"
if grep -q '@[A-Z]*@' "$D/LEGGIMI.md"; then echo "segnaposto rimasti nel LEGGIMI"; exit 1; fi
cd "$WT"
git add -A docs/archivio/$PARTE
git diff --cached --check
altro=$(git diff --cached --name-only | grep -vc "^docs/archivio/$PARTE/" || true)
[ "$altro" = 0 ] || { echo "tocca altri file: $altro"; exit 1; }
if grep -rqiE "$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')" docs/archivio/$PARTE; then echo "NOMI TROVATI"; exit 1; fi
echo "$(git diff --cached --name-only | wc -l) file pronti, nomi ok"
[ "$SPINGI" = spingi ] || exit 0
git commit -q -F - <<MSG
archivio: fascicoli dell'esecuzione della parte $NOME

@FIRMA1@
@FIRMA2@
MSG
echo "$(git rev-parse HEAD) firma=$(git cat-file commit HEAD | grep -c 'BEGIN SSH SIGNATURE')"
for i in 1 2 3 4; do git push origin HEAD:refs/heads/archivio/m3c-fascicoli 2>&1 | tail -1 && break; sleep $((i * 2)); done
git ls-remote origin refs/heads/archivio/m3c-fascicoli
