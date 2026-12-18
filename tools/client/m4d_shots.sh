#!/usr/bin/env bash
# La sequenza della parte 4d ("le luci della tuta") nel client vero: un'esecuzione di client_shot.sh con i passi qui
# sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh e sul log del client. Prova lo strato
# delle luci (design M4 par. 16): cella, spie e vetro della visiera della tuta accesi anche al buio, solo sulle ossa del
# disegno in corso, dopo una ricarica delle risorse, sul telaio piazzato e di notte all'aperto.
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>
#
# Il giocatore resta in creativa e parte in 0,5 -60 0,5 rivolto a sud. La tuta la veste e la cambia "exoframe debug
# wear scrap <state>" (sei pezzi Rottame tutti nello stesso stato, 0 integro, 3 rotto, con una cella carica) o
# "exoframe debug wear bare" (il telaio senza pezzi); F5 ("@tieni F5 0.2") porta la telecamera dalla prima persona a
# da dietro, poi di fronte, poi di nuovo alla prima persona, dove ogni fase la lascia. Gli scatti hanno i nomi di quelli
# della seconda prova del design M4 par. 16, piu' la notte, che la prova non ha: i controlli si provano anche senza
# client, sulle cartelle di quella prova (M4D_SOLO_CONTROLLI, sotto).
#
#   1. attesa     "@attendi 12": la riga in chat del "gamemode creative" di client_shot.sh e l'avviso "Chat messages
#                 can't be verified" spariscono prima del primo scatto misurato (vedi tools/client/README.md, regole
#                 degli scatti misurati)
#   2. giorno     la tuta integra: luce-retro (da dietro) e luce-fronte (di fronte); i pezzi rotti: luce-fronte-rotto;
#                 il telaio nudo: luce-fronte-nudo
#   3. buio       "fill -6 -61 -6 6 -54 6 minecraft:stone hollow": una scatola di pietra chiusa attorno al giocatore,
#                 con luce 0 dentro; gli scatti del giorno al buio, buio-retro, buio-fronte, buio-fronte-rotto e
#                 buio-fronte-nudo, e con la tuta integra in prima persona buio-prima
#   4. ricarica   la tuta integra; F3+T ("@tieni F3+t 0.3") ricarica le risorse e scrive in chat "Reloaded resource
#                 packs"; dopo 30 s la ricarica e' finita e la riga della chat sparita: ricarica-retro e ricarica-fronte
#   5. telaio     in 0,5 -60 4,5, rivolto a nord, "exoframe debug place scrap" piazza sotto i piedi del giocatore un
#                 telaio Rottame armato, con il fronte a nord; il giocatore va in 0,5 -60 -1,5 rivolto a sud, con
#                 l'inclinazione 8: il telaio a 6 blocchi, nella scatola, in prima persona: buio-telaio
#   6. notte      "fill -6 -60 -6 6 -54 6 minecraft:air" toglie pareti e tetto (il pavimento resta), "time set
#                 midnight"; il giocatore in 0,5 -60 -1,5 rivolto a nord, con l'inclinazione di partenza di
#                 client_shot.sh (15): il telaio piazzato resta alle spalle della telecamera da dietro. Dopo la
#                 giravolta, da fermo, il corpo resta girato fino a una cinquantina di gradi rispetto alla testa: un
#                 passo avanti ("@tieni w 0.8") e lo stesso tp lo raddrizzano, come all'avvio di client_shot.sh, e la
#                 tuta e' di schiena come negli altri scatti da dietro: notte-retro
#   7. fine       "time set noon" e tp in 0,5 -60 -3,5 rivolto a sud, quattro blocchi a nord della partenza: la
#                 telecamera di fronte, a quattro blocchi dal giocatore, non finisce dentro il telaio piazzato in
#                 0,5 -60 4,5. I tre scatti finali di client_shot.sh partono dalla prima persona, di giorno
#
# Controlli sugli scatti (arm_measure.sh) e sul log del client. "luci" conta i pixel rosso lampada (la cella e le spie),
# "chiari" quelli con la luminosita' oltre 40/255; le luci si contano nella scena, SCENE_RECT (sopra la barra degli
# oggetti e l'HUD della tuta), tranne in prima, che le conta in tutto lo scatto meno l'HUD della tuta, HUD_RECT; i
# chiari nella visiera dell'elmo integro vista di fronte, VISOR_RECT. Nella scatola, senza le luci, la tuta in terza
# persona non ha pixel ne' rossi ne' chiari; i chiari si contano solo in terza persona, perche' in prima persona e'
# chiaro anche il mirino (design M4 par. 16).
#   giorno        luci di luce-retro almeno LUCI_RETRO_MIN: la tuta si disegna. Vista da dietro la tuta integra conta
#                 di giorno quanto al buio con le luci accese, con e senza lo strato: e' il riferimento del controllo
#                 luci (il telaio nudo, invece, di giorno conta di piu': qualche suo colore e' rosso lampada)
#   luci          luci di buio-retro almeno LUCI_RETRO_MIN e lontane da quelle di luce-retro al piu' un ventesimo di
#                 queste: al buio le luci sono quelle di giorno (la luce piena non dipende dalla luce del posto)
#   fronte        luci di buio-fronte almeno LUCI_FRONTE_MIN: le luci di fronte, al buio
#   stati         luci di buio-fronte-rotto piu' di 0 e meno di quelle di buio-fronte: nello stato 3 alcune spie sono
#                 spente, come vuole la maschera, e le altre accese. Lo scatto dei pezzi rotti e' inquadrato in un
#                 altro modo, con le luci in un riquadro piu' grande (24x28+571+363 contro 22x24+556+349), e ne ha
#                 meno lo stesso (160 contro 209): il confronto va nel verso sicuro, ma dipende da quell'inquadratura
#   ossa          chiari di buio-fronte nella visiera almeno OSSA_MIN e chiari di buio-fronte-nudo nella visiera 0: la
#                 passata delle luci vede solo le ossa del disegno, e senza l'elmo nessuna visiera si accende; luci di
#                 buio-fronte-nudo almeno NUDO_MIN: le luci del telaio. I chiari della visiera sono il texel del
#                 riflesso del vetro (circa rgb 54,84,90), mentre il resto del vetro (circa 14,26,31) resta sotto i
#                 40/255: il controllo della visiera si regge su quel riflesso
#   prima         luci di buio-prima in tutto lo scatto meno quelle in HUD_RECT, 0: nessun rosso lampada sullo schermo
#                 fuori dall'HUD della tuta, cioe' nessuna luce fuori posto in prima persona, anche nelle righe sotto
#                 SCENE_RECT, di fianco all'HUD e sopra la barra degli oggetti. Nella posa di riposo la cella della
#                 schiena e le spie del petto, se la passata delle luci le accendesse, cadrebbero sotto il bordo dello
#                 schermo, e la spia dell'avambraccio resta fuori dall'inquadratura (design M4 par. 16): il controllo
#                 e' solo per assenza, e le pose che muovono il braccio sono nella checklist
#                 (docs/test-in-gioco/m4d-grafica.md)
#   ricarica      una riga sola con "Reloaded resource packs" in client.log (F3+T e' arrivato al gioco, una volta); luci
#                 di ricarica-retro almeno LUCI_RETRO_MIN e lontane da quelle di buio-retro al piu' un ventesimo di
#                 queste; chiari di ricarica-fronte nella visiera almeno OSSA_MIN: dopo una ricarica delle risorse le
#                 luci restano accese
#   telaio        luci di buio-telaio almeno TELAIO_MIN: le luci del telaio piazzato, al buio
#   notte         luci di notte-retro almeno LUCI_RETRO_MIN: di notte, all'aperto, le luci sono accese come nella
#                 scatola, sotto un cielo vero
# Da guardare, non misurati: luce-* (la tuta di giorno, come prima), buio-* e ricarica-* (le luci al loro posto: cella e
# spie rosse, il vetro della visiera verde scuro), notte-retro. Le regole degli scatti misurati: il primo almeno 12 s
# dopo il primo passo; nessun oggetto dato al giocatore (niente ricette sbloccate, niente avvisi); nessun "gamemode".
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); le luci della tuta nell'inventario e
# nell'anteprima della stazione; la spia dell'avambraccio in prima persona, fuori dall'inquadratura; la nebbia e gli
# effetti (sott'acqua, cecita', Oscurita', il bordo della distanza di disegno); altre mod di grafica e molti telai in
# vista; un pacchetto di risorse che ridipinge la tuta. Sono nella checklist per il PC della parte,
# docs/test-in-gioco/m4d-grafica.md.
#
# Dura circa quattro minuti a cache calde: misurati da 236 a 249 s sulle quattro varianti, di cui da 222 a 235 s
# l'esecuzione di client_shot.sh e una decina di secondi i controlli.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti valutati anche dopo
# un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh e' uscito con 0 e
# ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano solo se ci sono
# tutti gli scatti. Con M4D_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli sugli scatti e sul
# client.log che la cartella ha gia' (per fissare le soglie senza riavviare il client). Uscita 2: uso sbagliato. Le
# variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria). Istruzioni in
# tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato cambierebbe l'HUD e la vignetta degli
# scatti.
unset EXO_SHOT_CLIENT_PREFS
# Le opzioni di prima: un EXO_SHOT_PLAIN_VIEW ereditato cambierebbe gli scatti.
unset EXO_SHOT_PLAIN_VIEW
# E il server e il client di prima: un EXO_SHOT_SPAWN_ANIMALS ereditato farebbe nascere animali nel mondo, e un
# EXO_SHOT_AIM_LOG la riga della mira nel log del client.
unset EXO_SHOT_SPAWN_ANIMALS EXO_SHOT_AIM_LOG

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
u=${EXO_SHOT_USER:-Exo}

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# I riquadri negli scatti, a 960x540 con la scala 2: la scena, sopra la barra degli oggetti e l'HUD della tuta, dove si
# contano le luci; la visiera dell'elmo integro, vista di fronte, dove si contano i chiari; l'HUD della tuta con la mano
# destra, lo stesso riquadro di HUD_RIGHT di arm_measure.sh, che prima toglie dalle luci di tutto lo scatto (misurate
# 32 luci in buio-prima, nel riquadro 4x8+142+486, la cella dell'HUD, con e senza lo strato).
SCENE_RECT=960x440+0+0
VISOR_RECT=80x12+440+266
HUD_RECT=176x70+4+466
# Ciascuna soglia e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato da questa
# sequenza su 1.21.1-neoforge, con lo strato delle luci (fra parentesi; lo stesso sulle altre tre varianti, dove non e'
# detto altro, e nella seconda prova del design M4 par. 16).
# Le luci della tuta integra da dietro: giorno, luci, ricarica e notte (misurati 2771 di giorno, al buio e dopo F3+T,
# nel riquadro 152x125+404+310; di notte 2745, nel riquadro 153x125+403+310, anche su 1.21.1-fabric, e 2756 sulle due
# varianti 1.20.1, nel riquadro 152x125+404+310: le stesse luci, salvo qualche decina di pixel ai bordi).
LUCI_RETRO_MIN=1380
# Le luci della tuta integra di fronte, al buio: fronte (misurati 209, nel riquadro 22x24+556+349; con i pezzi rotti
# 160, nel riquadro 24x28+571+363).
LUCI_FRONTE_MIN=100
# Le luci del telaio nudo di fronte, al buio: ossa (misurati 450; 451 su 1.20.1-forge, 449 su 1.20.1-fabric, 446 su
# 1.21.1-fabric, da 445 a 452 nella prova: le spie degli avambracci cambiano posto di qualche pixel da una corsa
# all'altra, e la soglia ha margine).
NUDO_MIN=220
# Le luci del telaio piazzato, a 6 blocchi, al buio: telaio (misurati 72, nel riquadro 12x14+524+273).
TELAIO_MIN=30
# I pixel chiari della visiera accesa, di fronte, al buio: ossa e ricarica (misurati 30, il riflesso del vetro, nel
# riquadro 6x5+462+270, prima e dopo F3+T; 0 senza l'elmo).
OSSA_MIN=10
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
W="execute as $u run exoframe debug wear" # seguito da "scrap <state>" o da "bare"
F="@tieni F5 0.2"                         # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona

