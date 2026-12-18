#!/usr/bin/env bash
# La sequenza della parte 4p-1 ("dentro e fuori dal pesante") nel client vero: l'esecuzione A di client_shot.sh con i
# passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh. E' il cancello del pesante
# (design exoframe pesante §6.1): il segnaposto del torso del pesante, che rende il giocatore alto 4,95 sui due lati; il
# secondo renderer GeckoLib, con il suo modello (il segnaposto di design exoframe pesante §4.5) e il suo strato delle
# luci; il secondo tipo di entita', heavy_exoframe, creato dal record del pesante all'uscita con V; su 1.20.1-fabric la
# configurazione dei mixin solo di Fabric, caricata dal client (un errore di mixin finirebbe in log-check.txt e
# fermerebbe l'esecuzione).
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
#                 nord e con l'inclinazione -15 (il centro della cella sta a circa 22 gradi sopra l'orizzonte: cosi'
#                 sta sopra il mirino, che a -20 ne coprirebbe 56 pixel), e la scatola buia attorno ai due;
#   P             0,5 -60 -20,5, il pilota.
# Un telaio piazzato in F si toglie (REMOVE) da tre blocchi, con lo sguardo su di lui: "exoframe remove" lo elimina e
# lascia a terra pezzi e cella, che "kill" toglie prima che finisca il ritardo di raccolta. I controlli fatti durante
# l'esecuzione sono comandi "execute if|unless" fra i passi: uno che non riesce ferma client_shot.sh (uscita 1, il
# comando in rcon.log), e la sequenza lo dice con "esecuzione A: client_shot.sh e' uscito con 1".
#
#   1. attesa     "@attendi 12", poi F1: l'interfaccia resta nascosta fino alla cella, e con lei chat e avvisi (vedi
#                 tools/client/README.md, regole degli scatti misurati)
#   2. vuoto      da S, senza telai: lo scatto vuoto
#   3. pesante    in F, rivolto a nord, "debug wear heavy scrap": sul server il giocatore e' alto oltre 4,90 e non fino
#                 a 5,0 (un volume sopra la testa, con e senza intersezione); V tenuto 2 s: l'uscita piazza in F un
#                 heavy_exoframe e nessun telaio di oggi, alto oltre 4,90 e non fino a 5,0 e largo oltre 0,7 e non
#                 fino a 0,9 (il riquadro 0,8 x 4,95); da S lo scatto piazzato-pesante; REMOVE
#   4. oggi       in F, rivolto a nord, "debug place scrap" piazza un telaio di oggi; da S lo scatto piazzato-oggi;
#                 REMOVE
#   5. indossati  in F, rivolto a nord con l'inclinazione 36; un passo avanti e lo stesso tp allineano il corpo alla
#                 testa, come in m4d_shots.sh. Il pesante dipinto di magenta ("debug wear heavy scrap 0 FF00FF
#                 FF00FF"), da dietro: indossato-pesante; il cambio di corporatura ("debug wear scrap 0 FF00FF FF00FF")
#                 e il telaio di oggi dipinto, da dietro: indossato-oggi; "debug wear off". Con la telecamera a 4
#                 blocchi dagli occhi (4,455) 34 e' la prima delle inclinazioni provate (30, 32, 34) con i piedi del
#                 pesante nello scatto: a 30 e a 32 escono dal bordo in basso (misurato su 1.21.1-neoforge)
#   6. soffitti   (design exoframe pesante §10.2) i due soffitti e i tappeti; il pesante dalla prima partenza, W tenuto
#                 3 s: in piedi passa sotto il soffitto a 5 (oltre x 29,5); dalla seconda, W tenuto 3 s: sopra i
#                 tappeti, in piedi, si ferma al bordo (mai oltre x 24,05); Maiusc e W tenuti 8 s: accovacciato passa
#                 (oltre x 29,5); "debug wear off"
#   7. cella      in F2, rivolto a nord, "debug wear heavy scrap" e V tenuto 2 s: il pesante piazzato in F2, con la
#                 cella verso sud; F1 rimostra l'interfaccia (sotto, le regole); dall'osservatore, di giorno, 8 s
#                 dopo, quando la riga in chat di "debug wear" e il messaggio dell'uscita sono spariti, cella-giorno;
#                 nella scatola di pietra chiusa ("fill -6 -61 24 6 -54 37 minecraft:stone hollow", luce 0 dentro),
#                 dopo 8 s, cella-buio; poi pareti e tetto via (il pavimento resta): l'esecuzione esce dalla scatola
#                 prima dei tre scatti finali
#   8. pilota     (design exoframe pesante §3.2, §10.3) in P, rivolto a nord con l'inclinazione 15; un passo avanti e
#                 lo stesso tp allineano il corpo alla testa. "debug wear heavy bare", F1 nasconde l'interfaccia e
#                 F5 due volte porta la telecamera di fronte: finestra, il pilota dalla finestra del telaio nudo; lo
#                 stesso con il pilota invisibile ("effect give ... invisibility 30 0 true", particelle nascoste,
#                 come in m3d_shots.sh), finestra-invisibile; tolto l'effetto, "debug wear heavy scrap": torso, e lo
#                 stesso con il pilota invisibile, torso-invisibile; F5 e F1 riportano la prima persona e
#                 l'interfaccia; "debug wear off"
#   9. fine       tp in 0,5 -60 -5,5 rivolto a sud: i tre scatti di client_shot.sh partono dalla prima persona, con
#                 l'interfaccia visibile, all'aperto, di giorno
#
# Controlli dopo l'esecuzione, sugli scatti (arm_measure.sh), ciascuno con il suo riquadro e l'immagine sbagliata ma
# plausibile che rifiuta:
#   sagoma        differenza piazzato-pesante vuoto e differenza piazzato-oggi vuoto: la riga in fondo dei due
#                 riquadri uguale entro SIL_BOTTOM_TOL (gli stessi piedi); l'altezza del pesante divisa per quella di
#                 oggi fra SIL_RATIO_MIN e SIL_RATIO_MAX centesimi; il riquadro del pesante entro ROW_TOL pixel per
#                 lato da SIL_RECT. Rifiuta il pesante disegnato a 2,75 invece che a 3 (il rapporto 1,48 [stima]), il
#                 disegno di oggi al posto del pesante (1,00), un pesante piazzato altrove o di un'altra misura
#   indossato     magenta indossato-pesante e magenta indossato-oggi: l'altezza del primo divisa per quella del secondo
#                 fra WORN_RATIO_MIN e WORN_RATIO_MAX centesimi; la riga in fondo del pesante al piu' WORN_BOTTOM_MAX
#                 (i piedi nello scatto, con 2 pixel di margine dal bordo); la riga in cima e quella in fondo del
#                 pesante entro ROW_TOL da quelle di WORN_RECT (la larghezza no: le braccia oscillano, design exoframe
#                 pesante §10.3). Rifiuta il pesante disegnato a 2,75 (circa 1,20 [stima]), il disegno di oggi con la
#                 grandezza del pesante (0,73 [stima]) e un pesante tagliato dal bordo dello scatto
#   cella         luci di cella-buio almeno CELL_MIN e lontane da quelle di cella-giorno al piu' un ventesimo di queste
#                 (al buio la cella e' quella di giorno: la luce piena non dipende dalla luce del posto); il riquadro
#                 delle luci di cella-buio dentro CELL_RECT. Rifiuta un pesante senza il suo strato delle luci, o con
#                 la maschera di oggi, che sul segnaposto non accende nulla (0 luci al buio), e la cella fuori posto
#   finestra      differenza finestra finestra-invisibile in WINDOW_RECT, le colonne fra i due bracci della tuta (le
#                 braccia oscillano da ferme, design exoframe pesante §10.3, e lo scatto intero ne avrebbe la
#                 differenza anche con la finestra chiusa): almeno PILOT_MIN pixel, il pilota senza torso. Rifiuta un
#                 segnaposto con la finestra chiusa (0 pixel del pilota) e un pilota nascosto senza torso (una regola
#                 che lo nasconde comunque). Con il telaio nudo e con tutti i pezzi la regola del pesante e quella di
#                 oggi nascondono le stesse parti: l'elmo e le braccia senza torso li prova PilotPoseTest
#   torso         differenza torso torso-invisibile in TORSO_RECT, le colonne di WINDOW_RECT dalla riga 0 al fondo di
#                 WINDOW_RECT (il busto e la testa della tuta, senza le braccia): al piu' TORSO_MAX pixel, due scatti
#                 identici (design exoframe pesante §10.3): con il torso il pilota non si vede. Con tutti i pezzi la
#                 regola nasconde tutto il pilota, quindi rifiuta una parte del pilota, o il suo secondo strato della
#                 skin, che resta disegnata e si vede: fuori dal torso o dalla testa della tuta (con il sollevamento di
#                 48 il pilota li toccherebbe, design exoframe pesante §3.1) o da una finestra che il torso non chiude
#                 (che da sola, con il pilota nascosto, la prova HeavyPlaceholderGeometryTest). La riga dice anche la
#                 differenza nello scatto intero, che con le braccia fa migliaia di pixel: il riquadro le esclude
# Il riquadro del client in movimento non ha ancora un controllo che possa fallire: in creativa il server non scrive
# mai "moved wrongly" e rimanda indietro in silenzio un client che urta (design exoframe pesante §11).
# Da guardare, non misurati: vuoto e piazzato-* (il pesante grigio e intero, il telaio di oggi piu' basso, nello
# stesso posto), indossato-* (le due tute dipinte, da dietro, i piedi dentro lo scatto), cella-* (la cella rossa al
# centro della schiena, sopra il mirino, accesa al buio), finestra (il busto e la testa del pilota nella finestra) e
# torso (il torso chiuso, nessun pezzo del pilota fuori). Le regole degli scatti misurati (tools/client/README.md): il
# primo almeno 12 s dopo il primo passo; nessun oggetto dato al giocatore e nessun "gamemode"; le viste da osservatore
# e in terza persona con l'interfaccia nascosta (F1), che toglie anche chat e avvisi, tranne le due della cella. Nella
# scatola buia, con l'interfaccia nascosta, lo scatto avrebbe solo il nero e i rossi della cella, 21 colori, e
# client_shot.sh lo rifiuterebbe come schermo vuoto (ne vuole 64): con l'interfaccia visibile ha la barra degli
# oggetti, la mano vuota e il mirino (224-230 colori), nessuno dei quali e' rosso lampada, tranne di giorno su
# 1.20.1-fabric un pixel del bordo della mano (vedi CELL_MIN), e cella-giorno ha la stessa interfaccia, cosi' i due
# scatti si confrontano.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo; la configurazione dei mixin solo di Fabric
# nei jar la prova il controllo (e3) di check_jars.sh); la portata e gli scarti della mira (gli agganci del mixin di
# Fabric 1.20.1 non cambiano ancora nulla, design exoframe pesante §3.4); le ombre, spente nell'esecuzione A; il pilota
# accovacciato, camminando, da dietro e con il solo elmo o le sole braccia (la regola del pesante e' provata in
# PilotPoseTest); il braccio in prima persona, l'oggetto in mano e la testa della tuta del pesante; la morte, il
# rientro, la raccolta e un mondo riaperto con un pesante; le pose a carponi e a nuoto; un secondo giocatore.
#
# Dura circa tre minuti a cache calde: misurati 188 s su 1.21.1-neoforge e 196 s su 1.20.1-forge, con la compilazione
# della variante dopo un cambio del codice, quasi tutti dell'esecuzione di client_shot.sh (prima del passo del pilota
# 161 s su 1.21.1-neoforge, 159 s su 1.20.1-fabric, 166 s su 1.20.1-forge e 153 s su 1.21.1-fabric). I riquadri e i
# rapporti misurati sono uguali sulle quattro varianti in cio' che i controlli ne leggono (di WORN_RECT la riga in cima
# e quella in fondo: vedi sotto); i conti dei pixel cambiano di qualche unita' (i valori accanto alle soglie, piu'
# sotto).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti valutati anche dopo
# un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh e' uscito con 0 e
# ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano solo se ci sono
# tutti e undici gli scatti. Con M4P1_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli sugli scatti
# che la cartella ha gia' (per fissare soglie e riquadri senza riavviare il client): un log-check.txt non vuoto nella
# cartella fa fallire anche cosi', e anche uno che manca (l'esecuzione non e' arrivata al controllo dei log), e la riga
# finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)". Uscita 2: uso sbagliato,
# anche una variante che non e' delle quattro, prima di ogni altra cosa (e anche con M4P1_SOLO_CONTROLLI=1). Le
# variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria); EXO_SHOT_MAIN_HAND ed
# EXO_SHOT_PLAIN_VIEW le imposta questo script per l'esecuzione, qualunque valore abbiano nell'ambiente di chi lo
# chiama. Istruzioni in tools/client/README.md.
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
# exoframe pesante §8); un riquadro vuoto fa scrivere al suo controllo il riquadro misurato, con KO "da misurare".
# Il pesante piazzato in F, visto da S: il riquadro di "differenza piazzato-pesante vuoto" (misurato 154x226+403+120,
# 26430 pixel; lo stesso riquadro sulle altre tre varianti, con 26426 pixel sulle due 1.20.1). Con il segnaposto intero
# (design exoframe pesante §4.5) lo stesso riquadro, con 25846 pixel su 1.21.1-neoforge e 25842 su 1.20.1-forge.
SIL_RECT=154x226+403+120
# Il pesante indossato, dipinto, da dietro: il riquadro di "magenta indossato-pesante" (misurato 274x303+343+220,
# 20321 pixel; poi, sulle quattro varianti, da 20232 a 20361 pixel, con la riga in cima e quella in fondo sempre
# queste, e una volta su 1.21.1-fabric 284x303+333+220, 20232 pixel, per un pixel del braccio sinistro: le braccia
# oscillano), di cui il controllo legge solo la riga in cima e quella in fondo. Con il segnaposto intero, in due
# esecuzioni per variante, larghezze da 289 a 295 e da 22051 a 22382 pixel su 1.21.1-neoforge, da 285 a 294 e da
# 21932 a 22296 pixel su 1.20.1-forge: la cima e il fondo sempre queste, e piu' magenta, perche' sotto il gomito il
# dietro dei pezzi non e' piu' coperto dal telaio del braccio.
WORN_RECT=274x303+343+220
# Le luci del pesante piazzato in F2, al buio, dall'osservatore: il riquadro di "luci cella-buio" (misurato
# 50x12+455+229, la faccia della cella) allargato di 8 pixel per lato.
CELL_RECT=66x28+447+221
# Le luci di cella-buio: la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su
# 1.21.1-neoforge (600, come di giorno; 600 al buio anche sulle altre tre varianti, e di giorno 601 su 1.20.1-fabric,
# dove e' rosso lampada anche un pixel del bordo della mano).
CELL_MIN=300
# I rapporti fra le altezze, in centesimi: il pesante piazzato e quello di oggi visti da S (misurato 1,60, 226 su 141
# pixel; il pesante disegnato a 2,75 darebbe 1,48 [stima]); il pesante e quello di oggi indossati, da dietro con
# l'inclinazione 36 (misurato 1,31, 303 su 231 pixel; il pesante disegnato a 2,75 darebbe circa 1,20 [stima]).
SIL_RATIO_MIN=154
SIL_RATIO_MAX=168
WORN_RATIO_MIN=126
WORN_RATIO_MAX=145
# La riga in fondo del pesante indossato, al piu': i piedi dentro lo scatto, con 2 pixel di margine dal bordo, la riga
# 539 (misurata 522).
WORN_BOTTOM_MAX=537
# Pixel di scarto ammessi fra le righe in fondo dei due telai piazzati, gli stessi piedi (misurate 345 e 344).
SIL_BOTTOM_TOL=4
# Il pilota dalla finestra del pesante nudo, di fronte: il riquadro della differenza finestra finestra-invisibile nelle
# colonne fra i due bracci della tuta, allargato di 4 pixel per lato dentro quelle colonne (misurato 91x121+434+314,
# 8871 pixel, nelle colonne da 370 a 589, e lo stesso con 12 pixel di margine per lato, 0,6 px del modello: la
# differenza delle braccia, che oscillano, finisce alla colonna 369 e comincia alla 590, al bordo del busto, che di
# fronte copre il resto del braccio). Nelle esecuzioni dopo, il pilota in 91x121+434+314 o 92x121+434+314, da 8765 a
# 8881 pixel sulle due varianti provate: le sue braccia oscillano.
WINDOW_RECT=99x129+430+310
# I pixel del pilota in WINDOW_RECT, almeno: la meta', arrotondata per difetto alla decina, del valore misurato su
# 1.21.1-neoforge (8871).
PILOT_MIN=4430
# Con il torso, i pixel diversi in TORSO_RECT fra il pilota disegnato e quello invisibile, al piu': due scatti identici
# (design exoframe pesante §10.3). TORSO_RECT sono le colonne di WINDOW_RECT, dalla riga 0 al fondo di WINDOW_RECT,
# cioe' 99x439+430+0 (misurati 0 pixel; nello scatto intero 4540, tutti nelle braccia; nelle esecuzioni dopo 0, con
# lo scatto intero da 4540 a 8574).
TORSO_MAX=8
# Pixel di scarto ammessi per un lato o una riga di un riquadro misurato.
ROW_TOL=2
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
W="execute as $u run exoframe debug wear" # seguito da "heavy scrap", "heavy bare", "scrap" o "off"
F1="@tieni F1 0.2"                        # nasconde o rimostra l'interfaccia
F5="@tieni F5 0.2"                        # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona
INV="effect give $u minecraft:invisibility 30 0 true" # il pilota invisibile, senza particelle
VIS="effect clear $u minecraft:invisibility"
# Toglie il telaio piazzato in F (vedi il commento di testa).
REMOVE=("tp $u 0.5 -60 -2.5 0 15" "@attendi 1" "execute as $u run exoframe remove" "@attendi 0.5"
    "kill @e[type=minecraft:item]")

