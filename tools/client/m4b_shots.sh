#!/usr/bin/env bash
# La sequenza della parte 4b-1 ("riparare") nel client vero (design M4 §19.5): un'esecuzione di client_shot.sh con i
# passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh. Prova la riparazione alla
# stazione in sopravvivenza, con "Repair" pagato dalla seconda mano e "All: N" pagato dalla barra, e il kit di
# riparazione da campo su un telaio piazzato e dentro la tuta.
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4b_shots.sh <variante> <cartella>
#
# Finestra 960x540 e scala dell'interfaccia 2, quindi interfaccia 480x270 e schermata della stazione (316x232) con
# l'angolo nel punto 82,19 dell'interfaccia: un punto (x, y) della schermata e' il punto (2 (82 + x), 2 (19 + y)) degli
# scatti. La stazione sta in 0 -60 1 (la meta' principale) e -1 -60 1 (la laterale), con il fronte a nord, verso il
# giocatore, come in m4a_shots.sh; dal passo 4 il telaio sta sopra la principale, con i piedi in 0,5 -59 1,5.
#
#   1. attesa       "@attendi 12": la riga in chat del "gamemode creative" di client_shot.sh e l'avviso "Chat
#                   messages can't be verified" spariscono prima del primo scatto misurato (vedi tools/client/README.md,
#                   regole degli scatti misurati)
#   2. ricette      un lingotto di rame e uno di ferro nell'inventario sbloccano le ricette: il rame quella del kit,
#                   come le altre della mod ("recipe take" riesce solo se il giocatore la conosce), il ferro quelle del
#                   gioco base, cosi' i lingotti di ferro dei passi dopo non ne sbloccano altre; poi i due lingotti si
#                   tolgono (il ferro sarebbe materiale per la stazione) e "@attendi 12", perche' l'avviso delle ricette
#                   sbloccate sparisca prima del primo scatto misurato
#   3. posa         come il passo 3 di m4a_shots.sh, senza lo scatto: con la stazione in mano e il mirino sul pavimento
#                   davanti (inclinazione 55) un clic destro la posa; "execute if block" vuole la principale in
#                   0 -60 1 e la laterale in -1 -60 1, con il fronte a nord; poi la mano torna vuota
#   4. telaio       in piedi sopra la principale il giocatore indossa la tuta Rottame con i sei pezzi rotti, a 0, senza
#                   colori (/exoframe debug wear scrap 3: il magenta di m4a_shots.sh farebbe fallire icona), e ne esce
#                   tenendo V: il telaio resta piazzato sopra la principale ("execute if entity" lo vuole in 0,5 -59
#                   1,5); poi il giocatore torna in 0,5 -60 0,5 con l'inclinazione 60
#   5. rotto        in sopravvivenza, un solo lingotto di ferro nella seconda mano ("execute if data" lo vuole li');
#                   11 s dopo il "gamemode" un clic destro sul fianco nord della principale, sotto il telaio, apre la
#                   stazione sul telaio, con l'elmo scelto, rotto; il puntatore nel punto neutro 10,10; scatto rotto, da
#                   guardare: "Scrap Helmet", "Broken" in grigio, "0 / 180" e la barra vuota; il riquadro del materiale
#                   con il lingotto di ferro e "1"; "Repair" acceso e "All: 1"; i pezzi del pannello del telaio con il
#                   bordo scuro dei pezzi rotti e la tuta scura nell'anteprima; il lingotto nel posto della seconda
#                   mano, sotto la schermata, e in prima persona, nella mano sinistra, a sinistra della schermata
#   6. ripara       clic su "Repair" (punto 412,160): il server ripara l'elmo di un'unita', da 0 a 45, e prende il
#                   lingotto dalla seconda mano ("execute unless data" la vuole vuota); il puntatore nel punto neutro;
#                   scatto riparato, da guardare: "Damaged" in giallo, "45 / 180", la barra gialla a un quarto e il
#                   bordo giallo dell'elmo; il riquadro spento, con il lingotto sotto il velo e senza numero (il conto
#                   e' 0), e "Repair" e "All: 0" spenti; la seconda mano vuota anche sul client, con la schermata
#                   aperta: il posto sotto la schermata non c'e' piu' e la mano sinistra non ha il lingotto. Il
#                   menu della stazione non ha la seconda mano, e il server, che a ogni tick manda al client solo il
#                   menu aperto, dopo un pagamento dalla seconda mano manda al client quel posto, con il pacchetto di
#                   un posto dell'inventario, che il client applica con qualunque menu aperto (design M4 §19.4, scelta
#                   9)
#   7. tutto        tre lingotti di ferro nel primo posto della barra ("execute if data" li vuole li'); 3 s dopo,
#                   quando il nome del ferro sopra la barra degli oggetti e' sparito, clic su "All: 3" (punto
#                   519,160): da 45 servono tre unita', e il server le prende tutte ("execute unless data" vuole vuoto
#                   il posto); il puntatore nel punto neutro; 3 s dopo, scatto tutto, da guardare: "Intact" in verde,
#                   "180 / 180", la barra piena, verde, e il bordo verde dell'elmo; il riquadro e i due pulsanti spenti
#                   come in riparato
#   8. chiusura     con la schermata ancora aperta un lingotto torna nella seconda mano ("execute if data" ce lo
#                   vuole), come all'apertura della schermata, e il client non lo vede: il menu della stazione non
#                   ha la seconda mano. Escape chiude la schermata, e il menu dell'inventario rimanda al client la
#                   seconda mano, perche' il server sa che il client l'ha vuota (lo segna il pagamento del passo 6,
#                   insieme all'invio del posto); 2 s dopo scatto chiusa, da guardare: il lingotto nel posto della
#                   seconda mano e nella mano sinistra. Poi la seconda mano torna vuota ("execute unless data"),
#                   come prima, per i passi dopo
#   9. kit, telaio  in creativa, con il kit in mano e lo sguardo sul telaio (inclinazione -40, come al passo 13 di
#                   m4a_shots.sh); 11 s dopo il "gamemode" scatto kit-prima; un clic destro ripara il pezzo messo
#                   peggio, il torso (l'elmo e' integro, gli altri cinque pezzi sono rotti, e a parita' vince il primo
#                   nell'ordine dei pezzi), da 0 a 45, e scrive "Torso: +45" sulla barra delle azioni; scatto kit-telaio
#                   1,5 s dopo, da guardare: "Torso: +45" sopra la barra degli oggetti, e le piastre del torso, sopra
#                   lo sguardo, che da nere diventano marroni; scatto kit-telaio-dopo 4 s dopo ancora, senza il
#                   messaggio. In creativa il kit non si consuma: la barra degli oggetti e' la stessa nei tre scatti (il
#                   consumo lo prova il passo 10, in sopravvivenza)
#  10. kit, tuta    in 0,5 -60 -3,5, lontano da stazione e telaio (la tuta e' piu' larga e non deve toccarli), con lo
#                   sguardo sul terreno a nord (inclinazione 60), /exoframe debug wear scrap 3 veste la tuta con i sei
#                   pezzi rotti: con l'elmo rotto l'HUD ha la sola barra, senza sagoma e senza vignetta (design M4
#                   §5.12). Poi in sopravvivenza un kit nella mano principale ("execute if data" lo vuole nel primo
#                   posto della barra) e quattro farine d'ossa nella seconda mano ("execute if data" ce le vuole, e
#                   "clear" con 0 ne conta quattro); il mirino sull'erba (0 -61 -6, con l'aria sopra: "execute if
#                   block"), su cui la farina d'ossa fa crescere erba e fiori. 11 s dopo il "gamemode" scatto
#                   tuta-prima; un clic destro con il kit ripara l'elmo, il primo dei sei pezzi rotti, da 0 a 45, e
#                   consuma il kit ("execute unless data" vuole vuoto il primo posto); la farina d'ossa resta quattro
#                   (gli stessi due controlli di prima: altrimenti l'esecuzione si ferma). Sul client l'uso del kit
#                   risponde riuscito perche' la copia dello stato dice che il giocatore indossa un telaio, e cosi' lo
#                   stesso clic non usa l'oggetto della seconda mano (design M4 §19.4, scelta 12, e §19.6): con una
#                   risposta pass il client passerebbe alla seconda mano, e la farina d'ossa sull'erba ne
#                   consumerebbe una. 4 s dopo il clic scatto tuta-kit, da guardare: l'HUD intero, con la sagoma
#                   (l'elmo giallo, gli altri pezzi rotti) accanto all'energia, e i riflessi della vignetta negli
#                   angoli in alto; la fila dell'armatura sopra i cuori (l'elmo riparato da' 2 punti); nella mano
#                   destra il braccio della tuta al posto del kit e il primo posto della barra vuoto; la farina d'ossa
#                   nella mano sinistra e "4" nel suo posto, e l'erba senza nulla di cresciuto
#  11. fine         tp in 0,5 -60 -5,5, con la tuta addosso, per i tre scatti di client_shot.sh
#
# Controlli sugli scatti (arm_measure.sh), ciascuno nel suo riquadro. "Dentro R" vuol dire un riquadro con X >= Rx,
# Y >= Ry, X + L <= Rx + RL e Y + A <= Ry + RA. I colori sono quelli della barra della durata della schermata: verde
# 55FF55 con il pezzo integro, giallo FFFF55 con il pezzo danneggiato.
#   ripara          nella barra della durata (BAR_RECT): in rotto nessun pixel verde ne' giallo; in riparato almeno
#                   RIPARA_MIN gialli e nessun verde: un'unita' ripara l'elmo di un quarto (danneggiato, giallo), e
#                   "Repair" era acceso con il ferro nella sola seconda mano, quindi il conto della vista la comprende
#                   (design M4 §19.4, scelta 9)
#   materiale       nel riquadro del materiale (MATERIAL_RECT): in rotto almeno BRIGHT_MIN pixel chiari (l'icona del
#                   lingotto, oltre al disegno del riquadro acceso), e nel posto del numero (NUMBER_RECT) almeno
#                   NUMBER_MIN pixel bianchi (FFFFFF), il "1"; fra riparato e rotto almeno MATERIAL_MIN pixel diversi:
#                   il riquadro mostra l'icona e il numero, e si spegne quando il conto della vista torna a 0. I chiari
#                   da soli non vedono il numero: il riquadro acceso senza numero (in creativa) e quello spento ne hanno
#                   812 e 620, sopra BRIGHT_MIN
#   seconda-mano    fra riparato e rotto almeno OFFHAND_MIN pixel diversi nel posto della seconda mano sotto la
#                   schermata (OFFHAND_RECT): il lingotto pagato lascia la seconda mano anche sul client, subito, con la
#                   schermata aperta (senza l'invio del posto della seconda mano resterebbe uguale: 0 pixel)
#   chiusura        in chiusa almeno CLOSE_MIN pixel bianchi (FFFFFF) nel posto della seconda mano (OFFHAND_RECT): i
#                   riflessi del lingotto tornato nella seconda mano con la schermata aperta, che il client vede
#                   dopo la chiusura (senza il posto segnato come mandato dal pagamento il menu dell'inventario non
#                   lo rimanderebbe, perche' uguale a cio' che aveva mandato prima della schermata: 0 pixel)
#   tutto           nella barra della durata di tutto almeno TUTTO_MIN pixel verdi (la barra piena) e nessun giallo:
#                   "All: 3" paga le unita' che servono e porta il pezzo al massimo
#   icona           in tutto kit-prima nessun pixel magenta: l'icona del kit nella barra degli oggetti e il kit in mano
#                   ci sono, sulle due versioni (una texture o un modello mancanti sono a scacchi magenta e neri)
#   kit-telaio      fra kit-telaio-dopo e kit-prima almeno KIT_FRAME_MIN pixel diversi, dentro FRAME_RECT: il telaio
#                   nel mondo cambia aspetto, il riassunto dell'entita' e' rifatto
#   kit-messaggio   fra kit-telaio e kit-telaio-dopo almeno KIT_MESSAGE_MIN pixel diversi, dentro MESSAGE_RECT, al
#                   centro della barra delle azioni: un messaggio solo, "Torso: +45", e non quello che dice dove si usa
#                   il kit, largo 512 pixel: sul client il clic e' finito sul telaio e non e' caduto sull'uso
#                   dell'oggetto (design M4 §19.6)
#   kit-tuta        fra tuta-kit e tuta-prima almeno KIT_SUIT_MIN pixel diversi nella sagoma (SIL_RECT), e nello scatto
#                   intero tanti pixel diversi quanti, insieme, nel gruppo dell'HUD (HUD_RECT), nei tre angoli della
#                   vignetta in alto e in basso a sinistra, nella fila dell'armatura (ARMOR_RECT), nel primo posto della
#                   barra (SLOT0_RECT) e nella mano destra (HAND_RECT, che contiene il quarto angolo), meno quelli del
#                   pezzo che il gruppo e l'angolo in basso a sinistra hanno in comune (HUD_CORNER_RECT): il kit dentro
#                   la tuta ripara l'elmo e l'HUD torna intero, con la sagoma e la vignetta (design M4 §5.12), e
#                   cambiano solo l'armatura e il kit consumato; non la seconda mano, con la farina d'ossa e il suo
#                   "4", ne' l'erba davanti. Che il client non abbia usato la farina d'ossa lo dicono i controlli del
#                   passo 10, sul server: con il ramo del client del kit che risponde sempre pass l'esecuzione si ferma
#                   li' ("Found 3 matching item(s)"), e anche kit-tuta fallisce, per l'erba e i fiori cresciuti
#                   (provato una volta su 1.21.1-neoforge)
# Le regole degli scatti misurati (tools/client/README.md): il primo almeno 12 s dopo il primo passo; nessun avviso
# delle ricette (il rame e il ferro del passo 2 le sbloccano all'inizio, poi 12 s); niente "gamemode" negli 11 s prima
# di uno scatto misurato; 4 s dopo un messaggio sulla barra delle azioni (il kit, /exoframe debug wear) e 3 s dopo che
# cambia l'oggetto in mano, il cui nome resta sopra la barra degli oggetti (design M4 §19.5); il puntatore nel punto
# neutro in tutti e due gli scatti di un confronto nella schermata. Con due eccezioni, che servono ai controlli:
# kit-telaio viene 1,5 s dopo il clic del kit, con il messaggio ancora sulla barra delle azioni (sbiadisce solo nel suo
# ultimo secondo) e finita l'attesa di 20 tick del kit, che si vede sul suo posto della barra degli oggetti; e quattro
# riquadri vengono dalle misure, non da una disposizione: FRAME_RECT, OFFHAND_RECT e HAND_RECT dalle differenze della
# prima variante misurata, in kit-telaio, in seconda-mano e nella mano di kit-tuta (FRAME_RECT e HAND_RECT allargati di
# 8 pixel per lato, dentro lo scatto), e NUMBER_RECT dal "1" di rotto, misurato sulle quattro varianti. Sulle altre
# varianti i controlli vogliono gli stessi cambi negli stessi posti.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); i suoni (il client non ha audio); il
# consumo del kit sul telaio piazzato (al passo 9 la creativa non lo consuma), l'attesa fra due usi, il kit tenuto nella
# seconda mano, uno scudo o un cibo nella seconda mano al posto della farina d'ossa, il kit con nulla da riparare e
# altrove, il telaio bloccato di un altro e due giocatori sullo stesso telaio (li provano i test in mondo di
# RepairKitGameTests e la checklist per il PC); "Repair" e "All: N" con tutti i pezzi scelti, le risposte not_needed,
# none_needed e missing, l'ordine del pagamento e il cursore, il registro che rifiuta la scrittura (li provano i test in
# mondo di RepairGameTests); i suggerimenti dei widget della riparazione e del kit, che si guardano e non si misurano;
# un materiale diverso nella config e la frazione cambiata; le altre scale dell'interfaccia e il gioco in italiano. Sono
# nella checklist per il PC della parte, docs/test-in-gioco/m4b1-riparare.md (design M4 §19.5).
#
# Dura circa tre minuti: misurati 196 s su 1.21.1-neoforge, 208 s su 1.20.1-forge, 193 s su 1.20.1-fabric e 197 s su
# 1.21.1-fabric, di cui 174, 187, 171 e 175 s l'esecuzione di client_shot.sh. Le misure sono uguali al pixel sulle
# quattro varianti, salvo i pixel del telaio di kit-telaio (da 125208 a 125266, sempre nello stesso riquadro) e alcune
# parti di kit-tuta, la mano destra, il primo posto e gli angoli a sinistra, che cambiano di qualche pixel o di qualche
# decina (i valori accanto alle soglie, piu' sotto).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, nove controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e nove gli scatti. Con M4B_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli
# sugli scatti che la cartella ha gia' (per fissare le soglie senza riavviare il client): un log-check.txt non vuoto
# nella cartella fa fallire anche cosi', e la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata,
# solo i controlli)". Uscita 2: uso sbagliato, anche una variante che non e' delle quattro, prima di ogni altra cosa (e
# anche con M4B_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria).
# Istruzioni in tools/client/README.md.
set -u
# Soglie valide solo con la config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente le falserebbe.
unset EXO_SHOT_SERVER_CONFIG
# E con le preferenze del client predefinite: un EXO_SHOT_CLIENT_PREFS ereditato potrebbe nascondere l'HUD o la vignetta
# degli scatti della tuta.
unset EXO_SHOT_CLIENT_PREFS
# E con la mano principale predefinita, la destra: un EXO_SHOT_MAIN_HAND ereditato sposterebbe l'HUD della tuta.
unset EXO_SHOT_MAIN_HAND
# Le opzioni di prima: un EXO_SHOT_PLAIN_VIEW ereditato cambierebbe gli scatti.
unset EXO_SHOT_PLAIN_VIEW
# E il server e il client di prima: un EXO_SHOT_SPAWN_ANIMALS ereditato farebbe nascere animali nel mondo, e un
# EXO_SHOT_AIM_LOG la riga della mira nel log del client.
unset EXO_SHOT_SPAWN_ANIMALS EXO_SHOT_AIM_LOG

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4b_shots.sh <variante> <cartella>" >&2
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

