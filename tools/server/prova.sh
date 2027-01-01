#!/usr/bin/env bash
# Prova ogni ramo di server.sh, e le uscite 1, 2 e 130 di quattro.sh, con un server finto (server_finto.py), senza
# Gradle e senza il gioco.
#
#   bash tools/server/prova.sh <cartella di lavoro, che non esiste>
#
# SOLO="giusto pezzo-perso": solo questi casi, e nessuno degli usi e delle interruzioni di server.sh.
#
# Per ogni caso un repository finto: gradlew e' il server finto, tools/check_log.py e tools/log_allowlist.txt sono copie
# di quelli veri. Un caso va bene se l'uscita e' quella attesa e se fra le righe KO c'e' quella attesa, e nessun'altra
# oltre a quelle dette; dopo ogni caso nessun processo deve restare nel repository finto. Riga "ok"/"KO" per caso,
# l'ultima "OK server.sh: ..." (uscita 0) o "FAIL ..." (uscita 1).
set -u
qui=$(cd "$(dirname "$0")" && pwd)
lavoro=${1:?la cartella di lavoro}
[ ! -e "$lavoro" ] || { echo "$lavoro c'e' gia'" >&2; exit 2; }
mkdir -p "$lavoro"
lavoro=$(cd "$lavoro" && pwd -P)
export EXO_ACCEPT_EULA=true EXO_SERVER_PASSO=0.2 EXO_SERVER_ATTESA_AVVIO=4 EXO_SERVER_ATTESA_FINE=3
export EXO_SERVER_ATTESA_TELAI=3 EXO_SERVER_ATTESA_LETTURA=2
casi=0
male=0