steps=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. giorno: la tuta integra da dietro e di fronte, poi di fronte i pezzi rotti e il telaio nudo
    "$W scrap 0" "@attendi 5" "$F" "@attendi 4" "@scatto luce-retro" "$F" "@attendi 3" "@scatto luce-fronte"
    "$F" "@attendi 1"
    "$W scrap 3" "@attendi 5" "$F" "$F" "@attendi 3" "@scatto luce-fronte-rotto" "$F" "@attendi 1"
    "$W bare" "@attendi 5" "$F" "$F" "@attendi 3" "@scatto luce-fronte-nudo" "$F" "@attendi 1"
    # 3. buio: la scatola di pietra chiusa, con luce 0 dentro; gli stessi scatti, piu' la prima persona
    "fill -6 -61 -6 6 -54 6 minecraft:stone hollow" "@attendi 8"
    "$W scrap 0" "@attendi 5" "$F" "@attendi 4" "@scatto buio-retro" "$F" "@attendi 3" "@scatto buio-fronte"
    "$F" "@attendi 2" "@scatto buio-prima"
    "$W scrap 3" "@attendi 5" "$F" "$F" "@attendi 3" "@scatto buio-fronte-rotto" "$F" "@attendi 1"
    "$W bare" "@attendi 5" "$F" "$F" "@attendi 3" "@scatto buio-fronte-nudo" "$F" "@attendi 1"
    # 4. ricarica: F3+T con la tuta integra; in 30 s la ricarica finisce e la riga della chat sparisce
    "$W scrap 0" "@attendi 5" "@tieni F3+t 0.3" "@attendi 30"
    "$F" "@attendi 4" "@scatto ricarica-retro" "$F" "@attendi 3" "@scatto ricarica-fronte" "$F" "@attendi 1"
    # 5. telaio: piazzato con il fronte a nord e guardato da 6 blocchi, nella scatola, in prima persona
    "tp $u 0.5 -60 4.5 180 0" "execute as $u run exoframe debug place scrap" "tp $u 0.5 -60 -1.5 0 8"
    "@attendi 4" "@scatto buio-telaio"
    # 6. notte: pareti e tetto via, mezzanotte; rivolto a nord, il telaio alle spalle della telecamera da dietro; un
    # passo avanti e lo stesso tp raddrizzano il corpo dopo la giravolta
    "fill -6 -60 -6 6 -54 6 minecraft:air" "time set midnight" "tp $u 0.5 -60 -1.5 180 15" "@attendi 2"
    "@tieni w 0.8" "tp $u 0.5 -60 -1.5 180 15" "@attendi 4"
    "$F" "@attendi 4" "@scatto notte-retro" "$F" "$F" "@attendi 1"
    # 7. fine: di giorno e in prima persona, per i tre scatti di client_shot.sh, con la telecamera di fronte fuori dal
    # telaio piazzato
    "time set noon" "tp $u 0.5 -60 -3.5 0 0" "@attendi 4"
)
shots=(luce-retro luce-fronte luce-fronte-rotto luce-fronte-nudo buio-retro buio-fronte buio-prima buio-fronte-rotto
    buio-fronte-nudo ricarica-retro ricarica-fronte buio-telaio notte-retro)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
