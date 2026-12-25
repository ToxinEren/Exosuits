#!/usr/bin/env bash
# uso: corse-finali.sh <checkout> <cartella>: sul commit del checkout le dodici sequenze della stazione, lo scatto con i
# colori suoi (due varianti) e i quattro server dedicati, uno alla volta e ognuno col suo turno (posto.sh). Un fallimento
# non ferma gli altri. In <cartella>: diario.txt (una riga per corsa), <sequenza>-<variante>/ con il suo .log, server/.
set -u
C=$(cd "$1" && pwd); mkdir -p "$2"; F=$(cd "$2" && pwd)
P=$(cd "$(dirname "$0")" && pwd)/posto.sh
export EXO_ACCEPT_EULA=true
cd "$C" || exit 1
nota() { echo "$(date -u +%H:%M:%S) $*" | tee -a "$F/diario.txt"; }
nota "commit $(git rev-parse --short HEAD), righe non committate: $(git status --porcelain | wc -l)"
for v in 1.21.1-neoforge 1.20.1-forge 1.21.1-fabric 1.20.1-fabric; do
  for s in m4b m4p2 m4a; do
    o=$F/$s-$v; mkdir -p "$o"
    bash "$P" bash "$C/tools/client/${s}_shots.sh" "$v" "$o" > "$o.log" 2>&1
    e=$?
    nota "$s $v esce $e, ok $(grep -c '^ok ' "$o.log"), KO $(grep -c '^KO' "$o.log"), avvisi $(wc -l < "$o/log-check.txt" 2>/dev/null), $(grep -oE 'fatto in [0-9]+ s' "$o.log" | tail -1)"
  done
done
for v in 1.21.1-neoforge 1.20.1-forge; do
  o=$F/colori-$v; mkdir -p "$o"
  bash "$P" bash "$C/tools/client/client_shot.sh" "$v" "$o" "@attendi 12" \
    "item replace entity Exo weapon.mainhand with redstone_exoframes:station" "tp Exo 0.5 -60 0.5 0 55" "@attendi 1" \
    "@click destro" "@attendi 1" "item replace entity Exo weapon.mainhand with minecraft:air" "tp Exo 0.5 -59 1.5 0 15" \
    "execute as Exo run exoframe debug place scrap" "tp Exo 0.5 -60 0.5 0 60" "@attendi 1" "@click destro" "@attendi 2" \
    "@punta 10 10" "@attendi 1" "@scatto stazione-colori-suoi" "@tieni Escape 0.2" > "$o.log" 2>&1
  e=$?
  nota "colori $v esce $e, avvisi $(wc -l < "$o/log-check.txt" 2>/dev/null), $(ls "$o" | grep -c stazione-colori-suoi) scatto"
done
mkdir -p "$F/server"
for v in 1.21.1-neoforge 1.20.1-forge 1.21.1-fabric 1.20.1-fabric; do
  t=$SECONDS
  EXO_SERVER_PROVE=$F/server bash "$P" bash "$C/tools/server/server.sh" "$v" > "$F/server/$v.log" 2>&1
  nota "server $v esce $? in $((SECONDS - t)) s: $(grep -E '^(OK|FAIL|ERRORE)' "$F/server/$v.log" | tail -1 | cut -c1-80)"
done
nota "FINE, corse con uscita diversa da 0: $(grep -E ' esce [1-9]' "$F/diario.txt" | wc -l)"
