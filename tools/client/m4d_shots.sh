#!/usr/bin/env bash
# La sequenza della parte 4d ("le luci della tuta") nel client vero: le esecuzioni A e B di client_shot.sh con i passi
# qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh e sul log del client. La A prova
# lo strato delle luci (design M4 par. 16): cella, spie e vetro della visiera della tuta accesi anche al buio, solo
# sulle ossa del disegno in corso, dopo una ricarica delle risorse, sul telaio piazzato e di notte all'aperto. La B
# prova che a 0 RE quelle luci si spengono, di giorno e al buio, e che con la cella di nuovo carica tornano (design
# exoframe pesante §12.8).
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>
#
# Il giocatore resta in creativa e parte in 0,5 -60 0,5 rivolto a sud. La tuta la veste e la cambia "exoframe debug
# wear scrap <state>" (sei pezzi Rottame tutti nello stesso stato, 0 integro, 3 rotto, con una cella carica) o
# "exoframe debug wear bare" (il telaio senza pezzi); F5 ("@tieni F5 0.2") porta la telecamera dalla prima persona a
# da dietro, poi di fronte, poi di nuovo alla prima persona, dove ogni fase la lascia.
#
# Esecuzione A, con le opzioni di sempre, scatti in <cartella>, con i nomi di quelli della seconda prova del design M4
# par. 16, piu' la notte, che la prova non ha:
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
# Esecuzione B, con EXO_SHOT_PLAIN_VIEW=true, scatti in <cartella>/spenta: a 0 RE il giocatore e' piu' lento e il gioco
# gli stringe di piu' il campo visivo, quindi solo con la vista piatta uno scatto spento e il suo gemello acceso hanno
# la stessa inquadratura (design exoframe pesante §10.1). La tuta integra e' dipinta di magenta ("exoframe debug wear
# scrap 0 FF00FF FF00FF"), che fra le luci non conta e dice che la tuta c'e'; la telecamera resta da dietro per tutti e
# quattro gli scatti, e fra uno scatto e il suo gemello cambia solo la carica ("exoframe debug energy <RE>"):
#   1. attesa     "@attendi 12", come nella A
#   2. giorno     a 0 RE spenta-giorno, a 10 000 RE accesa-giorno, ciascuno 5 s dopo il comando
#   3. buio       nella scatola di pietra della A accesa-buio, poi di nuovo a 0 RE spenta-buio
#   4. fine       la scatola via, "exoframe debug wear off" e la prima persona, per i tre scatti di client_shot.sh
#
# Controlli sugli scatti (arm_measure.sh) e sul log del client. "luci" conta i pixel rosso lampada (la cella e le spie),
# "chiari" quelli con la luminosita' oltre 40/255, "magenta" i pezzi dipinti, "colore" quelli di un colore dato, qui il
# riflesso del vetro della visiera. Le luci si contano nella scena, SCENE_RECT (sopra la barra degli oggetti e l'HUD
# della tuta), tranne in prima, che le conta in tutto lo scatto meno l'HUD della tuta, HUD_RECT, e negli scatti della B,
# che le contano nella scena sotto l'orizzonte, SPENTA_RECT; i chiari e il riflesso nella visiera dell'elmo integro
# vista di fronte, VISOR_RECT. Nella scatola, senza le luci, la tuta in terza persona non ha pixel ne' rossi ne' chiari;
# i chiari si contano solo in terza persona, perche' in prima persona e' chiaro anche il mirino (design M4 par. 16).
# LUCI_RETRO_MIN e' la meta' delle 2771 luci della tuta da dietro di giorno e al buio, e controlla anche notte, che ne
# ha 2745, 2756 o 2765 secondo la corsa, e gli scatti accesi della B, che ne hanno 2247.
#   giorno        luci di luce-retro almeno LUCI_RETRO_MIN; nella visiera di luce-fronte chiari almeno VISOR_DAY_MIN e
#                 pixel del riflesso del vetro, il colore GLASS_TINT, almeno GLASS_DAY_MIN: la tuta si disegna, da
#                 dietro e di fronte, con il vetro della visiera. Vista da dietro la tuta integra conta di giorno
#                 quanto al buio con le luci accese, con e senza lo strato: e' il riferimento del controllo luci (il
#                 telaio nudo, invece, di giorno conta di piu': qualche suo colore e' rosso lampada). Di fronte i
#                 chiari sono l'elmo attorno al vetro, con i colori del giorno, e rifiutano un fronte nero: con i pezzi
#                 rotti, quasi neri, sono 0. Il riflesso e' il vetro stesso, con e senza lo strato, e rifiuta un vetro
#                 che manca o e' nero, che ai chiari toglie al piu' 30 pixel. Il resto dell'aspetto di giorno si misura
#                 altrove: il braccio in prima persona in dipinto di m3d_shots.sh, la tuta nell'anteprima della
#                 stazione in anteprima di m4a_shots.sh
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
#                 40/255: il controllo della visiera si regge su quel riflesso. Sul telaio nudo la visiera cade fra le
#                 sbarre della gabbia, quindi lo zero vale anche per cio' che una passata sbagliata accendesse li'
#                 dietro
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
#   spenta-giorno luci di spenta-giorno 0 e magenta almeno SPENTA_MAGENTA_MIN, luci di accesa-giorno almeno
#                 LUCI_RETRO_MIN: a 0 RE la tuta c'e' e le sue luci sono spente, con la cella carica tornano. Rifiuta le
#                 luci sempre accese, una tuta che non si disegna e le luci che non tornano
#   spenta-buio   luci di spenta-buio 0 e di accesa-buio almeno LUCI_RETRO_MIN: lo stesso al buio, dove la tuta spenta
#                 e' quasi nera sul nero, e che ci sia lo dice solo spenta-giorno
# Da guardare, non misurati: luce-* (la tuta di giorno, come prima), buio-* e ricarica-* (le luci al loro posto: cella e
# spie rosse, il vetro della visiera verde scuro), notte-retro, spenta/spenta-giorno accanto a spenta/accesa-giorno (la
# cella e le spie di un rosso scurissimo, da vetro spento). Le regole degli scatti misurati: il primo almeno 12 s dopo
# il primo passo; almeno 4 s dopo un comando che scrive sulla barra delle azioni; nessun oggetto dato al giocatore
# (niente ricette sbloccate, niente avvisi); nessun "gamemode".
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); le luci della tuta nell'inventario e
# nell'anteprima della stazione; la spia dell'avambraccio in prima persona, fuori dall'inquadratura; la nebbia e gli
# effetti (sott'acqua, cecita', Oscurita', il bordo della distanza di disegno); altre mod di grafica e molti telai in
# vista; un pacchetto di risorse che ridipinge la tuta. Sono nella checklist per il PC della parte,
# docs/test-in-gioco/m4d-grafica.md. Delle luci spente vede solo la schiena della tuta indossata: non le spie e il vetro
# della visiera di fronte, ne' il telaio piazzato.
#
# Dura circa sei minuti a cache calde: misurati 375 s su 1.21.1-neoforge e 376 s su 1.20.1-forge, di cui 232 s
# l'esecuzione A, 109 e 114 s la B e circa mezzo minuto i controlli.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti valutati anche dopo
# un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se le due esecuzioni di
# client_shot.sh sono uscite con 0 (la B parte solo se la A e' riuscita) e ogni controllo e' ok, altrimenti "FAIL
# <variante>: ..." su stderr (uscita 1). I controlli girano solo se ci sono tutti gli scatti. Con M4D_SOLO_CONTROLLI=1
# lo script salta le esecuzioni e rifa' i controlli sugli scatti e sul client.log che la cartella ha gia' (per fissare
# le soglie senza riavviare il client): un log-check.txt non vuoto nella cartella o in <cartella>/spenta fa fallire
# anche cosi', e la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)". Uscita
# 2: uso sbagliato, anche una variante che non e' delle quattro, prima di ogni altra cosa (e anche con
# M4D_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria);
# EXO_SHOT_PLAIN_VIEW la imposta questo script per ogni esecuzione, qualunque valore abbia nell'ambiente. Istruzioni in
# tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato cambierebbe l'HUD e la vignetta degli
# scatti.
unset EXO_SHOT_CLIENT_PREFS
# E con la mano principale predefinita, la destra: con la sinistra l'HUD della tuta sta nell'altro angolo, e il
# controllo "prima" darebbe un KO senza un errore vero.
unset EXO_SHOT_MAIN_HAND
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
# Una variante che non e' delle quattro esce con 2 prima di ogni altra cosa, anche senza l'esecuzione.
case "$variant" in
    1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric | 1.21.1-neoforge) ;;
    *)
        echo "ERRORE: variante sconosciuta '$variant' (varianti: 1.20.1-forge 1.20.1-fabric 1.21.1-fabric" \
            "1.21.1-neoforge)" >&2
        exit 2
        ;;
