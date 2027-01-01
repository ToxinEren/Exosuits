#!/usr/bin/env bash
# La sequenza della parte 4a ("il banco" e "il banco al lavoro") nel client vero: un'esecuzione di client_shot.sh con
# i passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh.
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <variante> <cartella>
#
# Il giocatore resta in creativa in 0,5 -60 0,5 rivolto a sud; finestra 960x540 e scala dell'interfaccia 2, quindi
# interfaccia 480x270 e schermata della stazione (316x232) con l'angolo nel punto 82,19 dell'interfaccia, cioe' il
# riquadro 632x464+164+38 negli scatti. Un punto (x, y) della schermata e' il punto (2 (82 + x), 2 (19 + y)) degli
# scatti. La stazione sta in 0 -60 1 (la meta' principale) e -1 -60 1 (la laterale, alla destra di chi la posa
# guardando a sud), con il fronte a nord, verso il giocatore; dal passo 5 al passo 16 il telaio sta sopra la
# principale, con i piedi in 0,5 -59 1,5.
#
#   1. attesa       "@attendi 12": la riga in chat del "gamemode creative" di client_shot.sh e l'avviso "Chat
#                   messages can't be verified" (460x110+500+0, sopra il ritaglio dell'anteprima) spariscono prima
#                   del primo scatto misurato (vedi tools/client/README.md, regole degli scatti misurati)
#   2. ricetta      un lingotto di rame nell'inventario sblocca la ricetta della stazione, come le altre della mod:
#                   "recipe take" riesce solo se il giocatore la conosce; poi "@attendi 12", perche' l'avviso delle
#                   ricette sbloccate sparisca prima del primo scatto misurato
#   3. posa         con la stazione in mano e il mirino sul pavimento davanti (inclinazione 55) un clic destro la posa
#                   con l'oggetto: "execute if block" vuole la principale in 0 -60 1 e la laterale in -1 -60 1, con
#                   il fronte a nord; la mano torna vuota, e dopo un secondo, quando l'oggetto che scende non copre piu'
#                   la laterale, scatto stazione-posata, da guardare: le due meta' affiancate e scoperte, con la
#                   grafica della parte 4d (direzione A, Officina: a sinistra lo schermo di redstone, le manopole e
#                   la leva della principale, a destra i due cassetti della laterale) e i fronti verso il giocatore
#                   (l'estremo ovest della laterale esce dal bordo destro dello scatto), nessun blocco viola e nero
#                   (un modello o una texture mancante)
#   4. senza telaio con l'inclinazione 60 il mirino sta sul fianco nord della principale: un clic destro, senza telai
#                   a portata, non apre nulla; scatto nessun-telaio mezzo secondo dopo, da guardare: nessuna
#                   schermata e, sulla barra delle azioni, "No exoframe nearby: place one on the station or within 2
#                   blocks"
#   5. telaio       in piedi sopra la principale il giocatore indossa la tuta Rottame dipinta di magenta (/exoframe
#                   debug wear: sei pezzi e una cella carica) e ne esce tenendo V: il telaio resta piazzato dove
#                   stavano i piedi, sopra la principale ("execute if entity" lo vuole in 0,5 -59 1,5); poi il
#                   giocatore torna in 0,5 -60 0,5 con l'inclinazione 60
#   6. apertura     il mirino sul fianco nord della principale, sotto il telaio: un clic destro la apre sul telaio, con
#                   i dati extra; la schermata si apre solo se la stazione trova il telaio, se il tipo del menu porta i
#                   dati e se la schermata e' registrata (su NeoForge un errore della registrazione sarebbe
#                   silenzioso); il puntatore nel punto neutro 10,10, fuori dalla schermata; scatto stazione-aperta, da
#                   guardare: la schermata scura al centro; a sinistra il pannello del telaio, i sei pezzi con il bordo
#                   verde (integri), l'elmo, la scelta dell'apertura, con il secondo bordo bianco, e la cella con il
#                   bordo rosso; al centro "Scrap Helmet", "Intact" in verde, "180 / 180" e la barra piena, e sotto
#                   la barra il riquadro del materiale con il lingotto di ferro, acceso e senza numero (in creativa
#                   non si paga), e "Repair" e "Max: 0" spenti, con le etichette scure (il pezzo scelto e' al massimo:
#                   design M4 §19.4); la riga della riparazione resta cosi' in tutti gli scatti della schermata, dove
#                   il pezzo scelto e' sempre integro; sotto di lei la vernice (design M4 §21.4): "Primary" premuto e
#                   "Secondary", le sedici tinte senza velo (in creativa non si paga) e il colore del livello; in fondo
#                   i moduli (design moduli §7.1): il posto dell'elmo, vuoto, e "Craft"; a destra la tuta dipinta di
#                   magenta, di fronte, in piedi, tagliata dal ritaglio se ne esce, e sotto di lei le tre righe dei
#                   preset di colori, "empty" perche' il mondo e' nuovo, con "apply" spento e "save" acceso; sotto
#                   l'inventario (la schermata e' opaca: il telaio dipinto dietro, nel mondo, si vede solo attorno)
#   7. rotazione    trascinando con il tasto sinistro nel ritaglio dell'anteprima da 620,250 a 740,250 (60 pixel
#                   dell'interfaccia, 1,5 gradi per pixel) la tuta gira di 90 gradi; l'angolo segue la distanza dal
#                   punto premuto, quindi non conta il salto del puntatore da 10,10 a 620,250 che su 1.21.1, a pochi
#                   fotogrammi al secondo, arriva alla schermata nel primo trascinamento; il puntatore di nuovo nel
#                   punto neutro; scatto girata, da guardare: la tuta di fianco, nient'altro cambiato
#   8. suggerimento il puntatore sul posto del torso nel pannello del telaio (punto 244,144); scatto
#                   suggerimento-torso, da guardare: il suggerimento con le quattro righe del torso, "Torso", "Scrap
#                   Torso", "Durability 180 / 180" e "Intact" in verde; poi il puntatore di nuovo nel punto neutro
#   9. scelta       clic sinistro sul posto del torso (punto 244,144) con il cursore vuoto: il client sceglie il torso
#                   subito, come i menu del gioco base, e manda il numero 1 al server; il puntatore nel punto neutro;
#                   scatto scelta-torso, da guardare: il secondo bordo bianco attorno al torso e non piu' attorno
#                   all'elmo, nell'intestazione "Scrap Torso", e in fondo due posti per i moduli invece di uno e
#                   "Craft" spento, perche' per il torso non c'e' un modulo da costruire (design moduli §7.1)
#  10. smontaggio   clic sinistro con le maiuscole sul posto dell'elmo (punto 244,100): il numero 16 va al server, che
#                   smonta l'elmo e lo da' al giocatore, nel primo slot libero che non e' quello in mano, lo slot 1
#                   della barra ("execute if data" lo vuole li'); il puntatore nel punto neutro; scatto smontato, da
#                   guardare: al posto dell'elmo il posto vuoto con il fantasma dell'elmo, la tuta senza elmo e l'elmo
#                   nel secondo posto della barra
#  11. montaggio    clic sinistro sullo slot 1 della barra (punto 232,470): l'elmo va sul cursore ("execute unless
#                   data" vuole vuoto lo slot 1); trascinando da 244,100 (premuto sul posto dell'elmo: il numero 8 va
#                   al server, che monta l'elmo del cursore) a 100,250 (lasciato fuori dalla schermata) il rilascio non
#                   arriva al gioco base, che altrimenti getterebbe la pila: "execute unless entity" vuole nessun
#                   oggetto a terra; in creativa montare non consuma il pezzo, quindi l'elmo e' ancora sul cursore. Il
#                   puntatore sul posto dell'elmo (punto 244,100); scatto prima-della-risposta; un clic li' manda di
#                   nuovo 8, ora su un posto occupato, e il server risponde con la risposta dello slot occupato, che
#                   arriva con la vista (design M4 §19.3); un secondo dopo scatto risposta, da guardare: nella
#                   vaschetta della riga dei costi, in due righe, "That slot is already" e "taken"; quattro secondi
#                   dopo ancora, finiti i 60 tick della risposta, scatto risposta-finita. Poi un clic sinistro sullo
#                   slot 1 della barra ci rimette l'elmo ("execute if data" lo vuole li'); il puntatore nel punto
#                   neutro; scatto montato, da guardare: come scelta-torso, piu' l'elmo nel secondo posto della barra
#  12. lucchetto    clic sinistro sul lucchetto (punto 764,56): il giocatore e' il proprietario del telaio, la vista ha
#                   canToggleLock e il numero 26 va al server, che sblocca il telaio; il client non predice il
#                   lucchetto, che si apre solo con la vista del server, insieme alla risposta di conferma; il
#                   puntatore nel punto neutro; un secondo dopo il clic scatto risposta-lucchetto, da guardare: il
#                   lucchetto aperto e, nella riga dei costi, "Exoframe unlocked: anyone can use it"; quattro secondi
#                   dopo, senza la risposta, scatto sbloccato, da guardare: il lucchetto aperto (l'arco alzato e la
#                   gamba destra fuori dal corpo), il resto come in montato
#  13. vista        con lo sguardo sul telaio (inclinazione -40; la schermata resta aperta) /exoframe lock lo blocca: la
#                   vista del telaio cambia, al tick dopo il server la manda al client con il pacchetto station_view, e
#                   la schermata la disegna; scatto bloccato, da guardare: il lucchetto chiuso, come in montato. E' la
#                   prova misurata del pacchetto che arriva a schermata aperta dopo un cambio fatto da un comando, che
#                   la parte 4a-1 aveva solo come prova di fumo (/exoframe unlock, senza nulla da vedere; design M4
#                   §13); dopo 2 s il giocatore e' ancora nel server (un pacchetto che il client non legge lo farebbe
#                   uscire) e nessuna riga del mod finisce in log-check.txt
#  14. rinforzato   /exoframe debug reinforced true segna come rinforzato il telaio guardato; scatto rinforzato, da
#                   guardare: lo scudo di bronzo a sinistra del lucchetto e, in fondo al pannello centrale, un posto in
#                   piu' per i moduli del torso (design moduli §14): tre invece di due; il resto come in bloccato
#  15. inventario   tre lingotti di ferro nel primo slot dell'inventario principale (inventory.0, lo slot 9
#                   dell'inventario) e un clic sinistro con le maiuscole al suo centro (punto 196,354): lo spostamento
#                   rapido del menu li porta nel primo slot della barra; "execute if data" li vuole nello slot 0 e
#                   "execute unless data" vuole vuoto lo slot 9. Il lingotto sblocca ricette, ma dopo l'ultimo scatto
#                   misurato; da qui il giocatore li tiene in mano, e la rottura in creativa resta la stessa
#  16. chiusura     con lo sguardo sul telaio (inclinazione -40; la schermata resta aperta) /exoframe remove lo toglie,
#                   e il server chiude la schermata al tick dopo; scatto telaio-tolto mezzo secondo dopo, da guardare:
#                   nessuna schermata e, sulla barra delle azioni, "The exoframe is no longer available at the station";
#                   "execute unless entity" vuole nessun telaio rimasto, e kill toglie i pezzi e la cella che il
#                   comando lascia a terra (prima dei 2 s del ritardo di raccolta)
#  17. rottura      con il mirino sul fianco nord della laterale (rotazione 63,4, inclinazione 45) un clic sinistro,
#                   in creativa, rompe la laterale: la principale sparisce con lei, senza bottino ("execute if block"
#                   vuole l'aria nelle due meta', "execute unless entity" nessun oggetto a terra)
#  18. fine         tp in 0,5 -60 -5,5 per i tre scatti di client_shot.sh
#
# Controlli sugli scatti (arm_measure.sh), solo dentro il riquadro della schermata o di una sua parte: attorno si vede
# il mondo. "Dentro R" vuol dire un riquadro con X >= Rx, Y >= Ry, X + L <= Rx + RL e Y + A <= Ry + RA.
#   anteprima       magenta di stazione-aperta nel ritaglio dell'anteprima (184x232+596+74) almeno MAGENTA_MIN, e
#                   uguale al magenta di tutta la schermata: la schermata si e' aperta, l'anteprima disegna con SuitDraw
#                   la tuta della vista del telaio (sei pezzi magenta) e nella schermata il magenta sta solo nel
#                   ritaglio (nessun colore della schermata e' magenta: lo controlla StationLayoutTest); e nella casella
#                   della tinta lime (24x20+466+214) almeno LIME_MIN pixel del suo colore: in creativa la tavolozza e'
#                   accesa
#   rotazione       sagoma fra girata e stazione-aperta: almeno ROT_MIN pixel diversi, tutti dentro il ritaglio; il
#                   magenta di girata in tutta la schermata uguale a quello del ritaglio, non zero e in un riquadro piu'
#                   stretto di quello di stazione-aperta: il trascinamento ha girato la tuta di fianco (di fronte e di
#                   spalle e' larga uguale: misurati 167 e 173 pixel, di fianco 111), la tuta c'e' ancora e non e'
#                   cambiato altro (il verso dell'angolo 0 l'ha provato il primo task della parte 4a con la tuta fissa,
#                   e la trasformazione non e' cambiata)
#   scelta          differenza fra scelta-torso e girata: almeno SEL_MIN pixel diversi nella schermata, tutti dentro il
#                   pannello del telaio e il pannello centrale (408x236+178+72: cambiano solo il bordo della scelta,
#                   l'intestazione e, in fondo, i posti dei moduli e "Craft"), e nessuno nel ritaglio dell'anteprima: il
#                   clic ha scelto il torso, e nient'altro e' cambiato (la scelta la predice il client: questo controllo
#                   prova il clic e la schermata)
#   smontaggio      differenza fra smontato e scelta-torso nel posto dell'elmo (40x40+224+80) di almeno PLACE_MIN
#                   pixel (il posto diventa vuoto, con il fantasma); il magenta del ritaglio di smontato almeno
#                   HELMET_MIN sotto quello di scelta-torso (l'elmo lascia la tuta: la vista e' arrivata dal server),
#                   e il magenta di tutta la schermata di smontato uguale a quello del suo ritaglio
#   montaggio       differenza fra montato e scelta-torso: zero pixel nel ritaglio e zero nel posto dell'elmo (tuta e
#                   posto tornati uguali al pixel: il server ha montato l'elmo con il suo colore e la sua durata), e
#                   nella schermata nessun pixel fuori dallo slot 1 della barra (36x36+214+452), dove in creativa sta
#                   di nuovo l'elmo
#   lucchetto       differenza fra sbloccato e montato: almeno LOCK_MIN pixel nella schermata, tutti dentro il
#                   lucchetto (32x24+748+44): il clic e' andato al server e la vista e' tornata (il client non predice
#                   il lucchetto)
#   vista           differenza fra bloccato e sbloccato: almeno LOCK_MIN pixel nella schermata, tutti dentro il
#                   lucchetto; e zero pixel nel lucchetto fra bloccato e montato (chiuso tutte e due le volte): un
#                   cambio fatto da un comando arriva nella schermata con station_view, la prova misurata del pacchetto
#                   che la parte 4a-1 aspettava
#   rinforzato      differenza fra rinforzato e bloccato: almeno SHIELD_MIN pixel dentro lo scudo (28x24+716+44) e
#                   almeno EXTRA_PLACE_MIN dentro il terzo posto della striscia dei moduli (36x36+398+264), quello che
#                   il torso ha in piu' sul telaio rinforzato; e nel resto della schermata nessuno
#   risposta        differenza fra risposta e prima-della-risposta, e fra risposta-lucchetto e sbloccato: almeno
#                   REPLY_MIN pixel nella schermata ciascuna, tutti dentro la riga dei costi (260x38+518+448), in un
#                   riquadro alto almeno REPLY_HEIGHT_MIN (le due righe di ciascuna risposta: una riga sola, anche
#                   con REPLY_MIN pixel, non basta); e zero pixel nella schermata fra risposta-finita e
#                   prima-della-risposta: una risposta di rifiuto (lo slot occupato) e una di conferma (il lucchetto)
#                   arrivano con la vista e si scrivono nella riga dei costi, a capo, e dopo 60 tick se ne vanno
#                   (design M4 §19.3 e §19.5)
# Le regole degli scatti misurati: il primo almeno 12 s dopo il primo passo; nessun oggetto che sblocca ricette nei 12 s
# prima di uno scatto misurato (la sequenza ne da' due: il lingotto di rame della fase 2, seguito da "@attendi 12" dopo
# "recipe take" e lontano dal primo scatto misurato, stazione-aperta, che viene dopo la posa e il telaio; i lingotti di
# ferro della fase 15, dopo l'ultimo); nessun "gamemode"; il puntatore nel punto neutro in tutti e due gli scatti di una
# coppia (sopra un pulsante lo schiarisce e ne mostra il suggerimento, sopra l'anteprima e il pannello del telaio mostra
# il loro). Salvo i tre scatti della risposta del passo 11, prima-della-risposta, risposta e risposta-finita: il
# puntatore resta sul posto dell'elmo, dove il clic manda il numero (lo vuole il design M4 §19.5), perche' con l'elmo
# sul cursore la schermata non mostra suggerimenti e i posti non hanno un disegno sotto il mouse; il puntatore e
# l'elmo del cursore, disegnato li', sono gli stessi nei tre scatti.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); la rottura in sopravvivenza, con e senza
# piccone, i pistoni e i comandi che tolgono una meta' (li provano i test in mondo di StationBlockGameTests); la scelta
# fra piu' telai, i telai bloccati, la portata misurata al bordo e le altre ragioni che chiudono la schermata (le
# provano i test in mondo di StationMenuGameTests); il consumo del cursore in sopravvivenza (la sequenza resta in
# creativa), la cella, gli altri rifiuti (senza risposta), il registro che rifiuta la scrittura e la sua risposta, la
# risposta del lucchetto che blocca, due giocatori sullo stesso telaio, il lucchetto di chi non puo' cambiarlo,
# l'operatore, la schermata di un altro che si chiude quando il telaio si blocca e il rinforzo del telaio indossato (li
# provano i test in mondo di StationActionGameTests); le risposte con altre grandezze dell'interfaccia e una risposta
# che non deve tornare cambiando la finestra (le guarda la checklist della parte 4b-1, design M4 §19.5); la raccolta
# del telaio e la sua posa di nuovo (test in mondo); i colori e i testi del pannello del telaio e dei suggerimenti, che
# si guardano negli scatti e non si misurano, e i suggerimenti del lucchetto e dello scudo; pezzi danneggiati, critici
# o rotti (il comando di debug monta sei pezzi intatti); la riparazione, con "Repair" e "Max: N" accesi e il riquadro
# del materiale con il conto, il kit di riparazione, la vernice e i preset di colori (li prova m4b_shots.sh, design M4
# §19.5 e §21.9); lo spostamento rapido nell'altro verso e con la barra piena (li prova il test in mondo
# quickMoveSwapsInventoryAndHotbar); la schermata con altre scale dell'interfaccia e altre misure della finestra; una
# ricarica delle risorse (F3+T) fra due aperture della schermata (con una schermata aperta il gioco non prende F3+T);
# un'esplosione vera; i suoni (il client non ha audio); un secondo giocatore; il rilascio di una pressione sopra uno
# slot, con una pila sul cursore; la morte e l'uscita dal server con la schermata aperta e una pila sul cursore. Sono
# nella checklist per il PC.
#
# Dura circa tre minuti: misurati 149-199 s sulle quattro varianti, di cui 138-184 s l'esecuzione di client_shot.sh.
# Dentro la schermata gli scatti delle quattro varianti sono uguali al pixel, anteprima di fronte compresa: la scala
# della tuta nell'interfaccia passa da GuiEntityScale, che la applica come il gioco base di ogni versione (senza, su
# 1.20.1 la tuta usciva piu' scura). Di fianco, da girata a rinforzato, le due varianti di una versione restano uguali
# al pixel, mentre fra le due versioni la luce della tuta differisce di 1/255 al piu' (in 11906 pixel, 11470 in
# smontato, senza l'elmo, tutti nel ritaglio dell'anteprima), e la sagoma della rotazione, che conta i pixel vicini alla
# soglia del 4 %, cambia di poco (i valori accanto alle soglie, piu' sotto); le misure della scelta, dello smontaggio,
# del montaggio, del lucchetto, della vista, del rinforzato e della risposta sono le stesse sulle quattro varianti, e la
# riga dei costi dei quattro scatti della risposta e' uguale al pixel. Il kill degli oggetti a terra della fase 16 deve
# arrivare prima che finiscano i 2 s del ritardo di raccolta (poi il giocatore, a un blocco, li raccoglierebbe e kill
# fallirebbe senza bersagli): sulle quattro varianti arriva entro il secondo dopo "/exoframe remove" (orari del log di
# client_shot.sh) e toglie i sette oggetti.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, nove controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e sedici gli scatti. Con M4A_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli
# sugli scatti che la cartella ha gia' (per fissare le soglie senza riavviare il client): un log-check.txt non vuoto
# nella cartella fa fallire anche cosi', e anche uno che manca (l'esecuzione non e' arrivata in fondo al controllo dei
# log); la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)". Uscita 2: uso
# sbagliato, anche una variante che non e' delle quattro, prima di ogni altra cosa (e anche con M4A_SOLO_CONTROLLI=1).
# Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria). Istruzioni in
# tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato potrebbe nascondere l'HUD degli scatti.
unset EXO_SHOT_CLIENT_PREFS
# E con un mondo senza preset di colori: un EXO_SHOT_PRESET_FILE ereditato ce li metterebbe.
unset EXO_SHOT_PRESET_FILE
# E con la mano principale predefinita, la destra: un EXO_SHOT_MAIN_HAND ereditato cambierebbe gli scatti misurati.
unset EXO_SHOT_MAIN_HAND
# Le opzioni di prima: un EXO_SHOT_PLAIN_VIEW ereditato cambierebbe gli scatti.
unset EXO_SHOT_PLAIN_VIEW
# E il server e il client di prima: un EXO_SHOT_SPAWN_ANIMALS ereditato farebbe nascere animali nel mondo, e un
# EXO_SHOT_AIM_LOG la riga della mira nel log del client.
unset EXO_SHOT_SPAWN_ANIMALS EXO_SHOT_AIM_LOG

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4A_SOLO_CONTROLLI:-}
# Lo scheletro comune delle sequenze e gli aiuti delle misure. Una variante che non e' delle quattro esce con 2 prima di
# ogni altra cosa, anche in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
u=${EXO_SHOT_USER:-Exo}

