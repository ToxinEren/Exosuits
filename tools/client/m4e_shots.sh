#!/usr/bin/env bash
# La sequenza della parte 4e ("Animazioni") nel client vero: tre esecuzioni di client_shot.sh, e poi i controlli.
# Le prime due, oggi e pesante, una per corporatura, riprendono sei ingressi, sei uscite e un ingresso da una barca, e i
# controlli guardano un film alla volta, con film.py. Entrando e uscendo telaio e tuta si danno il cambio nello stesso
# istante: mai un fotogramma senza ne' l'uno ne' l'altra e, uscendo, mai tutti e due insieme; e la tuta di chi entra si
# vede subito dritta, in mezzo allo schermo ("il primo istante", design M4 §23.3). Compare chiusa, si apre, si richiude
# dodici tick dopo e poi sta ferma ("la tuta che si apre", §23.4). Due cose il film di un ingresso non le puo' dire, e
# le dice il server, dopo ogni ingresso: che la tuta stia al posto del telaio, perche' la telecamera segue chi entra
# dovunque finisca, e che il telaio li' non ci sia piu', perche' starebbe sotto la tuta e non si distinguerebbe. Che se
# ne vada nello stesso istante lo prova un test in mondo, con i pacchetti (enterSendsTheSuitBeforeTheFrameGoes, §23.12).
# Con il telaio di oggi, altri quattro film: in due, in prima persona, le mani scendono e risalgono entrando, e tenendo
# R finche' si vede la percentuale; negli altri due la tuta compare senza un ingresso, e non si deve muovere. Uno scatto
# dopo il clic prende un istante a caso, e un attimo vuoto dura al piu' un tick: per questo si filma (§23.7).
# La terza, pose, fa scatti, non film, di tute che il comando di prova "exoframe debug opening" tiene ferme a una
# percentuale dell'apertura (§23.4). L'elmo e le braccia devono stare dove li mette suit_reference.py, luci comprese, e
# chi non si apre non deve cambiare di un pixel. Tutte le tute di una corporatura si disegnano con le stesse ossa: se un
# disegno non le riscrive tutte, la tuta prende la posa di quella disegnata prima di lei.
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>
#   M4E_SOLO_POSE=1 EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>     la sola pose
#
# Ogni esecuzione sta nella sua sottocartella. Finestra 960x540, mano destra ed EXO_SHOT_PLAIN_VIEW=true, che toglie le
# ombre, l'ondeggiamento della vista e gli effetti sul campo visivo, anche quello della velocita'. Il giocatore e' in
# creativa, di giorno, e si chiama Comparsa, qualunque sia EXO_SHOT_USER: il gioco sceglie dal nome la pelle di un
# giocatore offline, e quella di Exo ha i capelli del rosso delle luci (vedi il commento accanto a u).
#
# Le esecuzioni oggi e pesante. Il giocatore e' sull'erba, con lo sguardo orizzontale e la telecamera alle sue spalle,
# salvo per le mani (passo 6); la tuta e' dipinta di magenta, che nel mondo non c'e'. I posti:
#   F             0,5 -60 0,5, il posto del telaio, che guarda a nord (imbardata 180);
#   D             0,5 -60 -0,8, davanti al telaio, a 1,3 blocchi, rivolto verso di lui (imbardata 0): da qui si entra;
#   M             0,5 -60 -2,5, a tre blocchi, rivolto verso di lui: da qui si entra dalla barca, che in D starebbe a un
#                 centimetro da dove spinge chi e' nella tuta [calcolo], e, con lo sguardo in giu' di 15 gradi, in prima
#                 persona: da D il telaio starebbe anche nel riquadro del braccio, con 45917 pixel della sua vernice;
#   la pietra     0 -60 -1, il blocco davanti al telaio, solo durante le uscite. Chi esce va davanti, dove il telaio lo
#                 nasconderebbe alla telecamera; con la pietra va a sinistra, e i due si vedono fianco a fianco.
# I passi:
#   1. ferma      "@attendi 12" (tools/client/README.md, regole degli scatti misurati); "exoframe debug wear [heavy]
#                 scrap 0 FF00FF FF00FF" in F; tre clic sinistri a vuoto raddrizzano il corpo, che il tp non gira (ogni
#                 colpo lo porta verso lo sguardo del 30 % a tick per cinque tick; per questo fra l'uno e l'altro c'e'
#                 mezzo secondo); F5 porta la telecamera alle spalle e F1 toglie l'interfaccia: la cella dell'HUD della
#                 tuta (e in sopravvivenza i cuori) e' rossa come le luci, e ne sposterebbe il centro. riferimento e' lo
#                 scatto della tuta ferma e dritta nel posto del telaio, e fermo un film di 4 s della stessa scena, piu'
#                 lungo dell'ondeggiata delle braccia (70 tick, 3,5 s). aperta e' la stessa tuta tenuta tutta aperta,
#                 "exoframe debug opening 100"; poi la prova si toglie, perche' e' del giocatore, e un'altra tuta che si
#                 mette sarebbe gia' aperta
#   2. fuori      V tenuto 2 s: il telaio dipinto resta in F ("debug place" non prende colori)
#   3. sei giri   tp in D, un secondo, @filma ingresso-<n> 3, clic destro sul telaio e, sul server, il posto di chi e'
#                 entrato, dove il telaio non c'e' piu'; poi la pietra, @filma uscita-<n> 3, V tenuto 2 s, e via la
#                 pietra. Un film finisce sempre prima del passo che cambia la scena
#   4. la barca   tp in M, una barca li', girata verso il telaio perche' chi ci sale ne prende lo sguardo, e il
#                 giocatore a bordo ("ride"); un secondo, @filma ingresso-barca 3 e il clic destro da li'. Sul server
#                 chi e' entrato sta al suo posto, il telaio non c'e' piu' e la barca e' vuota; poi via la barca, e V
#                 tenuto 2 s
#   5. ritorno    F5, F5 e F1 riportano la prima persona e l'interfaccia: senza, il gioco non disegna la mano
#   6. le mani    solo con il telaio di oggi: tp in M, @filma mani-ingresso 3 e il clic destro un secondo dopo, perche'
#                 appena partita la ripresa il film vede l'ingresso in ritardo su quando lo conta il gioco; mani-riposo,
#                 lo scatto del braccio della tuta fermo. Poi la cella a 1 000 RE e una da 5 000 nello zaino, non in
#                 mano, dove il gioco disegnerebbe lei e non il braccio; quattro secondi, @filma mani-r 6 e R tenuto
#                 4 s, il doppio di quanti ne vuole il cambio. Sul server la cella dev'essere quella da 5 000
#   7. compare    solo con il telaio di oggi, di nuovo da dietro e senza interfaccia: due volte la tuta di chi non e'
#                 appena entrato. Senza tuta, nel posto F, dove l'ingresso di prima ha lasciato il corpo dritto: @filma
#                 indossa 3 e "debug wear". Poi un tp sul tetto del Nether, 0,5 128 0,5, guardando in giu', perche' di
#                 fronte la roccia di la' sembrerebbe tutta luci; dieci secondi, che il server lo deve creare, @filma
#                 ritorno 5 e il tp che riporta in F, rivolti a sud (imbardata 0): per il client chi cambia dimensione
#                 e' un giocatore nuovo, con il corpo voltato da quella parte, e da un'altra la tuta si vedrebbe storta.
#                 F5, F5 e F1
#   8. fine       tp sul prato, per i tre scatti di client_shot.sh
# F5 e F1 sono interruttori: ogni passo dice come li lascia.
#
# L'esecuzione pose. I posti:
#   la fila       quattro telai a z 30,5, i piedi a y -60, rivolti a nord; da davanti A sta a destra, D a sinistra:
#                   A   x -6,75  tutti i pezzi di Rottame, integri; negli scatti pezzi e al buio senza elmo
#                   B   x -1,75  tutti i pezzi di Rottame, integri
#                   C   x 2,75   tutti i pezzi di Rottame, nello stato visivo 2 (critici)
#                   D   x 7,75   come B; negli scatti pezzi e al buio nudo, senza cella: spento
#   chi guarda    sul pilastro di m4p3_shots.sh, alto 3, a otto blocchi dalla fila e con l'inclinazione 10. La vista e'
#                 la stessa, la fila piu' larga: li' un pesante aperto arriverebbe davanti a quello accanto
#   le stazioni   in 24 -60 1 per il telaio di oggi e in 0 -60 1 per il pesante, con il fronte a nord, e un telaio sopra
# I passi (<c> e' oggi o pesante):
#   1. vuota      "@attendi 12"; F1 toglie l'interfaccia, fino al passo 5; il pilastro, e lo scatto senza tute, lo
#                 sfondo su cui il riferimento disegna la fila. Prima si passa da un chunk piu' a sud: sulla 1.20.1
#                 l'ultima riga di chunk dell'orizzonte si vede solo se quella dopo era gia' caricata quando chi guarda
#                 arriva
#   2. la fila    del telaio di oggi: A, B e D li piazza "exoframe debug place scrap"; C il giocatore lo indossa ("debug
#                 wear scrap 2") e lo lascia li' con V. <c>-riposo, con nessuno in prova; poi la prova di ognuno dei
#                 quattro, e un secondo dopo lo scatto: <c>-0-100 (A e C a 0, B e D a 100), <c>-100-0 (scambiati) e
#                 <c>-33-66 (A e C a 33, B e D a 66)
#   3. i pezzi    un clic destro da accovacciati smonta l'elmo di A, e al posto di D ne va uno nudo; A e C a 50, D a
#                 100, e a B la prova si toglie: <c>-pezzi
#   4. il pesante "exoframe remove" toglie i quattro, e i passi 2 e 3 si rifanno con il pesante
#   5. la propria F1 rimette l'interfaccia: senza, il gioco non disegna la mano. Con il telaio di oggi e poi con il
#                 pesante: un telaio dipinto di magenta sulla stazione, e una tuta uguale addosso al giocatore, in prima
#                 persona, da dove quel telaio sta tutto a sinistra del braccio: <c>-braccio-riposo. Un clic destro apre
#                 la stazione: <c>-anteprima-riposo. Con la schermata aperta il telaio va a 100 e la propria tuta a 50:
#                 <c>-anteprima-50. Di nuovo al posto di prima: <c>-braccio-50. F5, e da dietro <c>-addosso-50 e, tolta
#                 la prova alla propria tuta, <c>-addosso-riposo. Toglierla serve anche alla tuta dopo: la prova e' del
#                 giocatore, e un'altra tuta che si mette e' gia' aperta
#   6. buio       con la fila del pesante: "fill ... outline" la chiude in una scatola di pietra con luce 0 dentro, piu'
#                 alta di quella di m4p3_shots.sh; 8 s dopo, da davanti e con tutti a 0, buio-0; poi con tutti a 100 e
#                 da un pilastro alto sei, in mezzo fra B e C, 30 gradi sopra gli occhi dei loro elmi ribaltati,
#                 buio-100. Solo il pesante, perche' le luci dell'elmo di oggi sono verdi e lights conta le rosse; e con
#                 l'interfaccia visibile, per la ragione scritta in m4p3_shots.sh
#   7. fine       tp sul prato, per i tre scatti di client_shot.sh
#
# Controlli dei film, quattordici per corporatura (<c> e' oggi o pesante) e quattro del solo telaio di oggi, ognuno su
# un film intero:
#   <c>/fermo         film.py ingresso fermo riferimento aperta: tutti i fotogrammi "dopo", con il centro delle luci mai
#                     piu' di STILL_TOL pixel lontano dal mezzo dello schermo; e la tuta di aperta piu' larga di
#                     WIDE_TODAY o WIDE_HEAVY pixel. Se fallisce e' sbagliato lo strumento, non la mod: un riferimento
#                     storto, o visto da un'altra parte, darebbe per buona una tuta storta come lui
#   <c>/ingresso-<n>, <c>/ingresso-barca
#                     film.py ingresso contro riferimento e aperta, con il centro delle luci entro CENTRE_TODAY o
#                     CENTRE_HEAVY pixel: almeno un fotogramma "prima" e uno "dopo", nessuno vuoto e nessun altro. La
#                     tuta si allarga (largo) almeno di tre quarti di quanto e' larga quella di aperta; l'apertura, che
#                     finisce con l'elmo, dura i millisecondi di LASTS_TODAY o LASTS_HEAVY (ms), e le braccia non
#                     restano aperte oltre il piu' alto dei due (braccia). Che nell'ultimo mezzo secondo sia chiusa lo
#                     dice gia' il primo conto, perche' li' una tuta aperta e' "altro". Rifiuta l'attimo senza telaio
#                     ne' tuta; la tuta che compare girata, storta, monca, gia' aperta o fuori dal mezzo dello schermo;
#                     che non si apre, si apre a meta' o da una parte sola, non si richiude, si riapre, ci mette troppo
#                     o troppo poco, o tiene aperte le braccia quando l'elmo si e' gia' chiuso; il telaio che si rivede
#                     dopo di lei; un clic andato a vuoto, che non ha nessun "dopo"
#   <c>/uscita-<n>    film.py uscita, con lo stesso centro e il telaio solo in ALONE_TODAY o ALONE_HEAVY: almeno un
#                     "prima" e un "dopo", nessun vuoto e nessun altro. Rifiuta il telaio e la tuta insieme, anche fino
#                     in fondo al film; il telaio che compare girato; la tuta che si rivede dopo di lui; un'uscita che
#                     non c'e' stata, che non ha nessun "dopo"
#   oggi/mani-ingresso  film.py mani, ingresso, contro mani-riposo, che ha almeno REST_MIN pixel del braccio: nel primo
#                     fotogramma ce ne sono almeno un decimo, senno' lo zero non direbbe nulla; fino a 200 ms
#                     dall'ingresso (200 esclusi) nemmeno uno e' dipinto, perche' la tuta lo e' e la mano no; fra 100 e
#                     200 ms nemmeno uno, dipinto o no; a 600 almeno la meta'. Rifiuta il braccio della tuta che compare
#                     di colpo, anche per un solo istante; una mano che si ferma a meta'; le mani che non risalgono
#   oggi/mani-r       film.py mani, percentuale, contro lo stesso scatto: nemmeno un pixel da 100 ms dopo la prima
#                     percentuale fino all'ultima, e fra 300 e 600 ms dopo almeno la meta', con R ancora giu'. Rifiuta
#                     anche le mani che restano giu' finche' lo e' il tasto
#   oggi/indossa, oggi/ritorno
#                     film.py ingresso, con gli stessi riferimenti: almeno STAYS_MIN fotogrammi "dopo", e nessun altro
#                     dal primo in poi; nemmeno prima uno in cui la tuta e' al suo posto ma si muove, che si riconosce
#                     dalle luci della schiena; e l'elmo non resta su quanto in un'apertura (ms). In indossa, dove
#                     prima c'e' solo chi e' senza tuta, nessuno e' "altro"; in ritorno lo sono il Nether e la
#                     schermata di caricamento. Rifiuta la tuta che si apre addosso a chi non e' appena entrato in un
#                     telaio, anche se compare gia' aperta e si richiude
# E fra un passo e l'altro, sul server, tre comandi che se non tornano fermano l'esecuzione: dopo ogni ingresso chi e'
# entrato sta entro 0,1 blocchi da F, li' non c'e' piu' il telaio, e la barca da cui e' entrato e' vuota.
# Le classi dei fotogrammi, e che cosa guardano, stanno in testa a film.py, che accanto a ogni film scrive un .csv con
# la misura e la classe di ogni fotogramma: da li' si trova quello che non va, e si estrae per guardarlo. Il primo ha il
# numero 0:
#   ffmpeg -i <film>.mkv -vf 'select=eq(n\,<numero>)' -fps_mode passthrough -frames:v 1 fotogramma.png
# Un solo ingresso che cade, con qualche "altro" appena compare la tuta, puo' essere un disegno del gioco in ritardo: si
# rifa' la corsa. Due o piu', o di nuovo uno, no: che cosa guardare allora lo dice tools/client/README.md.
#
# Controlli di pose, sedici: sette per corporatura e due al buio. Lo scatto di una fila si divide in quattro strisce,
# una per telaio (STRIPS), che insieme lo coprono tutto, e ogni striscia si misura da sola:
#   pose/<c>-riposo   suit_reference.py compare con vuota: in ogni striscia al piu' OPEN_MAX pixel sbagliati, su almeno
#                     SUIT_MIN del telaio. Dice che i quattro ci sono, chiusi, con i pezzi e nello stato che servono
#                     agli altri scatti
#   pose/<c>-0-100, pose/<c>-100-0, pose/<c>-33-66, pose/<c>-pezzi
#                     per un telaio aperto la stessa misura, contro il riferimento aperto altrettanto; per uno fermo, a
#                     0 o senza prova, arm_measure.sh differenza con <c>-riposo, e 0 pixel. Rifiutano un telaio fermo
#                     che prende la posa di quello accanto; un osso che non si muove, o si muove troppo, poco o
#                     dall'altra parte; un osso di un altro stato visivo; un telaio di oggi nudo che si apre
#   pose/<c>-braccio  differenza fra <c>-braccio-50 e <c>-braccio-riposo nel riquadro del braccio (ARM_RECT): 0 pixel.
#                     Perche' lo zero dica qualcosa, li' dev'esserci il braccio dipinto della tuta (ARM_MIN), il telaio
#                     in vista deve essersi aperto (DOCKED_MIN), e la propria tuta anche: lo si legge da dietro, nel
#                     riquadro del suo elmo (OWN_MIN). Rifiuta il braccio che si apre con la propria tuta, e quello che
#                     prende la posa del telaio disegnato prima di lui
#   pose/<c>-anteprima
#                     lo stesso fra <c>-anteprima-50 e <c>-anteprima-riposo, nel ritaglio dell'anteprima (CLIP_RECT),
#                     dove c'e' il telaio dipinto (PREVIEW_MIN). Rifiuta l'anteprima che si apre con il telaio che
#                     mostra, o con chi la guarda. Che le due prove fossero in corso non lo dice lui ma
#                     pose/<c>-braccio, con gli scatti che vengono subito dopo e le stesse prove
#   pose/buio-0, pose/buio-100
#                     suit_reference.py lights, lo scatto intero: ci sono tutte le luci del riferimento (mancanti=0) e
#                     nessun'altra (fuori=0), e negli occhi di B e di C il riferimento ne ha almeno EYES_MIN. Rifiutano
#                     una passata delle luci che non segue la tuta, e gli occhi che restano indietro quando l'elmo va
# Da guardare, non misurati: <c>-0-100 e <c>-33-66, come si vede la tuta aperta, e <c>-addosso-50, la propria da dietro.
#
# Non prova: una tuta giusta ma troppo in alto o in basso, perche' in verticale si legge solo la fine dell'apertura
# (entrando la telecamera sale per qualche tick); per la stessa ragione, il solo elmo che si muove nei primi 450 ms di
# chi compare gia' vestito; una tuta storta di 7 gradi o meno, di meno di 10 nel pesante, e un telaio che nasce girato
# di 3 gradi e mezzo o meno, di uno e mezzo nel pesante [calcolo]; un pesante a cui manca l'elmo, se non gli manca
# proprio alla fine dell'apertura: gli restano 96 centesimi della vernice [calcolo]; un'apertura ampia quasi quanto si
# deve, che si guarda da ferma in pose; un'apertura che comincia un tick dopo, che passa sempre, o un tick prima, che fa
# cadere piu' di un ingresso di oggi su tre e quasi nessuno del pesante [calcolo]: che tick sia lo prova un JUnit
# (EntryClockTest); quando le braccia cominciano a richiudersi, che potrebbe essere anche appena aperte: i film dicono
# solo quando hanno finito, e quei tempi un JUnit (SuitOpeningTest) li confronta con il file dei numeri; che chi entra
# stia al posto del telaio, e che il telaio non ci sia piu', dal primo istante, perche' il server lo dice a film finito;
# il passo in avanti di chi esce, che qui va di lato; che cosa vede un altro giocatore; le mani nel pesante, da mancini
# o con un oggetto nell'altra mano; il colpo di chiusura, che qui non si sente. Due casi di chi compare vestito restano
# ai test in mondo: chi rinasce, che qui sarebbe senza tuta, perche' chi muore la lascia, e la tuta che il server
# rimette nello slot del petto, dove l'inventario aperto copre le luci della schiena. Prima della 4e-1 l'attimo vuoto e
# quello doppio duravano al piu' un fotogramma del gioco, e capitavano in meno di meta' dei casi: che non possano piu'
# esserci lo provano i test in mondo, con i pacchetti. I film lo confermano, tranne il doppio entrando, che non vedono.
# E pose non prova: un movimento, perche' ogni scatto e' fermo; la corsa che richiude la tuta, che una percentuale non
# ce l'ha e di cui i film dicono quando finisce, non quando comincia; le ossa degli stati visivi 1 e 3, che un JUnit
# (OpeningBonesTest) confronta con i file della geometria e con quelle dello stato 0; il telaio aperto visto da dietro;
# la tuta indossata contro il riferimento, perche' oscilla; i numeri dell'apertura, che il riferimento legge da
# tools/art/designs/suit_opening.json come il codice: se sono sbagliati lo sono tutti e due.
#
# Dura da dieci a undici minuti a cache calde, e lascia circa 1,4 GB di film (misurati 577, 601 e 637 s su
# 1.21.1-neoforge, 593 e 657 s su 1.20.1-forge, 606 s su 1.21.1-fabric: 184-197 s l'esecuzione oggi, 140-148 s pesante,
# 176-202 s pose; il resto, al piu' due minuti, i controlli e le chiusure). La sola pose, con i suoi controlli, tre
# minuti e mezzo (misurati 210 e 216 s).
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti e quarantotto
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se le tre
# esecuzioni sono uscite con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). Se
# un'esecuzione fallisce quelle dopo non partono; una ripresa a cui mancano fotogrammi la fa fallire (client_shot.sh, il
# passo @filma). I controlli girano solo se ci sono tutti i film e tutti gli scatti. Con M4E_SOLO_POSE=1 lo script fa la
# sola esecuzione pose e i suoi sedici controlli, non tocca le cartelle delle altre due, e la riga finale dice "(solo le
# pose ferme)". Con M4E_SOLO_CONTROLLI=1 salta le esecuzioni e rifa' i controlli sui film e sugli scatti che le cartelle
# hanno gia': un log-check.txt non vuoto, o che manca, in una di loro fa fallire anche cosi', e cosi' una cartella fatta
# con un'altra variante; la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)".
# Le due variabili si possono dare insieme. Uscita 2: uso sbagliato, anche una variante che non e' delle quattro, oppure
# numpy o ffmpeg che mancano, o un ffmpeg di prima della 5.1 (li vuole film.py), prima di ogni altra cosa. Le variabili
# d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria); EXO_SHOT_USER, EXO_SHOT_W, EXO_SHOT_H,
# EXO_SHOT_MAIN_HAND, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS ed EXO_SHOT_AIM_LOG le imposta questo script,
# qualunque valore abbiano nell'ambiente di chi lo chiama. Istruzioni in tools/client/README.md.
set -u
# La scena e' quella della config predefinita: una EXO_SHOT_SERVER_CONFIG ereditata dall'ambiente la cambierebbe.
unset EXO_SHOT_SERVER_CONFIG
# E quella delle preferenze del client predefinite.
unset EXO_SHOT_CLIENT_PREFS
# E quella di un mondo senza preset di colori: un EXO_SHOT_PRESET_FILE ereditato ce li metterebbe.
unset EXO_SHOT_PRESET_FILE

