#!/usr/bin/env bash
# La sequenza della parte 4p-3 ("l'arte del pesante") nel client vero: un'esecuzione di client_shot.sh con i passi qui
# sotto, e poi i controlli che lo script fa da se' sugli scatti con suit_reference.py e arm_measure.sh. Dice se il gioco
# disegna cio' che c'e' nei file della grafica (design exoframe pesante §14.9): quattro pesanti in fila, senza pezzi e
# armati, integri e rotti, accesi e spenti, da davanti e da dietro, di giorno e al buio, e gli occhi da vicino, contro
# le stesse tute disegnate da suit_reference.py a partire da quei file.
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4p3_shots.sh <variante> <cartella>
#
# Finestra 960x540, scala dell'interfaccia 2, mano destra ed EXO_SHOT_PLAIN_VIEW=true, che toglie le ombre,
# l'ondeggiamento della vista e gli effetti sul campo visivo (design exoframe pesante §10.1): il riferimento non li
# disegna. Il giocatore e' in creativa. I posti:
#   la fila       a z 30,5, i piedi a y -60, rivolta a nord; da davanti A sta a destra, da dietro a sinistra:
#                   A   x -5,5   senza pezzi, con una cella carica: accesa
#                   B   x -1,5   con tutti i pezzi di Rottame, stato visivo 0 (integri), con una cella carica: accesa
#                   C   x 2,5    con tutti i pezzi di Rottame, stato visivo 3 (rotti), con la cella a 0 RE: spenta
#                   D   x 6,5    senza pezzi e senza cella: spenta
#   chi guarda    in piedi su un pilastro di pietra alto 3, cioe' con gli occhi all'altezza della visiera, a otto
#                 blocchi dalla fila e con l'inclinazione 10: davanti (FRONT) e dietro (BACK)
#   gli occhi     su un terzo pilastro, a quattro blocchi da B (EYES)
# Un comando che non riesce ferma client_shot.sh (uscita 1, il comando in rcon.log), e la sequenza lo dice con
# "client_shot.sh e' uscito con 1".
#
#   1. attesa      "@attendi 12": la riga in chat del "gamemode creative" di client_shot.sh e l'avviso "Chat messages
#                  can't be verified" spariscono prima del primo scatto misurato (tools/client/README.md, regole degli
#                  scatti misurati). Poi F1 toglie l'interfaccia: la mano coprirebbe le gambe di una tuta
#   2. vuote       i pilastri davanti e dietro, e le due viste senza tute, vuota-retro e poi vuota-fronte: lo sfondo su
#                  cui il riferimento disegna la fila. In quest'ordine, perche' sulla 1.20.1 l'ultima riga di chunk
#                  dell'orizzonte si vede solo se quella dopo era gia' caricata quando chi guarda arriva, e la carica
#                  chi passa prima dal pilastro dietro, un chunk piu' a sud
#   3. la fila     A e C il giocatore li indossa ("exoframe debug wear heavy", che mette sempre una cella carica; a C la
#                  svuota "exoframe debug energy 0", che vale solo sul telaio addosso) e ne esce tenendo V: restano
#                  piazzati li'. B e D li piazza "exoframe debug place heavy", B con la cella carica e D senza. Poi un
#                  "execute if entity" per ciascuno: "debug place" senza posto risponde con un errore e conta come
#                  riuscito. Che C sia spento lo dicono i controlli: acceso, li farebbe cadere tutti tranne occhi
#   4. giorno      fila-fronte e fila-retro
#   5. occhi       il terzo pilastro e occhi-giorno; F1 rimette l'interfaccia, e una scatola di pietra, con luce 0
#                  dentro, chiude la fila e i pilastri ("fill ... outline": "hollow" svuoterebbe anche l'interno, e chi
#                  guarda cadrebbe); 8 s dopo, occhi-buio
#   6. buio        via il terzo pilastro, che da davanti copre B; buio-fronte e buio-retro
#   7. fine        tp in 0,5 -60 -5,5 rivolto a sud, e la scatola si apre: i tre scatti di client_shot.sh partono dalla
#                  prima persona, con l'interfaccia visibile, all'aperto, di giorno
#
# Controlli sugli scatti, ciascuno con dove guarda e l'immagine sbagliata ma plausibile che rifiuta. Il riferimento sono
# le quattro tute disegnate da suit_reference.py, viste dallo stesso posto dello scatto:
#   fronte        suit_reference.py compare fila-fronte vuota-fronte, lo scatto intero: al piu' REF_MAX pixel sbagliati,
#                 su almeno REF_FRONT_MIN della fila (un riferimento vuoto non ne avrebbe di sbagliati contro uno scatto
#                 senza tute). Rifiuta una tuta che manca o che sta altrove; forme, rotazioni, UV, colori o stato visivo
#                 che non sono quelli dei file; una tuta spenta con le luci accese
#   retro         lo stesso con fila-retro e vuota-retro, su almeno REF_BACK_MIN
#   luci-fronte   suit_reference.py lights buio-fronte: ci sono tutte le luci del riferimento (mancanti=0), nessun'altra
#                 (fuori=0), e il riferimento ne ha almeno una; e arm_measure.sh braci nella meta' dello schermo di C e
#                 D (OFF_FRONT_RECT), zero. Rifiuta una luce che manca, una di troppo, una tuta spenta che brilla, anche
#                 solo del rosso quasi nero delle luci spente disegnate a luce piena, e uno scatto di giorno al posto
#                 di quello al buio
#   luci-retro    lo stesso con buio-retro e OFF_BACK_RECT
#   occhi         suit_reference.py lights occhi-buio e occhi-giorno, nel riquadro degli occhi di B (EYES_RECT): in
#                 ognuno dei due tutte le luci del riferimento, nessun'altra, e almeno una. Rifiuta gli occhi che non
#                 sono rossi o che al buio non brillano, e una maschera senza occhi, che non ha luci da aspettarsi
# Da guardare, non misurati: fila-* e occhi-giorno (come si vede il pesante: i pistoni, le piastre inclinate, C rotto
# accanto a B integro), buio-* e occhi-buio (quanto spiccano le sue luci: la cella dietro le lamelle della schiena, gli
# occhi nella fessura dell'elmo, le spie di A).
# Le regole degli scatti misurati (tools/client/README.md): il primo piu' di 12 s dopo il primo passo; al buio
# l'interfaccia resta visibile, e non copre nessuna luce. E' un margine: client_shot.sh rifiuta uno scatto con meno di
# 64 colori, e questi ne hanno piu' di 200 anche fuori dall'interfaccia. Nessuno scatto misurato di giorno dopo la
# scatola, perche' la vignetta del buio impiega 20 s a sparire.
#
# Non prova: che i file della grafica siano giusti, perche' il riferimento li legge (li provano i JUnit e
# tools/check_art.sh); quale di due facce sullo stesso piano si veda; gli stati visivi 1 e 2; una tuta indossata, che si
# muove, il suo pilota e il braccio in prima persona (m4p1_shots.sh); l'anteprima e l'icona (m4p2_shots.sh); il jar di
# produzione (il client gira nell'ambiente di sviluppo); un secondo giocatore.
#
# Dura circa due minuti e mezzo a cache calde (misurati 144 s su 1.21.1-neoforge e 149 s su 1.20.1-forge: 137 e 142 s
# l'esecuzione di client_shot.sh, il resto i controlli).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, cinque controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e otto gli scatti. Con M4P3_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli
# sugli scatti che la cartella ha gia', contro i file della grafica di adesso: un log-check.txt non vuoto nella cartella
# fa fallire anche cosi', e anche uno che manca (l'esecuzione non e' arrivata in fondo al controllo dei log); la riga
# finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)". Uscita 2: uso sbagliato, anche
# una variante che non e' delle quattro, o numpy che manca (lo vuole suit_reference.py), prima di ogni altra cosa (e
# anche con M4P3_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA
# obbligatoria); EXO_SHOT_MAIN_HAND, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS ed EXO_SHOT_AIM_LOG le imposta questo
# script, qualunque valore abbiano nell'ambiente di chi lo chiama. Istruzioni in tools/client/README.md.
set -u
# La scena e' quella della config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente la cambierebbe.
unset EXO_SHOT_SERVER_CONFIG
# E quella delle preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato cambierebbe l'HUD e la vignetta.
unset EXO_SHOT_CLIENT_PREFS
# E quella di un mondo senza preset di colori: un EXO_SHOT_PRESET_FILE ereditato ce li metterebbe.
unset EXO_SHOT_PRESET_FILE

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4p3_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4P3_SOLO_CONTROLLI:-}
# Lo scheletro comune delle sequenze e gli aiuti delle misure. Una variante che non e' delle quattro esce con 2 prima di
# ogni altra cosa, anche in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
# Tutti i controlli vogliono numpy: se manca, suit_reference.py lo dice adesso, non dopo l'esecuzione.
python3 -I -c 'import numpy' 2>/dev/null || { python3 -I "$here/suit_reference.py"; exit 2; }
u=${EXO_SHOT_USER:-Exo}

