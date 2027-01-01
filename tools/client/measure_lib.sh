# shellcheck shell=bash
# Lo scheletro comune (design exoframe pesante §12.12) delle sequenze del client che controllano gli scatti con
# arm_measure.sh (m3d_shots.sh, m4a_shots.sh, m4b_shots.sh, m4c_shots.sh, m4d_shots.sh, m4e_shots.sh, m4p1_shots.sh,
# m4p2_shots.sh, m4p3_shots.sh), e m4e_shots.sh anche i film con film.py: le esecuzioni di client_shot.sh, le ragioni di
# un FAIL, gli scatti che mancano e l'ultima riga; e gli aiuti che trasformano le righe delle misure in controlli "ok" o
# "KO". Si carica con source dalla sequenza, prima di avviare qualunque cosa; eseguito fa solo la prova dello scheletro,
# degli aiuti e di cio' che le sequenze passano a client_shot.sh, senza client, e stampa "OK measure_lib":
#
#   bash tools/client/measure_lib.sh --selftest
#
# Prima di caricarlo la sequenza imposta here (la sua cartella, che e' anche quella di client_shot.sh), measure (il
# percorso di arm_measure.sh), variant e SOLO, il valore della sua variabile <sequenza>_SOLO_CONTROLLI: con 1 la
# sequenza salta le esecuzioni e rifa' solo i controlli ("solo controlli"). Caricare il file svuota tre elenchi,
# problems (le ragioni di un FAIL, nell'ordine), missing (gli scatti che mancano) e failed (i controlli falliti, per
# nome), azzera due conti, verdicts (i controlli valutati) ed expected (quelli dichiarati), toglie una CLIENT_SHOT
# ereditata e definisce lo scheletro:
#   known_variant <variante>
#       vero se e' una delle quattro; altrimenti lo scrive su stderr ed e' falso. La sequenza la chiama prima di ogni
#       altra cosa, anche in "solo controlli", e se e' falsa esce con 2
#   fresh <cartella> [<scatto>...]
#       toglie log-check.txt e gli scatti dati: un'uscita anticipata di client_shot.sh (uso o ambiente sbagliati), o
#       un'esecuzione che non parte, non lascia leggere quelli di un'altra volta
#   run_shots <nome> <cartella> <passo>...
#       un'esecuzione di client_shot.sh (o dello script in CLIENT_SHOT, che imposta solo la prova, dopo aver caricato il
#       file) con la variante; se esce con un errore ne aggiunge la ragione a problems, con "esecuzione <nome>: "
#       davanti se il nome non e' vuoto, ed e' falso. Le variabili EXO_SHOT_* dell'esecuzione le mette chi chiama,
#       davanti alla chiamata
#   logs_read <nome> <cartella>
#       al posto di run_shots in "solo controlli": e' un problema anche li' un log-check.txt non vuoto (gli avvisi del
#       mod dell'esecuzione che ha fatto gli scatti) e uno che manca. client_shot.sh lo toglie all'inizio e lo scrive
#       in fondo: senza, l'esecuzione si e' fermata prima, o il controllo dei log non e' riuscito, e i suoi log non li
#       ha letti nessuno. E' un problema anche una cartella di un'altra variante, o che non dice di quale: il suo
#       gradle-client.log deve nominare :<variante>:runClient, se no l'ultima riga direbbe OK di una mai provata
#   want_shots <cartella> <prefisso> <scatto>...
#       aggiunge a missing gli scatti che mancano, con il prefisso (per esempio "mancino/") davanti al nome
#   run_checks <funzione> <quanti>
#       chiama la funzione dei controlli se non manca nessuno scatto; altrimenti gli scatti che mancano sono un
#       problema, se non ce n'e' gia' uno. Il secondo argomento dice quanti controlli valuta la sequenza, compresi
#       quelli che valuta dopo, fuori dalla funzione: senza, o se non e' un intero positivo, la funzione non gira e c'e'
#       un "KO run_checks" che lo dice
#   finish <cartella>
#       aggiunge a problems i controlli falliti e, se quelli valutati non sono quanti ne dichiara run_checks,
#       "controlli valutati N, attesi M"; scrive l'ultima riga ed esce: "OK <variante>: scatti in <cartella>" con 0,
#       seguita in "solo controlli" da " (esecuzione saltata, solo i controlli)", oppure "FAIL <variante>: <le ragioni>"
#       su stderr con 1. Il conto serve perche' in bash un errore aritmetico abbandona la funzione dei controlli e lo
#       script riprende dalla riga dopo: i controlli mai valutati non sono falliti, e l'ultima riga direbbe OK. Se
#       mancano degli scatti i controlli non girano, la ragione c'e' gia' e il conto non si guarda
# Gli aiuti delle misure:
#   take_measure <argomenti di arm_measure.sh>
#       stampa la riga della misura, oppure "misura-non-riuscita" se arm_measure.sh esce con un errore
#   val <riga> <nome>
#       stampa il valore dopo "<nome>=" nella riga di una misura, oppure -1 se non c'e'
#   box <riga>
#       mette larghezza, altezza, X e Y del riquadro della misura in BL, BA, BX e BY (tutti 0 se non ce n'e' uno)
#   inside <LxA+X+Y>
#       vero se il riquadro dell'ultima box non e' vuoto e sta dentro il rettangolo dato
#   rect_of <LxA+X+Y>
#       mette larghezza, altezza, X e Y del rettangolo in RL, RA, RX e RY
#   near <tolleranza> <scarto>...
#       vero se ogni scarto dato e' al piu' la tolleranza, in pixel, in un verso o nell'altro
#   close <a> <b>
#       vero se a dista da b al piu' un ventesimo di b
#   by_piece differenza <scatto> <scatto di prima> "<pezzo> <LxA+X+Y> <minimo>"...
#   by_piece colore <scatto> <RRGGBB> "<pezzo> <LxA+X+Y> <minimo>"...
#       la misura nel riquadro di ogni pezzo della tuta: vero se nessuno ha meno pixel del suo minimo. Mette quanti ne
#       ha ognuno in PIECES_GOT, e quanti ne vuole in PIECES_WANT, per la riga del controllo
#   verdict <nome> <0 se vale> <misure> <atteso>
#       stampa "ok <nome>: <misure>" oppure "KO <nome>: <misure> (atteso <atteso>)" e aggiunge il nome a failed; una
#       misura non riuscita fa fallire il controllo comunque. Conta un controllo valutato
#   judge <nome> <0 se il resto vale> <0 se il riquadro vale> <riquadro> <misure> <atteso> <misurato>
#       verdict per un controllo che ha anche un riquadro della sequenza: con il riquadro ancora vuoto (da misurare) il
#       controllo e' KO, e la riga dice il riquadro misurato e se il resto vale
# E, per i controlli del braccio in prima persona (design M3 §13) di m3d_shots.sh e m4p1_shots.sh, quattro aiuti che
# leggono, quando si chiamano, le soglie della sequenza COVER_MIN, COVER_MAX e SAME_FACTOR:
#   criteria_bc <riga>
#       vero se la riga di una sagoma soddisfa i criteri (b) e (c): nulla in mirino, barra e HUD; copertura fra
#       COVER_MIN e COVER_MAX centesimi di punto
#   lower_right <riga>, lower_left <riga>
#       vero se il riquadro della misura (in BL, BA, BX e BY, come dopo box) sta nel quarto in basso a destra, o a
#       sinistra per il mancino: la parte misurabile del criterio (a)
#   not_base_arm <riga>
#       vero se nella riga di "uguali" i pixel uguali per SAME_FACTOR non superano la sagoma: il braccio del gioco non
#       e' disegnato insieme a quello della tuta
# con le attese che quei controlli scrivono: CRITERIA, RIGHT, LEFT e SAME. CRITERIA dice COVER_MIN e COVER_MAX e SAME
# dice SAME_FACTOR, quindi ci sono solo se la sequenza ha impostato le soglie prima di caricare il file.