here=$(cd "$(dirname "$0")" && pwd)
measure="$here/arm_measure.sh"

if [ "$#" -ne 2 ]; then
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4e_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4E_SOLO_CONTROLLI:-}
# Le esecuzioni, nell'ordine; con M4E_SOLO_POSE=1 la sola pose, senza i film.
runs=(oggi pesante pose)
[ "${M4E_SOLO_POSE:-}" != 1 ] || runs=(pose)
filmed() { [ "${runs[0]}" = oggi ]; } # ci sono anche le due con i film
# Lo scheletro comune delle sequenze. Una variante che non e' delle quattro esce con 2 prima di ogni altra cosa, anche
# in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
# I controlli vogliono numpy e ffmpeg, dalla versione 5.1: se mancano, o se ffmpeg e' piu' vecchio, film.py lo dice
# adesso, non dopo le esecuzioni. suit_reference.py vuole solo numpy.
python3 -I "$here/film.py" --programmi || exit 2
# Il nome del giocatore. La pelle che il gioco gli da' non ha un pixel rosso lampada; quella di Exo, di spalle davanti
# al telaio, ne metteva 2400 nel primo fotogramma di un ingresso (misurato su 1.21.1-neoforge), piu' della meta' di
# quelli della tuta: nessun fotogramma era "prima", e ognuno contava fra gli altri, con il codice giusto come con lo
# sbagliato.
u=Comparsa