# --- riquadri e colori ----------------------------------------------------------------------------------------------
# I riquadri negli scatti, a 960x540 con la scala 2. Della schermata della stazione: la barra della durata (81,44-207,49
# della schermata) e il riquadro del materiale (81,52-99,70), che StationLayoutTest tiene uguali al codice.
BAR_RECT=252x10+326+126
MATERIAL_RECT=36x36+326+142
# Il posto del numero nel riquadro del materiale, in basso a destra dell'icona, dove la schermata scrive il conto: il
# "1" bianco di rotto sta nel riquadro 10x14+350+162 (misurato sulle quattro varianti).
NUMBER_RECT=12x16+350+162
# Il posto della seconda mano della barra degli oggetti, la parte sotto la schermata: il riquadro della differenza fra
# riparato e rotto su 1.21.1-neoforge (misurato 44x38+240+502), che lascia fuori la seconda mano in prima persona, a
# sinistra della schermata (anche lei vuota in riparato: misurati 20855 pixel, nel riquadro 213x209+0+331).
OFFHAND_RECT=44x38+240+502
# Al centro della barra delle azioni, che ha il testo centrato con la cima a y 396: contiene "Torso: +45" (53 pixel
# dell'interfaccia, 106 dello scatto, piu' l'ombra: misurato il riquadro 108x16+426+396) e non il messaggio che dice
# dove si usa il kit (256 pixel dell'interfaccia, 512 dello scatto).
MESSAGE_RECT=128x24+416+392
# Il telaio piazzato nello scatto: il riquadro della differenza fra kit-telaio-dopo e kit-prima su 1.21.1-neoforge
# (misurato 960x398+0+0) allargato di 8 pixel per lato, dentro lo scatto. Da 0,5 -60 0,5, a un blocco dal telaio e con
# lo sguardo in alto, il telaio riempie lo scatto sopra la barra delle azioni, e il torso che cambia aspetto (le piastre
# in alto, da un bordo all'altro, e le due spalle) arriva ai bordi: il riquadro lascia fuori solo le righe sotto, con
# la barra degli oggetti e la parte bassa del messaggio e del kit in mano.
FRAME_RECT=960x406+0+0
# Dell'HUD della tuta con la mano destra, che HudLayoutTest.screenRectsAtNineSixtyMatchTheSequence tiene uguali al
# codice: il gruppo (HUD_RIGHT di arm_measure.sh), la sagoma verso il bordo, tre dei quattro angoli della vignetta,
# 72x40 dell'interfaccia (HudLayout.vignetteCorners), e il pezzo che il gruppo e l'angolo in basso a sinistra hanno in
# comune. Il quarto angolo, in basso a destra (144x80+816+460), sta dentro HAND_RECT, qui sotto.
HUD_RECT=176x70+4+466
SIL_RECT=42x70+4+466
CORNER_TOP_LEFT=144x80+0+0
CORNER_TOP_RIGHT=144x80+816+0
CORNER_BOTTOM_LEFT=144x80+0+460
HUD_CORNER_RECT=140x70+4+466
# Cio' che il clic del kit nella tuta cambia, in sopravvivenza, oltre all'HUD e alla vignetta (misurato su
# 1.21.1-neoforge): la fila dell'armatura sopra i cuori, che compare perche' l'elmo riparato da' 2 punti (misurati 2412
# pixel, tutta la fila); il primo posto della barra degli oggetti, che il kit consumato lascia vuoto (misurati 716
# pixel, nel riquadro 32x28+304+504, dentro il posto 32x32+304+502); la mano destra in prima persona, che al posto del
# kit mostra il braccio della tuta (misurati 58300 pixel, nel riquadro 286x273+674+267: HAND_RECT e' quel riquadro
# allargato di 8 pixel per lato, dentro lo scatto, come FRAME_RECT, e contiene l'angolo in basso a destra della
# vignetta).
ARMOR_RECT=162x18+298+442
SLOT0_RECT=32x32+304+502
HAND_RECT=294x281+666+259
# I colori della barra della durata, RRGGBB: integro e danneggiato; e il bianco del numero del riquadro del materiale.
GREEN=55FF55
YELLOW=FFFF55
WHITE=FFFFFF