problems=() # le ragioni di un FAIL, nell'ordine in cui si incontrano
missing=()  # gli scatti che mancano
failed=()   # i controlli falliti, per nome
verdicts=0  # i controlli valutati, una riga di verdict ciascuno
expected=0  # i controlli che la sequenza dichiara a run_checks; vuoto se non girano, e allora finish non li conta
# Una CLIENT_SHOT ereditata farebbe girare un altro script al posto di client_shot.sh senza dirlo: la imposta solo la
# prova, dopo aver caricato il file.
unset CLIENT_SHOT

# --- lo scheletro ---------------------------------------------------------------------------------------------------
known_variant() {
    case "$1" in
        1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge) return 0 ;;
    esac
    echo "ERRORE: variante sconosciuta '$1' (varianti: 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge)" >&2
    return 1
}
fresh() {
    local dir=$1 s
    shift
    rm -f "$dir/log-check.txt"
    for s in "$@"; do rm -f "$dir/$s.png"; done
}
run_shots() {
    local name=$1 dir=$2 code
    shift 2
    bash "${CLIENT_SHOT:-$here/client_shot.sh}" "$variant" "$dir" "$@"
    code=$?
    [ "$code" -eq 0 ] && return 0
    if [ -s "$dir/log-check.txt" ]; then
        problems+=("${name:+esecuzione $name: }avvisi del mod fuori elenco in $dir/log-check.txt")
    else
        problems+=("${name:+esecuzione $name: }client_shot.sh e' uscito con $code")
    fi
    return 1
}
logs_read() {
    local name=$1 log=$2/log-check.txt
    if [ ! -f "$log" ]; then
        problems+=("${name:+esecuzione $name: }manca $log, l'esecuzione non e' arrivata in fondo al controllo dei log")
    elif [ -s "$log" ]; then
        problems+=("${name:+esecuzione $name: }avvisi del mod fuori elenco in $log")
    fi
    # la variante la dice il compito di Gradle che ha avviato il client
    local task=:$variant:runClient
    grep -qsF "$task" "$2/gradle-client.log" \
        || problems+=("${name:+esecuzione $name: }$2 non e' di $variant: gradle-client.log non nomina $task")
}
want_shots() {
    local dir=$1 prefix=$2 s
    shift 2
    for s in "$@"; do [ -f "$dir/$s.png" ] || missing+=("$prefix$s"); done
}
run_checks() {
    expected=""
    if ! [[ "${2:-}" =~ ^[1-9][0-9]*$ ]]; then
        verdict run_checks 1 "il numero dei controlli e' '${2:-}'" "un intero positivo"
    elif [ "${#missing[@]}" -eq 0 ]; then
        expected=$2
        "$1"
    elif [ "${#problems[@]}" -eq 0 ]; then
        problems+=("mancano gli scatti: ${missing[*]}")
    fi
}
finish() {
    local skipped="" reason
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
    [ -z "$expected" ] || [ "$verdicts" -eq "$expected" ] \
        || problems+=("controlli valutati $verdicts, attesi $expected")
    if [ "${#problems[@]}" -eq 0 ]; then
        [ "$SOLO" = 1 ] && skipped=" (esecuzione saltata, solo i controlli)"
        echo "OK $variant: scatti in $1$skipped"
        exit 0
    fi
    reason=$(printf '%s; ' "${problems[@]}")
    echo "FAIL $variant: ${reason%; }" >&2
    exit 1
}