# --- soglie ---------------------------------------------------------------------------------------------------------
# Quelle comuni alle due corporature stanno in film.py: 14 pixel per i bordi della tuta, che le braccia a riposo
# spostano di 8-10 (misurati 10 in fermo, in un'ondeggiata intera, nelle due corporature), e 2 per quelli del telaio da
# solo, che sta fermo (misurati 0 in 108 ingressi e 84 uscite).
# Quanti pixel il centro delle luci della schiena puo' stare lontano da quello del riferimento. Una tuta dritta lo tiene
# fermo (misurati al piu' 0,4 pixel, 0,1 nel pesante); girata di 12 gradi, com'era prima della 4e-1, lo sposta di 18, e
# di 10 nel pesante, che la telecamera guarda da piu' lontano (misurati, in fondo a ogni ingresso, 460,7 contro 479,0
# e, nel pesante, 469,3-469,7 contro 479,5). La soglia sta a mezza strada.
CENTRE_TODAY=10
CENTRE_HEAVY=5
# Il mezzo dello schermo, dove una tuta dritta vista dalle sue spalle ha il centro delle luci, e quanti pixel se ne puo'
# allontanare la tuta ferma (misurati 478,7 e, nel pesante, 479,4).
MIDDLE=479.5
STILL_TOL=3
# Dove sta il telaio rimasto solo in fondo a un'uscita: i due bordi della sua vernice, che film.py vuole entro 2 pixel.
# Il telaio non si muove e chi esce finisce sempre nello stesso posto, con la telecamera alle spalle: sono i bordi
# dell'ultimo fotogramma di tutte le 108 uscite filmate il 31 dicembre 2026 su 1.21.1-neoforge, 1.20.1-fabric e
# 1.21.1-fabric, sul codice di prima della 4e-1 e su quello giusto.
ALONE_TODAY=(447 730)
ALONE_HEAVY=(412 751)
# I pixel del braccio della tuta fermo, in mani-riposo: almeno la meta' (misurati 45442; quello del gioco ne ha 18075).
REST_MIN=22720
# Quanti millisecondi dura l'apertura (ms di film.py): cento per parte attorno ai 590 della curva, e ai 570 del pesante
# [calcolo]. Un film giusto puo' averne fino a 100 di meno: la tuta si vede la prima volta anche un tick intero dopo
# l'inizio del conto (50), l'ultima volta con l'elmo su un disegno del gioco prima della fine (33), e i fotogrammi sono
# uno ogni 17. Di piu', perche' il primo tick puo' farsi aspettare 50 (misurati da 533 a 633 e, nel pesante, da 500 a
# 600, in 152 ingressi su 1.21.1-neoforge, 1.20.1-forge e 1.21.1-fabric). Le braccia si chiudono prima dell'elmo
# (braccia di film.py, misurati da 400 a 517 e da 333 a 517): oltre il secondo dei due numeri non possono essere ancora
# aperte.
LASTS_TODAY=(490 690)
LASTS_HEAVY=(470 670)
# Di quanti pixel la tuta dello scatto aperta e' piu' larga che nel fotogramma piu' stretto di fermo, almeno: la meta'
# del valore misurato su 1.21.1-neoforge, arrotondata per difetto alla decina (da 100 a 103, e nel pesante da 71 a 76;
# su 1.20.1-forge 91 e 92, 66 e 67, su 1.21.1-fabric 94 e 68: cambia secondo dove lo scatto prende le braccia, che
# ondeggiano). Ogni ingresso deve averne tre quarti di quelli dello scatto.
WIDE_TODAY=50
WIDE_HEAVY=30
# Quanti fotogrammi la tuta che compare da sola deve restare chiusa, almeno: un secondo, e un'apertura ne dura 0,6.
STAYS_MIN=60
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12
# Quanti ingressi e quante uscite per esecuzione.
TURNS=6

