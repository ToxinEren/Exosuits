#!/usr/bin/env bash
# uso: fai-incarico.sh <N> <titolo> <checkout> <ramo> <base> <prima> <dopo> [senza-gioco]
# con META=b davanti (la seconda meta' di un task) i file si chiamano task-<N>b-...; il numero del task nel piano resta <N>
# legge task-<N>-contesto.md e scrive task-<N>-brief.md (dal piano del checkout) e task-<N>-incarico.md
set -euo pipefail
W=$(cd "$(dirname "$0")/.." && pwd)
S=@ABILITA@/subagent-driven-development
N=$1 T=$2 C=$3 R=$4 B=$5 P=$6 D=$7 G=${8:-} Q=$1${META:-}
bash "$S/scripts/task-brief" "$C/docs/superpowers/plans/2027-01-01-m4e2-la-tuta-che-si-apre.md" "$N" "$W/task-$Q-brief.md"
mkdir -p "$W/task-$Q-prove"
{ cat "$W/modelli/incarico-testa.md"; echo; cat "$W/task-$Q-contesto.md" "$W/modelli/incarico-comune.md"; [ -n "$G" ] && cat "$W/modelli/incarico-$G.md"; echo; cat "$W/modelli/incarico-coda.md"; } \
  | N="$N" Q="$Q" T="$T" C="$C" R="$R" B="$B" P="$P" D="$D" python3 -I -c '
import os,sys
s=sys.stdin.read()
for k,v in (("@N@","N"),("@FILE@","Q"),("@TITOLO@","T"),("@CHECKOUT@","C"),("@RAMO@","R"),("@BASE@","B"),("@PRIMA@","P"),("@DOPO@","D")):
    s=s.replace(k,os.environ[v])
sys.stdout.write(s)' > "$W/task-$Q-incarico.md"
grep -c '@[A-Z]*@' "$W/task-$Q-incarico.md" || true
wc -l "$W/task-$Q-incarico.md" "$W/task-$Q-brief.md"