# --- le misure e i controlli ----------------------------------------------------------------------------------------
# Una misura di arm_measure.sh: la sua riga, oppure una parola che fa fallire il controllo che la usa.
take_measure() { bash "$measure" "$@" 2>/dev/null || echo "misura-non-riuscita"; }
# val <riga> <nome>: il valore dopo "<nome>=" nella riga di una misura; -1 se non c'e'. Le parole della riga si leggono
# in un vettore, senza espansione dei percorsi: una parola con * o ? resta com'e'.
val() {
    local w words
    read -r -d '' -a words <<<"$1"
    for w in "${words[@]}"; do
        case "$w" in "$2="*) echo "${w#*=}"; return 0 ;; esac
    done
    echo -1
}
# box <riga>: larghezza, altezza, X e Y del riquadro della misura in BL, BA, BX, BY.
box() {
    local r
    r=$(val "$1" riquadro)
    IFS='x+' read -r BL BA BX BY <<<"$r"
    [[ "$BL" =~ ^[0-9]+$ && "$BA" =~ ^[0-9]+$ && "$BX" =~ ^[0-9]+$ && "$BY" =~ ^[0-9]+$ ]] && return 0
    BL=0 BA=0 BX=0 BY=0
}
# inside <LxA+X+Y>: il riquadro dell'ultima box non e' vuoto e sta dentro il rettangolo dato.
inside() {
    local rl ra rx ry
    IFS='x+' read -r rl ra rx ry <<<"$1"
    [ "$BL" -gt 0 ] && [ "$BX" -ge "$rx" ] && [ "$BY" -ge "$ry" ] && [ $((BX + BL)) -le $((rx + rl)) ] \
        && [ $((BY + BA)) -le $((ry + ra)) ]
}
# rect_of <LxA+X+Y>: larghezza, altezza, X e Y del rettangolo in RL, RA, RX e RY.
rect_of() { IFS='x+' read -r RL RA RX RY <<<"$1"; }
# near <tolleranza> <d>...: ogni scarto dato e' al piu' la tolleranza, in pixel, in un verso o nell'altro.
near() {
    local tol=$1 d
    shift
    for d in "$@"; do [ "${d#-}" -le "$tol" ] || return 1; done
}
# close <a> <b>: a dista da b al piu' un ventesimo di b.
close() {
    local d=$(($1 - $2))
    [ "${d#-}" -le $(($2 / 20)) ]
}
# by_piece differenza|colore <scatto> <l'altro scatto, o il colore> "<pezzo> <LxA+X+Y> <minimo>"...: nel riquadro di
# ogni pezzo la misura e' almeno il suo minimo; una non riuscita vale -1. I pixel in PIECES_GOT, le attese in
# PIECES_WANT.
by_piece() {
    local what=$1 shot=$2 with=$3 field=$1 piece name rect min now short=0
    shift 3
    [ "$what" = colore ] || field=pixel
    PIECES_GOT="" PIECES_WANT=""
    for piece in "$@"; do
        read -r name rect min <<<"$piece"
        now=$(val "$(take_measure "$what" "$shot" "$with" "$rect")" "$field")
        [ "$now" -ge "$min" ] || short=1
        PIECES_GOT+="${PIECES_GOT:+, }$name $now"
        PIECES_WANT+="${PIECES_WANT:+, }$name $min in $rect"
    done
    return "$short"
}
# verdict <nome> <0 se vale> <misure> <atteso>: la riga del controllo; una misura non riuscita lo fa fallire comunque.
verdict() {
    local good=$2
    verdicts=$((verdicts + 1))
    case "$3" in *misura-non-riuscita*) good=1 ;; esac
    if [ "$good" -eq 0 ]; then
        echo "ok $1: $3"
    else
        echo "KO $1: $3 (atteso $4)"
        failed+=("$1")
    fi
}
# judge <nome> <0 se il resto vale> <0 se il riquadro vale> <riquadro> <misure> <atteso> <misurato>: la riga del
# controllo; con il riquadro ancora vuoto (da misurare) il controllo e' KO e la riga dice il riquadro misurato e se il
# resto del controllo vale.
judge() {
    local name=$1 rest=$2 rect=$3 value=$4 got=$5 want=$6 measured=$7 state=KO
    if [ -z "$value" ]; then
        [ "$rest" -eq 0 ] && state=ok
        verdict "$name" 1 "$got" "$want; il riquadro e' da misurare: misurato $measured, il resto del controllo $state"
    else
        verdict "$name" $((rest || rect)) "$got" "$want"
    fi
}