esac
off="$out/spenta" # la cartella dell'esecuzione B
u=${EXO_SHOT_USER:-Exo}

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# I riquadri negli scatti, a 960x540 con la scala 2: la scena, sopra la barra degli oggetti e l'HUD della tuta, dove si
# contano le luci; la visiera dell'elmo integro, vista di fronte, dove si contano i chiari e il riflesso del vetro;
# l'HUD della tuta con la mano destra, lo stesso riquadro di HUD_RIGHT di arm_measure.sh, che prima toglie dalle luci
# di tutto lo scatto (misurate 32 luci in buio-prima, nel riquadro 4x8+142+486, la cella dell'HUD, con e senza lo
# strato).
SCENE_RECT=960x440+0+0
VISOR_RECT=80x12+440+266
HUD_RECT=176x70+4+466
# La scena da y 200, per la B: su 1.20.1-forge all'orizzonte (y 192) una riga conta 25 luci anche con la tuta spenta.
SPENTA_RECT=960x240+0+200
# Ciascuna soglia e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato da questa
# sequenza su 1.21.1-neoforge, con lo strato delle luci (fra parentesi; lo stesso sulle altre tre varianti, dove non e'
# detto altro, e, per le misure che ha, nella seconda prova del design M4 par. 16; quelle della B sono misurate solo su
# 1.21.1-neoforge e 1.20.1-forge).
# Le luci della tuta integra da dietro: giorno, luci, ricarica, notte, spenta-giorno e spenta-buio (misurati 2771 di
# giorno, al buio e dopo F3+T, nel riquadro 152x125+404+310; di notte 2745, 2756 o 2765 secondo la corsa: le stesse
# luci, salvo qualche decina di pixel ai bordi; nella B, dove la vista piatta tiene il campo visivo piu' largo, 2247 al
# buio e di giorno, un pixel in piu' in una corsa).
LUCI_RETRO_MIN=1380
# I pixel chiari della visiera di giorno, di fronte: giorno (misurati 719, 713 sulle due varianti 1.20.1; 0 con i pezzi
# rotti).
VISOR_DAY_MIN=350
# Il riflesso del vetro della visiera, di giorno, di fronte: giorno. Il suo colore, RRGGBB (rgb 54,84,90), e i suoi
# pixel (misurati 30, nel riquadro 6x5+462+270, anche senza lo strato delle luci; 0 con i pezzi rotti e sul telaio
# nudo).
GLASS_TINT=36545A
GLASS_DAY_MIN=10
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
# I pixel magenta della tuta spenta e dipinta, da dietro, di giorno: spenta-giorno (misurati 17598, nel riquadro
# 288x206+336+225; 17461 su 1.20.1-forge).
SPENTA_MAGENTA_MIN=8790
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
W="execute as $u run exoframe debug wear"   # seguito da "scrap <state>", da "bare" o da "off"
E="execute as $u run exoframe debug energy" # seguito dai RE
F="@tieni F5 0.2"                           # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona

