#!/usr/bin/env bash
# Un server dedicato vero, su una variante: parte con i file di config delle versioni prima e non se ne lamenta (design
# exoframe pesante §12.4, design M4 §21.6, design moduli §6), e ritrova dopo un riavvio due telai piazzati, uno di oggi
# e uno pesante, con i pezzi, i loro colori e la cella (design M4 §21.9).
#
#   EXO_SERVER_PROVE=<cartella> EXO_ACCEPT_EULA=true bash tools/server/server.sh <variante>
#   EXO_SERVER_PROVE=<cartella> EXO_ACCEPT_EULA=true bash tools/server/server.sh <variante> riletti
#             solo l'ultimo avvio, un'altra volta, sul mondo che lo script ha lasciato; le prove in riletti-2 (-3, ...)
#
# Le varianti una dopo l'altra le prova quattro.sh.
#
# Gli avvii, ciascuno "./gradlew :<variante>:runServer" fino a "Done (" e poi "stop" dalla console:
#   nuova     solo se fra le prove non c'e' ancora config-nuova.json, cioe' sulla prima variante che si prova: senza
#             mondo e senza file di config. Al file che il server scrive config_vecchia.py toglie cio' che ogni
#             versione ha aggiunto, e ogni volta deve restare, byte per byte, quello che il codice di prima ha scritto
#             da se': senza la tabella dei costi config-4b2.json, senza anche le due tinte per regione config-4p3.json,
#             senza anche la sezione "heavy" config-4b1.json
#   vecchia   config-4b1.json al suo posto e il mondo tolto: nessuna riga su cio' che manca, e il file resta com'e'
#   telai     config-4p3.json al suo posto, con le stesse pretese, anche per l'avvio dopo; lo stesso mondo, con i due
#             telai nel registro (telai.py, a server fermo): le loro entita' le crea il riallineamento, alla seconda
#             verifica (200 tick, dieci secondi); la console da' alle due l'etichetta "riletto", "save-all flush" le
#             scrive nei chunk, e il server si ferma
#   riletti   ancora lo stesso mondo: le due entita' si rileggono dal disco, e il mod guarda il registro gia' mentre
#             il chunk le carica. Devono esserci tutte e due appena il server e' pronto, con l'etichetta, che
#             un'entita' rifatta dal riallineamento non ha, e ancora dopo altre due verifiche, una sola per tipo. Il
#             mod riscrive il registro solo se cambia: perche' lo riscriva anche questo server, da cio' che ha letto,
#             prima dell'avvio telai.py vi aggiunge una voce dello schema 1
# Perche' il registro e non un comando: dalla console un telaio non si piazza ("exoframe debug place" vuole un
# giocatore, e un'entita' di "summon" senza il suo record si elimina al primo tick); vedi telai.py.
#
# Per ogni avvio e' KO, da solo: "Done (" che non arriva in EXO_SERVER_ATTESA_AVVIO secondi (900), o un server che esce
# prima; un'uscita di Gradle diversa da 0, un server che non si ferma in EXO_SERVER_ATTESA_FINE secondi (300) dopo
# "stop", o che si ferma da solo: anche dopo un crollo il gioco esce con 0, ma nella console manca "Stopping the
# server", la sua risposta a "stop"; una riga "Config file" (qualunque livello) in latest.log o nella console; il file
# di config cambiato, anche di un byte, o un altro file del mod accanto; una riga che tools/check_log.py non ammette, in
# latest.log o nella console (su Forge e NeoForge le due hanno forme diverse). Sono KO anche un telaio che non nasce,
# che manca dopo il riavvio, che e' stato rifatto o che c'e' due volte, e un registro che il server, riscrivendolo, ha
# cambiato.
#
# Righe "ok"/"KO", l'ultima "OK <variante>: ..." (uscita 0) o "FAIL <variante>: ..." (uscita 1). Uscita 2: uso
# sbagliato, EULA non accettata, EXO_SERVER_PROVE che manca, prove di questa variante gia' presenti, o assenti se si
# vuole solo l'ultimo avvio. Uscita 3: un gioco, un server o una prova JUnit lavora gia' in una cartella di versions/ di
# questo repository, o la porta del server e' occupata. Le prove vanno in <EXO_SERVER_PROVE>/<variante>/: esito.txt e,
# per ogni avvio, console.txt, latest.log, comandi.txt, cio' che ha detto check_log.py e, dopo gli ultimi due, il
# registro.
#
# Nel repository tocca solo versions/<variante>/run/: eula.txt, world, config/redstone_exoframes.json e logs/latest.log.
# Ferma solo il server che ha avviato: il suo Gradle, e il processo che lavora in versions/<variante>/run, dove prima
# dell'avvio non ce n'era nessuno. Anche se lo si interrompe.
#
# Le variabili: EXO_SERVER_PROVE e' la cartella delle prove, che si crea se manca; e' obbligatoria, perche' una corsa
# non scriva mai le sue prove nel repository. EXO_SERVER_ROOT e' il repository da provare (se manca, quello dello
# script), EXO_SERVER_PASSO ogni quanti secondi guarda, EXO_SERVER_ATTESA_* le attese qui sotto. Ogni ramo di questo
# script lo prova prova.sh con un server finto, senza Gradle e senza il gioco.
set -u
qui=$(cd "$(dirname "$0")" && pwd)
root=$(cd "${EXO_SERVER_ROOT:-$qui/../..}" && pwd -P) || exit 2
prove=${EXO_SERVER_PROVE:-}
attesa_avvio=${EXO_SERVER_ATTESA_AVVIO:-900}
attesa_fine=${EXO_SERVER_ATTESA_FINE:-300}
attesa_telai=${EXO_SERVER_ATTESA_TELAI:-60}     # che i telai scritti nel registro diventino entita'
attesa_lettura=${EXO_SERVER_ATTESA_LETTURA:-6}  # che un chunk caricato all'avvio legga le sue entita'
passo=${EXO_SERVER_PASSO:-2}

