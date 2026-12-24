# shellcheck shell=bash
# Lo scheletro comune delle sequenze del client che controllano gli scatti con arm_measure.sh (m3d_shots.sh,
# m4a_shots.sh, m4b_shots.sh, m4c_shots.sh, m4d_shots.sh, m4p1_shots.sh, m4p2_shots.sh; design exoframe pesante
# §12.12): le esecuzioni di client_shot.sh, le ragioni di un FAIL, gli scatti che mancano e l'ultima riga; e gli aiuti
# che trasformano le righe delle misure in controlli "ok" o "KO". Si carica con source dalla sequenza, prima di avviare
# qualunque cosa; eseguito fa solo la prova dello scheletro, senza client, e stampa "OK measure_lib":
#
#   bash tools/client/measure_lib.sh --selftest
#
# Prima di caricarlo la sequenza imposta here (la sua cartella, che e' anche quella di client_shot.sh), measure (il
# percorso di arm_measure.sh), variant e SOLO, il valore della sua variabile <sequenza>_SOLO_CONTROLLI: con 1 la
# sequenza salta le esecuzioni e rifa' solo i controlli ("solo controlli"). Caricare il file svuota tre elenchi,
# problems (le ragioni di un FAIL, nell'ordine), missing (gli scatti che mancano) e failed (i controlli falliti, per
# nome), toglie una CLIENT_SHOT ereditata e definisce lo scheletro:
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
#       in fondo: senza, l'esecuzione si e' fermata prima e i suoi log non li ha letti nessuno
#   want_shots <cartella> <prefisso> <scatto>...
#       aggiunge a missing gli scatti che mancano, con il prefisso (per esempio "mancino/") davanti al nome
#   run_checks <funzione>
#       chiama la funzione dei controlli se non manca nessuno scatto; altrimenti gli scatti che mancano sono un
#       problema, se non ce n'e' gia' uno
#   finish <cartella>
#       aggiunge a problems i controlli falliti, scrive l'ultima riga ed esce: "OK <variante>: scatti in <cartella>" con
#       0, seguita in "solo controlli" da " (esecuzione saltata, solo i controlli)", oppure "FAIL <variante>: <le
#       ragioni>" su stderr con 1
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
#   verdict <nome> <0 se vale> <misure> <atteso>
#       stampa "ok <nome>: <misure>" oppure "KO <nome>: <misure> (atteso <atteso>)" e aggiunge il nome a failed; una
#       misura non riuscita fa fallire il controllo comunque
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
        problems+=("${name:+esecuzione $name: }manca $log, l'esecuzione non e' arrivata al controllo dei log")
    elif [ -s "$log" ]; then
        problems+=("${name:+esecuzione $name: }avvisi del mod fuori elenco in $log")
    fi
}
want_shots() {
    local dir=$1 prefix=$2 s
    shift 2
    for s in "$@"; do [ -f "$dir/$s.png" ] || missing+=("$prefix$s"); done
}
run_checks() {
    if [ "${#missing[@]}" -eq 0 ]; then
        "$1"
    elif [ "${#problems[@]}" -eq 0 ]; then
        problems+=("mancano gli scatti: ${missing[*]}")
    fi
}
finish() {
    local skipped="" reason
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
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
# verdict <nome> <0 se vale> <misure> <atteso>: la riga del controllo; una misura non riuscita lo fa fallire comunque.
verdict() {
    local good=$2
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
# prende uno script finto (CLIENT_SHOT), e tutto cio' che scrive e il codice con cui esce sono quelli attesi. Nessun
# client parte. Stampa "OK measure_lib" (uscita 0) oppure, per ogni caso che fallisce, una riga "FAIL:" con l'atteso e
# il trovato (uscita 1).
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
# L'inizio e la fine di una sequenza finta: la sua cartella e' scatti, e i suoi controlli dicono solo di girare.
start='set -u
here=$1 measure=$1/arm_measure.sh variant=1.21.1-neoforge SOLO=$2
source "$here/measure_lib.sh" || exit 2
CLIENT_SHOT=$3
checks() { echo "controlli girati"; }
'
end='
want_shots scatti "" uno
run_checks checks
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
    "controlli girati" "$ok"
try "un'uscita con 3" "" 'run_shots "" scatti "crea uno.png" "esce 3"'"$end" 1 \
    "controlli girati" "$fail client_shot.sh e' uscito con 3"
try "un'uscita con 3, con il nome: quella dopo non parte" "" \
    'run_shots A scatti "crea uno.png" "esce 3" && run_shots B scatti vista'"$end" 1 \
    "controlli girati" "$fail esecuzione A: client_shot.sh e' uscito con 3"
try "gli avvisi del mod" "" 'run_shots "" scatti "crea uno.png" "scrive log-check.txt" "esce 1"'"$end" 1 \
    "controlli girati" "$fail avvisi del mod fuori elenco in scatti/log-check.txt"
try "gli avvisi del mod, con il nome" "" \
    'run_shots A scatti "crea uno.png" && run_shots B scatti "scrive log-check.txt" "esce 1"'"$end" 1 \
    "controlli girati" "$fail esecuzione B: avvisi del mod fuori elenco in scatti/log-check.txt"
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
    'touch scatti/uno.png scatti/log-check.txt; logs_read "" scatti; logs_read A scatti'"$end" 0 \
    "controlli girati" "$ok (esecuzione saltata, solo i controlli)"
try "solo controlli, log-check.txt non vuoto" 1 \
    'touch scatti/uno.png; echo riga >scatti/log-check.txt; logs_read "" scatti; logs_read A scatti'"$end" 1 \
    "controlli girati" "$fail avvisi del mod fuori elenco in scatti/log-check.txt; esecuzione A: avvisi del mod fuori \
elenco in scatti/log-check.txt"
try "solo controlli, log-check.txt che manca" 1 \
    'touch scatti/uno.png; logs_read "" scatti; logs_read A scatti'"$end" 1 \
    "controlli girati" "$fail manca scatti/log-check.txt, l'esecuzione non e' arrivata al controllo dei log; \
esecuzione A: manca scatti/log-check.txt, l'esecuzione non e' arrivata al controllo dei log"

try "scatti che mancano: i controlli non girano" "" \
    'mkdir scatti/mancino; touch scatti/mancino/due.png; want_shots scatti/mancino mancino/ due tre'"$end" 1 \
    "$fail mancano gli scatti: mancino/tre uno"
try "controlli falliti" "" 'verdict a 1 misura altra; verdict b 0 misura misura; verdict c 1 misura altra
    problems+=("una ragione"); finish scatti' 1 "KO a: misura (atteso altra)" "ok b: misura" \
    "KO c: misura (atteso altra)" "$fail una ragione; controlli falliti: a c"

try "CRITERIA da COVER_MIN e COVER_MAX" "" \
    'for c in 300,1400 305,999; do
        COVER_MIN=${c%,*} COVER_MAX=${c#*,}; source "$here/measure_lib.sh"; echo "$CRITERIA"
    done' 0 \
    "mirino=0 barra=0 hud=0, copertura fra 3.00 e 14.00" "mirino=0 barra=0 hud=0, copertura fra 3.05 e 9.99"
try "close" "" 'for n in 94 95 105 106; do if close "$n" 100; then echo "$n"; fi; done' 0 95 105
try "rect_of e near" "" 'rect_of 12x34+5+6; echo "$RL $RA $RX $RY"
    for d in 2 -2 3 -3; do if near 2 0 "$d"; then echo "$d"; fi; done' 0 "12 34 5 6" 2 -2
try "judge" "" 'judge a 0 0 1x1+0+0 misura attesa 1x1+0+0; judge b 0 1 1x1+0+0 misura attesa 2x2+0+0
    judge c 1 0 1x1+0+0 misura attesa 1x1+0+0; judge d 0 1 "" misura attesa 2x2+0+0
    judge e 1 1 "" misura attesa 2x2+0+0; echo "${failed[*]}"' 0 "ok a: misura" "KO b: misura (atteso attesa)" \
    "KO c: misura (atteso attesa)" \
    "KO d: misura (atteso attesa; il riquadro e' da misurare: misurato 2x2+0+0, il resto del controllo ok)" \
    "KO e: misura (atteso attesa; il riquadro e' da misurare: misurato 2x2+0+0, il resto del controllo KO)" "b c d e"

[ "$wrong" -eq 0 ] || exit 1
echo "OK measure_lib"
