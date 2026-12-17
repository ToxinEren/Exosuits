#!/usr/bin/env bash
# La sequenza della parte 4p-1 ("dentro e fuori dal pesante") nel client vero: l'esecuzione A di client_shot.sh con i
# passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh e sul log del server. E' il
# cancello del pesante (design exoframe pesante §6.1): il segnaposto del torso del pesante, che rende il giocatore alto
# 4,95 sui due lati; il secondo renderer GeckoLib, con il suo modello (il segnaposto di design exoframe pesante §4.5) e
# il suo strato delle luci; il secondo tipo di entita', heavy_exoframe, creato dal record del pesante all'uscita con V;
# su 1.20.1-fabric la configurazione dei mixin solo di Fabric, caricata dal client (un errore di mixin finirebbe in
# log-check.txt e fermerebbe l'esecuzione).
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>
#
# Il giocatore resta in creativa, nella finestra di 960x540 con la scala 2. L'esecuzione A ha la mano destra ed
# EXO_SHOT_PLAIN_VIEW=true (design exoframe pesante §10.1): senza ombre, ondeggiamento della vista ed effetti sul campo
# visivo due scatti della stessa scena coincidono, quindi un telaio piazzato si misura per differenza con lo scatto
# senza telaio. Il pesante lo veste "exoframe debug wear heavy scrap" (sei pezzi Rottame e una cella carica, con la
# corporatura del pesante), il telaio di oggi "exoframe debug wear scrap"; "@tieni F1 0.2" nasconde e rimostra
# l'interfaccia, "@tieni F5 0.2" porta la telecamera dalla prima persona a da dietro, poi di fronte, poi di nuovo alla
# prima persona. I posti:
#   F             0,5 -60 0,5, dove si indossa e si piazza;
#   S             0,5 -60 -8,5, l'osservatore dei telai piazzati in F, rivolto a sud;
#   gallerie      soffitti di vetro a y -55 sopra x 24..28, la prima per z -3..3 sull'erba, la seconda per z 7..13
#                 sopra un pavimento di tappeti bianchi (luce 4,9375), con le partenze 22,5 -60 0,5 e 22,5 -60 10,5,
#                 rivolte a est;
#   F2            0,5 -60 30,5, dove il pesante si lascia per la cella, con l'osservatore in 0,5 -60 35,5, rivolto a
#                 nord e con l'inclinazione -20 (il centro della cella sta a circa 22 gradi sopra l'orizzonte), e la
#                 scatola buia attorno ai due.
# Un telaio piazzato in F si toglie (REMOVE) da tre blocchi, con lo sguardo su di lui: "exoframe remove" lo elimina e
# lascia a terra pezzi e cella, che "kill" toglie prima che finisca il ritardo di raccolta. I controlli fatti durante
# l'esecuzione sono comandi "execute if|unless" fra i passi: uno che non riesce ferma client_shot.sh (uscita 1, il
# comando in rcon.log), e la sequenza lo dice con "esecuzione A: client_shot.sh e' uscito con 1".
#
#   1. attesa     "@attendi 12", poi F1: l'interfaccia resta nascosta fino alla fine, e con lei chat e avvisi (vedi
#                 tools/client/README.md, regole degli scatti misurati)
#   2. vuoto      da S, senza telai: lo scatto vuoto
#   3. pesante    in F, rivolto a nord, "debug wear heavy scrap": sul server il giocatore e' alto oltre 4,90 e non fino
#                 a 5,0 (un volume sopra la testa, con e senza intersezione); V tenuto 2 s: l'uscita piazza in F un
#                 heavy_exoframe e nessun telaio di oggi, alto oltre 4,90 e non fino a 5,0 e largo oltre 0,7 e non
#                 fino a 0,9 (il riquadro 0,8 x 4,95); da S lo scatto piazzato-pesante; REMOVE
#   4. oggi       in F, rivolto a nord, "debug place scrap" piazza un telaio di oggi; da S lo scatto piazzato-oggi;
#                 REMOVE
#   5. indossati  in F, rivolto a nord con l'inclinazione 30; un passo avanti e lo stesso tp allineano il corpo alla
#                 testa, come in m4d_shots.sh. Il pesante dipinto di magenta ("debug wear heavy scrap 0 FF00FF
#                 FF00FF"), da dietro: indossato-pesante; il cambio di corporatura ("debug wear scrap 0 FF00FF FF00FF")
#                 e il telaio di oggi dipinto, da dietro: indossato-oggi; "debug wear off"
#   6. soffitti   (design exoframe pesante §10.2) i due soffitti e i tappeti; il pesante dalla prima partenza, W tenuto
#                 3 s: in piedi passa sotto il soffitto a 5 (oltre x 29,5); dalla seconda, W tenuto 3 s: sopra i
#                 tappeti, in piedi, si ferma al bordo (mai oltre x 24,05); Maiusc e W tenuti 8 s: accovacciato passa
#                 (oltre x 29,5); "debug wear off"
#   7. cella      in F2, rivolto a nord, "debug wear heavy scrap" e V tenuto 2 s: il pesante piazzato in F2, con la
#                 cella verso sud; dall'osservatore, di giorno, cella-giorno; nella scatola di pietra chiusa
#                 ("fill -6 -61 24 6 -54 37 minecraft:stone hollow", luce 0 dentro), dopo 8 s, cella-buio; poi
#                 pareti e tetto via (il pavimento resta): l'esecuzione esce dalla scatola prima dei tre scatti finali
#   8. fine       F1 rimostra l'interfaccia; tp in 0,5 -60 -5,5 rivolto a sud: i tre scatti di client_shot.sh partono
#                 dalla prima persona, all'aperto, di giorno
#
# Controlli dopo l'esecuzione, sugli scatti (arm_measure.sh) e sul log del server, ciascuno con il suo riquadro e
# l'immagine sbagliata ma plausibile che rifiuta:
#   sagoma        differenza piazzato-pesante vuoto e differenza piazzato-oggi vuoto: la riga in fondo dei due
#                 riquadri uguale entro ROW_TOL (gli stessi piedi); l'altezza del pesante divisa per quella di oggi fra
#                 SIL_RATIO_MIN e SIL_RATIO_MAX centesimi; il riquadro del pesante entro ROW_TOL pixel per lato da
#                 SIL_RECT. Rifiuta il pesante disegnato a 2,75 invece che a 3 (il rapporto 1,48 [stima]), il disegno
#                 di oggi al posto del pesante (1,00), un pesante piazzato altrove o di un'altra misura
#   indossato     magenta indossato-pesante e magenta indossato-oggi: l'altezza del primo divisa per quella del secondo
#                 fra WORN_RATIO_MIN e WORN_RATIO_MAX centesimi; la riga in cima e quella in fondo del pesante entro
#                 ROW_TOL da quelle di WORN_RECT (la larghezza no: le braccia oscillano, design exoframe pesante
#                 §10.3). Rifiuta il pesante disegnato a 2,75 (1,20 [stima]) e il disegno di oggi con la grandezza
#                 del pesante (0,73 [stima])
#   cella         luci di cella-buio almeno CELL_MIN e lontane da quelle di cella-giorno al piu' un ventesimo di queste
#                 (al buio la cella e' quella di giorno: la luce piena non dipende dalla luce del posto); il riquadro
#                 delle luci di cella-buio dentro CELL_RECT. Rifiuta un pesante senza il suo strato delle luci, o con
#                 la maschera di oggi, che sul segnaposto non accende nulla (0 luci al buio)
#   mosso         le righe "moved wrongly" di server.log, 0: la grandezza del client e quella del server sono la
#                 stessa (il server scrive la riga quando il client si muove dove per lui non si puo', per esempio un
#                 client che crede il pesante piu' basso e passa sotto il soffitto sopra i tappeti)
# Da guardare, non misurati: vuoto e piazzato-* (il pesante grigio e intero, il telaio di oggi piu' basso, nello
# stesso posto), indossato-* (le due tute dipinte, da dietro), cella-* (la cella rossa al centro della schiena, accesa
# al buio). Le regole degli scatti misurati (tools/client/README.md): il primo almeno 12 s dopo il primo passo; tutti
# con l'interfaccia nascosta; nessun oggetto dato al giocatore e nessun "gamemode".
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo; la configurazione dei mixin solo di Fabric
# nei jar la prova il controllo (e3) di check_jars.sh); la portata e gli scarti della mira (gli agganci del mixin di
# Fabric 1.20.1 non cambiano ancora nulla, design exoframe pesante §3.4); le ombre, spente nell'esecuzione A; il pilota
# dalla finestra, il braccio in prima persona, l'oggetto in mano e la testa della tuta del pesante; la morte, il
# rientro, la raccolta e un mondo riaperto con un pesante; le pose a carponi e a nuoto; un secondo giocatore.
#
# Dura circa ... (da misurare).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti valutati anche dopo
# un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh e' uscito con 0 e
# ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano solo se ci sono
# tutti e sette gli scatti. Con M4P1_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli sugli scatti e
# sul server.log che la cartella ha gia' (per fissare soglie e riquadri senza riavviare il client): un log-check.txt
# non vuoto nella cartella fa fallire anche cosi', e la riga finale e' "OK <variante>: scatti in <cartella>
# (esecuzione saltata, solo i controlli)". Uscita 2: uso sbagliato, anche una variante che non e' delle quattro,
# prima di ogni altra cosa (e anche con M4P1_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di client_shot.sh
# (EXO_ACCEPT_EULA obbligatoria); EXO_SHOT_MAIN_HAND ed EXO_SHOT_PLAIN_VIEW le imposta questo script per l'esecuzione,
# qualunque valore abbiano nell'ambiente di chi lo chiama. Istruzioni in tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato cambierebbe l'HUD e la vignetta.
unset EXO_SHOT_CLIENT_PREFS

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
# Una variante che non e' delle quattro esce con 2 prima di ogni altra cosa, anche senza l'esecuzione.
case "$variant" in
    1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge) ;;
    *)
        echo "ERRORE: variante sconosciuta '$variant' (varianti: 1.20.1-forge 1.20.1-fabric 1.21.1-fabric" \
            "1.21.1-neoforge)" >&2
        exit 2
        ;;
