#!/usr/bin/env bash
# uso: fai-revisione.sh <N> <titolo> <checkout> <ramo> <base> <head> <diff> <dopo>; se c'e' task-<N>-revisione-contesto.md lo mette dopo la testa
set -euo pipefail
W=$(cd "$(dirname "$0")/.." && pwd)
N=$1 T=$2 C=$3 R=$4 B=$5 H=$6 F=$7 D=$8 Q=$1${META:-}
{ cat "$W/modelli/revisione-testa.md"; [ -f "$W/task-$Q-revisione-contesto.md" ] && cat "$W/task-$Q-revisione-contesto.md"; cat "$W/modelli/revisione-meta.md" "$W/modelli/revisione-coda.md"; } \
  | N="$N" Q="$Q" T="$T" C="$C" R="$R" B="$B" H="$H" F="$F" D="$D" python3 -I -c '
import os,sys
s=sys.stdin.read()
for k,v in (("@N@","N"),("@FILE@","Q"),("@TITOLO@","T"),("@CHECKOUT@","C"),("@RAMO@","R"),("@BASE@","B"),("@HEAD@","H"),("@DIFF@","F"),("@DOPO@","D")):
    s=s.replace(k,os.environ[v])
sys.stdout.write(s)' > "$W/task-$Q-revisione-prompt.md"
grep -c '@[A-Z]*@' "$W/task-$Q-revisione-prompt.md" || true
wc -l "$W/task-$Q-revisione-prompt.md"