steps_a=(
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
shots_a=(luce-retro luce-fronte luce-fronte-rotto luce-fronte-nudo buio-retro buio-fronte buio-prima buio-fronte-rotto
    buio-fronte-nudo ricarica-retro ricarica-fronte buio-telaio notte-retro)
steps_b=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. giorno: la tuta dipinta, da dietro; spenta, poi di nuovo accesa
    "$W scrap 0 FF00FF FF00FF" "$F" "$E 0" "@attendi 5" "@scatto spenta-giorno"
    "$E 10000" "@attendi 5" "@scatto accesa-giorno"
    # 3. buio: la scatola di pietra della A; accesa, poi spenta
    "fill -6 -61 -6 6 -54 6 minecraft:stone hollow" "@attendi 8" "@scatto accesa-buio"
    "$E 0" "@attendi 5" "@scatto spenta-buio"
    # 4. fine: all'aperto, senza la tuta e in prima persona, per i tre scatti di client_shot.sh
    "fill -6 -60 -6 6 -54 6 minecraft:air" "$W off" "$F" "$F" "@attendi 4"
)
shots_b=(spenta-giorno accesa-giorno accesa-buio spenta-buio)

# --- le esecuzioni --------------------------------------------------------------------------------------------------
problems=() # le ragioni di un FAIL, nell'ordine in cui si incontrano
if [ "${M4D_SOLO_CONTROLLI:-}" != 1 ]; then
    echo "=== $variant m4d"
    # un'uscita anticipata di client_shot.sh (uso o ambiente sbagliati) non lascia leggere gli avvisi o gli scatti di
    # un'altra esecuzione, e se la B non parte i controlli non girano sui suoi scatti di una volta prima
    rm -f "$out/log-check.txt" "$off/log-check.txt"
    for s in "${shots_a[@]}"; do rm -f "$out/$s.png"; done
    for s in "${shots_b[@]}"; do rm -f "$off/$s.png"; done
    # run <nome> <vista piatta> <cartella> <passi...>: un'esecuzione di client_shot.sh con il valore di
    # EXO_SHOT_PLAIN_VIEW dato qui, qualunque valore abbia nell'ambiente
    run() {
        local name=$1 plain=$2 dir=$3 code
        shift 3
        EXO_SHOT_PLAIN_VIEW=$plain bash "$here/client_shot.sh" "$variant" "$dir" "$@"
        code=$?
        [ "$code" -eq 0 ] && return 0
        if [ -s "$dir/log-check.txt" ]; then
            problems+=("esecuzione $name: avvisi del mod fuori elenco in $dir/log-check.txt")
        else
            problems+=("esecuzione $name: client_shot.sh e' uscito con $code")
        fi
        return 1
    }
    run A false "$out" "${steps_a[@]}" && run B true "$off" "${steps_b[@]}"