# --- le pose ferme: la scena e le soglie ----------------------------------------------------------------------------
# La fila: i nomi e le X di A, B, C e D; di tutti e quattro l'altezza dei piedi, la Z e l'imbardata (nord). Con le X di
# m4p3_shots.sh, a quattro blocchi l'uno dall'altro, un pesante aperto arriva nelle colonne di quello accanto [calcolo].
ROW=(A B C D)
ROW_X=(-6.75 -1.75 2.75 7.75)
ROW_Y=-60 ROW_Z=30.5 ROW_YAW=180
# Chi guarda, nella forma del tp; con le virgole al posto degli spazi e' la camera del riferimento. Davanti alla fila,
# come in m4p3_shots.sh, e dall'alto, in mezzo fra B e C: 30 gradi sopra gli occhi dei loro elmi ribaltati.
FRONT="0.5 -57 22.5 0 10"
ABOVE="0.5 -54 25.7 0 30"
# Una striscia per telaio, alta quanto lo scatto: insieme lo coprono tutto, e nessun telaio, in nessuna posa della
# sequenza, esce dalla sua [calcolo: fra un pesante aperto e quello accanto, aperto anche lui, restano 8 colonne].
STRIPS=(254x540+706+0 226x540+480+0 226x540+254+0 254x540+0+0)
# I pixel sbagliati ammessi in una striscia contro il riferimento: il doppio del massimo misurato, 5 su 1.21.1-neoforge
# e 4 su 1.20.1-forge, in trenta strisce per variante. Sono arrotondamenti, come in m4p3_shots.sh. Un osso solo che
# resta indietro ne da' almeno 104 nello scatto che lo mostra meglio, salvo gli occhi del pesante, 20 nello stato visivo
# 0 e 17 nel 2 [calcolo]. Un telaio rimasto chiuso ne da' piu' di 4000, e uno aperto di tre punti su cento in piu' o in
# meno almeno 70, dove l'elmo e le braccia sono a mezza corsa, a 33 e a 66 (misurati, con questi scatti e un riferimento
# aperto d'altro).
OPEN_MAX=10
# I pixel di un telaio nel riferimento, almeno: la meta', arrotondata per difetto alla decina, di quello che ne ha di
# meno (15647, il telaio di oggi chiuso, in B e in C).
SUIT_MIN=7820
# Gli occhi degli elmi di B e di C nella scatola buia, chiusi da davanti e aperti dall'alto: il riquadro delle loro luci
# nel riferimento, allargato di 8 pixel per lato, e quanti ne aspetta almeno (30 da davanti e 29 dall'alto, in ognuno).
EYES_FRONT=(42x23+575+196 42x23+343+196)
EYES_ABOVE=(52x25+621+278 52x25+287+278)
EYES_MIN=10
# Il braccio in prima persona, con le due corporature: il riquadro di m3d_shots.sh, 286x205+674+335, e quello di
# m4p1_shots.sh, 231x170+670+370, fino al bordo destro. E il ritaglio dell'anteprima della stazione, di m4a_shots.sh.
ARM_RECT=290x205+670+335
CLIP_RECT=184x232+596+74
# Che cosa dev'esserci perche' uno zero li' dentro dica qualcosa, per il telaio di oggi e per il pesante. Ogni soglia e'
# la meta' del valore misurato, arrotondata per difetto alla decina.
# Il magenta del braccio della tuta (misurati 39962 e 13504) e quello del telaio nell'anteprima (18582 e 14146).
ARM_MIN=(19980 6750)
PREVIEW_MIN=(9290 7070)
# Il telaio sulla stazione visto da dove si guarda il braccio, chiuso o aperto [calcolo], e i pixel che cambiano
# andando a 100 (misurati 9151 e 13179, e in tutto lo scatto nessun altro).
DOCKED_RECT=(216x210+198+58 233x271+160+73)
DOCKED_MIN=(4570 6580)
# L'elmo della propria tuta visto da dietro, e i pixel che cambiano andando a 50 (misurati 5333 e 1043).
OWN_RECT=(108x60+426+206 44x40+460+228)
OWN_MIN=(2660 520)

