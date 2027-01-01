#!/usr/bin/env bash
# La sequenza della parte 4p-2 ("fabbricarlo, e la stazione") nel client vero: un'esecuzione di client_shot.sh con i
# passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh. Guarda cio' che nessun
# test in mondo vede, perche' li' il clic si chiama senza la portata e non si disegna nulla (design exoframe pesante
# §6.2): l'anteprima del pesante alla stazione, a 22 pixel dell'interfaccia per blocco (design exoframe pesante
# §12.11), anche con un colore in prova (design M4 §21.4); la sua icona (design exoframe pesante §12.10); le luci di un
# pesante piazzato, spente senza cella e accese con una cella carica (design exoframe pesante §12.8); il pesante posato
# dall'oggetto, a terra e, da accovacciati, sulla stazione; in sopravvivenza e da terra, tutti i pezzi di un pesante
# smontati a mano, elmo compreso (design exoframe pesante §12.6).
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4p2_shots.sh <variante> <cartella>
#
# Finestra 960x540, scala dell'interfaccia 2, mano destra ed EXO_SHOT_PLAIN_VIEW=true: senza ombre, ondeggiamento della
# vista ed effetti sul campo visivo due scatti della stessa scena coincidono (design exoframe pesante §10.1). Il
# giocatore e' in creativa fino al passo 8, che e' in sopravvivenza. I posti:
#   B             la stazione, nel posto e con le coordinate di m4a_shots.sh: la meta' principale in 0 -60 1, la
#                 laterale in -1 -60 1, il fronte a nord; il pesante sta sopra la principale, con i piedi in
#                 0,5 -59 1,5
#   F2            0,5 -60 30,5, dove il pesante si posa a terra e riceve la cella, con l'osservatore in 0,5 -60 35,5,
#                 rivolto a nord e con l'inclinazione -15, e la scatola buia attorno ai due: il posto e l'inquadratura
#                 della cella di m4p1_shots.sh
#   P             0,5 -60 -20,5, dove si smonta il pesante da terra
# I controlli fatti durante l'esecuzione sono comandi fra i passi: "execute if|unless", e per l'inventario il conto di
# "clear ... 0", che fallisce se l'oggetto non c'e'. Uno che non riesce ferma client_shot.sh (uscita 1, il comando in
# rcon.log), e la sequenza lo dice con "client_shot.sh e' uscito con 1".
#
#   1. attesa      "@attendi 12": la riga in chat del "gamemode creative" di client_shot.sh e l'avviso "Chat messages
#                  can't be verified" spariscono prima del primo scatto misurato (tools/client/README.md, regole degli
#                  scatti misurati)
#   2. ricetta     un lingotto di rame sblocca la ricetta del pesante, come le altre della mod (design exoframe pesante
#                  §12.9): "recipe take" riesce solo se il giocatore la conosce; l'inventario si svuota, poi "@attendi
#                  12", perche' l'avviso delle ricette sparisca
#   3. icona       nel secondo posto della barra, che non e' in mano, l'oggetto del pesante, quello di oggi e nulla:
#                  icona-pesante, icona-oggi, icona-vuota
#   4. a terra     un pavimento di pietra attorno a F2, lo stesso nei quattro scatti dopo; con l'oggetto del pesante in
#                  mano e il mirino sul pavimento in F2, un clic destro: li' c'e' un heavy_exoframe, e nessun telaio di
#                  oggi; la mano torna vuota
#   5. luci        dall'osservatore, almeno 8 s dopo ogni cambio: spento-giorno, il pesante appena posato, senza cella;
#                  spento-buio, nella scatola di pietra chiusa ("fill ... hollow", luce 0 dentro); da due blocchi e
#                  mezzo un clic destro con una cella carica in mano gliela monta; acceso-buio; pareti e tetto via
#                  (il pavimento resta) e, 20 s dopo, acceso-giorno: la vignetta del gioco, che al buio scurisce i bordi
#                  dello schermo, segue la luce dell'1 % a tick, e dopo 8 s ne resta un quinto. L'interfaccia resta
#                  visibile: e' un margine, perche' client_shot.sh rifiuta uno scatto con meno di 64 colori, e
#                  spento-buio ne ha 341, 128 anche fuori dall'interfaccia
#   6. sulla       la stazione posata dall'oggetto in B, come in m4a_shots.sh; in piedi su una pietra dietro di lei,
#      stazione    con l'oggetto del pesante in mano, un clic destro da accovacciati sulla faccia di sopra della
#                  principale lo posa la' sopra (in piedi il clic la aprirebbe); scatto pesante-sulla-stazione, dal
#                  fronte della stazione, quindi con il pesante di spalle: guarda chi lo posa. Poi, a mano vuota, un
#                  clic destro da accovacciati lo raccoglie: la' sopra non c'e' piu', e il suo oggetto e'
#                  nell'inventario
#   7. anteprima   sopra la principale il giocatore indossa il pesante dipinto di magenta ("exoframe debug wear heavy
#                  scrap 0 FF00FF FF00FF": sei pezzi e una cella carica) e ne esce tenendo V: il telaio resta piazzato
#                  li'. Il mirino sul fianco nord della principale, un clic destro la apre; il puntatore nel punto
#                  neutro 10,10, fuori dalla schermata: anteprima-0. Un clic sul posto del torso nel pannello del
#                  telaio: anteprima-scelta. Un clic su "All" e il puntatore sulla tinta lime, senza cliccare:
#                  prova-pesante, il primario dei sei pezzi in lime e il resto com'era. Tre trascinamenti nel ritaglio,
#                  da 620,250 a 648, 712 e 740 (0,75 gradi per pixel): anteprima-21, dove il pesante e' piu' largo,
#                  anteprima-90 e anteprima-180. Esc chiude la schermata; "exoframe remove", con lo sguardo sul telaio,
#                  lo toglie, e "kill" i pezzi e la cella che lascia a terra
#   8. da terra    in sopravvivenza, in P, un pesante armato rivolto a nord, senza armatura stivata. Il giocatore gli
#                  sta davanti a mano vuota: ogni "@click destro maiuscole" lo fa accovacciare (gli occhi a 1,27, la
#                  portata a 3,0) e smonta, e un secondo dopo si legge sul server, nell'inventario, che cosa e'
#                  arrivato:
#                    fascia   tp, altezza colpita e raggio [calcolo]      che cosa arriva, un clic alla volta
#                    mezzo    0.5 -60 -22.1 0 -55.2532, 3,0 a 2,105       il busto; un braccio; l'altro; l'elmo, e
#                                                                         ancora nessuna cella; la cella
#                    gambe    0.5 -60 -22.1 0 12.6804, 1,0 a 1,230        una gamba; l'altra; il telaio vuoto torna
#                                                                         oggetto, heavy_exoframe, e non e' piu' li'
#                    testa    0.5 -60 -21.2 0 -84.2223, 4,235 a 2,980     l'elmo, e non il busto (un secondo pesante
#                                                                         armato, nello stesso posto)
#                  Da terra si arriva a 4,27, e la testa comincia a 4,2: l'ultimo clic e' la prova di quella striscia, i
#                  cinque della fascia di mezzo che l'elmo ci arriva senza mirarla (design exoframe pesante §12.6)
#   9. fine        creativa, tp in 0,5 -60 -5,5 rivolto a sud: i tre scatti di client_shot.sh partono dalla prima
#                  persona, con l'interfaccia visibile, all'aperto, di giorno
#
# Controlli sugli scatti (arm_measure.sh), ciascuno con dove guarda e l'immagine sbagliata ma plausibile che rifiuta.
# "Dentro R" vuol dire un riquadro con X >= Rx, Y >= Ry, X + L <= Rx + RL e Y + A <= Ry + RA:
#   icona         nel secondo posto della barra (SLOT1_RECT): il magenta di icona-pesante, zero; la differenza fra
#                 icona-pesante e icona-vuota, almeno ICON_MIN pixel; quella fra icona-pesante e icona-oggi, almeno
#                 ICON_DIFF_MIN. Rifiuta la texture che manca, a scacchi magenta e neri; nessuna icona; l'icona del
#                 telaio di oggi al posto della sua
#   luci-giorno   le luci di spento-giorno nel riquadro della cella (CELL_RECT), zero; la differenza fra acceso-giorno e
#                 spento-giorno nell'area del pesante (HEAVY_RECT), almeno CELL_MIN pixel, tutti dentro CELL_RECT.
#                 Rifiuta una cella sempre accesa; un pesante che in uno dei due scatti non c'e', si sposta o cambia
#                 (pixel diversi fuori dalla cella); una cella carica che non riaccende nulla. Zero luci le darebbe
#                 anche un pesante che non c'e': per questo ogni scatto spento ha il suo gemello acceso (design exoframe
#                 pesante §6.2)
#   luci-buio     lo stesso con spento-buio e acceso-buio, nella scatola chiusa, ma di spento-buio si contano le braci
#                 (arm_measure.sh braci), zero: rifiuta anche una cella spenta disegnata a luce piena, di un rosso quasi
#                 nero che luci non conta. Di giorno e' una brace anche la cella spenta giusta
#   anteprima     il magenta dei quattro angoli nel ritaglio dell'anteprima (CLIP_RECT), almeno PREVIEW_MIN, e lo stesso
#                 numero in tutta la schermata (SCREEN_RECT): la tuta e' disegnata, e solo li'; la differenza nel
#                 ritaglio fra ogni angolo e ognuno di quelli prima, almeno ROT_MIN pixel: i trascinamenti l'hanno
#                 girata; a 0 gradi ogni lato del suo riquadro entro ROW_TOL pixel da PREVIEW_RECT. Rifiuta un'anteprima
#                 vuota; un trascinamento che non arriva o una vista che torna a un angolo di prima, e allora bordi
#                 guarderebbe due volte lo stesso lato; il telaio di oggi al posto del pesante, piu' basso e piu' largo;
#                 il pesante a un'altra scala
#   bordi         a ognuno dei quattro angoli: il riquadro del magenta dentro INSIDE_RECT, cioe' il ritaglio senza le
#                 quattro strisce del suo bordo; e in ciascuna striscia (STRIPS: le prime due righe, cioe' il pixel
#                 dell'interfaccia libero sopra l'elmo, l'ultima riga, la prima e l'ultima colonna) nessun pixel diverso
#                 dal fondo dell'anteprima senza tuta. Rifiuta il pesante a 32 pixel per blocco, che tocca la riga in
#                 alto, e una parte non dipinta che tocca il bordo a un angolo o a tutti e quattro: per questi
#                 ultimi il confronto e' con il fondo e non con anteprima-0, dove quella parte sarebbe la stessa. Uno
#                 scatto della stazione senza tuta non si puo' fare (senza un telaio vicino non si apre): il fondo e' lo
#                 sfondo della schermata com'e' nella sua texture (GUI_TEXTURE), con la scala 2, che il client disegna
#                 per primo, sotto la tuta. Che sia lo stesso lo dice il controllo quando e' ok: le quattro strisce,
#                 segni d'ottone degli angoli compresi, ne sono uguali al pixel
#   scelta        la differenza fra anteprima-scelta e anteprima-0 nel pannello del telaio e in quello centrale
#                 (PANELS_RECT), almeno SEL_MIN pixel: il clic e' arrivato (il bordo della scelta, l'intestazione e i
#                 posti dei moduli, design moduli §7.1); e nessuno nel ritaglio: dopo il clic la tuta e' ancora il
#                 pesante, nello stesso posto. Rifiuta un clic che non arriva e una vista che dopo il clic ha perso la
#                 corporatura (design exoframe pesante §12.11)
#   prova-pesante la differenza fra prova-pesante e anteprima-0 nel ritaglio, almeno TRIAL_MIN pixel, tutti dentro
#                 PREVIEW_RECT, dove stava il magenta, e in ogni pezzo almeno i suoi (PIECES); e il lime della tuta in
#                 prova (LIME_ON_SUIT), almeno TRIAL_LIME_MIN pixel. Rifiuta un colore che non si prova; un pezzo solo,
#                 qualunque, che resta magenta; e una prova che perde la corporatura e mostra il telaio di oggi, che
#                 cambierebbe anche pixel fuori da quel riquadro
# Da guardare, non misurato: pesante-sulla-stazione (il pesante senza pezzi, di spalle, in piedi sulla meta' principale,
# con il posto della cella scuro).
# Le regole degli scatti misurati (tools/client/README.md): il primo piu' di 12 s dopo il primo passo; nessun "gamemode"
# prima dell'ultimo; 3 s dopo che cambia un oggetto della barra; di giorno, 20 s dopo la scatola buia; il puntatore nel
# punto neutro con la schermata aperta, salvo in prova-pesante, che lo ha sulla tinta e si guarda solo nel ritaglio.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); il rifiuto con quattro blocchi liberi, il
# libro delle ricette vero e la fabbricazione (test in mondo e checklist); gli occhi dell'elmo e le spie, spenti o
# accesi, che stanno davanti (m4p3_shots.sh); l'ordine dei pezzi cliccando oltre 0,25 dal centro e l'armatura
# stivata, che torna per prima (test in mondo); un pezzo montato, smontato, riparato o dipinto alla stazione su un
# pesante (test in mondo); la portata di chi il pesante lo indossa (m4p1_shots.sh); un secondo giocatore.
#
# Dura circa quattro minuti a cache calde (misurati 221-261 s sulle quattro varianti: 200-234 s l'esecuzione di
# client_shot.sh, 16-27 s i controlli).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, sette controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e quattordici gli scatti. Con M4P2_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i
# controlli sugli scatti che la cartella ha gia' (per fissare soglie e riquadri senza riavviare il client): un
# log-check.txt non vuoto nella cartella fa fallire anche cosi', e anche uno che manca (l'esecuzione non e' arrivata in
# fondo al controllo dei log); la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i
# controlli)". Uscita 2: uso sbagliato, anche una variante che non e' delle quattro, prima di ogni altra cosa (e anche
# con M4P2_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria);
# EXO_SHOT_MAIN_HAND, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS ed EXO_SHOT_AIM_LOG le imposta questo script,
# qualunque valore abbiano nell'ambiente di chi lo chiama. Istruzioni in tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato cambierebbe l'HUD e la vignetta.
unset EXO_SHOT_CLIENT_PREFS
# E con un mondo senza preset di colori: un EXO_SHOT_PRESET_FILE ereditato ce li metterebbe.
unset EXO_SHOT_PRESET_FILE

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4p2_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4P2_SOLO_CONTROLLI:-}
# Lo scheletro comune delle sequenze e gli aiuti delle misure. Una variante che non e' delle quattro esce con 2 prima di
# ogni altra cosa, anche in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
u=${EXO_SHOT_USER:-Exo}

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# Una soglia di pixel e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su
# 1.21.1-neoforge, scritto accanto (quelli di icona e prova-pesante uguali al pixel sulle altre tre varianti; quello di
# scelta, cambiato con i moduli, misurato solo li').
# Il secondo posto della barra degli oggetti: il primo, 32x32+304+502, piu' i 40 pixel del passo.
SLOT1_RECT=32x32+344+502
# I pixel dell'icona del pesante che non sono quelli del posto vuoto (misurati 912, su 1024) e quelli che non sono
# dell'icona di oggi (misurati 772).
ICON_MIN=450
ICON_DIFF_MIN=380
# Il pesante piazzato in F2, dall'osservatore: l'area che lo contiene, dove acceso e spento si confrontano, e il
# riquadro e la soglia della cella, quelli di m4p1_shots.sh, con la stessa inquadratura (la faccia della cella
# fra le sue lamelle, misurata 50x20+455+229 e 588 pixel, allargata di 8 pixel per lato).
HEAVY_RECT=400x400+280+100
CELL_RECT=66x36+447+221
CELL_MIN=290
# Riquadri della schermata, quelli di m4a_shots.sh: la schermata, il ritaglio dell'anteprima, il pannello del telaio e
# il pannello centrale insieme.
SCREEN_RECT=632x464+164+38
CLIP_RECT=184x232+596+74
PANELS_RECT=408x236+178+72
# Il ritaglio dell'anteprima senza le quattro strisce del suo bordo, e le strisce: in alto, in basso, a sinistra e a
# destra.
INSIDE_RECT=182x229+597+76
STRIPS=(184x2+596+74 184x1+596+305 1x232+596+74 1x232+779+74)
# Il magenta del pesante nel ritaglio, a ogni angolo: la meta' del piu' piccolo dei quattro, quello di fianco (misurati
# 14146 a 0 gradi, 15905 a 21, 8009 a 90 e 13120 a 180).
PREVIEW_MIN=4000
# I pixel del ritaglio che cambiano fra due angoli: la meta' della coppia che cambia meno, il fronte e la schiena
# (misurati 17821 fra 0 e 21 gradi, 19458 fra 0 e 90, 20605 fra 21 e 90, 12007 fra 0 e 180, 18741 fra 21 e 180 e
# 19202 fra 90 e 180). Ogni angolo si confronta con tutti quelli prima e non con il solo precedente: una vista tornata a
# 0 gradi al posto di 90 o di 180 differirebbe dal precedente quanto basta.
ROT_MIN=6000
# Il riquadro del magenta a 0 gradi (misurato). Il telaio di oggi, a 32 pixel per blocco, sta in 167x198+604+96; il
# pesante a 32 arriverebbe alla riga in alto e ai due lati del ritaglio.
PREVIEW_RECT=147x217+614+77
# I pixel dei due pannelli che cambiano scegliendo il torso (misurati 3656, nel riquadro 350x222+222+78, gli stessi di
# m4a_shots.sh: il bordo della scelta che passa dall'elmo al torso, il nome nell'intestazione, il secondo posto per i
# moduli e "Craft", che per il torso e' spento).
SEL_MIN=1820
# I pixel del ritaglio che cambiano con il colore in prova sul pesante (misurati 9168, nel riquadro 132x207+622+77: le
# parti del primario dei sei pezzi), e quelli che prendono il colore piu' frequente delle piastre in lime, RRGGBB
# (misurati 2519; 0 prima della prova).
TRIAL_MIN=4580
LIME_ON_SUIT=619717
TRIAL_LIME_MIN=1250
# Gli stessi pixel pezzo per pezzo: il nome (sinistra e destra sono quelle dello scatto), un riquadro senza nemmeno un
# pixel degli altri pezzi, e il minimo (misurati 429, 2711, 942, 977, 1965 e 1972). Di chi e' ogni pixel lo dice la
# stessa prova con un pezzo scelto alla volta, fatta una volta su 1.21.1-neoforge: 429 dell'elmo, 2883 del torso, 942 e
# 977 delle braccia, 1965 e 1972 delle gambe, nessuno di due pezzi, e insieme i 9168.
PIECES=("elmo 27x29+674+77 210" "torso 70x70+653+108 1350" "braccio-sx 29x70+622+114 470"
    "braccio-dx 29x70+725+114 480" "gamba-sx 35x106+646+178 980" "gamba-dx 35x106+695+178 980")