steps_a=(
    # 1. attesa, poi l'interfaccia nascosta fino alla cella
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
    "tp $u 0.5 -60 0.5 180 36" "@tieni w 0.8" "tp $u 0.5 -60 0.5 180 36"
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
    # 7. la cella: il pesante lasciato con V in F2, guardato da dietro con l'interfaccia visibile (vedi il commento di
    # testa), di giorno, quando chat e barra delle azioni sono vuote, e nella scatola buia, da cui si esce prima della
    # fine
    "tp $u 0.5 -60 30.5 180 0" "$W heavy scrap" "@attendi 2" "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=30.5,distance=..0.2]"
    "$F1" "tp $u 0.5 -60 35.5 180 -15" "@attendi 8" "@scatto cella-giorno"
    "fill -6 -61 24 6 -54 37 minecraft:stone hollow" "@attendi 8" "@scatto cella-buio"
    "fill -6 -60 24 6 -54 37 minecraft:air" "@attendi 2"
    # 8. il pilota, di fronte, con l'interfaccia nascosta: dalla finestra del pesante nudo, poi con il torso, ogni volta
    # anche invisibile (design exoframe pesante §3.2, §10.3)
    "tp $u 0.5 -60 -20.5 180 15" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 15" "$W heavy bare" "@attendi 3"
    "$F1" "$F5" "$F5" "@attendi 3" "@scatto finestra" "$INV" "@attendi 1" "@scatto finestra-invisibile" "$VIS"
    "$W heavy scrap" "@attendi 3" "@scatto torso" "$INV" "@attendi 1" "@scatto torso-invisibile" "$VIS"
    "$F5" "$F1" "$W off"
    # 9. fine: in prima persona, con l'interfaccia visibile, all'aperto, per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15" "@attendi 4"
)
shots_a=(vuoto piazzato-pesante piazzato-oggi indossato-pesante indossato-oggi cella-giorno cella-buio finestra
    finestra-invisibile torso torso-invisibile)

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
elif [ ! -f "$out/log-check.txt" ]; then
    # solo i controlli: client_shot.sh toglie log-check.txt all'inizio e lo scrive in fondo, quindi senza il file
    # l'esecuzione si e' fermata prima e i suoi log non li ha letti nessuno
    problems+=("esecuzione A: manca $out/log-check.txt, l'esecuzione non e' arrivata al controllo dei log")