# --- passi ----------------------------------------------------------------------------------------------------------
F1="@tieni F1 0.2" # toglie o rimette l'interfaccia
F5="@tieni F5 0.2" # la telecamera: prima persona, da dietro, di fronte, di nuovo prima persona
STONE="setblock 0 -60 -1 minecraft"
BOAT='@e[type=minecraft:boat,limit=1]'
# Dopo un ingresso, sul server: chi e' entrato sta al posto del telaio, e non e' su un veicolo. La barca vuota si vede
# solo cosi': un giocatore fra i Passengers di un veicolo il gioco non lo scrive mai. E il telaio li' non c'e' piu'
# (gone, qui sotto): rimasto, nel film starebbe sotto la tuta, e nessun controllo lo distinguerebbe.
IN_PLACE="execute if entity @a[name=$u,x=0.5,y=-60,z=0.5,distance=..0.1]"
ON_FOOT="execute unless data entity $u RootVehicle"
# standing <tipo> <piedi>: li' c'e' un telaio piazzato di quel tipo; gone, con gli stessi argomenti: li' non c'e'
standing() {
    local x y z
    read -r x y z <<<"$2"
    echo "execute if entity @e[type=redstone_exoframes:$1,x=$x,y=$y,z=$z,distance=..0.2]"
}
gone() {
    local there
    there=$(standing "$@")
    echo "${there/ if / unless }"
}
# La cella piu' carica di quella della tuta: dati dello stack come NBT su 1.20.1, nel componente custom_data su 1.21.1.
case "$variant" in
    1.20.1-*) cell='redstone_exoframes:redstone_cell{exoframes:{energy:5000}}' ;;
    *) cell='redstone_exoframes:redstone_cell[minecraft:custom_data={exoframes:{energy:5000}}]' ;;
esac
# I film, con la loro cartella, e gli scatti delle pose ferme.
films=(oggi/mani-ingresso oggi/mani-r oggi/indossa oggi/ritorno)
poses=(vuota buio-0 buio-100)
for b in oggi pesante; do
    films+=("$b/fermo" "$b/ingresso-barca")
    for n in $(seq "$TURNS"); do films+=("$b/ingresso-$n" "$b/uscita-$n"); done
    for s in riposo 0-100 100-0 33-66 pezzi {addosso,braccio,anteprima}-{riposo,50}; do poses+=("$b-$s"); done
done

# steps_of <corporatura e livello, come li vuole "debug wear">: i passi 1-5 di un'esecuzione, in steps
steps_of() {
    local n type=exoframe free
    [ "$1" = scrap ] || type=heavy_exoframe
    free=$(gone "$type" "0.5 -60 0.5")
    steps=(
        # 1. la tuta ferma e dritta nel posto del telaio
        "@attendi $FIRST_WAIT" "execute as $u run exoframe debug wear $1 0 FF00FF FF00FF" "tp $u 0.5 -60 0.5 180 0"
        "@click sinistro" "@attendi 0.5" "@click sinistro" "@attendi 0.5" "@click sinistro" "@attendi 1"
        "$F5" "$F1" "@scatto riferimento" "@filma fermo 4" "@attendi 4"
        # aperta: la prova e' del giocatore, e se non si toglie la tuta dopo e' gia' aperta
        "execute as $u run exoframe debug opening 100" "@attendi 1" "@scatto aperta"
        "execute as $u run exoframe debug opening off"
        # 2. il telaio resta li'
        "@tieni v 2" "@attendi 1"
    )
    # 3. i giri. @filma torna ai primi fotogrammi, quindi da li' al passo che cambia la scena devono passare almeno i
    # secondi del film. La pietra si toglie solo dove c'e': un setblock che non cambia nulla ferma l'esecuzione
    for n in $(seq "$TURNS"); do
        steps+=(
            "tp $u 0.5 -60 -0.8 0 0" "@attendi 1" "@filma ingresso-$n 3" "@click destro" "@attendi 3" "$IN_PLACE"
            "$free" "$STONE:stone" "@filma uscita-$n 3" "@tieni v 2" "@attendi 1" "$STONE:air"
        )
    done
    steps+=(
        # 4. dalla barca, che se ne va appena finito il film: nei due delle mani il suo legno sembrerebbe tutto braccio
        "tp $u 0.5 -60 -2.5 0 0" "summon minecraft:boat 0.5 -60 -2.5 {Rotation:[0f,0f]}" "ride $u mount $BOAT"
        "@attendi 1" "@filma ingresso-barca 3" "@click destro" "@attendi 3" "$IN_PLACE" "$free" "$ON_FOOT"
        "kill $BOAT" "@tieni v 2" "@attendi 1"
        # 5. la prima persona e l'interfaccia
        "$F5" "$F5" "$F1"
    )
}
# 6. le mani. Il film dell'ingresso comincia un secondo prima del clic
hands=(
    "tp $u 0.5 -60 -2.5 0 15" "@attendi 1" "@filma mani-ingresso 3" "@attendi 1" "@click destro" "@attendi 2"
    "$IN_PLACE" "$(gone exoframe "0.5 -60 0.5")" "@scatto mani-riposo"
    "execute as $u run exoframe debug energy 1000" "item replace entity $u inventory.0 with $cell" "@attendi 4"
    "@filma mani-r 6" "@tieni r 4" "@attendi 2"
    "execute store result score #cella exo_shot run execute as $u run exoframe debug energy"
    "execute if score #cella exo_shot matches 4900..5000"
)
# 7. la tuta che compare da sola: chi la prende dal comando sta dove e' entrato, gia' dritto; chi torna dal Nether e' un
# giocatore nuovo per il client, con il corpo a imbardata 0, e guarda da quella parte
appears=(
    "execute as $u run exoframe debug wear off" "tp $u 0.5 -60 0.5 180 0" "$F5" "$F1" "@attendi 1"
    "@filma indossa 3" "execute as $u run exoframe debug wear scrap 0 FF00FF FF00FF" "@attendi 3"
    "execute in minecraft:the_nether run tp $u 0.5 128 0.5 0 90" "@attendi 10"
    "@filma ritorno 5" "execute in minecraft:overworld run tp $u 0.5 -60 0.5 0 0" "@attendi 5"
    "$F5" "$F5" "$F1"
)