esac
u=${EXO_SHOT_USER:-Exo}

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# I riquadri si misurano sulla prima variante, 1.21.1-neoforge, e si scrivono qui con il valore misurato accanto (design
# exoframe pesante §8); finche' sono vuoti il loro controllo scrive il riquadro misurato e da' KO "da misurare".
# Il pesante piazzato in F, visto da S: il riquadro di "differenza piazzato-pesante vuoto".
SIL_RECT=
# Il pesante indossato, dipinto, da dietro: il riquadro di "magenta indossato-pesante", di cui contano la riga in cima
# e quella in fondo.
WORN_RECT=
# Le luci del pesante piazzato in F2, al buio, dall'osservatore: il riquadro di "luci cella-buio" allargato di 8 pixel
# per lato.
CELL_RECT=
# Le luci di cella-buio: la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su
# 1.21.1-neoforge (provvisoria a 10 finche' non e' misurato).
CELL_MIN=10
# I rapporti fra le altezze, in centesimi: il pesante piazzato e quello di oggi visti da S [stima: 1,61 con la
# prospettiva dello scatto]; il pesante e quello di oggi indossati, da dietro [stima: 1,37 con la telecamera a 4 blocchi
# dagli occhi e l'inclinazione 30].
SIL_RATIO_MIN=154
SIL_RATIO_MAX=168
WORN_RATIO_MIN=130
WORN_RATIO_MAX=145
# Pixel di scarto ammessi per una riga o un lato di un riquadro.
ROW_TOL=2
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
W="execute as $u run exoframe debug wear" # seguito da "heavy scrap", "scrap" o "off"
F1="@tieni F1 0.2"                        # nasconde o rimostra l'interfaccia
F5="@tieni F5 0.2"                        # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona
# Toglie il telaio piazzato in F (vedi il commento di testa).
REMOVE=("tp $u 0.5 -60 -2.5 0 15" "@attendi 1" "execute as $u run exoframe remove" "@attendi 0.5"
    "kill @e[type=minecraft:item]")