# --- la scena -------------------------------------------------------------------------------------------------------
# La fila: le X di A, B, C e D; di tutti e quattro l'altezza dei piedi, la Z e l'imbardata (nord); e le tute come le
# vuole suit_reference.py.
A=-5.5 B=-1.5 C=2.5 D=6.5
ROW_Y=-60 ROW_Z=30.5 ROW_YAW=180
ROW=("heavy:$A,$ROW_Y,$ROW_Z:$ROW_YAW:bare:0:on" "heavy:$B,$ROW_Y,$ROW_Z:$ROW_YAW:armed:0:on"
    "heavy:$C,$ROW_Y,$ROW_Z:$ROW_YAW:armed:3:off" "heavy:$D,$ROW_Y,$ROW_Z:$ROW_YAW:bare:0:off")
# I tre posti di chi guarda, nella forma del tp; con le virgole al posto degli spazi sono la camera del riferimento.
FRONT="0.5 -57 22.5 0 10"
BACK="0.5 -57 38.5 180 10"
EYES="-1.5 -57 26.5 0 0"

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# I pixel sbagliati ammessi in una vista della fila (design exoframe pesante §14.9). Sono arrotondamenti: la scheda
# mette i vertici su una griglia di 1/256 di pixel e la distanza in 24 bit, e un pixel con il centro su uno spigolo, o
# dove due facce si incrociano (in retro 189;381 e 770;381), puo' prendere il colore della faccia accanto, del texel
# appena fuori dalla toppa o di cio' che sta dietro. Su 1.21.1-neoforge sono 15 davanti e 23 dietro, su 1.20.1-forge 16
# e 24, sparsi sulle quattro tute e mai uno accanto all'altro; calcolati con gli arrotondamenti che cadono in altro
# modo, in 200 prove per vista al piu' 30. Oltre 30 non si va: gli occhi di C accesi, di giorno, ne danno 35 su
# 1.21.1-neoforge, e fronte li deve vedere. Un solo cubo del telaio girato dalla parte sbagliata ne da' almeno 143. Un
# gruppo, o un pixel dentro una faccia e lontano da dove ne incrocia un'altra, e' un difetto.
REF_MAX=30
# I pixel della fila nel riferimento, almeno: la meta', arrotondata per difetto alla decina, dei 99980 davanti e dei
# 96592 dietro.
REF_FRONT_MIN=49990
REF_BACK_MIN=48290
# La meta' dello schermo dove stanno C e D, da davanti e da dietro.
OFF_FRONT_RECT=480x540+0+0
OFF_BACK_RECT=480x540+480+0
# Gli occhi di B da vicino: il riquadro delle loro luci, 56x14+452+275 (184 pixel, di giorno e al buio), allargato di 8
# pixel per lato. Fuori ci sono le spie di A e, di giorno, gli anelli color rame degli avambracci, che per la misura
# luci sono rossi.
EYES_RECT=72x30+444+267
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
TOGGLE_UI="@tieni F1 0.2" # F1 e' un interruttore: la prima volta toglie l'interfaccia, la seconda la rimette
WEAR="execute as $u run exoframe debug wear heavy"
PLACE="execute as $u run exoframe debug place heavy"
LEAVE=("@attendi 2" "@tieni v 2" "@attendi 1") # il giocatore esce dal telaio, che resta li'
# stand <x>: il giocatore nel posto di una tuta della fila, rivolto come lei. placed <x>: li' c'e' un pesante piazzato.
stand() { echo "tp $u $1 $ROW_Y $ROW_Z $ROW_YAW 0"; }
placed() {
    echo "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=$1,y=$ROW_Y,z=$ROW_Z,distance=..0.2]"
}