# --- il braccio in prima persona ------------------------------------------------------------------------------------
# Criteri (b) e (c) di design M3 §13 sulla riga di una sagoma: nulla in mirino, barra e HUD della mano principale;
# copertura fra COVER_MIN e COVER_MAX centesimi di punto.
criteria_bc() {
    local c
    c=$(val "$1" copertura)
    [[ "$c" =~ ^[0-9]+\.[0-9][0-9]$ ]] || return 1
    c=$((10#${c/./}))
    [ "$(val "$1" mirino)" -eq 0 ] && [ "$(val "$1" barra)" -eq 0 ] && [ "$(val "$1" hud)" -eq 0 ] \
        && [ "$c" -ge "$COVER_MIN" ] && [ "$c" -le "$COVER_MAX" ]
}
# La parte misurabile del criterio (a): il riquadro nel quarto in basso a destra, o a sinistra per il mancino.
lower_right() { box "$1"; [ "$BL" -gt 0 ] && [ "$BX" -ge 480 ] && [ "$BY" -ge 270 ]; }
lower_left() { box "$1"; [ "$BL" -gt 0 ] && [ $((BX + BL)) -le 480 ] && [ "$BY" -ge 270 ]; }
# Il braccio del gioco non e' disegnato insieme a quello della tuta: la riga di "uguali".
not_base_arm() {
    [ "$(val "$1" sagoma)" -gt 0 ] && [ $(($(val "$1" uguali) * SAME_FACTOR)) -le "$(val "$1" sagoma)" ]
}
# Le attese che quei controlli scrivono. CRITERIA dice COVER_MIN e COVER_MAX, SAME dice SAME_FACTOR: ci sono solo se la
# sequenza ha impostato le soglie prima di caricare il file (con set -u una sequenza che non le ha, come m4a_shots.sh,
# qui si fermerebbe).
if [ -n "${COVER_MIN:-}" ] && [ -n "${COVER_MAX:-}" ]; then
    printf -v CRITERIA 'mirino=0 barra=0 hud=0, copertura fra %d.%02d e %d.%02d' \
        $((COVER_MIN / 100)) $((COVER_MIN % 100)) $((COVER_MAX / 100)) $((COVER_MAX % 100))
fi
RIGHT="riquadro con X >= 480 e Y >= 270"
LEFT="riquadro con X + L <= 480 e Y >= 270"
if [ -n "${SAME_FACTOR:-}" ]; then
    SAME="uguali x $SAME_FACTOR <= sagoma"
fi

# Caricato con source il file finisce qui.
[ "${BASH_SOURCE[0]}" = "$0" ] || return 0

# --- prova dello scheletro (--selftest) -----------------------------------------------------------------------------
# Ogni caso e' una sequenza finta, in una shell sua: carica questo file come le vere, poi al posto di client_shot.sh
# prende uno script finto (CLIENT_SHOT), e tutto cio' che scrive e il codice con cui esce sono quelli attesi. In fondo
# le sequenze vere, anche loro con un client finto. Nessun client parte. Stampa "OK measure_lib" (uscita 0) oppure, per
# ogni caso che fallisce, una riga "FAIL:" con l'atteso e il trovato (uscita 1).
set -u
if [ "$#" -ne 1 ] || [ "$1" != --selftest ]; then
    echo "ERRORE: si carica con source da una sequenza; eseguito vuole --selftest e nessun altro argomento" >&2
    exit 2
fi
unset EXO_SHOT_PLAIN_VIEW COVER_MIN COVER_MAX SAME_FACTOR
here=$(cd "$(dirname "$0")" && pwd)
tmp=$(mktemp -d) || { echo "ERRORE: cartella temporanea non creata" >&2; exit 2; }
trap 'rm -rf "$tmp"' EXIT
# Il client finto, con gli argomenti di client_shot.sh. I suoi passi: "crea <file>", vuoto; "scrive <file>", con una
# riga; "vista", che dice EXO_SHOT_PLAIN_VIEW; "esce <codice>".
cat >"$tmp/client.sh" <<'CLIENT'
for step in "${@:3}"; do
    case "$step" in
        "crea "*) : >"$2/${step#crea }" ;;
        "scrive "*) echo "una riga" >"$2/${step#scrive }" ;;
        vista) echo "vista piatta: ${EXO_SHOT_PLAIN_VIEW-nessuna}" ;;
        "esce "*) exit "${step#esce }" ;;
    esac