# --- soglie ---------------------------------------------------------------------------------------------------------
# Ciascuna e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su 1.21.1-neoforge, la
# prima variante (fra parentesi; lo stesso sulle altre tre varianti, dove non e' detto altro).

# I pixel gialli della barra della durata con l'elmo riparato di un'unita': ripara (misurati 496, nel riquadro
# 62x8+326+128: un quarto della barra, da sinistra, nelle sue otto righe di colore).
RIPARA_MIN=240
# I pixel chiari del riquadro del materiale acceso, con il lingotto e "1": materiale (misurati 864). Mai sotto 280: il
# solo disegno del riquadro acceso (MATERIALE) ha 68 texel chiari, 272 pixel a scala 2, e sotto quel numero il
# controllo non proverebbe l'icona. Il riquadro acceso senza numero (in creativa) ne ha 812, e quello spento di
# riparato, con il lingotto sotto il velo, 620: il numero lo vede NUMBER_MIN, e che il riquadro si spenga MATERIAL_MIN.
BRIGHT_MIN=430
# I pixel bianchi del numero "1" del riquadro del materiale: materiale (misurati 48, nel riquadro 10x14+350+162; 0 nel
# riquadro spento di riparato e nel riquadro acceso senza numero della creativa). La meta', 24, arrotondata per
# difetto alla decina.
NUMBER_MIN=20
# I pixel del riquadro del materiale che cambiano quando il conto torna a 0, il riquadro spento con l'icona sotto il
# velo e senza numero: materiale (misurati 1276, nel riquadro 36x36+326+142, quasi tutti i 1296).
MATERIAL_MIN=630
# I pixel del posto della seconda mano che cambiano quando il lingotto pagato la lascia: seconda-mano (misurati 927,
# nel riquadro 44x38+240+502: il posto e il lingotto, che spariscono con la seconda mano vuota).
OFFHAND_MIN=460
# I pixel bianchi del lingotto nel posto della seconda mano dopo la chiusura: chiusura (misurati 52, nel riquadro
# 26x8+248+514: i riflessi del lingotto, come nel riquadro del materiale; 0 con la seconda mano vuota sul client). La
# meta', 26, arrotondata per difetto alla decina. Con la schermata aperta lo sfondo scuro della schermata toglie i
# bianchi anche al lingotto sotto di lei (0 in rotto): il controllo guarda solo lo scatto dopo la chiusura.
CLOSE_MIN=20
# I pixel verdi della barra della durata piena: tutto (misurati 2016, nel riquadro 252x8+326+128: tutta la barra).
TUTTO_MIN=1000
# I pixel del telaio piazzato che cambiano quando il kit ripara il torso: kit-telaio (misurati 125208, nel riquadro
# 960x398+0+0: le piastre del torso in alto e le due spalle; 125243 su 1.20.1-forge, 125265 su 1.20.1-fabric e 125266 su
# 1.21.1-fabric, nello stesso riquadro).
KIT_FRAME_MIN=62600
# I pixel del messaggio del kit sulla barra delle azioni: kit-messaggio (misurati 732, nel riquadro 108x16+426+396:
# "Torso: +45" con l'ombra).
KIT_MESSAGE_MIN=360
# I pixel della sagoma dell'HUD che cambiano quando il kit ripara l'elmo: kit-tuta (misurati 2940: ogni pixel della
# sagoma, 42x70, la sua piastra e i pezzi che compaiono con l'HUD intero). Nello scatto intero cambiano 67505 pixel
# (67487 su 1.20.1-forge, 67412 su 1.20.1-fabric, 67409 su 1.21.1-fabric), tutti nelle parti attese: 3088 del gruppo,
# nel riquadro 50x70+4+466, tutti dentro l'angolo in basso a sinistra; negli angoli in alto e in basso a sinistra 1396,
# 1347 e 3334 (1397 e 3339 su 1.20.1-forge, 3338 in basso a sinistra su 1.20.1-fabric); 2412 nella fila dell'armatura;
# 716 nel primo posto (714 su 1.20.1-forge); 58300 nella mano (58278 su 1.20.1-forge, 58203 e 58204 sulle due varianti
# Fabric, nel riquadro 286x272+674+268).
KIT_SUIT_MIN=1470
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata
# La farina d'ossa del passo 10: nella seconda mano, e quattro in tutto. "clear" con 0 conta senza togliere, uguale
# sulle due versioni (nei dati il conteggio e' Count:4b su 1.20.1 e count:4 su 1.21.1); se non ne trova fallisce.
BONE_IN_OFFHAND="execute if data entity $u Inventory[{Slot:-106b,id:\"minecraft:bone_meal\"}]"
BONE_COUNT="execute store result score #farina exo_m4b run clear $u minecraft:bone_meal 0"
BONE_FOUR="execute if score #farina exo_m4b matches 4"