v=${1:-}
case "$v" in
    1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge) [ "$#" -eq 1 ] || [ "$*" = "$v riletti" ] || v= ;;
    *) v= ;;
esac
if [ -z "$v" ]; then
    echo "Uso: EXO_SERVER_PROVE=<cartella> EXO_ACCEPT_EULA=true bash tools/server/server.sh" \
        "1.20.1-forge|1.20.1-fabric|1.21.1-fabric|1.21.1-neoforge [riletti]" >&2
    exit 2
fi
if [ "${EXO_ACCEPT_EULA:-}" != true ]; then
    echo "ERRORE: il server vuole l'EULA di Minecraft accettata: EXO_ACCEPT_EULA=true" >&2
    exit 2
fi
if [ -z "$prove" ]; then
    echo "ERRORE: manca EXO_SERVER_PROVE, la cartella delle prove: non si scrivono mai nel repository" >&2
    exit 2
fi
run=$root/versions/$v/run
conf=$run/config/redstone_exoframes.json
D=$prove/$v
if [ -z "${2:-}" ] && [ -e "$D" ]; then
    echo "ERRORE: $D c'e' gia': le prove non si sovrascrivono" >&2
    exit 2
fi
if [ -n "${2:-}" ]; then
    prima=riletti n=2 # l'ultimo avvio fatto finora, e il numero del prossimo
    while [ -e "$D/riletti-$n" ]; do prima=riletti-$n n=$((n + 1)); done
    if ! cmp -s "$D/$prima/registro.dat" "$run/world/data/redstone_exoframes_frames.dat"; then
        echo "ERRORE: il mondo in $run non e' quello che lo script ha lasciato su questa variante ($D/$prima)" >&2
        exit 2
    fi
fi