done
CLIENT
# L'inizio e la fine di una sequenza finta: la sua cartella e' scatti, e ha un controllo solo, che vale sempre; made_by
# ci mette il log di Gradle di un'esecuzione con la variante data.
start='set -u
here=$1 measure=$1/arm_measure.sh variant=1.21.1-neoforge SOLO=$2
source "$here/measure_lib.sh" || exit 2
CLIENT_SHOT=$3
checks() { verdict controlli 0 girati attesi; }
made_by() { echo "> Task :$1:runClient" >scatti/gradle-client.log; }
'
end='
want_shots scatti "" uno
run_checks checks 1
finish scatti'
wrong=0
# try <nome> <SOLO> <passi della sequenza> <uscita attesa> [<riga attesa>...]: un caso, nella sua cartella vuota. Le
# righe di stderr vengono dopo quelle di stdout, con "stderr: " davanti.
try() {
    local name=$1 solo=$2 body=$3 want_code=$4 want got code
    want=$([ "$#" -lt 5 ] || printf '%s\n' "${@:5}")
    rm -rf "$tmp/caso"
    mkdir -p "$tmp/caso/scatti"
    (cd "$tmp/caso" && bash -c "$start$body" sequenza "$here" "$solo" "$tmp/client.sh") \
        >"$tmp/stdout" 2>"$tmp/stderr"
    code=$?
    got=$(cat "$tmp/stdout"; sed 's/^/stderr: /' "$tmp/stderr")
    [ "$code" -eq "$want_code" ] && [ "$got" = "$want" ] && return
    {
        echo "FAIL: $name: uscita $code, attesa $want_code"
        sed 's/^/  atteso:  /' <<<"$want"
        sed 's/^/  trovato: /' <<<"$got"
    } >&2
    wrong=1
}
ok="OK 1.21.1-neoforge: scatti in scatti"
fail="stderr: FAIL 1.21.1-neoforge:"

try "caricato da chi ha --selftest per primo argomento" "" \
    'set -- --selftest; source "$here/measure_lib.sh"; echo caricato' 0 caricato
try "le quattro varianti" "" \
    'for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do known_variant "$v" || echo "$v"; done' 0
try "una variante sconosciuta" 1 'known_variant 1.19.2-forge || exit 2' 2 "stderr: ERRORE: variante sconosciuta \
'1.19.2-forge' (varianti: 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge)"

try "un'esecuzione riuscita" "" 'run_shots "" scatti "crea uno.png" "crea log-check.txt"'"$end" 0 \
    "ok controlli: girati" "$ok"
