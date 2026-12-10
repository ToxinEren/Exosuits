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
#                   bordo scuro dei pezzi rotti e la tuta scura nell'anteprima
#   6. ripara       clic su "Repair" (punto 412,160): il server ripara l'elmo di un'unita', da 0 a 45, e prende il
#                   lingotto dalla seconda mano ("execute unless data" la vuole vuota); il puntatore nel punto neutro;
#                   scatto riparato, da guardare: "Damaged" in giallo, "45 / 180", la barra gialla a un quarto e il
#                   bordo giallo dell'elmo; il riquadro spento, con il lingotto sotto il velo e senza numero (il conto
#                   e' 0), e "Repair" e "All: 0" spenti. Il posto della seconda mano, sotto la schermata, mostra ancora
#                   il lingotto: il gioco base manda al client gli oggetti del menu aperto, il menu della stazione non
#                   ha la seconda mano, e il client la vede vuota quando la schermata si chiude (i controlli guardano
#                   la schermata, che legge il conto dalla vista)
#   7. tutto        tre lingotti di ferro nel primo posto della barra ("execute if data" li vuole li'); 3 s dopo,
#                   quando il nome del ferro sopra la barra degli oggetti e' sparito, clic su "All: 3" (punto
#                   519,160): da 45 servono tre unita', e il server le prende tutte ("execute unless data" vuole vuoto
#                   il posto); il puntatore nel punto neutro; 3 s dopo, scatto tutto, da guardare: "Intact" in verde,
#                   "180 / 180", la barra piena, verde, e il bordo verde dell'elmo; il riquadro e i due pulsanti spenti
#                   come in riparato
#   8. chiusura     Escape chiude la schermata
#   9. kit, telaio  in creativa, con il kit in mano e lo sguardo sul telaio (inclinazione -40, come al passo 13 di
#                   m4a_shots.sh); 11 s dopo il "gamemode" scatto kit-prima; un clic destro ripara il pezzo messo
#                   peggio, il torso (l'elmo e' integro, gli altri cinque pezzi sono rotti, e a parita' vince il primo
#                   nell'ordine dei pezzi), da 0 a 45, e scrive "Torso: +45" sulla barra delle azioni; scatto kit-telaio
#                   1,5 s dopo, da guardare: "Torso: +45" sopra la barra degli oggetti, e le piastre del torso, sopra
#                   lo sguardo, che da nere diventano marroni; scatto kit-telaio-dopo 4 s dopo ancora, senza il
#                   messaggio. In creativa il kit non si consuma: la barra degli oggetti e' la stessa nei tre scatti (il
#                   consumo lo provano i test in mondo)
#  10. kit, tuta    in 0,5 -60 -3,5, lontano da stazione e telaio (la tuta e' piu' larga e non deve toccarli), con lo
#                   sguardo sul terreno a nord (inclinazione 60), /exoframe debug wear scrap 3 veste la tuta con i sei
#                   pezzi rotti: con l'elmo rotto l'HUD ha la sola barra, senza sagoma e senza vignetta (design M4
#                   §5.12); 4 s dopo scatto tuta-prima; un clic destro con il kit ripara l'elmo, il primo dei sei pezzi
#                   rotti, da 0 a 45: l'HUD torna intero, con la sagoma, e la vignetta del casco negli angoli; 4 s dopo
#                   scatto tuta-kit, da guardare: l'HUD intero, con la sagoma (l'elmo giallo, gli altri pezzi rotti)
#                   accanto all'energia, e i riflessi della vignetta negli angoli in alto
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
#                   lingotto e il suo numero, oltre al disegno del riquadro acceso); fra riparato e rotto almeno
#                   MATERIAL_MIN pixel diversi: il riquadro mostra il materiale, e si spegne quando il conto della vista
#                   torna a 0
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
#                   intero tanti pixel diversi quanti nel gruppo dell'HUD (HUD_RECT) e nei quattro angoli della vignetta
#                   insieme, meno quelli del pezzo che il gruppo e l'angolo in basso a sinistra hanno in comune
#                   (HUD_CORNER_RECT): nessun pixel fuori dall'HUD e dagli angoli. Il clic destro vero, dentro la tuta,
#                   arriva all'uso del kit sul server, che ripara l'elmo, e l'HUD torna intero, con la sagoma e la
#                   vignetta (design M4 §5.12), e nient'altro cambia. Non vede il risultato dell'uso sul client: con la
#                   seconda mano vuota il clic manda l'uso al server anche se il client risponde pass (provato una
#                   volta su 1.21.1-neoforge con il ramo del client che risponde sempre pass: kit-tuta passa con le
#                   stesse misure)
# Le regole degli scatti misurati (tools/client/README.md): il primo almeno 12 s dopo il primo passo; nessun avviso
# delle ricette (il rame e il ferro del passo 2 le sbloccano all'inizio, poi 12 s); niente "gamemode" negli 11 s prima
# di uno scatto misurato; 4 s dopo un messaggio sulla barra delle azioni (il kit, /exoframe debug wear) e 3 s dopo che
# cambia l'oggetto in mano, il cui nome resta sopra la barra degli oggetti (design M4 §19.5); il puntatore nel punto
# neutro in tutti e due gli scatti di un confronto nella schermata. Con due eccezioni, che servono al controllo:
# kit-telaio viene 1,5 s dopo il clic del kit, con il messaggio ancora sulla barra delle azioni (sbiadisce solo nel suo
# ultimo secondo) e finita l'attesa di 20 tick del kit, che si vede sul suo posto della barra degli oggetti; e
# FRAME_RECT viene dalla differenza di kit-telaio della prima variante misurata, il suo riquadro allargato di 8 pixel
# per lato: sulle altre varianti il controllo vuole il telaio cambiato nello stesso posto.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); i suoni (il client non ha audio); il
# risultato dell'uso del kit sul client dentro la tuta, che decide se lo stesso clic usa anche l'oggetto della seconda
# mano (qui la seconda mano e' vuota, e il clic arriva al server in ogni caso: vedi kit-tuta); il consumo del kit (in
# creativa non si consuma), l'attesa fra due usi, il kit con un altro oggetto nell'altra mano, con nulla da riparare e
# altrove, il telaio bloccato di un altro e due giocatori sullo stesso telaio (li provano i test in mondo di
# RepairKitGameTests); "Repair" e "All: N" con tutti i pezzi scelti, le risposte not_needed, none_needed e missing,
# l'ordine del pagamento e il cursore, il registro che rifiuta la scrittura (li provano i test in mondo di
# RepairGameTests); i suggerimenti dei widget della riparazione e del kit, che si guardano e non si misurano; un
# materiale diverso nella config e la frazione cambiata; le altre scale dell'interfaccia e il gioco in italiano. Sono
# nella checklist per il PC della parte, docs/test-in-gioco/m4b1-riparare.md (design M4 §19.5).
#
# Dura circa tre minuti: misurati 185 s su 1.21.1-neoforge, 188 s su 1.20.1-forge, 183 s su 1.20.1-fabric e 183 s su
# 1.21.1-fabric, di cui 168, 171, 166 e 165 s l'esecuzione di client_shot.sh. Le misure sono uguali al pixel sulle
# quattro varianti, salvo i pixel del telaio di kit-telaio (da 125208 a 125266, sempre nello stesso riquadro) e un pixel
# dell'angolo in alto a sinistra di kit-tuta su 1.20.1-forge (i valori accanto alle soglie, piu' sotto).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, sette controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e otto gli scatti. Con M4B_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i controlli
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
# codice: il gruppo (HUD_RIGHT di arm_measure.sh), la sagoma verso il bordo, i quattro angoli della vignetta, 72x40
# dell'interfaccia (HudLayout.vignetteCorners), e il pezzo che il gruppo e l'angolo in basso a sinistra hanno in comune.
HUD_RECT=176x70+4+466
SIL_RECT=42x70+4+466
CORNER_TOP_LEFT=144x80+0+0
CORNER_TOP_RIGHT=144x80+816+0
CORNER_BOTTOM_LEFT=144x80+0+460
CORNER_BOTTOM_RIGHT=144x80+816+460
HUD_CORNER_RECT=140x70+4+466
# I colori della barra della durata, RRGGBB: integro e danneggiato.
GREEN=55FF55
YELLOW=FFFF55