steps=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. ricette: il rame sblocca quella del kit (e solo allora "recipe take" riesce), il ferro quelle del gioco base;
    # poi i due lingotti si tolgono, e l'avviso delle ricette sparisce
    "give $u minecraft:copper_ingot" "give $u minecraft:iron_ingot" "@attendi 2"
    "recipe take $u redstone_exoframes:repair_kit" "clear $u minecraft:copper_ingot" "clear $u minecraft:iron_ingot"
    "@attendi 12"
    # 3. posa con l'oggetto, come in m4a_shots.sh: la principale davanti, la laterale a destra, fronte a nord
    "item replace entity $u weapon.mainhand with redstone_exoframes:station" "tp $u 0.5 -60 0.5 0 55" "@attendi 1"
    "@click destro" "@attendi 1"
    "execute if block 0 -60 1 redstone_exoframes:station[facing=north,part=main]"
    "execute if block -1 -60 1 redstone_exoframes:station[facing=north,part=side]"
    "item replace entity $u weapon.mainhand with minecraft:air" "@attendi 1"
    # 4. telaio: la tuta con i sei pezzi rotti, indossata sopra la principale e lasciata li' con V
    "tp $u 0.5 -59 1.5 0 15" "execute as $u run exoframe debug wear scrap 3" "@attendi 2" "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]"
    "tp $u 0.5 -60 0.5 0 60" "@attendi 1"
    # 5. rotto: in sopravvivenza, un lingotto nella seconda mano; la stazione aperta sull'elmo, rotto
    "gamemode survival $u" "item replace entity $u weapon.offhand with minecraft:iron_ingot 1"
    "execute if data entity $u Inventory[{Slot:-106b,id:\"minecraft:iron_ingot\"}]" "@attendi 11" "@click destro"
    "@attendi 2" "$NEUTRAL" "@attendi 1" "@scatto rotto"
    # 6. ripara: un'unita' all'elmo, pagata con il lingotto della seconda mano
    "@clic 412 160" "@attendi 1" "execute unless data entity $u Inventory[{Slot:-106b}]" "$NEUTRAL" "@attendi 1"
    "@scatto riparato"
    # 7. tutto: tre lingotti nel primo posto della barra, e "All: 3" li prende tutti
    "item replace entity $u hotbar.0 with minecraft:iron_ingot 3"
    "execute if data entity $u Inventory[{Slot:0b,id:\"minecraft:iron_ingot\"}]" "@attendi 3" "@clic 519 160"
    "@attendi 1" "execute unless data entity $u Inventory[{Slot:0b}]" "$NEUTRAL" "@attendi 3" "@scatto tutto"
    # 8. chiusura: con la schermata ancora aperta il lingotto torna nella seconda mano, com'era all'apertura; chiusa la
    # schermata, il client lo vede nel suo posto; poi la seconda mano torna vuota, come prima, per i passi dopo
    "item replace entity $u weapon.offhand with minecraft:iron_ingot 1"
    "execute if data entity $u Inventory[{Slot:-106b,id:\"minecraft:iron_ingot\"}]" "@tieni Escape 0.2" "@attendi 2"
    "@scatto chiusa" "item replace entity $u weapon.offhand with minecraft:air"
    "execute unless data entity $u Inventory[{Slot:-106b}]" "@attendi 1"
    # 9. il kit sul telaio, in creativa: ripara il torso e lo dice sulla barra delle azioni
    "gamemode creative $u" "item replace entity $u weapon.mainhand with redstone_exoframes:repair_kit"
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 11" "@scatto kit-prima" "@click destro" "@attendi 1.5" "@scatto kit-telaio"
    "@attendi 4" "@scatto kit-telaio-dopo"
    # 10. il kit nella tuta, in sopravvivenza, lontano da stazione e telaio, con lo sguardo sull'erba: un kit nella mano
    # principale e quattro farine d'ossa nella seconda; il clic ripara l'elmo e consuma il kit, e la farina resta tutta
    "tp $u 0.5 -60 -3.5 180 60" "@attendi 1" "execute as $u run exoframe debug wear scrap 3" "gamemode survival $u"
    "item replace entity $u weapon.mainhand with redstone_exoframes:repair_kit"
    "execute if data entity $u Inventory[{Slot:0b,id:\"redstone_exoframes:repair_kit\"}]"
    "item replace entity $u weapon.offhand with minecraft:bone_meal 4" "scoreboard objectives add exo_m4b dummy"
    "$BONE_IN_OFFHAND" "$BONE_COUNT" "$BONE_FOUR" "execute if block 0 -61 -6 minecraft:grass_block"
    "execute if block 0 -60 -6 minecraft:air"
    "@attendi 11" "@scatto tuta-prima" "@click destro" "@attendi 4" "@scatto tuta-kit"
    "execute unless data entity $u Inventory[{Slot:0b}]" "$BONE_IN_OFFHAND" "$BONE_COUNT" "$BONE_FOUR"
    # 11. fine, all'aperto per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15"
)
shots=(rotto riparato tutto chiusa kit-prima kit-telaio kit-telaio-dopo tuta-prima tuta-kit)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
problems=() # le ragioni di un FAIL, nell'ordine in cui si incontrano
if [ "${M4B_SOLO_CONTROLLI:-}" != 1 ]; then
    echo "=== $variant m4b"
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
elif [ -s "$out/log-check.txt" ]; then
    # solo i controlli: gli avvisi del mod dell'esecuzione che ha fatto gli scatti fanno fallire lo stesso
    problems+=("avvisi del mod fuori elenco in $out/log-check.txt")
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
missing=()
for s in "${shots[@]}"; do [ -f "$out/$s.png" ] || missing+=("$s"); done