steps_a=(
    # 1. attesa, poi l'interfaccia nascosta fino alla fine
    "@attendi $FIRST_WAIT" "$F1"
    # 2. vuoto
    "tp $u 0.5 -60 -8.5 0 0" "@attendi 3" "@scatto vuoto"
    # 3. il pesante, indossato e lasciato con V: alto 4,95 sul server (oltre 4,90, non fino a 5,0), poi il telaio
    # piazzato del suo tipo, con il riquadro 0,8 x 4,95
    "tp $u 0.5 -60 0.5 180 0" "$W heavy scrap" "@attendi 2"
    "execute if entity @a[name=$u,x=0,y=-55.1,z=0,dx=0,dy=0,dz=0]"
    "execute unless entity @a[name=$u,x=0,y=-55.0,z=0,dx=0,dy=0,dz=0]"
    "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=0.5,distance=..0.2]"
    "execute unless entity @e[type=redstone_exoframes:exoframe]"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0,y=-55.1,z=0,dx=0,dy=0,dz=0]"
    "execute unless entity @e[type=redstone_exoframes:heavy_exoframe,x=0,y=-55.0,z=0,dx=0,dy=0,dz=0]"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.85,y=-60,z=0,dx=0,dy=0,dz=0]"
    "execute unless entity @e[type=redstone_exoframes:heavy_exoframe,x=0.95,y=-60,z=0,dx=0,dy=0,dz=0]"
    "tp $u 0.5 -60 -8.5 0 0" "@attendi 3" "@scatto piazzato-pesante" "${REMOVE[@]}"
    # 4. il telaio di oggi, piazzato
    "tp $u 0.5 -60 0.5 180 0" "execute as $u run exoframe debug place scrap" "tp $u 0.5 -60 -8.5 0 0" "@attendi 3"
    "@scatto piazzato-oggi" "${REMOVE[@]}"
    # 5. indossati, da dietro, dipinti di magenta: il corpo allineato alla testa (un passo avanti e lo stesso tp), il
    # pesante, poi il cambio di corporatura e il telaio di oggi
    "tp $u 0.5 -60 0.5 180 30" "@tieni w 0.8" "tp $u 0.5 -60 0.5 180 30"
    "$W heavy scrap 0 FF00FF FF00FF" "@attendi 3" "$F5" "@attendi 3" "@scatto indossato-pesante" "$F5" "$F5"
    "$W scrap 0 FF00FF FF00FF" "@attendi 3" "$F5" "@attendi 3" "@scatto indossato-oggi" "$F5" "$F5" "$W off"
    # 6. soffitti (design exoframe pesante §10.2): in piedi sotto 5 passa; sopra i tappeti, in piedi, fermo al bordo;
    # accovacciato passa
    "fill 24 -55 -3 28 -55 3 minecraft:glass" "fill 24 -55 7 28 -55 13 minecraft:glass"
    "fill 24 -60 7 28 -60 13 minecraft:white_carpet"
    "tp $u 22.5 -60 0.5 -90 0" "$W heavy scrap" "@attendi 2" "@tieni w 3"
    "execute if entity @a[name=$u,x=29.5,y=-61,z=-2,dx=20,dy=3,dz=4]"
    "tp $u 22.5 -60 10.5 -90 0" "@attendi 1" "@tieni w 3"
    "execute unless entity @a[name=$u,x=24.05,y=-61,z=6,dx=20,dy=3,dz=8]"
    "@tieni shift+w 8" "execute if entity @a[name=$u,x=29.5,y=-61,z=8,dx=20,dy=3,dz=4]" "$W off"
    # 7. la cella: il pesante lasciato con V in F2, guardato da dietro di giorno e nella scatola buia, da cui si esce
    # prima della fine
    "tp $u 0.5 -60 30.5 180 0" "$W heavy scrap" "@attendi 2" "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=30.5,distance=..0.2]"
    "tp $u 0.5 -60 35.5 180 -20" "@attendi 3" "@scatto cella-giorno"
    "fill -6 -61 24 6 -54 37 minecraft:stone hollow" "@attendi 8" "@scatto cella-buio"
    "fill -6 -60 24 6 -54 37 minecraft:air" "@attendi 2"
    # 8. fine: l'interfaccia visibile, in prima persona, all'aperto, per i tre scatti di client_shot.sh
    "$F1" "tp $u 0.5 -60 -5.5 0 15" "@attendi 4"
)
shots_a=(vuoto piazzato-pesante piazzato-oggi indossato-pesante indossato-oggi cella-giorno cella-buio)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
problems=() # le ragioni di un FAIL, nell'ordine in cui si incontrano
if [ "${M4P1_SOLO_CONTROLLI:-}" != 1 ]; then
    echo "=== $variant m4p1"
    # un'uscita anticipata di client_shot.sh (uso o ambiente sbagliati) non lascia leggere gli avvisi o gli scatti di
    # un'altra esecuzione
    rm -f "$out/log-check.txt"
    for s in "${shots_a[@]}"; do rm -f "$out/$s.png"; done
    # run <nome> <mano> <vista piatta> <cartella> <passi...>: un'esecuzione di client_shot.sh con i valori di
    # EXO_SHOT_MAIN_HAND ed EXO_SHOT_PLAIN_VIEW dati qui, qualunque valore abbiano nell'ambiente
    run() {
        local name=$1 hand=$2 plain=$3 dir=$4 code
        shift 4
        EXO_SHOT_MAIN_HAND=$hand EXO_SHOT_PLAIN_VIEW=$plain bash "$here/client_shot.sh" "$variant" "$dir" "$@"
        code=$?
        [ "$code" -eq 0 ] && return 0
        if [ -s "$dir/log-check.txt" ]; then
            problems+=("esecuzione $name: avvisi del mod fuori elenco in $dir/log-check.txt")
        else
            problems+=("esecuzione $name: client_shot.sh e' uscito con $code")
        fi
        return 1
    }
    run A right true "$out" "${steps_a[@]}"