# --- soglie ---------------------------------------------------------------------------------------------------------
# Ciascuna e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su 1.21.1-neoforge, la
# prima variante (fra parentesi; lo stesso sulle altre tre varianti, dove non e' detto altro).

# I pixel gialli della barra della durata con l'elmo riparato di un'unita': ripara (misurati 496, nel riquadro
# 62x8+326+128: un quarto della barra, da sinistra, nelle sue otto righe di colore).
RIPARA_MIN=240
# I pixel chiari del riquadro del materiale acceso, con il lingotto e "1": materiale (misurati 864). Mai sotto 280: il
# solo disegno del riquadro acceso (MATERIALE) ha 68 texel chiari, 272 pixel a scala 2, e sotto quel numero il
# controllo non proverebbe l'icona e il numero. Il riquadro spento di riparato, con il lingotto sotto il velo, ne ha
# 620: che il riquadro si spenga lo vede MATERIAL_MIN, non questa soglia.
BRIGHT_MIN=430
# I pixel del riquadro del materiale che cambiano quando il conto torna a 0, il riquadro spento con l'icona sotto il
# velo e senza numero: materiale (misurati 1276, nel riquadro 36x36+326+142, quasi tutti i 1296).
MATERIAL_MIN=630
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
# sagoma, 42x70, la sua piastra e i pezzi che compaiono con l'HUD intero). Nello scatto intero cambiano 7311 pixel
# (7312 su 1.20.1-forge): 3088 del gruppo, nel riquadro 50x70+4+466, tutti dentro l'angolo in basso a sinistra, e nei
# quattro angoli 1396 (1397 su 1.20.1-forge), 1347, 3356 e 1212.
KIT_SUIT_MIN=1470
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata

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
    # 8. chiusura
    "@tieni Escape 0.2" "@attendi 1"
    # 9. il kit sul telaio, in creativa: ripara il torso e lo dice sulla barra delle azioni
    "gamemode creative $u" "item replace entity $u weapon.mainhand with redstone_exoframes:repair_kit"
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 11" "@scatto kit-prima" "@click destro" "@attendi 1.5" "@scatto kit-telaio"
    "@attendi 4" "@scatto kit-telaio-dopo"
    # 10. il kit nella tuta, lontano da stazione e telaio, con lo sguardo sul terreno: ripara l'elmo
    "tp $u 0.5 -60 -3.5 180 60" "@attendi 1" "execute as $u run exoframe debug wear scrap 3" "@attendi 4"
    "@scatto tuta-prima" "@click destro" "@attendi 4" "@scatto tuta-kit"
    # 11. fine, all'aperto per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15"
)
shots=(rotto riparato tutto kit-prima kit-telaio kit-telaio-dopo tuta-prima tuta-kit)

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
    local suit_kit="$out/tuta-kit.png"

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
    m2=$(take_measure differenza "$repaired" "$broken" "$MATERIAL_RECT")
    good=1
    [ "$(val "$m1" chiari)" -ge "$BRIGHT_MIN" ] && [ "$(val "$m2" pixel)" -ge "$MATERIAL_MIN" ] && good=0
    want="in $MATERIAL_RECT chiari di rotto >= $BRIGHT_MIN (l'icona e il numero) e pixel >= $MATERIAL_MIN fra"
    want+=" riparato e rotto: il riquadro si spegne con il conto a 0"
    verdict materiale "$good" "rotto $m1; riparato contro rotto $m2" "$want"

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
    verdict kit-telaio "$good" "kit-telaio-dopo contro kit-prima $m1" \
        "pixel >= $KIT_FRAME_MIN dentro $FRAME_RECT: il telaio piazzato cambia aspetto, e nient'altro"

    m1=$(take_measure differenza "$kit_message" "$kit_after")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$KIT_MESSAGE_MIN" ] && inside "$MESSAGE_RECT" && good=0
    want="pixel >= $KIT_MESSAGE_MIN dentro $MESSAGE_RECT: il solo messaggio del kit sul telaio, non quello di dove"
    want+=" si usa"
    verdict kit-messaggio "$good" "kit-telaio contro kit-telaio-dopo $m1" "$want"

    m1=$(take_measure differenza "$suit_kit" "$suit_before" "$SIL_RECT")
    m2=$(take_measure differenza "$suit_kit" "$suit_before")
    m3=$(take_measure differenza "$suit_kit" "$suit_before" "$HUD_RECT")
    m4=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_TOP_LEFT")
    m5=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_TOP_RIGHT")
    m6=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_BOTTOM_LEFT")
    m7=$(take_measure differenza "$suit_kit" "$suit_before" "$CORNER_BOTTOM_RIGHT")
    m8=$(take_measure differenza "$suit_kit" "$suit_before" "$HUD_CORNER_RECT")
    sum=$(($(val "$m3" pixel) + $(val "$m4" pixel) + $(val "$m5" pixel) + $(val "$m6" pixel) + $(val "$m7" pixel)
        - $(val "$m8" pixel)))
    good=1
    [ "$(val "$m1" pixel)" -ge "$KIT_SUIT_MIN" ] && [ "$(val "$m2" pixel)" -eq "$sum" ] && good=0
    got="sagoma $m1; schermo $m2, gruppo e angoli $sum (gruppo $m3; angoli $m4; $m5; $m6; $m7; in comune $m8)"
    want="pixel >= $KIT_SUIT_MIN in $SIL_RECT, e nello schermo quanti nel gruppo $HUD_RECT e nei quattro angoli meno"
    want+=" $HUD_CORNER_RECT: l'HUD intero e la vignetta, e nient'altro"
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