# I processi che lavorano in una cartella di versions/ di questo repository, "<pid> <cartella>": un gioco o un server.
giochi() {
    local p dove
    for p in /proc/[0-9]*; do
        dove=$(readlink "$p/cwd" 2>/dev/null) || continue
        case "$dove" in "$root"/versions/*) echo "${p#/proc/} $dove" ;; esac
    done
}
occupato=$(giochi)
if [ -n "$occupato" ]; then
    echo "ERRORE: la macchina e' occupata da un gioco o da un server: $occupato" >&2
    exit 3
fi
porta=$(sed -n 's/^server-port=//p' "$run/server.properties" 2>/dev/null)
if (exec 3<>"/dev/tcp/127.0.0.1/${porta:-25565}") 2>/dev/null; then
    echo "ERRORE: la porta ${porta:-25565} e' occupata" >&2
    exit 3
fi

mkdir -p "$D" "$run/config"
nota() { echo "$*" | tee -a "$D/esito.txt"; }
fatti=0
falliti=()
ok() { fatti=$((fatti + 1)); nota "ok $nome, $1: $2"; }
ko() { fatti=$((fatti + 1)); falliti+=("$nome/$1"); nota "KO $nome, $1: $2"; }

# --- un avvio ---------------------------------------------------------------------------------------------------------
nome=""  # l'avvio in corso, e la sua cartella A
gpid=""  # il Gradle di questo avvio, finche' non e' finito
tpid=""  # chi porta i comandi alla console
vivo() { [ -n "$gpid" ] && kill -0 "$gpid" 2>/dev/null; }
nostri() { giochi | awk -v dove="$run" '$2 == dove { print $1 }'; }

# Ferma con la forza Gradle e il server di questo avvio, e nessun altro.
uccidi() {
    local segno p n
    for segno in TERM KILL; do
        vivo && kill -s "$segno" "$gpid" 2>/dev/null
        for p in $(nostri); do kill -s "$segno" "$p" 2>/dev/null; done
        for n in $(seq 1 30); do
            vivo || [ -n "$(nostri)" ] || return 0
            sleep 1
        done
    done
}
pulisci() {
    trap - EXIT INT TERM
    if vivo; then
        echo stop >>"$A/comandi.txt"
        sleep 5
        uccidi
    fi
    [ -z "$tpid" ] || kill "$tpid" 2>/dev/null
}
trap pulisci EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

# avvia <nome>: 0 quando il server ha scritto "Done ("
avvia() {
    local t0=$SECONDS riga
    nome=$1
    A=$D/$nome
    mkdir -p "$A"
    : >"$A/comandi.txt"
    : >"$A/console.txt"
    rm -f "$run/logs/latest.log" # quello che si legge dopo e' di questo avvio
    printf 'eula=true\n' >"$run/eula.txt"
    mkfifo "$A/in"
    tail -f "$A/comandi.txt" >"$A/in" &
    tpid=$!
    nota "== $nome: avvio alle $(date -u +%H:%M:%S) UTC, mondo $([ -e "$run/world" ] && echo "c'e'" || echo assente)," \
        "config $([ -e "$conf" ] && sha256sum <"$conf" | cut -c1-16 || echo assente)"
    (cd "$root" && exec ./gradlew --console=plain ":$v:runServer") <"$A/in" >"$A/console.txt" 2>&1 &
    gpid=$!
    while :; do
        riga=$(grep -m1 -oE 'Done \([0-9.]+s\)!' "$A/console.txt")
        if [ -n "$riga" ]; then
            ok avvio "$riga dopo $((SECONDS - t0)) s"
            return 0
        fi
        if ! vivo; then
            ko avvio "il server e' uscito prima di \"Done (\", dopo $((SECONDS - t0)) s"
            return 1
        fi
        if [ $((SECONDS - t0)) -ge "$attesa_avvio" ]; then
            ko avvio "\"Done (\" non e' arrivato in $attesa_avvio s"
            return 1
        fi
        sleep "$passo"
    done
}

# chiedi <atteso> <altro> <secondi> <comando>: manda il comando alla console e aspetta una riga nuova che corrisponda
# all'espressione <atteso> (0) o ad <altro> (1); 2 se non arriva. La riga trovata, dal messaggio in poi, in $risposta.
chiedi() {
    local da fine riga
    da=$(wc -l <"$A/console.txt")
    fine=$((SECONDS + $3))
    echo "$4" >>"$A/comandi.txt"
    while :; do
        riga=$(tail -n +"$((da + 1))" "$A/console.txt" | grep -m1 -oE "($1|$2)\$")
        if [ -n "$riga" ]; then
            risposta=$riga
            grep -qE "^($1)\$" <<<"$riga"
            return
        fi
        if ! vivo || [ "$SECONDS" -ge "$fine" ]; then
            risposta="nessuna risposta in $3 s"
            return 2
        fi
        sleep "$passo"
    done
}

# ferma <secondi>: "stop" dalla console, e la fine di Gradle
ferma() {
    local t0=$SECONDS codice forzato=""
    vivo && echo stop >>"$A/comandi.txt"
    while vivo; do
        if [ $((SECONDS - t0)) -ge "$1" ]; then
            forzato=1
            uccidi
            break
        fi
        sleep "$passo"
    done
    wait "$gpid" 2>/dev/null
    codice=$?
    gpid=""
    kill "$tpid" 2>/dev/null
    wait "$tpid" 2>/dev/null
    tpid=""
    rm -f "$A/in"
    if [ -n "$forzato" ]; then
        ko arresto "il server non si e' fermato in $1 s dopo \"stop\": fermato con la forza"
    elif [ "$codice" -ne 0 ]; then
        ko arresto "Gradle e' uscito con $codice"
    elif ! grep -q 'Stopping the server$' "$A/console.txt"; then
        ko arresto "il server si e' fermato da solo: uscita 0, ma nella console manca \"Stopping the server\""
    else
        ok arresto "Gradle e' uscito con 0, $((SECONDS - t0)) s dopo \"stop\""
    fi
}

# stato_config <file di config di prima>: che ne e' stato di quel file, e da quale byte cambia. Se uno dei due file e'
# solo l'inizio dell'altro cmp -l non elenca nulla, e il primo byte diverso e' quello dopo la fine del piu' corto.
stato_config() {
    local byte ora prima
    if cmp -s "$conf" "$qui/$1"; then echo "e' ancora $1"; return; fi
    if [ ! -e "$conf" ]; then echo "non c'e' piu'"; return; fi
    ora=$(stat -c %s "$conf") prima=$(stat -c %s "$qui/$1")
    byte=$(cmp -l "$conf" "$qui/$1" 2>/dev/null | awk '{ print $1; exit }')
    echo "non e' piu' $1: cambia dal byte ${byte:-$(((ora < prima ? ora : prima) + 1))} ($ora byte, prima $prima)"
}
# controlla [config-4b1.json|config-4p3.json]: i controlli di ogni avvio, a server fermo: i log e, se il server e'
# partito con un file di config di prima, che quel file sia ancora quello
controlla() {
    local f n righe altri
    if [ -s "$run/logs/latest.log" ]; then
        cp "$run/logs/latest.log" "$A/latest.log"
    else
        ko latest.log "non c'e', o e' vuoto"
    fi
    for f in latest.log console.txt; do
        [ -e "$A/$f" ] || continue
        python3 -I "$root/tools/check_log.py" client --variant "$v" "$A/$f" >"$A/check_log-${f%.*}.txt" 2>&1
        n=$?
        if [ "$n" -eq 0 ] && [ ! -s "$A/check_log-${f%.*}.txt" ]; then
            ok "$f" "check_log.py esce con 0 e non scrive nulla, su $(wc -l <"$A/$f") righe"
        else
            ko "$f" "check_log.py esce con $n: $(head -n 3 "$A/check_log-${f%.*}.txt" | cut -c1-400)"
        fi
    done
    righe=$(cd "$A" && grep -sn 'Config file' latest.log console.txt)
    if [ -s "$A/latest.log" ]; then
        grep -E '^\[[^]]*\] \[[^]]*/(WARN|ERROR|FATAL)\]' "$A/latest.log" >"$A/avvisi.txt"
        nota "-- $nome: $(wc -l <"$A/avvisi.txt") righe WARN, ERROR o FATAL in latest.log (avvisi.txt)," \
            "$(grep -ci exoframe "$A/avvisi.txt") nominano il mod"
    fi
    if [ -z "$righe" ]; then ok config-log "nessuna riga \"Config file\""; else ko config-log "$righe"; fi
    [ -n "${1:-}" ] || return 0
    altri=$(find "$run/config" -maxdepth 1 -name 'redstone_exoframes*' ! -name redstone_exoframes.json -printf '%f ')
    if cmp -s "$conf" "$qui/$1" && [ -z "$altri" ]; then
        ok config-file "e' ancora $1, byte per byte, e nessun altro file del mod accanto"
    else
        cp "$conf" "$A/config-dopo.json" 2>/dev/null
        ko config-file "$(stato_config "$1"); altri file del mod accanto: ${altri:-nessuno}"
    fi
}
fine() {
    if [ "${#falliti[@]}" -gt 0 ]; then
        nota "FAIL $v: ${#falliti[@]} di $fatti controlli: ${falliti[*]}"
        exit 1
    fi
    nota "OK $v: $fatti controlli, prove in $D"
    exit 0
}