elif [ -s "$out/log-check.txt" ]; then
    # solo i controlli: gli avvisi del mod dell'esecuzione che ha fatto gli scatti fanno fallire lo stesso
    problems+=("esecuzione A: avvisi del mod fuori elenco in $out/log-check.txt")
fi

# --- controlli sugli scatti e sul log del server --------------------------------------------------------------------
missing=()
for s in "${shots_a[@]}"; do [ -f "$out/$s.png" ] || missing+=("$s"); done

# Gli aiuti delle misure (take_measure, val, box, inside, verdict) e l'elenco failed: tools/client/measure_lib.sh.
source "$here/measure_lib.sh" || exit 2
# ratio <a> <b>: a / b con due decimali, "-" se b non e' positivo.
ratio() { awk -v a="$1" -v b="$2" 'BEGIN { if (b > 0) printf "%.2f", a / b; else printf "-" }'; }
# between <a> <b> <min> <max>: a / b fra min e max centesimi, estremi compresi (b positivo).
between() { [ "$2" -gt 0 ] && [ $(($1 * 100)) -ge $(($3 * $2)) ] && [ $(($1 * 100)) -le $(($4 * $2)) ]; }
# near <d>...: ogni scarto dato e' al piu' ROW_TOL pixel, in un verso o nell'altro.
near() {
    local d
    for d in "$@"; do [ "${d#-}" -le "$ROW_TOL" ] || return 1; done
}
# rect_of <LxA+X+Y>: larghezza, altezza, X e Y del rettangolo in RL, RA, RX e RY.
rect_of() { IFS='x+' read -r RL RA RX RY <<<"$1"; }
# close <a> <b>: a dista da b al piu' un ventesimo di b.
close() {
    local d=$(($1 - $2))
    [ "${d#-}" -le $(($2 / 20)) ]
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

checks() {
    local heavy today dark day moved hl ha hx hy tl ta tx ty rest rect got want measured

    # sagoma: i due telai piazzati in F visti da S, ciascuno per differenza con lo scatto vuoto
    heavy=$(take_measure differenza "$out/piazzato-pesante.png" "$out/vuoto.png")
    today=$(take_measure differenza "$out/piazzato-oggi.png" "$out/vuoto.png")
    box "$today"
    tl=$BL ta=$BA tx=$BX ty=$BY
    box "$heavy"
    hl=$BL ha=$BA hx=$BX hy=$BY
    rest=1
    [ "$hl" -gt 0 ] && [ "$tl" -gt 0 ] && near $((hy + ha - ty - ta)) \
        && between "$ha" "$ta" "$SIL_RATIO_MIN" "$SIL_RATIO_MAX" && rest=0
    rect=1
    if [ -n "$SIL_RECT" ]; then
        rect_of "$SIL_RECT"
        [ "$hl" -gt 0 ] && near $((hx - RX)) $((hy - RY)) $((hx + hl - RX - RL)) $((hy + ha - RY - RA)) && rect=0
    fi
    got="piazzato-pesante $heavy; piazzato-oggi $today; altezze $ha e $ta, rapporto $(ratio "$ha" "$ta");"
    got+=" fondo $((hy + ha)) e $((ty + ta))"
    want="fondo uguale entro $ROW_TOL; rapporto fra $SIL_RATIO_MIN e $SIL_RATIO_MAX centesimi; ogni lato del riquadro"
    want+=" del pesante entro $ROW_TOL pixel da SIL_RECT ${SIL_RECT:-(vuoto)}"
    judge sagoma "$rest" "$rect" "$SIL_RECT" "$got" "$want" "${hl}x${ha}+${hx}+${hy}"

    # indossato: le due tute dipinte, da dietro; contano le altezze, non le larghezze (le braccia oscillano)
    heavy=$(take_measure magenta "$out/indossato-pesante.png")
    today=$(take_measure magenta "$out/indossato-oggi.png")
    box "$today"
    ta=$BA
    box "$heavy"
    hl=$BL ha=$BA hx=$BX hy=$BY
    rest=1
    [ "$hl" -gt 0 ] && between "$ha" "$ta" "$WORN_RATIO_MIN" "$WORN_RATIO_MAX" && rest=0
    rect=1
    if [ -n "$WORN_RECT" ]; then
        rect_of "$WORN_RECT"
        [ "$hl" -gt 0 ] && near $((hy - RY)) $((hy + ha - RY - RA)) && rect=0
    fi
    got="indossato-pesante $heavy; indossato-oggi $today; altezze $ha e $ta, rapporto $(ratio "$ha" "$ta");"
    got+=" cima $hy, fondo $((hy + ha))"
    want="rapporto fra $WORN_RATIO_MIN e $WORN_RATIO_MAX centesimi; la cima e il fondo del pesante entro $ROW_TOL"
    want+=" pixel da quelli di WORN_RECT ${WORN_RECT:-(vuoto)}"
    judge indossato "$rest" "$rect" "$WORN_RECT" "$got" "$want" "${hl}x${ha}+${hx}+${hy}"

    # cella: le luci del pesante piazzato, al buio come di giorno, nel loro riquadro
    dark=$(take_measure luci "$out/cella-buio.png")
    day=$(take_measure luci "$out/cella-giorno.png")
    box "$dark"
    rest=1
    [ "$(val "$dark" luci)" -ge "$CELL_MIN" ] && close "$(val "$dark" luci)" "$(val "$day" luci)" && rest=0
    rect=1
    [ -n "$CELL_RECT" ] && inside "$CELL_RECT" && rect=0
    got="cella-buio $dark; cella-giorno $day"
    want="buio >= $CELL_MIN e |buio - giorno| <= giorno / 20; il riquadro del buio dentro CELL_RECT"
    want+=" ${CELL_RECT:-(vuoto)}"
    measured="nessuna luce"
    [ "$BL" -gt 0 ] && measured="${BL}x${BA}+${BX}+${BY}, allargato di 8 pixel per lato"
    [ "$BL" -gt 0 ] && measured+=" $((BL + 16))x$((BA + 16))+$((BX - 8))+$((BY - 8))"
    judge cella "$rest" "$rect" "$CELL_RECT" "$got" "$want" "$measured"

    # mosso: le righe del server, o una misura non riuscita (log mancante)
    moved=$(grep -c -F 'moved wrongly' "$out/server.log" 2>/dev/null)
    [[ "$moved" =~ ^[0-9]+$ ]] || moved=misura-non-riuscita
    got="righe \"moved wrongly\" in server.log $moved"
    verdict mosso "$([ "$moved" = 0 ] && echo 0 || echo 1)" "$got" \
        "0: la grandezza del client e quella del server sono la stessa"
}

if [ "${#missing[@]}" -eq 0 ]; then
    checks
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
elif [ "${#problems[@]}" -eq 0 ]; then
    problems+=("mancano gli scatti: ${missing[*]}")
fi

if [ "${#problems[@]}" -eq 0 ]; then
    if [ "${M4P1_SOLO_CONTROLLI:-}" = 1 ]; then
        echo "OK $variant: scatti in $out (esecuzione saltata, solo i controlli)"
    else
        echo "OK $variant: scatti in $out"
    fi
    exit 0
fi
reason=$(printf '%s; ' "${problems[@]}")
echo "FAIL $variant: ${reason%; }" >&2
exit 1