else
    # solo i controlli: gli avvisi del mod delle esecuzioni che hanno fatto gli scatti fanno fallire lo stesso
    for dir in "$out" "$off"; do
        [ -s "$dir/log-check.txt" ] && problems+=("avvisi del mod fuori elenco in $dir/log-check.txt")
    done
fi

# --- controlli sugli scatti e sul log -------------------------------------------------------------------------------
missing=()
for s in "${shots_a[@]}"; do [ -f "$out/$s.png" ] || missing+=("$s"); done
for s in "${shots_b[@]}"; do [ -f "$off/$s.png" ] || missing+=("spenta/$s"); done

# Gli aiuti delle misure (take_measure, val, verdict) e l'elenco failed: tools/client/measure_lib.sh.
source "$here/measure_lib.sh" || exit 2
# Le luci di uno scatto nella scena e i chiari nella visiera: la riga della misura, con il riquadro.
lamps() { take_measure luci "$out/$1.png" "$SCENE_RECT"; }
bright() { take_measure chiari "$out/$1.png" "$VISOR_RECT"; }
# flat <misura> <scatto>: una misura di uno scatto della B, nella scena sotto l'orizzonte.
flat() { take_measure "$1" "$off/$2.png" "$SPENTA_RECT"; }
# close <a> <b>: a dista da b al piu' un ventesimo di b.
close() {
    local d=$(($1 - $2))
    [ "${d#-}" -le $(($2 / 20)) ]
}