problems=() # le ragioni di un FAIL, nell'ordine in cui si incontrano
if [ "${M4D_SOLO_CONTROLLI:-}" != 1 ]; then
    echo "=== $variant m4d"
    # un'uscita anticipata di client_shot.sh (uso o ambiente sbagliati) non lascia leggere gli avvisi o gli scatti di
    # un'altra esecuzione
    rm -f "$out/log-check.txt"
    for s in "${shots[@]}"; do rm -f "$out/$s.png"; done
    bash "$here/client_shot.sh" "$variant" "$out" "${steps[@]}"
    code=$?
    if [ "$code" -ne 0 ]; then
        if [ -s "$out/log-check.txt" ]; then
            problems+=("avvisi del mod fuori elenco in $out/log-check.txt")
        else
            problems+=("client_shot.sh e' uscito con $code")
        fi
    fi
fi

# --- controlli sugli scatti e sul log -------------------------------------------------------------------------------
missing=()
for s in "${shots[@]}"; do [ -f "$out/$s.png" ] || missing+=("$s"); done

# Gli aiuti delle misure (take_measure, val, verdict) e l'elenco failed: tools/client/measure_lib.sh.
source "$here/measure_lib.sh" || exit 2
# Le luci di uno scatto nella scena e i chiari nella visiera: la riga della misura, con il riquadro.
lamps() { take_measure luci "$out/$1.png" "$SCENE_RECT"; }
bright() { take_measure chiari "$out/$1.png" "$VISOR_RECT"; }
# close <a> <b>: a dista da b al piu' un ventesimo di b.
close() {
    local d=$(($1 - $2))
    [ "${d#-}" -le $(($2 / 20)) ]
}

