#!/usr/bin/env bash
# uso: consegna.sh <checkout> <BASE>: i controlli alla consegna di un implementatore, poi il push
set -uo pipefail
cd "$1"; shift
B=$1; H=$(git rev-parse HEAD)
PAT="$(echo 'pynhqr|bchf|fbaarg|unvxh|snoyr|naguebcvp|bcranv|pbqrk|tcg-|zrful|xylagne|zneiry|veba ?z(n|b)a|snyybhg|unyb|zwbyave|wneivf|yhvtv|tznvy|/gzc/pynhqr|\.pynhqr/' | tr 'a-zA-Z' 'n-za-mN-ZA-M')"
git log --format='%h %an <%ae> %s' "$B..$H"
for c in $(git rev-list "$B..$H"); do printf '%s gpgsig=%s attrib=%s\n' "${c:0:7}" "$(git cat-file -p "$c" | grep -c ^gpgsig)" "$(git log -1 --format=%B "$c" | grep -cE '^(Co-Authored-By|@N3@-Session):')"; done
git diff --check "$B..$H" && echo "diff --check ok"
echo "nomi nelle righe aggiunte: $(git diff "$B..$H" -- . ':(exclude)graphify-out' | grep -aE '^\+' | grep -aciE "$PAT")"
echo "percorsi personali: $(git diff "$B..$H" | grep -aE '^\+' | grep -acE '/home/user|/tmp/@N1@|scratchpad')"
echo "graphify-out nel diff: $(git diff --name-only "$B..$H" | grep -c '^graphify-out/')"
echo "piani, task, ruling nei commenti: $(git diff "$B..$H" -- src tools | grep -aE '^\+' | grep -aciE 'ruling|revisione del task|\btask [0-9]+[ab]?\b|\bpiano 4p')"
git status --short | head
git diff --stat "$B..$H" | tail -40
if [ "${2:-}" = push ]; then for i in 1 2 3 4; do git push origin "$(git branch --show-current)" 2>&1 | tail -1 && break; sleep $((i*2)); done; fi