elif [ -s "$out/log-check.txt" ]; then
    # solo i controlli: gli avvisi del mod dell'esecuzione che ha fatto gli scatti fanno fallire lo stesso
    problems+=("esecuzione A: avvisi del mod fuori elenco in $out/log-check.txt")
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
missing=()
for s in "${shots_a[@]}"; do [ -f "$out/$s.png" ] || missing+=("$s"); done

# Gli aiuti delle misure (take_measure, val, box, inside, verdict) e l'elenco failed: tools/client/measure_lib.sh.
source "$here/measure_lib.sh" || exit 2
# ratio <a> <b>: a / b con due decimali, "-" se b non e' positivo.
ratio() { awk -v a="$1" -v b="$2" 'BEGIN { if (b > 0) printf "%.2f", a / b; else printf "-" }'; }
# between <a> <b> <min> <max>: a / b fra min e max centesimi, estremi compresi (b positivo).
between() { [ "$2" -gt 0 ] && [ $(($1 * 100)) -ge $(($3 * $2)) ] && [ $(($1 * 100)) -le $(($4 * $2)) ]; }
# near <tolleranza> <d>...: ogni scarto dato e' al piu' la tolleranza, in pixel, in un verso o nell'altro.
near() {
    local tol=$1 d
    shift
    for d in "$@"; do [ "${d#-}" -le "$tol" ] || return 1; done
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
    local heavy today dark day hl ha hx hy tl ta tx ty rest rect got want measured pilot torso_rect same whole n

    # sagoma: i due telai piazzati in F visti da S, ciascuno per differenza con lo scatto vuoto
    heavy=$(take_measure differenza "$out/piazzato-pesante.png" "$out/vuoto.png")
    today=$(take_measure differenza "$out/piazzato-oggi.png" "$out/vuoto.png")
    box "$today"
    tl=$BL ta=$BA tx=$BX ty=$BY
    box "$heavy"
    hl=$BL ha=$BA hx=$BX hy=$BY
    rest=1
    [ "$hl" -gt 0 ] && [ "$tl" -gt 0 ] && near "$SIL_BOTTOM_TOL" $((hy + ha - ty - ta)) \
        && between "$ha" "$ta" "$SIL_RATIO_MIN" "$SIL_RATIO_MAX" && rest=0
    rect=1
    if [ -n "$SIL_RECT" ]; then
        rect_of "$SIL_RECT"
        [ "$hl" -gt 0 ] && near "$ROW_TOL" $((hx - RX)) $((hy - RY)) $((hx + hl - RX - RL)) $((hy + ha - RY - RA)) \
            && rect=0
    fi
    got="piazzato-pesante $heavy; piazzato-oggi $today; altezze $ha e $ta, rapporto $(ratio "$ha" "$ta");"
    got+=" righe in fondo $((hy + ha - 1)) e $((ty + ta - 1))"
    want="righe in fondo uguali entro $SIL_BOTTOM_TOL; rapporto fra $SIL_RATIO_MIN e $SIL_RATIO_MAX centesimi; ogni"
    want+=" lato del riquadro del pesante entro $ROW_TOL pixel da SIL_RECT ${SIL_RECT:-(vuoto)}"
    judge sagoma "$rest" "$rect" "$SIL_RECT" "$got" "$want" "${hl}x${ha}+${hx}+${hy}"

    # indossato: le due tute dipinte, da dietro; contano le altezze, non le larghezze (le braccia oscillano)
    heavy=$(take_measure magenta "$out/indossato-pesante.png")
    today=$(take_measure magenta "$out/indossato-oggi.png")
    box "$today"
    ta=$BA
    box "$heavy"
    hl=$BL ha=$BA hx=$BX hy=$BY
    rest=1
    [ "$hl" -gt 0 ] && between "$ha" "$ta" "$WORN_RATIO_MIN" "$WORN_RATIO_MAX" \
        && [ $((hy + ha - 1)) -le "$WORN_BOTTOM_MAX" ] && rest=0
    rect=1
    if [ -n "$WORN_RECT" ]; then
        rect_of "$WORN_RECT"
        [ "$hl" -gt 0 ] && near "$ROW_TOL" $((hy - RY)) $((hy + ha - RY - RA)) && rect=0
    fi
    got="indossato-pesante $heavy; indossato-oggi $today; altezze $ha e $ta, rapporto $(ratio "$ha" "$ta");"
    got+=" righe in cima e in fondo del pesante $hy e $((hy + ha - 1))"
    want="rapporto fra $WORN_RATIO_MIN e $WORN_RATIO_MAX centesimi; la riga in fondo del pesante al piu'"
    want+=" $WORN_BOTTOM_MAX; la cima e il fondo del pesante entro $ROW_TOL pixel da quelli di WORN_RECT"
    want+=" ${WORN_RECT:-(vuoto)}"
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

    # finestra: senza torso il pilota si vede dalla finestra, nelle colonne fra i due bracci della tuta; con WINDOW_RECT
    # ancora vuoto la differenza dello scatto intero, braccia comprese, da cui si misura
    if [ -n "$WINDOW_RECT" ]; then
        pilot=$(take_measure differenza "$out/finestra.png" "$out/finestra-invisibile.png" "$WINDOW_RECT")
    else
        pilot=$(take_measure differenza "$out/finestra.png" "$out/finestra-invisibile.png")
    fi
    box "$pilot"
    rest=1
    [ "$(val "$pilot" pixel)" -ge "$PILOT_MIN" ] && rest=0
    got="finestra $pilot"
    want="pixel del pilota >= $PILOT_MIN in WINDOW_RECT ${WINDOW_RECT:-(vuoto)}"
    measured="${BL}x${BA}+${BX}+${BY} nello scatto intero, braccia comprese"
    judge finestra "$rest" 0 "$WINDOW_RECT" "$got" "$want" "$measured"

    # torso: con il torso il pilota non si vede, nel busto e nella testa della tuta (TORSO_RECT, senza le braccia)
    whole=$(take_measure differenza "$out/torso.png" "$out/torso-invisibile.png")
    torso_rect=
    same=$whole
    if [ -n "$WINDOW_RECT" ]; then
        rect_of "$WINDOW_RECT"
        torso_rect="${RL}x$((RY + RA))+${RX}+0"
        same=$(take_measure differenza "$out/torso.png" "$out/torso-invisibile.png" "$torso_rect")
    fi
    box "$same"
    rest=1
    n=$(val "$same" pixel)
    [ "$n" -ge 0 ] && [ "$n" -le "$TORSO_MAX" ] && rest=0
    got="torso $same; nello scatto intero $(val "$whole" pixel) pixel, braccia comprese"
    want="al piu' $TORSO_MAX pixel diversi in TORSO_RECT ${torso_rect:-(da WINDOW_RECT, vuoto)}"
    judge torso "$rest" 0 "$WINDOW_RECT" "$got" "$want" "${BL}x${BA}+${BX}+${BY} nello scatto intero"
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