checks() {
    local day dark front broken visor bare_visor bare first first_hud reloads reload reload_visor frame night
    local good got want

    day=$(lamps luce-retro)
    good=1
    [ "$(val "$day" luci)" -ge "$LUCI_RETRO_MIN" ] && good=0
    verdict giorno "$good" "luce-retro $day" "luci >= $LUCI_RETRO_MIN in $SCENE_RECT: la tuta si disegna"

    dark=$(lamps buio-retro)
    good=1
    [ "$(val "$dark" luci)" -ge "$LUCI_RETRO_MIN" ] && close "$(val "$dark" luci)" "$(val "$day" luci)" && good=0
    verdict luci "$good" "buio-retro $dark; luce-retro $day" \
        "buio >= $LUCI_RETRO_MIN in $SCENE_RECT e |buio - giorno| <= giorno / 20: al buio le luci di giorno"

    front=$(lamps buio-fronte)
    good=1
    [ "$(val "$front" luci)" -ge "$LUCI_FRONTE_MIN" ] && good=0
    verdict fronte "$good" "buio-fronte $front" "luci >= $LUCI_FRONTE_MIN in $SCENE_RECT: le luci di fronte, al buio"

    broken=$(lamps buio-fronte-rotto)
    good=1
    [ "$(val "$broken" luci)" -gt 0 ] && [ "$(val "$broken" luci)" -lt "$(val "$front" luci)" ] && good=0
    verdict stati "$good" "buio-fronte-rotto $broken; buio-fronte $front" \
        "0 < rotto < integro in $SCENE_RECT: nello stato 3 alcune spie sono spente"

    visor=$(bright buio-fronte)
    bare_visor=$(bright buio-fronte-nudo)
    bare=$(lamps buio-fronte-nudo)
    good=1
    [ "$(val "$visor" chiari)" -ge "$OSSA_MIN" ] && [ "$(val "$bare_visor" chiari)" -eq 0 ] \
        && [ "$(val "$bare" luci)" -ge "$NUDO_MIN" ] && good=0
    got="visiera di buio-fronte $visor; visiera di buio-fronte-nudo $bare_visor; buio-fronte-nudo $bare"
    want="chiari >= $OSSA_MIN dell'integro e 0 del nudo in $VISOR_RECT (senza elmo nessuna visiera accesa); luci del"
    want+=" nudo >= $NUDO_MIN in $SCENE_RECT (le luci del telaio)"
    verdict ossa "$good" "$got" "$want"

    # prima guarda tutto lo scatto, non solo la scena: le luci di buio-prima meno quelle dell'HUD della tuta
    first=$(take_measure luci "$out/buio-prima.png")
    first_hud=$(take_measure luci "$out/buio-prima.png" "$HUD_RECT")
    good=1
    [ "$(val "$first" luci)" -ge 0 ] && [ "$(val "$first_hud" luci)" -ge 0 ] \
        && [ $(($(val "$first" luci) - $(val "$first_hud" luci))) -eq 0 ] && good=0
    got="buio-prima $first; HUD di buio-prima $first_hud"
    want="luci di tutto lo scatto - luci in $HUD_RECT = 0:"
    want+=" nessun rosso lampada sullo schermo fuori dall'HUD della tuta"
    verdict prima "$good" "$got" "$want"

    # le righe del log del client che F3+T scrive in chat: il numero, oppure una misura non riuscita (log mancante)
    reloads=$(grep -c -F 'Reloaded resource packs' "$out/client.log" 2>/dev/null)
    [[ "$reloads" =~ ^[0-9]+$ ]] || reloads=misura-non-riuscita
    reload=$(lamps ricarica-retro)
    reload_visor=$(bright ricarica-fronte)
    good=1
    [ "$reloads" = 1 ] && [ "$(val "$reload" luci)" -ge "$LUCI_RETRO_MIN" ] \
        && close "$(val "$reload" luci)" "$(val "$dark" luci)" && [ "$(val "$reload_visor" chiari)" -ge "$OSSA_MIN" ] \
        && good=0
    got="righe \"Reloaded resource packs\" in client.log $reloads; ricarica-retro $reload; buio-retro $dark;"
    got+=" visiera di ricarica-fronte $reload_visor"
    want="una riga; ricarica >= $LUCI_RETRO_MIN in $SCENE_RECT e |ricarica - buio| <= buio / 20; chiari >= $OSSA_MIN"
    want+=" in $VISOR_RECT: dopo F3+T le luci restano accese"
    verdict ricarica "$good" "$got" "$want"

    frame=$(lamps buio-telaio)
    good=1
    [ "$(val "$frame" luci)" -ge "$TELAIO_MIN" ] && good=0
    verdict telaio "$good" "buio-telaio $frame" \
        "luci >= $TELAIO_MIN in $SCENE_RECT: le luci del telaio piazzato, al buio"

    night=$(lamps notte-retro)
    good=1
    [ "$(val "$night" luci)" -ge "$LUCI_RETRO_MIN" ] && good=0
    verdict notte "$good" "notte-retro $night" \
        "luci >= $LUCI_RETRO_MIN in $SCENE_RECT: di notte, all'aperto, le luci accese come nella scatola"
}

if [ "${#missing[@]}" -eq 0 ]; then
    checks
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
elif [ "${#problems[@]}" -eq 0 ]; then
    problems+=("mancano gli scatti: ${missing[*]}")
fi

if [ "${#problems[@]}" -eq 0 ]; then
    echo "OK $variant: scatti in $out"
    exit 0
fi
reason=$(printf '%s; ' "${problems[@]}")
echo "FAIL $variant: ${reason%; }" >&2
exit 1