checks() {
    local day day_visor day_glass dark front broken visor bare_visor bare first first_hud reloads reload reload_visor
    local frame night unlit paint relit good got want

    day=$(lamps luce-retro)
    day_visor=$(bright luce-fronte)
    day_glass=$(take_measure colore "$out/luce-fronte.png" "$GLASS_TINT" "$VISOR_RECT")
    good=1
    [ "$(val "$day" luci)" -ge "$LUCI_RETRO_MIN" ] && [ "$(val "$day_visor" chiari)" -ge "$VISOR_DAY_MIN" ] \
        && [ "$(val "$day_glass" colore)" -ge "$GLASS_DAY_MIN" ] && good=0
    got="luce-retro $day; visiera di luce-fronte $day_visor; vetro di luce-fronte $day_glass"
    want="luci >= $LUCI_RETRO_MIN in $SCENE_RECT; chiari >= $VISOR_DAY_MIN e colore $GLASS_TINT >= $GLASS_DAY_MIN in"
    want+=" $VISOR_RECT: la tuta si disegna, da dietro e di fronte, con il vetro della visiera"
    verdict giorno "$good" "$got" "$want"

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

    # La coppia della B, di giorno: spenta senza una luce ma disegnata, e di nuovo accesa con la cella carica.
    unlit=$(flat luci spenta-giorno)
    paint=$(flat magenta spenta-giorno)
    relit=$(flat luci accesa-giorno)
    good=1
    [ "$(val "$unlit" luci)" -eq 0 ] && [ "$(val "$paint" magenta)" -ge "$SPENTA_MAGENTA_MIN" ] \
        && [ "$(val "$relit" luci)" -ge "$LUCI_RETRO_MIN" ] && good=0
    want="luci di spenta-giorno 0 e magenta >= $SPENTA_MAGENTA_MIN, luci di accesa-giorno >= $LUCI_RETRO_MIN, in"
    want+=" $SPENTA_RECT: a 0 RE la tuta c'e' e le luci sono spente, con la cella carica tornano"
    verdict spenta-giorno "$good" "spenta-giorno $unlit $paint; accesa-giorno $relit" "$want"

    unlit=$(flat luci spenta-buio)
    relit=$(flat luci accesa-buio)
    good=1
    [ "$(val "$unlit" luci)" -eq 0 ] && [ "$(val "$relit" luci)" -ge "$LUCI_RETRO_MIN" ] && good=0
    want="luci di spenta-buio 0, luci di accesa-buio >= $LUCI_RETRO_MIN, in $SPENTA_RECT: lo stesso al buio"
    verdict spenta-buio "$good" "spenta-buio $unlit; accesa-buio $relit" "$want"
}

if [ "${#missing[@]}" -eq 0 ]; then
    checks
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
elif [ "${#problems[@]}" -eq 0 ]; then
    problems+=("mancano gli scatti: ${missing[*]}")
fi

if [ "${#problems[@]}" -eq 0 ]; then
    if [ "${M4D_SOLO_CONTROLLI:-}" = 1 ]; then
        echo "OK $variant: scatti in $out (esecuzione saltata, solo i controlli)"
    else
        echo "OK $variant: scatti in $out"
    fi
    exit 0
fi
reason=$(printf '%s; ' "${problems[@]}")
echo "FAIL $variant: ${reason%; }" >&2
exit 1