try "un'uscita con 3" "" 'run_shots "" scatti "crea uno.png" "esce 3"'"$end" 1 \
    "ok controlli: girati" "$fail client_shot.sh e' uscito con 3"
try "un'uscita con 3, con il nome: quella dopo non parte" "" \
    'run_shots A scatti "crea uno.png" "esce 3" && run_shots B scatti vista'"$end" 1 \
    "ok controlli: girati" "$fail esecuzione A: client_shot.sh e' uscito con 3"
try "gli avvisi del mod" "" 'run_shots "" scatti "crea uno.png" "scrive log-check.txt" "esce 1"'"$end" 1 \
    "ok controlli: girati" "$fail avvisi del mod fuori elenco in scatti/log-check.txt"
try "gli avvisi del mod, con il nome" "" \
    'run_shots A scatti "crea uno.png" && run_shots B scatti "scrive log-check.txt" "esce 1"'"$end" 1 \
    "ok controlli: girati" "$fail esecuzione B: avvisi del mod fuori elenco in scatti/log-check.txt"
try "un'uscita subito, con lo scatto e gli avvisi di una volta prima" "" \
    'touch scatti/uno.png; echo vecchia >scatti/log-check.txt; fresh scatti uno; run_shots "" scatti "esce 2"'"$end" \
    1 "$fail client_shot.sh e' uscito con 2"
try "una variabile EXO_SHOT_* davanti alla chiamata, solo per quella" "" \
    'EXO_SHOT_PLAIN_VIEW=true run_shots "" scatti vista; run_shots "" scatti vista' 0 \
    "vista piatta: true" "vista piatta: nessuna"
try "senza CLIENT_SHOT, client_shot.sh di here con la variante, la cartella e i passi" "" \
    'unset CLIENT_SHOT; here=$PWD; echo "printf \"[%s]\" \"\$@\"" >client_shot.sh
    run_shots "" scatti uno "d u e"' 0 "[1.21.1-neoforge][scatti][uno][d u e]"
try "una CLIENT_SHOT ereditata non conta: client_shot.sh di here" "" \
    'export CLIENT_SHOT; source "$here/measure_lib.sh"; here=$PWD; echo "echo quello di here" >client_shot.sh
    run_shots "" scatti "crea uno.png"; ls scatti' 0 "quello di here"

try "solo controlli, log-check.txt vuoto" 1 \
    'made_by $variant; touch scatti/uno.png scatti/log-check.txt; logs_read "" scatti; logs_read A scatti'"$end" 0 \
    "ok controlli: girati" "$ok (esecuzione saltata, solo i controlli)"
try "solo controlli, log-check.txt non vuoto" 1 \
    'made_by $variant; touch scatti/uno.png; echo riga >scatti/log-check.txt; logs_read "" scatti
    logs_read A scatti'"$end" 1 \
    "ok controlli: girati" "$fail avvisi del mod fuori elenco in scatti/log-check.txt; esecuzione A: avvisi del mod \
fuori elenco in scatti/log-check.txt"
try "solo controlli, log-check.txt che manca" 1 \
    'made_by $variant; touch scatti/uno.png; logs_read "" scatti; logs_read A scatti'"$end" 1 \
    "ok controlli: girati" "$fail manca scatti/log-check.txt, l'esecuzione non e' arrivata in fondo al controllo dei \
log; esecuzione A: manca scatti/log-check.txt, l'esecuzione non e' arrivata in fondo al controllo dei log"
try "solo controlli, la cartella di un'altra variante" 1 \
    'made_by 1.20.1-fabric; touch scatti/uno.png scatti/log-check.txt; logs_read "" scatti
    logs_read A scatti'"$end" 1 "ok controlli: girati" "$fail scatti non e' di 1.21.1-neoforge: gradle-client.log non \
nomina :1.21.1-neoforge:runClient; esecuzione A: scatti non e' di 1.21.1-neoforge: gradle-client.log non nomina \
:1.21.1-neoforge:runClient"
try "solo controlli, una cartella che non dice di quale variante e'" 1 \
    'touch scatti/uno.png scatti/log-check.txt; logs_read "" scatti'"$end" 1 "ok controlli: girati" \
    "$fail scatti non e' di 1.21.1-neoforge: gradle-client.log non nomina :1.21.1-neoforge:runClient"

try "scatti che mancano: i controlli non girano, e il conto non aggiunge una ragione" "" \
    'mkdir scatti/mancino; touch scatti/mancino/due.png; want_shots scatti/mancino mancino/ due tre'"$end" 1 \
    "$fail mancano gli scatti: mancino/tre uno"