# --- soglie ---------------------------------------------------------------------------------------------------------
# Ciascuna con la ragione e, fra parentesi, il valore misurato: lo stesso sulle quattro varianti dove non e' detto
# altro. La soglia e' la meta' del valore della prima variante misurata, 1.21.1-neoforge.

# Il magenta della tuta del telaio nel ritaglio dell'anteprima: la meta', arrotondata per difetto alla decina, del
# magenta di stazione-aperta (misurato 18582, nel riquadro 167x198+604+96: i sei pezzi dipinti, di fronte).
MAGENTA_MIN=9290
# I pixel 80C71F della tinta lime nella sua casella della tavolozza, in creativa, dove ogni tinta e' accesa: la meta'
# del valore di stazione-aperta (misurato 240, nel riquadro 20x12+468+218); sotto il velo di una tinta che non basta
# sono 0 (li misura m4b_shots.sh).
LIME_MIN=120
# I pixel dell'anteprima che cambiano girando la tuta di 90 gradi: la meta', arrotondata per difetto alla decina, della
# sagoma fra girata e lo scatto prima della rotazione (misurati 24332 sulle due varianti 1.21.1 e 24587 sulle due
# 1.20.1, nel riquadro 167x198+604+96, sul fondo piatto di prima; sul fondo dell'anteprima della parte 4d 24245 e 24503:
# la soglia resta; di fianco il magenta scende a 9225, nel riquadro 111x198+629+96).
ROT_MIN=12160
# I pixel che cambiano scegliendo il torso: la meta', arrotondata per difetto alla decina, della differenza fra
# scelta-torso e girata nella schermata (misurati 3656, nel riquadro 350x222+222+78: 972 del bordo della scelta che
# passa dall'elmo al torso e del nome nell'intestazione; gli altri del secondo posto per i moduli, che l'elmo non ha, e
# di "Craft", che per il torso e' spento).
SEL_MIN=1820
# I pixel del posto dell'elmo che cambiano smontandolo: la meta', arrotondata per difetto alla decina, della differenza
# fra smontato e scelta-torso nel posto (misurati 952, nel riquadro 40x40+224+80: il bordo verde che diventa grigio e
# l'icona che diventa il fantasma).
PLACE_MIN=470
# Il magenta che la tuta perde nel ritaglio smontando l'elmo: la meta', arrotondata per difetto alla decina, del calo
# fra scelta-torso e smontato (misurato 497, da 9225 a 8728: la tuta e' di fianco, e il riquadro del magenta perde le
# sei righe in alto, da 111x198+629+96 a 111x192+629+102).
HELMET_MIN=240
# I pixel del lucchetto che cambiano quando si apre o si chiude: la meta', arrotondata per difetto alla decina, della
# differenza fra sbloccato e montato nella schermata (misurati 144, nel riquadro 28x20+750+46: l'arco e il corpo del
# lucchetto; gli stessi fra bloccato e sbloccato).
LOCK_MIN=70
# I pixel dello scudo che compare con il telaio rinforzato: la meta', arrotondata per difetto alla decina, della
# differenza fra rinforzato e bloccato nella schermata (misurati 552, nel riquadro 28x24+716+44: lo scudo intero).
SHIELD_MIN=270
# I pixel del posto per i moduli che compare con il telaio rinforzato: la meta', arrotondata per difetto alla decina,
# della differenza fra rinforzato e bloccato in quel posto (misurati 1272, nel riquadro 36x36+398+264: il posto intero).
EXTRA_PLACE_MIN=630
# I pixel della riga dei costi che cambiano quando arriva una risposta della stazione: la meta', arrotondata per
# difetto alla decina, del minore dei due conti (misurati 1040 fra risposta e prima-della-risposta, nel riquadro
# 198x32+522+450: "That slot is already" e "taken"; 1484 fra risposta-lucchetto e sbloccato, nel riquadro
# 192x34+522+450: "Exoframe unlocked:" e "anyone can use it").
REPLY_MIN=520
# L'altezza del riquadro di ciascuna delle due risposte, che vanno a capo: le due righe (misurati 32, da y 450 a 482, e
# 34, a 484 con le discendenti di "anyone"). La prima riga da sola e' alta 16 e 14, e una riga sola, con la cima a
# y 458, al piu' 16: senza la seconda riga il controllo fallisce.
REPLY_HEIGHT_MIN=30
# Riquadri negli scatti: la schermata, il ritaglio dell'anteprima, il pannello del telaio e il pannello centrale
# insieme, il posto dell'elmo, lo slot 1 della barra (cornice compresa), il lucchetto, lo scudo, il terzo posto della
# striscia dei moduli, la riga dei costi e la casella della tinta lime nella tavolozza, con il suo colore.
SCREEN_RECT=632x464+164+38
CLIP_RECT=184x232+596+74
PANELS_RECT=408x236+178+72
HELMET_RECT=40x40+224+80
HOTBAR_SLOT1_RECT=36x36+214+452
LOCK_RECT=32x24+748+44
SHIELD_RECT=28x24+716+44
EXTRA_PLACE_RECT=36x36+398+264
COST_RECT=260x38+518+448
LIME_RECT=24x20+466+214
LIME=80C71F
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata

steps=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. ricetta: il lingotto di rame sblocca la ricetta della stazione, e solo allora "recipe take" riesce
    "give $u minecraft:copper_ingot" "@attendi 2" "recipe take $u redstone_exoframes:station" "@attendi 12"
    # 3. posa con l'oggetto: il mirino sul pavimento davanti; la principale li', la laterale a destra, fronte a nord
    "item replace entity $u weapon.mainhand with redstone_exoframes:station" "tp $u 0.5 -60 0.5 0 55" "@attendi 1"
    "@click destro" "@attendi 1"
    "execute if block 0 -60 1 redstone_exoframes:station[facing=north,part=main]"
    "execute if block -1 -60 1 redstone_exoframes:station[facing=north,part=side]"
    "item replace entity $u weapon.mainhand with minecraft:air" "@attendi 1" "@scatto stazione-posata"
    # 4. senza telaio: il clic non apre nulla e lo dice sulla barra delle azioni
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1" "@click destro" "@attendi 0.5" "@scatto nessun-telaio"
    # 5. telaio: la tuta indossata sopra la principale e lasciata li' con V
    "tp $u 0.5 -59 1.5 0 15" "execute as $u run exoframe debug wear scrap 0 FF00FF FF00FF" "@attendi 2"
    "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]"
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1"
    # 6. apertura: il mirino sul fianco nord della principale, sotto il telaio
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1" "@click destro" "@attendi 2" "$NEUTRAL" "@attendi 1"
    "@scatto stazione-aperta"
    # 7. rotazione: 60 pixel dell'interfaccia trascinati nel ritaglio dell'anteprima, 90 gradi
    "@trascina 620 250 740 250" "@attendi 0.5" "$NEUTRAL" "@attendi 1" "@scatto girata"
    # 8. suggerimento del posto del torso, da guardare
    "@punta 244 144" "@attendi 1" "@scatto suggerimento-torso" "$NEUTRAL"
    # 9. scelta: il clic sul posto del torso, con il cursore vuoto, lo sceglie
    "@clic 244 144" "$NEUTRAL" "@attendi 1" "@scatto scelta-torso"
    # 10. smontaggio: il clic con le maiuscole sul posto dell'elmo lo smonta nello slot 1 della barra
    "@clic 244 100 sinistro maiuscole" "@attendi 1"
    "execute if data entity $u Inventory[{Slot:1b,id:\"redstone_exoframes:scrap_helmet\"}]" "$NEUTRAL" "@attendi 1"
    "@scatto smontato"
    # 11. montaggio: l'elmo sul cursore, premuto sul suo posto (si monta) e lasciato fuori dalla schermata (nulla cade);
    # in creativa resta sul cursore: un altro clic sul posto, ora occupato, da' la risposta dello slot occupato nella
    # riga dei costi, che dopo 60 tick se ne va (il puntatore resta sul posto: vedi le regole in testa); poi l'elmo
    # torna nello slot 1
    "@clic 232 470" "@attendi 0.5" "execute unless data entity $u Inventory[{Slot:1b}]" "@trascina 244 100 100 250"
    "@attendi 1" "execute unless entity @e[type=minecraft:item]"
    "@punta 244 100" "@attendi 1" "@scatto prima-della-risposta" "@clic 244 100" "@attendi 1" "@scatto risposta"
    "@attendi 4" "@scatto risposta-finita"
    "@clic 232 470" "@attendi 0.5"
    "execute if data entity $u Inventory[{Slot:1b,id:\"redstone_exoframes:scrap_helmet\"}]" "$NEUTRAL" "@attendi 1"
    "@scatto montato"
    # 12. lucchetto: il clic sul lucchetto lo sblocca; il lucchetto aperto arriva solo con la vista del server, con la
    # risposta di conferma, che dopo 60 tick se ne va
    "@clic 764 56" "$NEUTRAL" "@attendi 1" "@scatto risposta-lucchetto" "@attendi 4" "@scatto sbloccato"
    # 13. vista: a schermata aperta, con lo sguardo sul telaio, /exoframe lock lo blocca; il lucchetto chiuso arriva con
    # il pacchetto station_view
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 1" "execute as $u run exoframe lock" "@attendi 2" "@scatto bloccato"
    # 14. rinforzato: /exoframe debug reinforced true sul telaio guardato; lo scudo arriva con la vista
    "execute as $u run exoframe debug reinforced true" "@attendi 2" "@scatto rinforzato"
    # 15. inventario: un clic con le maiuscole sposta i lingotti dal primo slot dell'inventario alla barra
    "item replace entity $u inventory.0 with minecraft:iron_ingot 3" "@attendi 1" "@clic 196 354 sinistro maiuscole"
    "@attendi 1" "execute if data entity $u Inventory[{Slot:0b,id:\"minecraft:iron_ingot\"}]"
    "execute unless data entity $u Inventory[{Slot:9b}]"
    # 16. chiusura: tolto il telaio con lo sguardo su di lui, il server chiude la schermata e lo dice
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 1" "execute as $u run exoframe remove" "@attendi 0.5"
    "@scatto telaio-tolto" "execute unless entity @e[type=redstone_exoframes:exoframe]"
    "kill @e[type=minecraft:item]"
    # 17. rottura: il mirino sul fianco nord della laterale; in creativa le due meta' spariscono senza bottino
    "tp $u 0.5 -60 0.5 63.4 45" "@attendi 1" "@click sinistro" "@attendi 1"
    "execute if block 0 -60 1 minecraft:air" "execute if block -1 -60 1 minecraft:air"
    "execute unless entity @e[type=minecraft:item]"
    # 18. fine, all'aperto per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15"
)
shots=(stazione-posata nessun-telaio stazione-aperta girata suggerimento-torso scelta-torso smontato
    prima-della-risposta risposta risposta-finita montato risposta-lucchetto sbloccato bloccato rinforzato telaio-tolto)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4a"
    fresh "$out" "${shots[@]}"
    run_shots "" "$out" "${steps[@]}"