# Pixel di scarto ammessi per un lato di PREVIEW_RECT.
ROW_TOL=2
# La texture della schermata della stazione, da cui i controlli fanno il fondo dell'anteprima senza tuta.
GUI_TEXTURE="$here/../../src/main/resources/assets/redstone_exoframes/textures/gui/station.png"
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
# La cella carica: dati dello stack come NBT su 1.20.1, nel componente custom_data su 1.21.1.
case "$variant" in
    1.20.1-*) cell='redstone_exoframes:redstone_cell{exoframes:{energy:10000}}' ;;
    *) cell='redstone_exoframes:redstone_cell[minecraft:custom_data={exoframes:{energy:10000}}]' ;;
esac
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata
OBSERVER="tp $u 0.5 -60 35.5 180 -15"
# Un clic da accovacciati a mano vuota sul pesante, e il secondo in cui il server smonta e consegna.
UNMOUNT=("@click destro maiuscole" "@attendi 1")
hold() { echo "item replace entity $u weapon.mainhand with $1"; }
slot1() { echo "item replace entity $u hotbar.1 with $1"; }
# heavy_at <if|unless> <x> <y> <z>: un pesante piazzato con i piedi in quel punto, o nessuno.
heavy_at() { echo "execute $1 entity @e[type=redstone_exoframes:heavy_exoframe,x=$2,y=$3,z=$4,distance=..0.2]"; }
# Gli oggetti della mod nell'inventario, sul server: count li conta in #conto ("clear" con 0 non toglie nulla, e
# fallisce se non ce n'e'), counted ne vuole tanti, none nessuno.
count() { echo "execute store result score #conto exo_shot run clear $u redstone_exoframes:$1 0"; }
counted() { echo "execute if score #conto exo_shot matches $1"; }
none() { echo "execute unless data entity $u Inventory[{id:\"redstone_exoframes:$1\"}]"; }