try "scatti che mancano, e un controllo valutato dopo run_checks: nemmeno" "" \
    'want_shots scatti "" uno; run_checks checks 2; verdict dopo 0 misura attesa; finish scatti' 1 \
    "ok dopo: misura" "$fail mancano gli scatti: uno"
try "controlli falliti" "" 'checks() { verdict a 1 misura altra; verdict b 0 misura misura; verdict c 1 misura altra; }
    run_checks checks 3; problems+=("una ragione"); finish scatti' 1 "KO a: misura (atteso altra)" "ok b: misura" \
    "KO c: misura (atteso altra)" "$fail una ragione; controlli falliti: a c"

# Un errore aritmetico abbandona la funzione dei controlli, e bash riprende dalla riga dopo: finish. Il messaggio di
# bash, che cambia con la versione, il caso lo butta.
try "un errore aritmetico a meta' dei controlli" "" \
    'checks() { verdict a 0 misura attesa; verdict b $((1 / 0)) misura attesa; verdict c 1 misura attesa; }
run_checks checks 3 2>/dev/null
finish scatti' 1 "ok a: misura" "$fail controlli valutati 1, attesi 3"
try "un controllo in piu' di quelli dichiarati" "" 'run_checks checks 1; checks; finish scatti' 1 \
    "ok controlli: girati" "ok controlli: girati" "$fail controlli valutati 2, attesi 1"
try "un controllo senza run_checks" "" 'checks; finish scatti' 1 \
    "ok controlli: girati" "$fail controlli valutati 1, attesi 0"
try "una sequenza senza controlli" "" 'finish scatti' 0 "$ok"
try "run_checks senza il numero dei controlli, o con uno che non e' un intero positivo" "" \
    'run_checks checks; for n in 0 -1 1.5 uno; do run_checks checks "$n"; done; finish scatti' 1 \
    "KO run_checks: il numero dei controlli e' '' (atteso un intero positivo)" \
    "KO run_checks: il numero dei controlli e' '0' (atteso un intero positivo)" \
    "KO run_checks: il numero dei controlli e' '-1' (atteso un intero positivo)" \
    "KO run_checks: il numero dei controlli e' '1.5' (atteso un intero positivo)" \
    "KO run_checks: il numero dei controlli e' 'uno' (atteso un intero positivo)" \
    "$fail controlli falliti: run_checks run_checks run_checks run_checks run_checks"
try "i conti con set -euo pipefail" "" 'set -euo pipefail; run_shots "" scatti "crea uno.png"'"$end" 0 \
    "ok controlli: girati" "$ok"