# Gli aiuti delle misure (take_measure, val, box, inside, verdict) e l'elenco failed: tools/client/measure_lib.sh.
source "$here/measure_lib.sh" || exit 2

checks() {
    local m1 m2 m3 m4 m5 m6 m7 m8 good got want sum
    local broken="$out/rotto.png" repaired="$out/riparato.png" full="$out/tutto.png" kit_before="$out/kit-prima.png"
    local kit_message="$out/kit-telaio.png" kit_after="$out/kit-telaio-dopo.png" suit_before="$out/tuta-prima.png"
    local suit_kit="$out/tuta-kit.png" closed="$out/chiusa.png"

    m1=$(take_measure colore "$broken" "$GREEN" "$BAR_RECT")
    m2=$(take_measure colore "$broken" "$YELLOW" "$BAR_RECT")
    m3=$(take_measure colore "$repaired" "$YELLOW" "$BAR_RECT")
    m4=$(take_measure colore "$repaired" "$GREEN" "$BAR_RECT")
    good=1
    [ "$(val "$m1" colore)" -eq 0 ] && [ "$(val "$m2" colore)" -eq 0 ] && [ "$(val "$m3" colore)" -ge "$RIPARA_MIN" ] \
        && [ "$(val "$m4" colore)" -eq 0 ] && good=0
    want="in $BAR_RECT rotto senza verde ne' giallo, riparato con giallo >= $RIPARA_MIN e senza verde: l'elmo a un"
    want+=" quarto"
    verdict ripara "$good" "rotto: verde $m1; giallo $m2; riparato: giallo $m3; verde $m4" "$want"

    m1=$(take_measure chiari "$broken" "$MATERIAL_RECT")
    m2=$(take_measure colore "$broken" "$WHITE" "$NUMBER_RECT")
    m3=$(take_measure differenza "$repaired" "$broken" "$MATERIAL_RECT")
    good=1
    [ "$(val "$m1" chiari)" -ge "$BRIGHT_MIN" ] && [ "$(val "$m2" colore)" -ge "$NUMBER_MIN" ] \
        && [ "$(val "$m3" pixel)" -ge "$MATERIAL_MIN" ] && good=0
    want="in $MATERIAL_RECT chiari di rotto >= $BRIGHT_MIN (l'icona), bianco $WHITE di rotto >= $NUMBER_MIN in"
    want+=" $NUMBER_RECT (il numero) e pixel >= $MATERIAL_MIN fra riparato e rotto: il riquadro si spegne con il conto"
    want+=" a 0"
    verdict materiale "$good" "rotto $m1; numero di rotto $m2; riparato contro rotto $m3" "$want"

    m1=$(take_measure differenza "$repaired" "$broken" "$OFFHAND_RECT")
    good=1
    [ "$(val "$m1" pixel)" -ge "$OFFHAND_MIN" ] && good=0
    want="pixel >= $OFFHAND_MIN in $OFFHAND_RECT: il lingotto pagato lascia la seconda mano anche sul client, con la"
    want+=" schermata aperta"
    verdict seconda-mano "$good" "riparato contro rotto $m1" "$want"

    m1=$(take_measure colore "$closed" "$WHITE" "$OFFHAND_RECT")
    good=1
    [ "$(val "$m1" colore)" -ge "$CLOSE_MIN" ] && good=0
    want="bianco $WHITE >= $CLOSE_MIN in $OFFHAND_RECT: chiusa la schermata, il client vede il lingotto tornato nella"
    want+=" seconda mano mentre era aperta"
    verdict chiusura "$good" "chiusa $m1" "$want"

    m1=$(take_measure colore "$full" "$GREEN" "$BAR_RECT")
    m2=$(take_measure colore "$full" "$YELLOW" "$BAR_RECT")
    good=1
    [ "$(val "$m1" colore)" -ge "$TUTTO_MIN" ] && [ "$(val "$m2" colore)" -eq 0 ] && good=0
    verdict tutto "$good" "verde $m1; giallo $m2" \
        "in $BAR_RECT verde >= $TUTTO_MIN e nessun giallo: la barra piena, l'elmo al massimo"

    m1=$(take_measure magenta "$kit_before")
    good=1
    [ "$(val "$m1" magenta)" -eq 0 ] && good=0
    verdict icona "$good" "kit-prima $m1" \
        "magenta=0 in tutto lo scatto: l'icona del kit e il kit in mano senza texture o modello mancanti"

    m1=$(take_measure differenza "$kit_after" "$kit_before")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$KIT_FRAME_MIN" ] && inside "$FRAME_RECT" && good=0
    want="pixel >= $KIT_FRAME_MIN dentro $FRAME_RECT (fuori restano solo le righe di sotto, con la barra degli"
    want+=" oggetti e la parte bassa del messaggio e del kit in mano): il telaio piazzato cambia aspetto, e li' sotto"
    want+=" nulla"
    verdict kit-telaio "$good" "kit-telaio-dopo contro kit-prima $m1" "$want"

    m1=$(take_measure differenza "$kit_message" "$kit_after")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$KIT_MESSAGE_MIN" ] && inside "$MESSAGE_RECT" && good=0
    want="pixel >= $KIT_MESSAGE_MIN dentro $MESSAGE_RECT: il solo messaggio del kit sul telaio, non quello di dove"
    want+=" si usa"
    verdict kit-messaggio "$good" "kit-telaio contro kit-telaio-dopo $m1" "$want"

    # Le parti misurate non si sovrappongono, salvo il gruppo e l'angolo in basso a sinistra (HUD_CORNER_RECT); l'angolo
    # in basso a destra sta dentro HAND_RECT.
    m1=$(take_measure differenza "$suit_kit" "$suit_before" "$SIL_RECT")
    m2=$(take_measure differenza "$suit_kit" "$suit_before")
    m3=$(take_measure differenza "$suit_kit" "$suit_before" "$HUD_RECT")
    m4=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_TOP_LEFT")
    m5=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_TOP_RIGHT")
    m6=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_BOTTOM_LEFT")
    m7=$(take_measure differenza "$suit_kit" "$suit_before" "$HUD_CORNER_RECT")
    m8=$(take_measure differenza "$suit_kit" "$suit_before" "$ARMOR_RECT")
    m9=$(take_measure differenza "$suit_kit" "$suit_before" "$SLOT0_RECT")
    m10=$(take_measure differenza "$suit_kit" "$suit_before" "$HAND_RECT")
    sum=$(($(val "$m3" pixel) + $(val "$m4" pixel) + $(val "$m5" pixel) + $(val "$m6" pixel) - $(val "$m7" pixel)
        + $(val "$m8" pixel) + $(val "$m9" pixel) + $(val "$m10" pixel)))
    good=1
    [ "$(val "$m1" pixel)" -ge "$KIT_SUIT_MIN" ] && [ "$(val "$m2" pixel)" -eq "$sum" ] && good=0
    got="sagoma $m1; schermo $m2, le parti attese $sum (gruppo $m3; angoli in alto e in basso a sinistra $m4; $m5;"
    got+=" $m6; in comune $m7; armatura $m8; primo posto $m9; mano $m10)"
    want="pixel >= $KIT_SUIT_MIN in $SIL_RECT, e nello schermo quanti nel gruppo $HUD_RECT, nei tre angoli, in"
    want+=" $ARMOR_RECT, $SLOT0_RECT e $HAND_RECT, meno $HUD_CORNER_RECT: l'HUD intero, la vignetta, l'armatura e il"
    want+=" kit consumato, e nient'altro (non la seconda mano ne' l'erba)"
    verdict kit-tuta "$good" "$got" "$want"
}

if [ "${#missing[@]}" -eq 0 ]; then
    checks
    [ "${#failed[@]}" -eq 0 ] || problems+=("controlli falliti: ${failed[*]}")
elif [ "${#problems[@]}" -eq 0 ]; then
    problems+=("mancano gli scatti: ${missing[*]}")
fi

if [ "${#problems[@]}" -eq 0 ]; then
    if [ "${M4B_SOLO_CONTROLLI:-}" = 1 ]; then
        echo "OK $variant: scatti in $out (esecuzione saltata, solo i controlli)"
    else
        echo "OK $variant: scatti in $out"
    fi
    exit 0
fi
reason=$(printf '%s; ' "${problems[@]}")
echo "FAIL $variant: ${reason%; }" >&2
exit 1