# finto <nome>: un repository finto con la sua cartella delle prove; in $c il percorso
finto() {
    local v
    c=$lavoro/$1
    mkdir -p "$c/tools" "$c/prove"
    # una porta sua, che nessuno apre: con quella del gioco, 25565, un server vero acceso sulla macchina farebbe cadere
    # tutti i casi
    for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do
        mkdir -p "$c/versions/$v/run"
        echo 'server-port=25998' >"$c/versions/$v/run/server.properties"
    done
    cp "$qui/../check_log.py" "$qui/../log_allowlist.txt" "$c/tools/"
    # il file di config che il gioco di oggi scrive da se': quello della parte della vernice con la tabella dei costi
    sed 's/"presetDyesPerRegion": 1$/&,\n    "buildCosts": {}/' "$qui/config-4b2.json" >"$c/config-nuova.json"
    printf '#!/usr/bin/env bash\nexec python3 %q "$@"\n' "$qui/server_finto.py" >"$c/gradlew"
    chmod +x "$c/gradlew"
}
# server <argomenti di server.sh>: lo script, sul repository finto in $c
server() { EXO_SERVER_ROOT=$c EXO_SERVER_PROVE=$c/prove bash "$qui/server.sh" "$@"; }
resti() { # i processi rimasti nel repository finto
    local p dove
    for p in /proc/[0-9]*; do
        dove=$(readlink "$p/cwd" 2>/dev/null) || continue
        case "$dove" in "$c"/versions/*) echo "${p#/proc/}" ;; esac
    done
}
giudica() { # <nome> <uscita> <uscita attesa> <espressione delle righe KO ammesse, tutte da trovare, separate da "&&">
    local nome=$1 e=$2 attesa=$3 testo=$c/uscita.txt ragioni="" pezzo tutte
    casi=$((casi + 1))
    [ "$e" = "$attesa" ] || ragioni+=" uscita $e e non $attesa;"
    tutte=${4//&&/|}
    if [ -n "$4" ]; then
        while read -r pezzo; do
            grep -qE "^(KO|ERRORE:|Uso:) ?.*($pezzo)" "$testo" || ragioni+=" manca /$pezzo/;"
        done <<<"${4//&&/$'\n'}"
        grep -E '^KO' "$testo" | grep -qvE "($tutte)" && ragioni+=" altri KO: $(grep -E '^KO' "$testo" |
            grep -vE "($tutte)" | cut -c1-200 | tr '\n' '|');"
    else
        tutte=$(grep -E '^(KO|FAIL|ERRORE)' "$testo" | head -n 3)
        [ -z "$tutte" ] || ragioni+=" righe KO: $tutte;"
    fi
    [ -z "$(resti)" ] || ragioni+=" processi rimasti: $(resti | tr '\n' ' ');"
    if [ -z "$ragioni" ]; then
        echo "ok $nome: uscita $e; $(grep -E '^(KO|ERRORE|Uso|OK)' "$testo" | head -n 2 | cut -c1-230 | tr '\n' '|')"
    else
        male=$((male + 1))
        echo "KO $nome:$ragioni"
    fi
}
caso() { # <difetto> <variante> <uscita attesa> <KO attesi>
    [[ -z "${SOLO:-}" || " $SOLO " == *" ${1:-giusto} "* ]] || return 0
    finto "${1:-giusto}-$2"
    # un server di prima della tabella dei costi scrive config-4b2.json
    [ "$1" != senza-costi ] || cp "$qui/config-4b2.json" "$c/config-nuova.json"
    FINTO=$1 server "$2" >"$c/uscita.txt" 2>&1
    giudica "${1:-giusto}, $2" "$?" "$3" "$4"
}

for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do caso "" "$v" 0 ""; done
# la config
caso senza-costi 1.21.1-fabric 1 'nuova, config-vecchie: KO: il file nuovo non ha station.buildCosts'
caso senza-heavy 1.20.1-forge 1 'nuova, config-vecchie: KO: il file nuovo non ha heavy'
caso senza-tinte 1.20.1-fabric 1 'nuova, config-vecchie: KO: il file nuovo non ha station.paintDyesPerRegion'
caso una-tinta 1.21.1-neoforge 1 'nuova, config-vecchie: KO: il file nuovo non ha station.presetDyesPerRegion'
# un predefinito di prima che cambia: si vede in tutti e tre i file; nella sezione "heavy", solo nei due che ce l'hanno
caso predefinito-cambiato 1.21.1-fabric 1 \
    "nuova, config-vecchie: KO: .* non e' config-4b2.json; .* non e' config-4p3.json; .* non e' config-4b1.json"
caso pesante-cambiato 1.20.1-forge 1 \
    "nuova, config-vecchie: KO: [^;]* non e' config-4b2.json; [^;]* non e' config-4p3.json$"
caso config-avviso 1.20.1-forge 1 'vecchia, config-log: && vecchia, latest.log: check_log.py esce con 1&& vecchia, console.txt: check_log.py esce con 1&& telai, (config-log|latest.log|console.txt):'
caso config-informa 1.21.1-fabric 1 'vecchia, config-log:&& telai, config-log:'
# il file di config cambiato, anche di un byte solo: il KO dice da quale. config-4b1.json e' di 1955 byte e
# config-4p3.json di 2074, e il numero che il server finto cambia sta in tutti e due al byte 1658
caso config-cambiata 1.20.1-forge 1 "vecchia, config-file: non e' piu' config-4b1.json: cambia dal byte 1658 \(1955 byte, prima 1955\);&& telai, config-file: non e' piu' config-4p3.json: cambia dal byte 1658 \(2074 byte, prima 2074\);"
caso config-riscritta 1.21.1-neoforge 1 "vecchia, config-file: non e' piu' config-4b1.json: cambia dal byte 1956 \(1956 byte, prima 1955\);&& telai, config-file: non e' piu' config-4p3.json: cambia dal byte 2075 \(2075 byte, prima 2074\);"
caso config-tronca 1.20.1-fabric 1 "vecchia, config-file: non e' piu' config-4b1.json: cambia dal byte 1955 \(1954 byte, prima 1955\);&& telai, config-file: non e' piu' config-4p3.json: cambia dal byte 2074 \(2073 byte, prima 2074\);"
caso config-tolta 1.21.1-fabric 1 "vecchia, config-file: non c'e' piu';&& telai, config-file: non c'e' piu';"
caso config-temporaneo 1.21.1-neoforge 1 "vecchia, config-file: e' ancora config-4b1.json; .*redstone_exoframes.json-123.tmp&& telai, config-file: e' ancora config-4p3.json;"
# i log
caso avviso-log 1.20.1-forge 1 'nuova, latest.log: check_log.py esce con 1'
caso avviso-console 1.21.1-neoforge 1 'nuova, console.txt: check_log.py esce con 1'
caso avviso-riletto 1.21.1-neoforge 1 'riletti, latest.log: check_log.py esce con 1&& riletti, console.txt: check_log.py esce con 1'
caso senza-correttore 1.20.1-fabric 1 'nuova, latest.log: .*esattamente 1 volte&& nuova, console.txt: .*esattamente 1 volte'
# l'avvio e l'arresto
caso senza-done 1.20.1-forge 1 'nuova, avvio: "Done \(" non e.* arrivato in 4 s&& nuova, arresto: .* con la forza'
caso esce-prima 1.20.1-fabric 1 'nuova, avvio: il server e.* uscito prima&& nuova, arresto: Gradle e.* uscito con 1&& nuova, (latest.log|console.txt): .*esattamente 1 volte'
caso sordo 1.21.1-fabric 1 'nuova, arresto: il server non si e.* fermato in 3 s dopo "stop": fermato con la forza'
caso uscita-1 1.21.1-neoforge 1 'nuova, arresto: Gradle e.* uscito con 1'
# un'eccezione subito dopo "Done (", in una traccia che non nomina il mod: il gioco si ferma da solo ed esce con 0
caso crolla 1.21.1-neoforge 1 'nuova, arresto: il server si e.* fermato da solo: uscita 0'
# i telai
caso telaio-mai 1.20.1-forge 1 'telai, nato dal registro heavy_exoframe: Test failed&& telai, etichetta heavy_exoframe: No entity was found'
caso telaio-perso 1.20.1-forge 1 "riletti, riletto dal disco heavy_exoframe: Test failed&& riletti, ancora li' dopo heavy_exoframe: Test failed"
caso telaio-rifatto 1.21.1-fabric 1 "riletti, riletto dal disco heavy_exoframe: Test failed&& riletti, ancora li' dopo heavy_exoframe: Test failed"
caso telaio-doppio 1.21.1-neoforge 1 "riletti, riletto dal disco exoframe: del suo tipo non ce n'e' una sola: Test passed, count: 2&& riletti, ancora li' dopo exoframe: del suo tipo"
caso telaio-spostato 1.21.1-neoforge 1 "riletti, riletto dal disco exoframe: Test failed&& riletti, ancora li' dopo exoframe: Test failed"
caso etichetta-persa 1.20.1-fabric 1 "riletti, riletto dal disco exoframe: Test failed&& riletti, riletto dal disco heavy_exoframe: Test failed&& riletti, ancora li' dopo"
caso pezzo-perso 1.20.1-forge 1 "telai, registro: KO: il record piazzato .*0001 e' cambiato"
# un pezzo che il server perde solo quando rilegge il registro, dopo il riavvio
caso pezzo-perso-dopo 1.20.1-forge 1 "riletti, registro: KO: il record piazzato .*0001 e' cambiato"
caso non-riscrive 1.21.1-neoforge 1 "telai, registro: KO: il file non l'ha riscritto il server"
caso non-salva 1.21.1-fabric 1 'telai, salvataggio: Unable to save the game'

caso tempo-fermo 1.20.1-forge 1 'riletti, due verifiche: non sono passati 200 tick in 60 s: The time is 0'

# solo l'ultimo avvio, sul mondo che lo script ha lasciato: due volte bene, poi un server che rileggendo perde un pezzo,
# poi un mondo che non e' piu' quello
ancora() { # <nome> <difetto> <uscita attesa> <KO attesi> <cartella delle prove attesa>
    FINTO=$2 server 1.21.1-fabric riletti >"$c/uscita.txt" 2>&1
    local e=$?
    [ -z "$5" ] || [ -s "$c/prove/1.21.1-fabric/$5/registro.dat" ] || e="$e, e non c'e' $5/registro.dat"
    giudica "$1" "$e" "$3" "$4"
}
if [[ -z "${SOLO:-}" || " $SOLO " == *" ancora "* ]]; then
    finto ancora
    server 1.21.1-fabric >"$c/uscita.txt" 2>&1
    giudica "la prova intera, prima di ancora" "$?" 0 ""
    ancora "ancora una volta" "" 0 "" riletti-2
    ancora "e una terza" "" 0 "" riletti-3
    ancora "ancora, con un pezzo perso" pezzo-perso-dopo 1 "riletti-4, registro: KO: il record piazzato .*0001 e' cambiato" riletti-4
    rm "$c/versions/1.21.1-fabric/run/world/data/redstone_exoframes_frames.dat"
    ancora "ancora, su un mondo cambiato" "" 2 "non e' quello che lo script ha lasciato" ""
fi

# quattro.sh: una variante che fallisce non ferma quella dopo, e l'uscita e' 1 anche se l'ultima va bene; senza la
# cartella delle prove, o con una che non si crea, 2; interrotto, 130, e la variante dopo non parte
if [[ -z "${SOLO:-}" || " $SOLO " == *" quattro "* ]]; then
    finto quattro
    quattro() { EXO_SERVER_ROOT=$c bash "$qui/quattro.sh" "$@" >"$c/uscita.txt" 2>&1; }
    quattro "$c/prove" 1.19.2-forge 1.21.1-fabric
    e=$?
    grep -q ' server 1.19.2-forge esce 2 in ' "$c/prove/server.txt" || e="$e, e la prima variante non esce con 2"
    grep -q ' server 1.21.1-fabric esce 0 in .*: OK 1.21.1-fabric: ' "$c/prove/server.txt" \
        || e="$e, e quella dopo non va bene"
    giudica "quattro.sh, una variante che fallisce e poi una buona" "$e" 1 ""
    quattro
    giudica "quattro.sh senza la cartella delle prove" "$?" 2 "bash tools/server/quattro.sh"
    touch "$c/file"
    quattro "$c/file/prove" 1.21.1-fabric
    giudica "quattro.sh, la cartella delle prove che non si crea" "$?" 2 "non riesco a creare $c/file/prove"
    # Ctrl-C dal terminale: SIGINT a tutto il gruppo. Il gruppo lo fa python3, che toglie anche a SIGINT il "si ignora"
    # che bash da' a cio' che lancia con "&". Se la variante dopo parte, un altro SIGINT ferma anche lei
    finto quattro-interrotto
    EXO_SERVER_ROOT=$c FINTO=muto EXO_SERVER_ATTESA_TELAI=60 python3 -c 'import os, signal, sys
os.setsid()
signal.signal(signal.SIGINT, signal.SIG_DFL)
os.execvp("bash", ["bash"] + sys.argv[1:])' \
        "$qui/quattro.sh" "$c/prove" 1.20.1-forge 1.21.1-fabric >"$c/uscita.txt" 2>&1 &
    corsa=$!
    until grep -qs '^== telai: avvio' "$c/prove/server-1.20.1-forge.log" || ! kill -0 "$corsa" 2>/dev/null; do
        sleep 0.2
    done
    sleep 3
    prima=$(resti | wc -l)
    kill -INT -- "-$corsa"
    dopo=$c/prove/server-1.21.1-fabric.log
    until [ -e "$dopo" ] || ! kill -0 "$corsa" 2>/dev/null; do sleep 0.2; done
    [ ! -e "$dopo" ] || { sleep 3; kill -INT -- "-$corsa"; }
    wait "$corsa"
    e=$?
    [ "$prima" -ge 1 ] || e="$e, ma non c'era un server"
    [ ! -e "$dopo" ] || e="$e, e la variante dopo e' partita"
    [[ "$(tail -n 1 "$c/uscita.txt")" == *" server interrotto" ]] || e="$e, e non dice di essere stato interrotto"
    giudica "quattro.sh, interrotto con Ctrl-C mentre un server gira" "$e" 130 ""
fi

if [ -n "${SOLO:-}" ]; then
    [ "$male" -eq 0 ] || { echo "FAIL server.sh: $male casi su $casi (solo $SOLO)"; exit 1; }
    echo "OK server.sh: $casi casi (solo $SOLO), tutti come attesi"
    exit 0
fi

# le quattro varianti una dopo l'altra, con le prove nella stessa cartella: solo la prima ha l'avvio senza config
finto in-fila
e=0
for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do
    server "$v" || e=1
done >"$c/uscita.txt" 2>&1
nuove=$(cd "$c/prove" && echo */nuova)
[ "$nuove" = 1.20.1-forge/nuova ] || e="$e, e l'avvio nuova c'e' in $nuove"
[ "$(grep -c '^OK ' "$c/uscita.txt")" -eq 4 ] || e="$e, e non ci sono quattro righe OK"
giudica "le quattro varianti in fila" "$e" 0 ""