steps=(
    # 1. attesa, e via l'interfaccia
    "@attendi $FIRST_WAIT" "$TOGGLE_UI"
    # 2. i pilastri di chi guarda, e le due viste senza tute, prima da dietro
    "fill 0 -60 22 0 -58 22 minecraft:stone" "fill 0 -60 38 0 -58 38 minecraft:stone"
    "tp $u $BACK" "@attendi 3" "@scatto vuota-retro" "tp $u $FRONT" "@attendi 3" "@scatto vuota-fronte"
    # 3. la fila
    "$(stand "$A")" "$WEAR bare" "${LEAVE[@]}"
    "$(stand "$B")" "$PLACE scrap"
    "$(stand "$C")" "$WEAR scrap 3" "execute as $u run exoframe debug energy 0" "${LEAVE[@]}"
    "$(stand "$D")" "$PLACE bare"
    "$(placed "$A")" "$(placed "$B")" "$(placed "$C")" "$(placed "$D")"
    # 4. giorno
    "tp $u $FRONT" "@attendi 3" "@scatto fila-fronte" "tp $u $BACK" "@attendi 3" "@scatto fila-retro"
    # 5. occhi, di giorno e poi nella scatola
    "fill -2 -60 26 -2 -58 26 minecraft:stone" "tp $u $EYES" "@attendi 3" "@scatto occhi-giorno"
    "$TOGGLE_UI" "fill -9 -61 20 10 -54 40 minecraft:stone outline" "@attendi 8" "@scatto occhi-buio"
    # 6. buio
    "tp $u $FRONT" "fill -2 -60 26 -2 -58 26 minecraft:air" "@attendi 3" "@scatto buio-fronte"
    "tp $u $BACK" "@attendi 3" "@scatto buio-retro"
    # 7. fine, all'aperto per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15" "fill -9 -60 20 10 -54 40 minecraft:air" "@attendi 4"
)
shots=(vuota-retro vuota-fronte fila-fronte fila-retro occhi-giorno occhi-buio buio-fronte buio-retro)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4p3"
    fresh "$out" "${shots[@]}"
    EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false \
        run_shots "" "$out" "${steps[@]}"