# --- i telai ----------------------------------------------------------------------------------------------------------
UNO='Test passed, count: 1'
NON='Test passed, count: [0-9]+|Test failed'
# selettore <riga di telai.py> [altre condizioni]: l'entita' di quel tipo, con quella identita', in quel punto
selettore() {
    local tipo x y z identita
    read -r tipo x y z identita <<<"$1"
    printf '@e[type=redstone_exoframes:%s,x=%s,y=%s,z=%s,distance=..0.01,nbt={UUID:%s}%s]' \
        "$tipo" "$x" "$y" "$z" "$identita" "${2:-}"
}
# c_e <che cosa> <riga> <etichetta> <secondi>: entro quei secondi quell'entita' c'e', con l'etichetta se la si chiede,
# ed e' la sola del suo tipo
c_e() {
    local tipo=${2%% *} altre="" limite=$((SECONDS + $4))
    [ -z "$3" ] || altre=",tag=$3"
    until chiedi "$UNO" "$NON" 20 "execute if entity $(selettore "$2" "$altre")"; do
        if [ "$SECONDS" -ge "$limite" ]; then
            ko "$1 $tipo" "$risposta"
            return
        fi
        sleep "$passo"
    done
    if ! chiedi "$UNO" "$NON" 20 "execute if entity @e[type=redstone_exoframes:$tipo]"; then
        ko "$1 $tipo" "del suo tipo non ce n'e' una sola: $risposta"
    else
        ok "$1 $tipo" "$risposta"
    fi
}
# due_verifiche: aspetta che il mondo vada avanti di 200 tick, cioe' due verifiche del riallineamento, una ogni 100
due_verifiche() {
    local da="" ora=0 limite=$((SECONDS + 60))
    while [ "$SECONDS" -lt "$limite" ]; do
        chiedi 'The time is [0-9]+' 'Unknown or incomplete command.*' 20 'time query gametime' || break
        ora=${risposta##* }
        da=${da:-$ora}
        if [ $((ora - da)) -ge 200 ]; then
            ok "due verifiche" "il mondo e' andato avanti di $((ora - da)) tick"
            return
        fi
        sleep "$passo"
    done
    ko "due verifiche" "non sono passati 200 tick in 60 s: $risposta"
}
registro() { # <quante voci dello schema 1 i server finora hanno trasformato>
    local detto
    if detto=$(python3 -I "$qui/telai.py" controlla "$run/world" "$1" 2>&1); then
        ok registro "${detto//$'\n'/; }"
    else
        ko registro "$detto"
    fi
    cp "$run/world/data/redstone_exoframes_frames.dat" "$A/registro.dat" 2>/dev/null
}

# rileggi <nome>: l'ultimo avvio, sul mondo con le due entita' salvate
rileggi() {
    local riga quante
    nome=$1
    if ! quante=$(python3 -I "$qui/telai.py" aggiungi "$run/world" 2>&1); then
        ko aggiunta "$quante"
        fine
    fi
    nota "== $nome: aggiunta al registro, a server fermo, una voce dello schema 1, la $quante^a"
    if ! avvia "$nome"; then
        ferma 30
        controlla config-4p3.json
        fine
    fi
    for riga in "${telaio[@]}"; do c_e "riletto dal disco" "$riga" riletto "$attesa_lettura"; done
    due_verifiche
    for riga in "${telaio[@]}"; do c_e "ancora li' dopo" "$riga" riletto 0; done
    ferma "$attesa_fine"
    controlla config-4p3.json
    registro "$quante"
    fine
}

# --- la prova ---------------------------------------------------------------------------------------------------------
nota "$v, $(date -u '+%Y-%m-%d %H:%M:%S') UTC, codice $(git -C "$root" rev-parse --short HEAD 2>/dev/null)" \
    "con $(git -C "$root" status --porcelain -- src build.gradle.kts 2>/dev/null | wc -l) file cambiati in src/"

if [ -n "${2:-}" ]; then
    mapfile -t telaio <"$D/telai.txt"
    rileggi "riletti-$n"
fi

if [ ! -e "$prove/config-nuova.json" ]; then
    rm -rf "$run/world" "$conf"
    if ! avvia nuova; then
        ferma 30
        controlla
        fine
    fi
    sleep "$passo"
    ferma "$attesa_fine"
    controlla
    cp "$conf" "$A/config.json" 2>/dev/null
    if detto=$(python3 -I "$qui/config_vecchia.py" "$A/config.json" "$A" 2>&1); then
        ok config-vecchie "$detto"
    else
        ko config-vecchie "$detto"
    fi
    [ "${#falliti[@]}" -eq 0 ] || fine
    cp "$A/config.json" "$prove/config-nuova.json"
fi

rm -rf "$run/world"
cp "$qui/config-4b1.json" "$conf"
if ! avvia vecchia; then
    ferma 30
    controlla config-4b1.json
    fine
fi
sleep "$passo"
ferma "$attesa_fine"
controlla config-4b1.json

nome=telai
if ! python3 -I "$qui/telai.py" scrivi "$run/world" >"$D/telai.txt" 2>&1; then
    ko scritti "$(tail -n 1 "$D/telai.txt")"
    fine
fi
mapfile -t telaio <"$D/telai.txt"
nota "== telai scritti nel registro, a server fermo: ${telaio[0]}; ${telaio[1]}"
cp "$qui/config-4p3.json" "$conf"
if ! avvia telai; then
    ferma 30
    controlla config-4p3.json
    fine
fi
for riga in "${telaio[@]}"; do
    c_e "nato dal registro" "$riga" "" "$attesa_telai"
    tipo=${riga%% *}
    chiedi "Added tag 'riletto' to .*" 'No entity was found|Target .*' 20 \
        "tag @e[type=redstone_exoframes:$tipo] add riletto" || ko "etichetta $tipo" "$risposta"
done
if chiedi 'Saved the game' 'Unable to save the game.*' 120 'save-all flush'; then
    ok salvataggio "$risposta"
else
    ko salvataggio "$risposta"
fi
ferma "$attesa_fine"
controlla config-4p3.json
registro 1
[ "${#falliti[@]}" -eq 0 ] || fine

rileggi riletti