try "CRITERIA da COVER_MIN e COVER_MAX" "" \
    'for c in 300,1400 305,999; do
        COVER_MIN=${c%,*} COVER_MAX=${c#*,}; source "$here/measure_lib.sh"; echo "$CRITERIA"
    done' 0 \
    "mirino=0 barra=0 hud=0, copertura fra 3.00 e 14.00" "mirino=0 barra=0 hud=0, copertura fra 3.05 e 9.99"
try "close" "" 'for n in 94 95 105 106; do if close "$n" 100; then echo "$n"; fi; done' 0 95 105
try "rect_of e near" "" 'rect_of 12x34+5+6; echo "$RL $RA $RX $RY"
    for d in 2 -2 3 -3; do if near 2 0 "$d"; then echo "$d"; fi; done' 0 "12 34 5 6" 2 -2
try "by_piece" "" 'echo "case \"\$1 \$2 \$3\" in
        \"differenza dopo prima\") echo pixel=\${4%x*} ;; \"colore dopo 80C71F\") echo colore=\${4%x*} ;; *) exit 1 ;;
    esac" >misura.sh; measure=misura.sh
    for m in "differenza dopo prima 4 7" "differenza dopo prima 5 7" "colore dopo 80C71F 4 7" "colore dopo 80C71F 4 8" \
        "colore dopo prima 0 0"; do
        read -r what shot with a b <<<"$m"
        if by_piece "$what" "$shot" "$with" "uno 4x1+0+0 $a" "due 7x1+0+1 $b"; then echo vero; else echo falso; fi
        echo "$PIECES_GOT; $PIECES_WANT"
    done' 0 vero "uno 4, due 7; uno 4 in 4x1+0+0, due 7 in 7x1+0+1" \
    falso "uno 4, due 7; uno 5 in 4x1+0+0, due 7 in 7x1+0+1" vero "uno 4, due 7; uno 4 in 4x1+0+0, due 7 in 7x1+0+1" \
    falso "uno 4, due 7; uno 4 in 4x1+0+0, due 8 in 7x1+0+1" falso "uno -1, due -1; uno 0 in 4x1+0+0, due 0 in 7x1+0+1"
try "judge" "" 'judge a 0 0 1x1+0+0 misura attesa 1x1+0+0; judge b 0 1 1x1+0+0 misura attesa 2x2+0+0
    judge c 1 0 1x1+0+0 misura attesa 1x1+0+0; judge d 0 1 "" misura attesa 2x2+0+0
    judge e 1 1 "" misura attesa 2x2+0+0; echo "${failed[*]}"' 0 "ok a: misura" "KO b: misura (atteso attesa)" \
    "KO c: misura (atteso attesa)" \
    "KO d: misura (atteso attesa; il riquadro e' da misurare: misurato 2x2+0+0, il resto del controllo ok)" \
    "KO e: misura (atteso attesa; il riquadro e' da misurare: misurato 2x2+0+0, il resto del controllo KO)" "b c d e"
try "una misura che non riesce, e un riquadro vuoto" "" 'm=$(take_measure luci scatti/non-c-e.png); echo "$m"
    val "$m" luci; verdict a 0 "$m" attesa; BL=9 BA=9 BX=9 BY=9; box "$m"; echo "$BL $BA $BX $BY"
    for r in 9x9+1+1 9x9+0+1 9x9+1+0 9x9+2+1 9x9+1+2 0x0+3+3; do
        box "riquadro=$r"; if inside 9x9+1+1; then echo "$r"; fi
    done' 0 misura-non-riuscita -1 "KO a: misura-non-riuscita (atteso attesa)" "0 0 0 0" 9x9+1+1
try "criteria_bc e not_base_arm" "" 'COVER_MIN=300 COVER_MAX=1400 SAME_FACTOR=4
    for m in "0 0 0 3.00" "0 0 0 14.00" "1 0 0 5.00" "0 1 0 5.00" "0 0 1 5.00" "0 0 0 2.99" "0 0 0 14.01"; do
        read -r a b c d <<<"$m"; if criteria_bc "mirino=$a barra=$b hud=$c copertura=$d"; then echo "$m"; fi
    done
    for m in "100 25" "100 26" "0 0"; do
        read -r a b <<<"$m"; if not_base_arm "sagoma=$a uguali=$b"; then echo "$m"; fi
    done
    if criteria_bc misura-non-riuscita || not_base_arm misura-non-riuscita; then echo guasta; fi' 0 \
    "0 0 0 3.00" "0 0 0 14.00" "100 25"

# Le sequenze vere, tutte, in una copia della loro cartella con un client_shot.sh finto, che scrive con quale
# EXO_SHOT_PRESET_FILE parte: mai quello di chi chiama la sequenza, che metterebbe nel suo mondo dei preset che lei non
# si aspetta. Una sequenza che non arriva a chiamarlo fallisce, con cio' che ha detto: m4p1_shots.sh, m4p3_shots.sh e
# m4e_shots.sh vogliono numpy, m4e_shots.sh anche ffmpeg.
mkdir -p "$tmp/tools/client"
cp "$here"/*.sh "$here"/*.py "$tmp/tools/client/"
cp "$here/../nbt.py" "$tmp/tools/"
echo 'echo "${EXO_SHOT_PRESET_FILE:-nessuno}" >>"$(dirname "$0")/preset.txt"' >"$tmp/tools/client/client_shot.sh"
# Una <SEQUENZA>_SOLO_CONTROLLI di chi lancia la prova farebbe saltare alla sua sequenza il client.
while read -r name; do unset -v "$name"; done < <(compgen -e | grep '_SOLO_CONTROLLI$')
for sequence in "$tmp"/tools/client/m*_shots.sh; do
    rm -rf "$tmp/caso" "$tmp/tools/client/preset.txt"
    EXO_SHOT_PRESET_FILE=/di/chi/chiama.dat bash "$sequence" 1.21.1-neoforge "$tmp/caso" >"$tmp/stdout" 2>"$tmp/stderr"
    if [ ! -s "$tmp/tools/client/preset.txt" ]; then
        echo "FAIL: $(basename "$sequence") non chiama client_shot.sh: $(head -n 1 "$tmp/stderr")" >&2
        wrong=1
    elif grep -qxF /di/chi/chiama.dat "$tmp/tools/client/preset.txt"; then
        echo "FAIL: $(basename "$sequence") da' a client_shot.sh l'EXO_SHOT_PRESET_FILE di chi la chiama" >&2
        wrong=1
    fi
done

[ "$wrong" -eq 0 ] || exit 1
echo "OK measure_lib"