# --- i passi delle pose ferme ---------------------------------------------------------------------------------------
WEAR="execute as $u run exoframe debug wear"
PLACE="execute as $u run exoframe debug place"
LEAVE=("@attendi 2" "@tieni v 2" "@attendi 1") # il giocatore esce dal telaio, che resta li'
# I piedi di un telaio della fila, per numero; e l'apertura di quello piazzato in un punto: "off" toglie la prova.
feet() { echo "${ROW_X[$1]} $ROW_Y $ROW_Z"; }
opening() { echo "execute positioned $1 run exoframe debug opening $2"; }
# hold <apertura di A> <di B> <di C> <di D>: la fila si ferma cosi'
hold() {
    local i
    for i in 0 1 2 3; do steps+=("$(opening "$(feet "$i")" "${@:i+1:1}")"); done
    steps+=("@attendi 1")
}
# put <telaio> <che cosa>: il giocatore va al suo posto, rivolto come lui, e lo piazza
put() { steps+=("tp $u $(feet "$1") $ROW_YAW 0" "$PLACE $2"); }
# take <telaio>: lo si toglie da tre blocchi, guardandolo; pezzi e cella restano a terra
take() { steps+=("tp $u ${ROW_X[$1]} $ROW_Y 27.5 0 0" "execute as $u run exoframe remove"); }

# row_steps <oggi|pesante>: la fila di una corporatura e i suoi cinque scatti
row_steps() {
    local heavy="" type=exoframe pitch=-39.7 i
    # da due blocchi, accovacciati, lo sguardo va in mezzo alla fascia della testa: a 2,6 dai piedi, a 4,5 nel pesante
    [ "$1" = oggi ] || { heavy="heavy "; type=heavy_exoframe pitch=-63.6; }
    for i in 0 1 3; do put "$i" "${heavy}scrap"; done
    steps+=("tp $u $(feet 2) $ROW_YAW 0" "$WEAR ${heavy}scrap 2" "${LEAVE[@]}")
    for i in 0 1 2 3; do steps+=("$(standing "$type" "$(feet "$i")")"); done
    steps+=("tp $u $FRONT" "@attendi 3" "@scatto $1-riposo")
    hold 0 100 0 100
    steps+=("@scatto $1-0-100")
    hold 100 0 100 0
    steps+=("@scatto $1-100-0")
    hold 33 66 33 66
    steps+=("@scatto $1-33-66")
    # A perde l'elmo, smontato a mano, e al posto di D ce n'e' uno nudo
    steps+=(
        "tp $u ${ROW_X[0]} $ROW_Y 28.5 0 $pitch" "@attendi 1" "@click destro maiuscole" "@attendi 1"
        "clear $u redstone_exoframes:scrap_helmet"
    )
    take 3
    put 3 "${heavy}bare"
    steps+=("kill @e[type=minecraft:item]" "$(standing "$type" "$(feet 3)")" "tp $u $FRONT" "@attendi 2")
    hold 50 off 50 100
    steps+=("@scatto $1-pezzi")
}
# own_steps <oggi|pesante>: la propria tuta, a riposo e a 50, davanti a un telaio sulla stazione, a riposo e a 100
own_steps() {
    local heavy="" type=exoframe main="24 -60 1" side="23 -60 1" on="24.5 -59 1.5"
    local arm="tp $u 21.5 -60 -5.5 0 15" touch="tp $u 24.5 -60 -0.5 0 55.3"
    [ "$1" = oggi ] || {
        heavy="heavy " type=heavy_exoframe main="0 -60 1" side="-1 -60 1" on="0.5 -59 1.5"
        arm="tp $u -3.5 -60 -6.5 0 15" touch="tp $u 0.5 -60 -1.5 0 57.7"
    }
    steps+=(
        "setblock $main redstone_exoframes:station[facing=north,part=main]"
        "setblock $side redstone_exoframes:station[facing=north,part=side]"
        "tp $u $on 180 15" "$WEAR ${heavy}scrap 0 FF00FF FF00FF" "${LEAVE[@]}" "$(standing "$type" "$on")"
        "$arm" "$WEAR ${heavy}scrap 0 FF00FF FF00FF" "@attendi 4" "@scatto $1-braccio-riposo"
        "$touch" "@attendi 1" "@click destro" "@attendi 2" "@punta 10 10" "@attendi 1"
        "@scatto $1-anteprima-riposo"
        "$(opening "$on" 100)" "execute as $u run exoframe debug opening 50" "@attendi 1" "@scatto $1-anteprima-50"
        "@tieni Escape 0.2" "$arm" "@attendi 2" "@scatto $1-braccio-50"
        "$F5" "@attendi 2" "@scatto $1-addosso-50"
        "execute as $u run exoframe debug opening off" "@attendi 1" "@scatto $1-addosso-riposo" "$F5" "$F5"
    )
}
# still_steps: i passi dell'esecuzione pose, in steps
still_steps() {
    local i
    steps=(
        # 1. via l'interfaccia, il pilastro, e la vista senza telai arrivando da sud
        "@attendi $FIRST_WAIT" "$F1"
        "fill 0 -60 22 0 -58 22 minecraft:stone" "tp $u 0.5 -60 38.5 0 0" "@attendi 3" "tp $u $FRONT" "@attendi 3"
        "@scatto vuota"
    )
    # 2, 3 e 4. la fila di oggi, e al suo posto quella del pesante
    row_steps oggi
    for i in 0 1 2 3; do take "$i"; done
    steps+=("@attendi 0.5" "kill @e[type=minecraft:item]")
    row_steps pesante
    # 5. la propria tuta, con l'interfaccia
    steps+=("$F1")
    own_steps oggi
    own_steps pesante
    # 6. il buio, attorno alla fila del pesante e a tutti e due i posti di chi guarda
    steps+=("$WEAR off" "tp $u $FRONT" "fill -10 -61 20 11 -50 40 minecraft:stone outline")
    hold 0 0 0 0
    steps+=("@attendi 7" "@scatto buio-0" "fill 0 -60 25 0 -55 25 minecraft:stone" "tp $u $ABOVE")
    hold 100 100 100 100
    steps+=("@attendi 2" "@scatto buio-100")
}