steps=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. ricetta: il lingotto di rame sblocca quella del pesante, e solo allora "recipe take" riesce
    "give $u minecraft:copper_ingot" "@attendi 2" "recipe take $u redstone_exoframes:heavy_exoframe" "clear $u"
    "@attendi 12"
    # 3. icona, nel secondo posto della barra
    "$(slot1 redstone_exoframes:heavy_exoframe)" "@attendi 3" "@scatto icona-pesante"
    "$(slot1 redstone_exoframes:exoframe)" "@attendi 3" "@scatto icona-oggi"
    "$(slot1 minecraft:air)" "@attendi 3" "@scatto icona-vuota"
    # 4. il pesante posato a terra dall'oggetto, in F2
    "fill -6 -61 24 6 -61 37 minecraft:stone" "$(hold redstone_exoframes:heavy_exoframe)"
    "tp $u 0.5 -60 27.5 0 28.3687" "@attendi 1" "@click destro" "@attendi 1"
    "$(heavy_at if 0.5 -60 30.5)" "execute unless entity @e[type=redstone_exoframes:exoframe]"
    "$(hold minecraft:air)"
    # 5. luci: spento di giorno e al buio, poi la cella carica, e acceso al buio e di giorno
    "$OBSERVER" "@attendi 8" "@scatto spento-giorno"
    "fill -6 -61 24 6 -54 37 minecraft:stone hollow" "@attendi 8" "@scatto spento-buio"
    "$(hold "$cell")" "tp $u 0.5 -60 33 180 0" "@attendi 1" "@click destro" "@attendi 1" "$(hold minecraft:air)"
    "$OBSERVER" "@attendi 8" "@scatto acceso-buio"
    "fill -6 -60 24 6 -54 37 minecraft:air" "@attendi 20" "@scatto acceso-giorno"
    # 6. la stazione, come in m4a_shots.sh, e il pesante posato sopra da accovacciati e poi raccolto
    "$(hold redstone_exoframes:station)" "tp $u 0.5 -60 0.5 0 55" "@attendi 1" "@click destro" "@attendi 1"
    "execute if block 0 -60 1 redstone_exoframes:station[facing=north,part=main]"
    "execute if block -1 -60 1 redstone_exoframes:station[facing=north,part=side]"
    "$(hold minecraft:air)" "@attendi 1"
    "setblock 0 -60 3 minecraft:stone" "$(hold redstone_exoframes:heavy_exoframe)"
    "tp $u 0.5 -59 3.5 180 32.4" "@attendi 1" "@click destro maiuscole" "@attendi 1" "$(heavy_at if 0.5 -59 1.5)"
    "$(hold minecraft:air)" "tp $u 0.5 -60 -5.5 0 0" "@attendi 3" "@scatto pesante-sulla-stazione"
    "tp $u 0.5 -59 3.5 180 0" "@attendi 1" "${UNMOUNT[@]}" "$(heavy_at unless 0.5 -59 1.5)"
    "$(count heavy_exoframe)" "$(counted 1)" "clear $u"
    # 7. anteprima: il pesante dipinto, indossato sopra la principale e lasciato li' con V; la schermata, la scelta del
    # torso, poi "All" con il puntatore sulla tinta lime, senza cliccare, e i tre trascinamenti; poi via la schermata,
    # il pesante e cio' che lascia a terra
    "tp $u 0.5 -59 1.5 0 15" "execute as $u run exoframe debug wear heavy scrap 0 FF00FF FF00FF" "@attendi 2"
    "@tieni v 2" "@attendi 1" "$(heavy_at if 0.5 -59 1.5)"
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1" "@click destro" "@attendi 2" "$NEUTRAL" "@attendi 1" "@scatto anteprima-0"
    "@clic 244 144" "$NEUTRAL" "@attendi 1" "@scatto anteprima-scelta"
    "@clic 276 260" "@punta 478 224" "@attendi 1" "@scatto prova-pesante" "$NEUTRAL"
    "@trascina 620 250 648 250" "@attendi 0.5" "$NEUTRAL" "@attendi 1" "@scatto anteprima-21"
    "@trascina 620 250 712 250" "@attendi 0.5" "$NEUTRAL" "@attendi 1" "@scatto anteprima-90"
    "@trascina 620 250 740 250" "@attendi 0.5" "$NEUTRAL" "@attendi 1" "@scatto anteprima-180"
    "@tieni Escape 0.2" "tp $u 0.5 -60 0.5 0 -40" "@attendi 1" "execute as $u run exoframe remove" "@attendi 0.5"
    "kill @e[type=minecraft:item]"
    # 8. da terra, in sopravvivenza: la fascia di mezzo, cinque clic
    "gamemode survival $u" "tp $u 0.5 -60 -20.5 180 0" "execute as $u run exoframe debug place heavy scrap"
    "tp $u 0.5 -60 -22.1 0 -55.2532" "@attendi 1"
    "${UNMOUNT[@]}" "$(count scrap_torso)" "$(counted 1)"
    "${UNMOUNT[@]}" "$(count scrap_arm)" "$(counted 1)"
    "${UNMOUNT[@]}" "$(count scrap_arm)" "$(counted 2)"
    "${UNMOUNT[@]}" "$(count scrap_helmet)" "$(counted 1)" "$(none redstone_cell)"
    "${UNMOUNT[@]}" "$(count redstone_cell)" "$(counted 1)"
    # le gambe, tre clic: con il terzo il telaio vuoto torna oggetto
    "tp $u 0.5 -60 -22.1 0 12.6804" "@attendi 1"
    "${UNMOUNT[@]}" "$(count scrap_leg)" "$(counted 1)"
    "${UNMOUNT[@]}" "$(count scrap_leg)" "$(counted 2)"
    "${UNMOUNT[@]}" "$(count heavy_exoframe)" "$(counted 1)" "$(heavy_at unless 0.5 -60 -20.5)"
    # la testa, un clic, su un secondo pesante armato
    "clear $u" "tp $u 0.5 -60 -20.5 180 0" "execute as $u run exoframe debug place heavy scrap"
    "tp $u 0.5 -60 -21.2 0 -84.2223" "@attendi 1"
    "${UNMOUNT[@]}" "$(count scrap_helmet)" "$(counted 1)" "$(none scrap_torso)"
    # 9. fine, all'aperto per i tre scatti di client_shot.sh
    "gamemode creative $u" "tp $u 0.5 -60 -5.5 0 15" "@attendi 4"
)
angles=(anteprima-0 anteprima-21 anteprima-90 anteprima-180)
shots=(icona-pesante icona-oggi icona-vuota spento-giorno spento-buio acceso-buio acceso-giorno pesante-sulla-stazione
    "${angles[@]}" anteprima-scelta prova-pesante)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4p2"
    fresh "$out" "${shots[@]}"
    EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false \
        run_shots "" "$out" "${steps[@]}"
