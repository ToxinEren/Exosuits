#!/usr/bin/env bash
# uso: corse.sh <checkout> <cartella> [sequenza...]: sul commit del checkout, sulle quattro varianti, le sequenze date
# (di norma quelle che la parte tocca) e, se fra le parole c'e' "server", i quattro server dedicati. Una alla volta, ognuna col
# suo turno (posto.sh); un fallimento non ferma le altre. In <cartella>: diario.txt, <sequenza>-<variante>/ e il suo .log.
set -u
C=$(cd "$1" && pwd); mkdir -p "$2"; F=$(cd "$2" && pwd); shift 2
[ $# -gt 0 ] || set -- m3b m4b m3c m3c_rules m3d m4p1 server
P=$(cd "$(dirname "$0")" && pwd)/posto.sh
export EXO_ACCEPT_EULA=true
cd "$C" || exit 1
nota() { echo "$(date -u +%H:%M:%S) $*" | tee -a "$F/diario.txt"; }
nota "commit $(git rev-parse --short HEAD), righe non committate: $(git status --porcelain | wc -l), da fare: $*"
for v in ${VARIANTI:-1.21.1-neoforge 1.20.1-forge 1.21.1-fabric 1.20.1-fabric}; do
  for s in "$@"; do
    t=$SECONDS
    if [ "$s" = server ]; then
      mkdir -p "$F/server"
      EXO_SERVER_PROVE=$F/server bash "$P" bash "$C/tools/server/server.sh" "$v" > "$F/server/$v.log" 2>&1
      nota "server $v esce $? in $((SECONDS - t)) s: $(grep -E '^(OK|FAIL|ERRORE)' "$F/server/$v.log" | tail -1 | cut -c1-90)"
      continue
    fi
    o=$F/$s-$v; mkdir -p "$o"
    bash "$P" bash "$C/tools/client/${s}_shots.sh" "$v" "$o" > "$o.log" 2>&1
    e=$?
    nota "$s $v esce $e in $((SECONDS - t)) s (attesa del posto compresa), ok $(grep -c '^ok ' "$o.log"), KO $(grep -c '^KO' "$o.log"), avvisi $(find "$o" -name log-check.txt -size +0 | wc -l) file: $(grep -E '^(OK|FAIL|ERRORE)' "$o.log" | tail -1 | cut -c1-90)"
  done
done
nota "FINE, corse con uscita diversa da 0: $(grep -cE ' esce [1-9]' "$F/diario.txt")"