# --- le esecuzioni --------------------------------------------------------------------------------------------------
# shoot <oggi|pesante|pose>: un'esecuzione, nella sua sottocartella
shoot() {
    case "$1" in
        oggi)
            steps_of scrap
            steps+=("${hands[@]}" "${appears[@]}") ;;
        pesante) steps_of "heavy scrap" ;;
        pose) still_steps ;;
    esac
    steps+=("tp $u 0.5 -60 -5.5 0 15" "@attendi 4") # la fine, per i tre scatti di client_shot.sh
    EXO_SHOT_USER=$u EXO_SHOT_W=960 EXO_SHOT_H=540 EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true \
        EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false run_shots "$1" "$out/$1" "${steps[@]}"
}
# shots_of <esecuzione>: i suoi scatti, in shots
shots_of() {
    case "$1" in
        oggi) shots=(riferimento aperta mani-riposo) ;;
        pesante) shots=(riferimento aperta) ;;
        pose) shots=("${poses[@]}") ;;
    esac
}
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4e"
    for r in "${runs[@]}"; do
        shots_of "$r"
        fresh "$out/$r" "${shots[@]}"
    done
    if filmed; then
        for f in "${films[@]}"; do rm -f "${out:?}/${f:?}.mkv" "${out:?}/${f:?}.csv"; done
    fi
    for r in "${runs[@]}"; do shoot "$r" || break; done
else
    for r in "${runs[@]}"; do logs_read "$r" "$out/$r"; done
fi

# --- controlli sui film ---------------------------------------------------------------------------------------------
# film <argomenti di film.py>, reference <argomenti di suit_reference.py>: la riga della misura, oppure, come
# take_measure, una parola che fa fallire il controllo, seguita dalla riga "ERRORE: ..." dello script, che dice perche'.
film() { said_by film.py "$@"; }
reference() { said_by suit_reference.py "$@"; }
said_by() {
    local said
    if said=$(python3 -I "$here/$1" "${@:2}" 2>&1); then
        echo "$said"
    else
        echo "misura-non-riuscita, $(tail -n 1 <<<"$said")"
    fi
}
# whole <riga>: il film ha la scena di prima e quella di dopo, e nient'altro.
whole() {
    [ "$(val "$1" prima)" -ge 1 ] && [ "$(val "$1" dopo)" -ge 1 ] && [ "$(val "$1" vuoti)" -eq 0 ] \
        && [ "$(val "$1" altri)" -eq 0 ]
}
WHOLE="prima e dopo almeno 1, vuoti=0, altri=0"
# centred <film.csv>: da dove a dove va il centro delle luci lungo il film; vero se e' sempre entro STILL_TOL dal mezzo.
centred() {
    LC_ALL=C awk -F, -v middle="$MIDDLE" -v tol="$STILL_TOL" '
        NR == 2 { low = high = $8 + 0 }
        NR > 1 { if ($8 + 0 < low) low = $8 + 0; if ($8 + 0 > high) high = $8 + 0 }
        END { printf "centro da %.1f a %.1f\n", low, high; exit !(low >= middle - tol && high <= middle + tol) }' "$1"
}