else
    logs_read "" "$out"
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
# reference <compare|lights> <argomenti di suit_reference.py>: la riga della misura con le tute della fila, oppure, come
# take_measure, una parola che fa fallire il controllo che la usa.
reference() { python3 -I "$here/suit_reference.py" "$@" --suit "${ROW[@]}" 2>/dev/null || echo "misura-non-riuscita"; }
# lit <riga di lights>: lo scatto ha tutte le luci del riferimento e nessun'altra, e il riferimento almeno una.
lit() { [ "$(val "$1" attesi)" -ge 1 ] && [ "$(val "$1" fuori)" -eq 0 ] && [ "$(val "$1" mancanti)" -eq 0 ]; }
LIT="attesi >= 1, fuori=0, mancanti=0"

# daylight <fronte|retro> <posto> <pixel della fila, almeno>: i controlli fronte e retro.
daylight() {
    local m n good=1
    m=$(reference compare "$out/fila-$1.png" "$out/vuota-$1.png" --camera "${2// /,}")
    n=$(val "$m" sbagliati)
    [ "$(val "$m" pixel)" -ge "$3" ] && [ "$n" -ge 0 ] && [ "$n" -le "$REF_MAX" ] && good=0
    verdict "$1" "$good" "fila-$1 contro il riferimento $m" "almeno $3 pixel della fila, al piu' $REF_MAX sbagliati"
}
# darkness <fronte|retro> <posto> <meta' dello schermo di C e D>: i controlli luci-fronte e luci-retro.
darkness() {
    local m1 m2 good=1
    m1=$(reference lights "$out/buio-$1.png" --camera "${2// /,}")
    m2=$(take_measure braci "$out/buio-$1.png" "$3")
    lit "$m1" && [ "$(val "$m2" braci)" -eq 0 ] && good=0
    verdict "luci-$1" "$good" "buio-$1 $m1; C e D, in $3, $m2" "$LIT; C e D braci=0"
}

checks() {
    local m1 m2 good=1

    daylight fronte "$FRONT" "$REF_FRONT_MIN"
    daylight retro "$BACK" "$REF_BACK_MIN"
    darkness fronte "$FRONT" "$OFF_FRONT_RECT"
    darkness retro "$BACK" "$OFF_BACK_RECT"

    # occhi: quelli di B, da vicino, al buio e di giorno
    m1=$(reference lights "$out/occhi-buio.png" --camera "${EYES// /,}" --rect "$EYES_RECT")
    m2=$(reference lights "$out/occhi-giorno.png" --camera "${EYES// /,}" --rect "$EYES_RECT")
    lit "$m1" && lit "$m2" && good=0
    verdict occhi "$good" "in $EYES_RECT, occhi-buio $m1; occhi-giorno $m2" "in tutti e due gli scatti $LIT"
}

want_shots "$out" "" "${shots[@]}"
run_checks checks 5
finish "$out"