# l'uso
finto uso
prova_uso() { # <nome> <uscita> <attesa> <argomenti...>
    local nome=$1 attesa=$2 atteso=$3
    shift 3
    server "$@" >"$c/uscita.txt" 2>&1
    giudica "$nome" "$?" "$attesa" "$atteso"
}
prova_uso "senza argomenti" 2 "bash tools/server/server.sh"
prova_uso "una variante che non esiste" 2 "bash tools/server/server.sh" 1.19.2-forge
prova_uso "un argomento in piu'" 2 "bash tools/server/server.sh" 1.20.1-forge 1.20.1-fabric
EXO_ACCEPT_EULA='' prova_uso "senza l'EULA" 2 "EULA" 1.20.1-forge
env -u EXO_SERVER_PROVE EXO_SERVER_ROOT="$c" bash "$qui/server.sh" 1.20.1-forge >"$c/uscita.txt" 2>&1
giudica "senza la cartella delle prove" "$?" 2 "manca EXO_SERVER_PROVE"
mkdir "$c/prove/1.20.1-forge"
prova_uso "prove gia' presenti" 2 "non si sovrascrivono" 1.20.1-forge
rmdir "$c/prove/1.20.1-forge"
# un gioco di un'altra variante in corso: si rifiuta, e non lo tocca
mkdir -p "$c/versions/1.21.1-fabric/run-shot-client"
(cd "$c/versions/1.21.1-fabric/run-shot-client" && exec sleep 300) &
altro=$!
sleep 0.3
server 1.20.1-forge >"$c/uscita.txt" 2>&1
e=$?
kill -0 "$altro" 2>/dev/null || e="$e, e l'altro gioco e' morto"
kill "$altro"
wait "$altro" 2>/dev/null
giudica "la macchina occupata da un altro gioco" "$e" 3 "la macchina e' occupata da un gioco o da un server"
# la porta occupata
echo 'server-port=25999' >"$c/versions/1.20.1-forge/run/server.properties"
python3 -c 'import socket, time; s = socket.create_server(("127.0.0.1", 25999)); time.sleep(300)' &
altro=$!
sleep 1
prova_uso "la porta occupata" 3 "la porta 25999 e' occupata" 1.20.1-forge
kill "$altro"
wait "$altro" 2>/dev/null

# interrotto a meta': ferma il suo server e solo quello
finto interrotto
sleep 300 &
altro=$!
FINTO=muto EXO_SERVER_ROOT=$c EXO_SERVER_PROVE=$c/prove EXO_SERVER_ATTESA_TELAI=60 \
    bash "$qui/server.sh" 1.20.1-forge >"$c/uscita.txt" 2>&1 & # non "server": il segnale va allo script
corsa=$!
until grep -q '^== telai: avvio' "$c/uscita.txt" || ! kill -0 "$corsa" 2>/dev/null; do sleep 0.2; done
sleep 3
prima=$(resti | wc -l)
kill -TERM "$corsa" 2>/dev/null
wait "$corsa" 2>/dev/null
e=$?
sleep 0.5
[ "$prima" -ge 1 ] || e="$e, ma non c'era un server"
kill -0 "$altro" 2>/dev/null || e="$e, ed e' morto un altro processo"
kill "$altro" 2>/dev/null
wait "$altro" 2>/dev/null
giudica "interrotto con TERM mentre il server gira" "$e" 143 ""

if [ "$male" -gt 0 ]; then
    echo "FAIL server.sh: $male casi su $casi"
    exit 1
fi
echo "OK server.sh: $casi casi, tutti come attesi"