else
    logs_read "" "$out"
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
# La schermata senza tuta: lo sfondo della texture (l'angolo in alto a sinistra), con la scala 2, dove sta la schermata.
# Se non riesce il file resta vuoto, e bordi, che lo legge, e' KO.
bare=$(mktemp) || { echo "ERRORE: file temporaneo non creato" >&2; exit 2; }
trap 'rm -f "$bare"' EXIT
bare_screen() {
    rect_of "$SCREEN_RECT"
    convert -size 960x540 xc:black \
        \( "$GUI_TEXTURE" -alpha off -crop "$((RL / 2))x$((RA / 2))+0+0" +repage -sample 200% \) \
        -geometry "+$RX+$RY" -composite "png:$bare"
}

checks() {
    local m1 m2 m3 good rest rect got want when lamps angle earlier strip borders
    local -a before # gli angoli gia' guardati
    local -A painted # il magenta di ogni angolo nel ritaglio, per anteprima e bordi

    # icona: quella del pesante nel suo posto della barra, contro il posto vuoto e contro quella di oggi
    m1=$(take_measure magenta "$out/icona-pesante.png" "$SLOT1_RECT")
    m2=$(take_measure differenza "$out/icona-pesante.png" "$out/icona-vuota.png" "$SLOT1_RECT")
    m3=$(take_measure differenza "$out/icona-pesante.png" "$out/icona-oggi.png" "$SLOT1_RECT")
    good=1
    [ "$(val "$m1" magenta)" -eq 0 ] && [ "$(val "$m2" pixel)" -ge "$ICON_MIN" ] \
        && [ "$(val "$m3" pixel)" -ge "$ICON_DIFF_MIN" ] && good=0
    want="in $SLOT1_RECT magenta=0, pixel >= $ICON_MIN contro il posto vuoto e >= $ICON_DIFF_MIN contro l'icona di oggi"
    verdict icona "$good" "$m1; contro il posto vuoto $m2; contro l'icona di oggi $m3" "$want"

    # luci-giorno e luci-buio: spento senza cella, e con la cella carica cambia la cella, e solo lei. Al buio la cella
    # spenta non deve avere nemmeno braci; di giorno le ha anche quando e' giusta
    for when in giorno buio; do
        lamps=luci
        [ "$when" = giorno ] || lamps=braci
        m1=$(take_measure "$lamps" "$out/spento-$when.png" "$CELL_RECT")
        m2=$(take_measure differenza "$out/acceso-$when.png" "$out/spento-$when.png" "$HEAVY_RECT")
        box "$m2"
        good=1
        [ "$(val "$m1" "$lamps")" -eq 0 ] && [ "$(val "$m2" pixel)" -ge "$CELL_MIN" ] && inside "$CELL_RECT" && good=0
        want="spento $lamps=0 in $CELL_RECT; fra acceso e spento, in $HEAVY_RECT, pixel >= $CELL_MIN, tutti dentro"
        want+=" $CELL_RECT"
        verdict "luci-$when" "$good" "spento $m1; fra acceso e spento $m2" "$want"
    done

    # anteprima: la tuta a ogni angolo, e solo nel ritaglio, girata rispetto a tutti quelli prima; di fronte, nel suo
    # riquadro
    rest=0 got="" before=()
    for angle in "${angles[@]}"; do
        m1=$(take_measure magenta "$out/$angle.png" "$CLIP_RECT")
        m2=$(take_measure magenta "$out/$angle.png" "$SCREEN_RECT")
        painted[$angle]=$m1
        [ "$(val "$m1" magenta)" -ge "$PREVIEW_MIN" ] && [ "$(val "$m2" magenta)" -eq "$(val "$m1" magenta)" ] || rest=1
        got+="${got:+; }$angle $m1, schermata $(val "$m2" magenta)"
        for earlier in "${before[@]}"; do
            m3=$(take_measure differenza "$out/$angle.png" "$out/$earlier.png" "$CLIP_RECT")
            [ "$(val "$m3" pixel)" -ge "$ROT_MIN" ] || rest=1
            got+=", contro $earlier $(val "$m3" pixel)"
        done
        before+=("$angle")
    done
    box "${painted[anteprima-0]}"
    rect=1
    if [ -n "$PREVIEW_RECT" ]; then
        rect_of "$PREVIEW_RECT"
        [ "$BL" -gt 0 ] && near "$ROW_TOL" $((BX - RX)) $((BY - RY)) $((BX + BL - RX - RL)) $((BY + BA - RY - RA)) \
            && rect=0
    fi
    want="magenta >= $PREVIEW_MIN nel ritaglio a ogni angolo, e lo stesso in tutta la schermata; nel ritaglio pixel"
    want+=" diversi >= $ROT_MIN contro ogni angolo prima; a 0 gradi ogni lato del riquadro entro $ROW_TOL pixel da"
    want+=" PREVIEW_RECT ${PREVIEW_RECT:-(vuoto)}"
    judge anteprima "$rest" "$rect" "$PREVIEW_RECT" "$got" "$want" "${BL}x${BA}+${BX}+${BY}"

    # bordi: a ogni angolo, dipinta o no, la tuta non tocca le strisce del ritaglio, che restano quelle del fondo
    bare_screen
    good=0 got=""
    for angle in "${angles[@]}"; do
        box "${painted[$angle]}"
        inside "$INSIDE_RECT" || good=1
        borders=""
        for strip in "${STRIPS[@]}"; do
            m2=$(val "$(take_measure differenza "$out/$angle.png" "$bare" "$strip")" pixel)
            [ "$m2" -eq 0 ] || good=1
            borders+=" $m2"
        done
        got+="${got:+; }$angle magenta in ${BL}x${BA}+${BX}+${BY}, strisce$borders"
    done
    want="il magenta dentro $INSIDE_RECT; in ogni striscia (alto, basso, sinistra, destra) 0 pixel diversi dal fondo"
    want+=" senza tuta"
    verdict bordi "$good" "$got" "$want"

    # scelta: il clic sul posto del torso cambia i pannelli, e non la tuta
    m1=$(take_measure differenza "$out/anteprima-scelta.png" "$out/anteprima-0.png" "$PANELS_RECT")
    m2=$(take_measure differenza "$out/anteprima-scelta.png" "$out/anteprima-0.png" "$CLIP_RECT")
    good=1
    [ "$(val "$m1" pixel)" -ge "$SEL_MIN" ] && [ "$(val "$m2" pixel)" -eq 0 ] && good=0
    verdict scelta "$good" "pannelli $m1; ritaglio $m2" \
        "pixel >= $SEL_MIN in $PANELS_RECT (il bordo della scelta, l'intestazione e i moduli), 0 nel ritaglio"

    # prova-pesante: il colore in prova si vede su ogni pezzo della tuta, che resta il pesante
    m1=$(take_measure differenza "$out/prova-pesante.png" "$out/anteprima-0.png" "$CLIP_RECT")
    m2=$(take_measure colore "$out/prova-pesante.png" "$LIME_ON_SUIT" "$CLIP_RECT")
    box "$m1"
    good=1
    by_piece differenza "$out/prova-pesante.png" "$out/anteprima-0.png" "${PIECES[@]}" \
        && [ "$(val "$m1" pixel)" -ge "$TRIAL_MIN" ] && inside "$PREVIEW_RECT" \
        && [ "$(val "$m2" colore)" -ge "$TRIAL_LIME_MIN" ] && good=0
    want="nel ritaglio pixel >= $TRIAL_MIN contro anteprima-0, tutti dentro $PREVIEW_RECT, il posto del pesante, in"
    want+=" ogni pezzo almeno i suoi ($PIECES_WANT), e $LIME_ON_SUIT >= $TRIAL_LIME_MIN"
    verdict prova-pesante "$good" "contro anteprima-0 $m1, per pezzo $PIECES_GOT; lime $m2" "$want"
}

want_shots "$out" "" "${shots[@]}"
run_checks checks 7
finish "$out"