# wider <scatto> <film.csv>: di quanti pixel la vernice dello scatto e' piu' larga che nel fotogramma del film in cui lo
# e' di meno.
wider() {
    local narrow
    narrow=$(awk -F, 'NR > 1 && $4 != "" && (!least || $5 - $4 + 1 < least) { least = $5 - $4 + 1 }
        END { print least + 0 }' "$2" 2>/dev/null)
    box "$(take_measure magenta "$1")"
    echo $((BL - ${narrow:-0}))
}

# build_checks <oggi|pesante> <pixel del centro> <i due bordi del telaio solo> <ms dell'apertura, da e a> <di quanto
# aperta dev'essere piu' larga>: i suoi quattordici controlli
build_checks() {
    local dir=$out/$1 from=$5 to=$6 least=$7 m n good=1 spread wide arms
    local shots=("$dir/riferimento.png" "$dir/aperta.png")

    # fermo: la tuta ferma e' quella del riferimento, ed e' dritta, e quella di aperta e' aperta; se fallisce e'
    # sbagliato lo strumento
    m=$(film ingresso "$dir/fermo.mkv" "${shots[@]}" "$2")
    wide=$(wider "$dir/aperta.png" "$dir/fermo.csv")
    spread=$(centred "$dir/fermo.csv" 2>/dev/null) && [ "$(val "$m" dopo)" -ge 1 ] \
        && [ "$(val "$m" dopo)" -eq "$(val "$m" fotogrammi)" ] && [ "$wide" -ge "$least" ] && good=0
    verdict "$1/fermo" "$good" "$m, ${spread:-centro non misurato}; aperta piu' larga di $wide" \
        "tutti dopo, centro entro $STILL_TOL da $MIDDLE, aperta almeno di $least: se no e' sbagliato lo strumento"

    for n in $(seq "$TURNS") barca; do
        m=$(film ingresso "$dir/ingresso-$n.mkv" "${shots[@]}" "$2")
        arms=$(val "$m" braccia)
        whole "$m" && [ $((4 * $(val "$m" largo))) -ge $((3 * wide)) ] \
            && [ "$(val "$m" ms)" -ge "$from" ] && [ "$(val "$m" ms)" -le "$to" ] \
            && [ "$arms" -ge 0 ] && [ "$arms" -le "$to" ]
        verdict "$1/ingresso-$n" $? "$m" \
            "$WHOLE, largo almeno tre quarti di $wide, ms fra $from e $to, braccia al piu' $to"
    done
    for n in $(seq "$TURNS"); do
        m=$(film uscita "$dir/uscita-$n.mkv" "$2" "$3" "$4")
        whole "$m"
        verdict "$1/uscita-$n" $? "$m" "$WHOLE"
    done
}
# appears_check <film>: la tuta compare a riposo, e non si muove: ne' le braccia ne' l'elmo. Dei fotogrammi che non
# sono "dopo" conta quelli che vengono dopo il primo (diversi), e quelli in cui, anche prima, una tuta al suo posto si
# muove (muove): hanno almeno la meta' delle luci della schiena del primo "dopo", che senza una tuta vista da dietro
# non ci sono (misurate al piu' 56 in dieci ritorni, contro le 3258 della tuta).
appears_check() {
    local dir=$out/oggi m seen good=1 want="dopo almeno $STAYS_MIN, diversi=0, muove=0, ms meno di ${LASTS_TODAY[0]}"
    m=$(film ingresso "$dir/$1.mkv" "$dir/riferimento.png" "$dir/aperta.png" "$CENTRE_TODAY")
    seen=$(awk -F, '
        $NF == "dopo" { if (!lamps) lamps = $7; next }
        NR > 1 { other[NR] = $7; if (lamps) after++ }
        END {
            for (n in other) if (lamps && 2 * other[n] >= lamps) moving++
            printf "diversi=%d muove=%d\n", after, moving
        }' "$dir/$1.csv" 2>/dev/null)
    [ "$(val "$m" dopo)" -ge "$STAYS_MIN" ] && [ "$(val "$seen" diversi)" -eq 0 ] && [ "$(val "$seen" muove)" -eq 0 ] \
        && [ "$(val "$m" ms)" -lt "${LASTS_TODAY[0]}" ] && good=0
    # in indossa prima della tuta c'e' chi non l'ha, senza un pixel di vernice; in ritorno la schermata di caricamento,
    # che sulla 1.21.1 e' tutta viola
    if [ "$1" = indossa ]; then
        [ "$(val "$m" altri)" -eq 0 ] || good=1
        want="altri=0, $want"
    fi
    verdict "oggi/$1" "$good" "$m $seen" "$want"
}
# hands_check <film> <ingresso|percentuale>: il controllo delle mani in un film
hands_check() {
    local m rest paint=0 zero="giu=0"
    m=$(film mani "$out/oggi/$1.mkv" "$out/oggi/mani-riposo.png" "$2")
    rest=$(val "$m" riposo)
    if [ "$2" = ingresso ]; then
        paint=$(val "$m" vernice)
        zero="vernice=0, $zero"
    fi
    [ "$rest" -ge "$REST_MIN" ] && [ $((10 * $(val "$m" prima))) -ge "$rest" ] && [ "$paint" -eq 0 ] \
        && [ "$(val "$m" giu)" -eq 0 ] && [ $((2 * $(val "$m" su))) -ge "$rest" ]
    verdict "oggi/$1" $? "$m" \
        "riposo almeno $REST_MIN, prima almeno un decimo di riposo, $zero, su almeno la meta' di riposo"
}

# --- controlli sulle pose ferme -------------------------------------------------------------------------------------
still=$out/pose
# suit <oggi|pesante> <telaio> <scatto> <apertura>: come lo vuole suit_reference.py
suit() {
    local build=standard what=(armed armed armed armed) state=(0 0 2 0) lit=(on on on on)
    [ "$1" = oggi ] || build=heavy
    [ "$3" != pezzi ] || { what=(armed-helmet armed armed bare) lit=(on on on off); }
    echo "$build:${ROW_X[$2]},$ROW_Y,$ROW_Z:$ROW_YAW:${what[$2]}:${state[$2]}:${lit[$2]}:$4"
}
# row_check <oggi|pesante> <scatto> <A> <B> <C> <D>: di ognuno l'apertura, o "-" se e' fermo
row_check() {
    local shot=$1-$2 i m n open got="" good=0
    for i in 0 1 2 3; do
        open=${@:i+3:1}
        if [ "$open" = - ]; then
            m=$(take_measure differenza "$still/$shot.png" "$still/$1-riposo.png" "${STRIPS[i]}")
            [ "$(val "$m" pixel)" -eq 0 ] || good=1
            got+="${got:+; }${ROW[i]} fermo $m"
        else
            m=$(reference compare "$still/$shot.png" "$still/vuota.png" --camera "${FRONT// /,}" \
                --rect "${STRIPS[i]}" --suit "$(suit "$1" "$i" "$2" "$open")")
            n=$(val "$m" sbagliati)
            [ "$(val "$m" pixel)" -ge "$SUIT_MIN" ] && [ "$n" -ge 0 ] && [ "$n" -le "$OPEN_MAX" ] || good=1
            got+="${got:+; }${ROW[i]} a $open $m"
        fi
    done
    verdict "pose/$shot" "$good" "$got" \
        "fermi pixel=0; gli altri al piu' $OPEN_MAX sbagliati, su almeno $SUIT_MIN del telaio"
}
# dark_check <apertura> <posto> <riquadro degli occhi di B> <di C>
dark_check() {
    local look=(lights "$still/buio-$1.png" --camera "${2// /,}") m n i eyes=() row=() good=1
    for i in 0 1 2 3; do row+=("$(suit pesante "$i" pezzi "$1")"); done
    m=$(reference "${look[@]}" --suit "${row[@]}")
    for i in "$3" "$4"; do
        n=$(reference "${look[@]}" --rect "$i" --suit "${row[@]}")
        eyes+=("$(val "$n" attesi)")
    done
    [ "$(val "$m" fuori)" -eq 0 ] && [ "$(val "$m" mancanti)" -eq 0 ] \
        && [ "${eyes[0]}" -ge "$EYES_MIN" ] && [ "${eyes[1]}" -ge "$EYES_MIN" ] && good=0
    verdict "pose/buio-$1" "$good" "$m; attesi negli occhi di B ${eyes[0]}, di C ${eyes[1]}" \
        "fuori=0, mancanti=0, attesi negli occhi di ognuno almeno $EYES_MIN"
}
# moved <oggi|pesante> <scatto> <riquadro>: i pixel cambiati fra lo scatto a riposo e quello con le prove in corso.
# painted, con gli stessi argomenti: quelli magenta con le prove in corso
moved() { val "$(take_measure differenza "$still/$1-$2-50.png" "$still/$1-$2-riposo.png" "$3")" pixel; }
painted() { val "$(take_measure magenta "$still/$1-$2-50.png" "$3")" magenta; }
# own_check <oggi|pesante>: i due controlli della propria tuta, il braccio e l'anteprima
own_check() {
    local i=0 n paint docked own good=1
    [ "$1" = oggi ] || i=1
    n=$(moved "$1" braccio "$ARM_RECT")
    paint=$(painted "$1" braccio "$ARM_RECT")
    docked=$(moved "$1" braccio "${DOCKED_RECT[i]}")
    own=$(moved "$1" addosso "${OWN_RECT[i]}")
    [ "$n" -eq 0 ] && [ "$paint" -ge "${ARM_MIN[i]}" ] && [ "$docked" -ge "${DOCKED_MIN[i]}" ] \
        && [ "$own" -ge "${OWN_MIN[i]}" ] && good=0
    verdict "pose/$1-braccio" "$good" \
        "nel braccio cambiati $n, dipinti $paint; cambiati nel telaio in vista $docked, nell'elmo addosso $own" \
        "0, almeno ${ARM_MIN[i]}; almeno ${DOCKED_MIN[i]}, almeno ${OWN_MIN[i]}"
    good=1
    n=$(moved "$1" anteprima "$CLIP_RECT")
    paint=$(painted "$1" anteprima "$CLIP_RECT")
    [ "$n" -eq 0 ] && [ "$paint" -ge "${PREVIEW_MIN[i]}" ] && good=0
    verdict "pose/$1-anteprima" "$good" "nell'anteprima cambiati $n, dipinti $paint" "0, almeno ${PREVIEW_MIN[i]}"
}
still_checks() {
    local b
    for b in oggi pesante; do
        row_check "$b" riposo 0 0 0 0
        row_check "$b" 0-100 - 100 - 100
        row_check "$b" 100-0 100 - 100 -
        row_check "$b" 33-66 33 66 33 66
        row_check "$b" pezzi 50 - 50 100
        own_check "$b"
    done
    dark_check 0 "$FRONT" "${EYES_FRONT[@]}"
    dark_check 100 "$ABOVE" "${EYES_ABOVE[@]}"
}

checks() {
    if filmed; then
        build_checks oggi "$CENTRE_TODAY" "${ALONE_TODAY[@]}" "${LASTS_TODAY[@]}" "$WIDE_TODAY"
        hands_check mani-ingresso ingresso
        hands_check mani-r percentuale
        appears_check indossa
        appears_check ritorno
        build_checks pesante "$CENTRE_HEAVY" "${ALONE_HEAVY[@]}" "${LASTS_HEAVY[@]}" "$WIDE_HEAVY"
    fi
    still_checks
}

for r in "${runs[@]}"; do
    shots_of "$r"
    want_shots "$out/$r" "$r/" "${shots[@]}"
done
count=16 only=" (solo le pose ferme)"
if filmed; then
    for f in "${films[@]}"; do [ -f "$out/$f.mkv" ] || missing+=("$f.mkv"); done
    count=$((count + 2 * (2 + 2 * TURNS) + 4)) only=""
fi
run_checks checks "$count"
finish "$out$only"
