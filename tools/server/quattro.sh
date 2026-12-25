#!/usr/bin/env bash
# server.sh sulle quattro varianti, una alla volta (design M4 §21.9): il server dedicato con i file di config delle
# versioni prima, e due telai dipinti ritrovati dopo un riavvio.
#
#   EXO_ACCEPT_EULA=true bash tools/server/quattro.sh <cartella delle prove> [variante...]
#
# Senza varianti le prova tutte e quattro. Una variante che fallisce non ferma le altre. Nella cartella delle prove, che
# si crea se manca: server.txt, una riga per variante con l'ora, l'uscita di server.sh, i secondi e la sua ultima riga,
# la stessa che esce a schermo; server-<variante>.log, tutto cio' che ha detto; <variante>/, le sue prove. Le altre
# variabili di server.sh (EXO_SERVER_ROOT, ...) valgono anche qui.
#
# Uscita 0 se ogni variante esce con 0, altrimenti 1; 2 senza la cartella delle prove, o se non si crea.
set -uo pipefail
qui=$(cd "$(dirname "$0")" && pwd)
dir=${1:-}
if [ -z "$dir" ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/server/quattro.sh <cartella delle prove> [variante...]" >&2
    exit 2
fi
shift
[ "$#" -gt 0 ] || set -- 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge
mkdir -p "$dir" || { echo "ERRORE: non riesco a creare $dir, la cartella delle prove" >&2; exit 2; }
nota() { echo "$(date -u +%H:%M:%S) server $*" | tee -a "$dir/server.txt"; }
esito=0
for v in "$@"; do
    t=$SECONDS
    EXO_SERVER_PROVE=$dir bash "$qui/server.sh" "$v" >"$dir/server-$v.log" 2>&1
    e=$?
    [ "$e" -eq 0 ] || esito=1
    nota "$v esce $e in $((SECONDS - t)) s: $(tail -n 1 "$dir/server-$v.log")"
done
nota finiti
exit "$esito"