else
    logs_read "" "$out"
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
checks() {
    local m1 m2 m3 m4 good want front_width side_width drop
    local open="$out/stazione-aperta.png" turned="$out/girata.png" chosen="$out/scelta-torso.png"
    local unmounted="$out/smontato.png" mounted="$out/montato.png" unlocked="$out/sbloccato.png"
    local locked="$out/bloccato.png" reinforced="$out/rinforzato.png" before_reply="$out/prima-della-risposta.png"
    local reply="$out/risposta.png" reply_gone="$out/risposta-finita.png" lock_reply="$out/risposta-lucchetto.png"

    m1=$(take_measure magenta "$open" "$CLIP_RECT")
    m2=$(take_measure magenta "$open" "$SCREEN_RECT")
    m3=$(take_measure colore "$open" "$LIME" "$LIME_RECT")
    box "$m1"
    front_width=$BL
    good=1
    [ "$(val "$m1" magenta)" -ge "$MAGENTA_MIN" ] && [ "$(val "$m2" magenta)" -eq "$(val "$m1" magenta)" ] \
        && [ "$(val "$m3" colore)" -ge "$LIME_MIN" ] && good=0
    want="magenta >= $MAGENTA_MIN nel ritaglio, e lo stesso in tutta la schermata: la tuta solo nel ritaglio; lime"
    want+=" $LIME >= $LIME_MIN in $LIME_RECT: in creativa la tavolozza e' accesa"
    verdict anteprima "$good" "ritaglio $m1; schermata $m2; tinta lime $m3" "$want"

    m2=$(take_measure magenta "$turned" "$SCREEN_RECT")
    m3=$(take_measure magenta "$turned" "$CLIP_RECT")
    box "$m3"
    side_width=$BL
    m1=$(take_measure sagoma "$turned" "$open")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$ROT_MIN" ] && inside "$CLIP_RECT" && [ "$(val "$m3" magenta)" -gt 0 ] \
        && [ "$(val "$m2" magenta)" -eq "$(val "$m3" magenta)" ] && [ "$side_width" -lt "$front_width" ] && good=0
    verdict rotazione "$good" "sagoma $m1; schermata $m2; ritaglio $m3" \
        "pixel >= $ROT_MIN dentro $CLIP_RECT; magenta > 0, solo nel ritaglio, piu' stretto che di fronte: di fianco"

    m1=$(take_measure differenza "$chosen" "$turned" "$SCREEN_RECT")
    m2=$(take_measure differenza "$chosen" "$turned" "$CLIP_RECT")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$SEL_MIN" ] && inside "$PANELS_RECT" && [ "$(val "$m2" pixel)" -eq 0 ] && good=0
    verdict scelta "$good" "schermata $m1; ritaglio $m2" \
        "pixel >= $SEL_MIN dentro $PANELS_RECT (il bordo della scelta, l'intestazione e i moduli), 0 nel ritaglio"

    m1=$(take_measure differenza "$unmounted" "$chosen" "$HELMET_RECT")
    m2=$(take_measure magenta "$chosen" "$CLIP_RECT")
    m3=$(take_measure magenta "$unmounted" "$CLIP_RECT")
    m4=$(take_measure magenta "$unmounted" "$SCREEN_RECT")
    drop=$(($(val "$m2" magenta) - $(val "$m3" magenta)))
    good=1
    [ "$(val "$m1" pixel)" -ge "$PLACE_MIN" ] && [ "$drop" -ge "$HELMET_MIN" ] \
        && [ "$(val "$m4" magenta)" -eq "$(val "$m3" magenta)" ] && good=0
    verdict smontaggio "$good" "posto dell'elmo $m1; ritaglio da $m2 a $m3 (cala di $drop); schermata $m4" \
        "pixel >= $PLACE_MIN in $HELMET_RECT; il magenta del ritaglio cala di almeno $HELMET_MIN, ed e' tutto li'"

    m1=$(take_measure differenza "$mounted" "$chosen" "$CLIP_RECT")
    m2=$(take_measure differenza "$mounted" "$chosen" "$HELMET_RECT")
    m3=$(take_measure differenza "$mounted" "$chosen" "$SCREEN_RECT")
    box "$m3"
    good=1
    [ "$(val "$m1" pixel)" -eq 0 ] && [ "$(val "$m2" pixel)" -eq 0 ] \
        && { [ "$(val "$m3" pixel)" -eq 0 ] || inside "$HOTBAR_SLOT1_RECT"; } && good=0
    verdict montaggio "$good" "ritaglio $m1; posto dell'elmo $m2; schermata $m3" \
        "0 nel ritaglio e 0 nel posto dell'elmo; nella schermata nulla fuori da $HOTBAR_SLOT1_RECT"

    m1=$(take_measure differenza "$unlocked" "$mounted" "$SCREEN_RECT")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$LOCK_MIN" ] && inside "$LOCK_RECT" && good=0
    verdict lucchetto "$good" "schermata $m1" \
        "pixel >= $LOCK_MIN dentro $LOCK_RECT: il clic e' andato al server e la vista e' tornata"

    m1=$(take_measure differenza "$locked" "$unlocked" "$SCREEN_RECT")
    m2=$(take_measure differenza "$locked" "$mounted" "$LOCK_RECT")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$LOCK_MIN" ] && inside "$LOCK_RECT" && [ "$(val "$m2" pixel)" -eq 0 ] && good=0
    verdict vista "$good" "schermata $m1; lucchetto contro montato $m2" \
        "pixel >= $LOCK_MIN dentro $LOCK_RECT, e 0 contro montato nel lucchetto: il comando arriva con la vista"

    m1=$(take_measure differenza "$reinforced" "$locked" "$SCREEN_RECT")
    m2=$(take_measure differenza "$reinforced" "$locked" "$SHIELD_RECT")
    m3=$(take_measure differenza "$reinforced" "$locked" "$EXTRA_PLACE_RECT")
    good=1
    [ "$(val "$m2" pixel)" -ge "$SHIELD_MIN" ] && [ "$(val "$m3" pixel)" -ge "$EXTRA_PLACE_MIN" ] \
        && [ "$(val "$m1" pixel)" -eq $(($(val "$m2" pixel) + $(val "$m3" pixel))) ] && good=0
    want="pixel >= $SHIELD_MIN in $SHIELD_RECT, lo scudo, e >= $EXTRA_PLACE_MIN in $EXTRA_PLACE_RECT, il posto in piu'"
    want+=" per i moduli; e nella schermata nessun altro"
    verdict rinforzato "$good" "schermata $m1; scudo $m2; posto $m3" "$want"

    # Ciascuna risposta dentro la riga dei costi, in un riquadro alto quanto due righe.
    local refusal_in=1 confirm_in=1
    m1=$(take_measure differenza "$reply" "$before_reply" "$SCREEN_RECT")
    box "$m1"
    inside "$COST_RECT" && [ "$BA" -ge "$REPLY_HEIGHT_MIN" ] && refusal_in=0
    m2=$(take_measure differenza "$lock_reply" "$unlocked" "$SCREEN_RECT")
    box "$m2"
    inside "$COST_RECT" && [ "$BA" -ge "$REPLY_HEIGHT_MIN" ] && confirm_in=0
    m3=$(take_measure differenza "$reply_gone" "$before_reply" "$SCREEN_RECT")
    good=1
    [ "$(val "$m1" pixel)" -ge "$REPLY_MIN" ] && [ "$refusal_in" -eq 0 ] && [ "$(val "$m2" pixel)" -ge "$REPLY_MIN" ] \
        && [ "$confirm_in" -eq 0 ] && [ "$(val "$m3" pixel)" -eq 0 ] && good=0
    want="pixel >= $REPLY_MIN dentro $COST_RECT, in un riquadro alto almeno $REPLY_HEIGHT_MIN (le due righe), per lo"
    want+=" slot occupato e per il lucchetto, e 0 a risposta finita"
    verdict risposta "$good" "slot occupato $m1; lucchetto $m2; finita $m3" "$want"
}

want_shots "$out" "" "${shots[@]}"
run_checks checks 9
finish "$out"
