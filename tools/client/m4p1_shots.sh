#!/usr/bin/env bash
# La sequenza della parte 4p-1 ("dentro e fuori dal pesante") nel client vero: le esecuzioni A, B e C di client_shot.sh
# con i passi qui sotto, la B con il giocatore mancino, la C con le gallerie, il percorso della portata, la visuale e la
# telecamera, e poi i controlli, sugli scatti con arm_measure.sh e suit_reference.py e sui log della C. E' il cancello
# del pesante (design exoframe pesante §6.1): il segnaposto del torso del pesante, che rende il giocatore alto 4,95 sui
# due lati, da fermo e in movimento (design exoframe pesante §6.2); il secondo renderer GeckoLib, con il suo modello e
# il suo strato delle luci; il secondo tipo di entita', heavy_exoframe,
# creato dal record del pesante all'uscita con V; il pilota nell'abitacolo, in piedi e accovacciato (design exoframe
# pesante §3.2, §14.13); il braccio del pesante in prima persona, a
# K 1,3 senza spostamento, e la mappa nelle sue mani (design exoframe pesante §3.5, §10.4); la portata del pesante, 5,75
# sui blocchi e 4,5 sulle entita', con gli scarti della mira su 1.20.1-fabric (design exoframe pesante §3.4, §10.2); la
# visuale, che la lentezza del pesante non stringe (design exoframe pesante §12.7); la telecamera in terza persona, che
# nel pesante sta una volta e mezza piu' lontana (design exoframe pesante §14.8); su 1.20.1-fabric la configurazione dei
# mixin solo di Fabric, caricata dal client (un errore di mixin finirebbe in log-check.txt e fermerebbe l'esecuzione).
#
#   EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>
#
# Nelle esecuzioni A e B il giocatore resta in creativa, nella finestra di 960x540 con la scala 2. L'esecuzione A ha la
# mano destra ed EXO_SHOT_PLAIN_VIEW=true (design exoframe pesante §10.1): senza ombre, ondeggiamento della vista ed
# effetti sul campo visivo due scatti della stessa scena coincidono, quindi un telaio piazzato si misura per differenza
# con lo scatto senza telaio. L'esecuzione B, in <cartella>/mancino, ha la mano sinistra (EXO_SHOT_MAIN_HAND=left) e la
# stessa vista piatta. Il pesante lo veste "exoframe debug wear heavy scrap" (sei pezzi Rottame e una cella carica, con
# la corporatura del pesante), il telaio di oggi "exoframe debug wear scrap"; "@tieni F1 0.2" nasconde e rimostra
# l'interfaccia, "@tieni F5 0.2" porta la telecamera dalla prima persona a da dietro, poi di fronte, poi di nuovo alla
# prima persona. I posti:
#   F             0,5 -60 0,5, dove si indossa e si piazza;
#   S             0,5 -60 -8,5, l'osservatore dei telai piazzati in F, rivolto a sud;
#   F2            0,5 -60 30,5, dove il pesante si lascia per la cella, con l'osservatore in 0,5 -60 35,5, rivolto a
#                 nord e con l'inclinazione -15 (il centro della cella sta a circa 20 gradi sopra l'orizzonte: cosi'
#                 sta sopra il mirino, che a -20 ne coprirebbe 50 pixel [calcolo]), e la scatola buia attorno ai due;
#   P             0,5 -60 -20,5, il pilota e il pugno.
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
#                 e il telaio di oggi dipinto, da dietro: indossato-oggi; "debug wear off". L'inclinazione e' di
#                 quando la telecamera del pesante stava a 4 blocchi dagli occhi (4,455): 34 era la prima di quelle
#                 provate (30, 32, 34) con i suoi piedi nello scatto, a 30 e a 32 uscivano dal bordo in basso (misurato
#                 su 1.21.1-neoforge); a 6 blocchi (design exoframe pesante §14.8) ci stanno da circa 15 [calcolo]
#   6. cella      in F2, rivolto a nord, "debug wear heavy scrap" e V tenuto 2 s: il pesante piazzato in F2, con la
#                 cella verso sud; F1 rimostra l'interfaccia (sotto, le regole); dall'osservatore, di giorno, 8 s
#                 dopo, quando la riga in chat di "debug wear" e il messaggio dell'uscita sono spariti, cella-giorno;
#                 nella scatola di pietra chiusa ("fill -6 -61 24 6 -54 37 minecraft:stone hollow", luce 0 dentro),
#                 dopo 8 s, cella-buio; poi pareti e tetto via (il pavimento resta): l'esecuzione esce dalla scatola
#                 prima dei tre scatti finali
#   7. pilota     (design exoframe pesante §3.2, §10.3) in P, rivolto a nord con l'inclinazione 15; un passo avanti e
#                 lo stesso tp allineano il corpo alla testa. "debug wear heavy bare", F1 nasconde l'interfaccia e
#                 F5 due volte porta la telecamera di fronte: finestra, il pilota dalla finestra del telaio nudo; lo
#                 stesso con il pilota invisibile ("effect give ... invisibility 30 0 true", particelle nascoste,
#                 come in m3d_shots.sh), finestra-invisibile; tolto l'effetto, gli stessi due da accovacciato
#                 (design exoframe pesante §14.13; "@tieni shift 4 <nome> 3": Maiusc tenuto 4 s, lo scatto dopo 3),
#                 china-fronte e china-fronte-invisibile; tolto l'effetto, "debug wear heavy scrap": torso, e lo
#                 stesso con il pilota invisibile, torso-invisibile; tolto l'effetto, di nuovo il telaio nudo, con
#                 l'inclinazione 30, e F5 due volte, che passa per la prima persona e porta la telecamera da dietro: da
#                 accovacciato, china-retro e china-retro-invisibile; F5 due volte e F1 riportano la prima persona e
#                 l'interfaccia; "debug wear off"
#   8. braccio    (design exoframe pesante §6.1, §10.4) in F, rivolto a sud con l'inclinazione 15, in prima persona con
#                 l'interfaccia visibile, come in m3d_shots.sh: senza tuta il braccio del gioco, base-prima, e lo
#                 stesso da invisibile, base-senza (da invisibile il gioco non disegna nessun braccio); il pesante
#                 dipinto di magenta ("debug wear heavy scrap 0 FF00FF FF00FF"), braccio-pesante, e da invisibile
#                 tuta-senza; il pesante nudo ("debug wear heavy bare"), braccio-nudo, e da invisibile nudo-senza
#   9. mappa      il pesante dipinto con una mappa in mano ("item replace ... filled_map", che non sblocca ricette),
#                 guardando in basso (l'inclinazione 50: con 15 mappa e mani stanno sotto lo schermo, anche nel gioco
#                 base): mappa, le due braccia del pesante ai lati; poi la mano vuota
#  10. pugno      (design exoframe pesante §10.4) in P, una spada in mano e un piccone nella seconda mano, rivolto a
#                 nord con l'inclinazione 35 (di quando la telecamera del pesante stava a 4 blocchi dagli occhi: con 15
#                 i suoi pugni stavano sul bordo in basso dello scatto; a 6 blocchi, design exoframe pesante §14.8,
#                 sono ben dentro anche con 15 [calcolo]); un
#                 passo avanti e lo stesso tp allineano il corpo alla testa; F1 nasconde l'interfaccia e F5 porta la
#                 telecamera da dietro: pugno-retro; F5 di fronte, con l'inclinazione -35: pugno-fronte; F5 due volte
#                 la riporta da dietro, un passo avanti e lo stesso tp riallineano il corpo, e un tp con l'imbardata 270
#                 gira la testa di 90 gradi, con il corpo indietro di 50: pugno-tre-quarti; F5 di fronte, il corpo
#                 riallineato, e con l'inclinazione -20 la testa girata di 90 gradi da una parte e poi dall'altra, che
#                 porta davanti un pugno per volta: pugno-spada (l'imbardata 270) e pugno-piccone (la 90); dalla vista
#                 di pugno-piccone, di fronte e dal lato del piccone, con Maiusc tenuto: china-pugno, il pesante
#                 accovacciato (design exoframe pesante §14.13), e, con "debug wear scrap", china-oggi, il telaio di
#                 oggi accovacciato (design exoframe pesante §14.10). Da dietro spada e piccone del telaio di oggi non
#                 si vedrebbero, nemmeno in piedi: li coprono gli avambracci e il busto. E dalla vista di pugno-fronte
#                 non si noterebbe un oggetto che nel pesante accovacciato segue il pilota invece del pugno: si sposta
#                 quasi lungo la linea di vista. F5 e F1 riportano
#                 la prima persona e l'interfaccia; le mani vuote, "debug wear off"
#  11. fine       tp in 0,5 -60 -5,5 rivolto a sud: i tre scatti di client_shot.sh partono dalla prima persona, con
#                 l'interfaccia visibile, all'aperto, di giorno
# L'esecuzione B, mancina, in <cartella>/mancino: "@attendi 12"; in F, rivolto a sud con l'inclinazione 15, come nel
# passo 8 della A, base-mancino senza tuta e base-senza da invisibile, braccio-mancino con il pesante dipinto e
# tuta-senza da invisibile; "debug wear off".
# L'esecuzione C, in <cartella>/percorso, e' quella in sopravvivenza: le due gallerie, dove il pesante cammina sotto un
# soffitto (design exoframe pesante §6.2, §10.2), il percorso della portata (design exoframe pesante §3.4, §10.2), la
# visuale (design exoframe pesante §12.7) e la telecamera in terza persona (design exoframe pesante §14.8). Ha la mano
# destra e le opzioni di sempre, anche gli effetti sul campo visivo, che la vista piatta di A e B spegne,
# EXO_SHOT_SPAWN_ANIMALS=true (con false il server toglie il coniglio al suo primo tick) ed EXO_SHOT_AIM_LOG=true (le
# righe "Aim", "Move", "View" e "Camera" di client.log, la mira, la posizione, la visuale e la distanza della telecamera
# del client, che leggono i controlli mira, bordo, visuale e telecamera).
# Mondo piatto con la cima dell'erba a y -60. Le gallerie sono due soffitti di vetro
# a y -55 sopra x 24..28, il primo per z -3..3 sull'erba, il secondo per z 7..13 sopra un pavimento di tappeti bianchi
# (luce 4,9375), con le partenze 22,5 -60 0,5 e 22,5 -60 10,5, rivolte a est. Nel percorso i piedi stanno in 0,5 -60
# 0,2, e si mira con "tp Exo 0.5 -60.0 0.2 <yaw> <pitch>" su un punto della faccia vista 0,03 dentro dai bordi vicini
# (il raggio e' la sua distanza dagli occhi, a 4,455 dai piedi in piedi e a 3,4925 accovacciati); solo la barca, che va
# sul vicino, mira piu' in la' sulla stessa faccia, a 0,25 dal bordo lontano. I bersagli: il
# pavimento di slime nelle celle 0 -61 -3 (vicino), 1 -61 -4 (mezzo) e 4 -61 -3 (lontano), mirati sopra; il bersaglio
# alto, slime in 2 -52 0, contro la cui faccia di sotto si posa un blocco in 2 -53 0; un pulsante di legno in 0 -52 -1,
# sulla pietra in 0 -52 -2, rivolto a sud; un coniglio senza IA in -1,2 -60 0,2 (salute 3: un pugno la porta a 2); un
# supporto per armature in 3,5 -60 0,2, che si rompe con due colpi entro 5 tick (in sopravvivenza un colpo solo non
# lascia nulla che il server sappia leggere); un secondo supporto in 0,5 -60 4,5, fuori portata (oltre): il suo punto
# piu' vicino sta a 4,749 dagli occhi in piedi, fra i 4,5 delle entita' e i 5,75 dei blocchi, e dietro di lui il raggio
# non incontra nulla entro 5,75 (tocca terra a 8,457). In mano 64 blocchi di slime: il clic sinistro rompe e colpisce,
# il destro posa e preme; per il suo passo, una barca di quercia.
# Dopo ogni clic "@attendi 1" (salvo fra i due clic su un supporto, di seguito, e dopo il
# pulsante, che ha le sue attese), poi l'esito letto sul server con "execute if|unless" e il ripristino di cio' che
# l'esito ha cambiato (mai un comando che non cambia nulla), e "@attendi 1" anche fra la cella rimessa e il clic destro:
#   1. preparazione  "@attendi 12"; "gamerule doMobSpawning false", un marcatore e "kill" di ogni entita' che non e' un
#                    giocatore (gli animali nati prima della regola, e il marcatore, che non lascia "kill" senza
#                    bersagli); sopravvivenza; i blocchi, il coniglio, i due supporti; lo slime in mano; "debug wear
#                    heavy scrap"
#   2. gallerie      i due soffitti e i tappeti; dalla prima partenza, W tenuto 5 s: in piedi il pesante passa sotto il
#                    soffitto a 5 (oltre x 29,5); dalla seconda, W tenuto 3 s: sopra i tappeti, in piedi, si ferma al
#                    bordo (mai oltre x 24,05 sul server; sul client lo legge bordo); Maiusc e W tenuti 12 s:
#                    accovacciato passa (oltre x 29,5). I tempi sono per la velocita' del pesante, 2,37 metri al secondo
#                    e 0,71 accovacciato (design exoframe pesante §12.5): con 3 s e con 8 passerebbe per pochi decimi di
#                    blocco [calcolo]. Vengono prima dei bersagli, cosi' un client con un riquadro sbagliato, che poi
#                    puo' fermare il percorso, ha gia' scritto le righe di bordo
#   3. in piedi      vicino, barca, mezzo, lontano (solo il clic sinistro), alto, pulsante, coniglio, supporto, oltre
#   4. accovacciato  due lastre in alto in 0 -56 0 e 0 -56 -1 lasciano 4,5 sopra i piedi, e il gioco accovaccia il
#                    pesante da solo: sul server e' alto piu' di 4,05 e meno di 4,2 (4,125). Vicino, mezzo, lontano,
#                    coniglio, supporto (il bersaglio alto e il pulsante no: le lastre stanno sulla loro linea); poi le
#                    lastre via
#   5. a carponi     la pietra in 60 -58 0, 2 sopra i piedi in 60,5 -60 0,5, e il bersaglio, slime in 64 -55 2; un tp
#                    li', guardando in basso: dopo 3 s il pesante e' a carponi sul server, alto piu' di 1,6 e meno di
#                    1,7 (1,65, con gli occhi a 1,10); poi il tp che mira il punto 64,03 -55 2,03 della faccia di sotto
#                    (raggio 5,478) e il clic sinistro. Il tp che mira viene dopo quello che porta li': il gioco mira
#                    all'inizio del tick e cambia la posa dopo, nel tick del giocatore, quindi la riga "Aim" del tick in
#                    cui la posa cambia ha gia' la posa nuova e il colpo mirato con gli occhi di prima, e la prima riga
#                    con la posa a carponi e la rotazione del bersaglio deve venire da un tick gia' a carponi
#   6. visuale e telecamera
#                    (design exoframe pesante §6.2, §12.7, §14.8) il pesante, ancora addosso, a 0 RE ("debug energy 0");
#                    in 40,5 -60 -20,5, all'aperto, rivolto a sud, F5 porta la telecamera da dietro, e ci resta fino in
#                    fondo al passo; un supporto per armature otto blocchi piu' a sud, "gamemode spectator" e
#                    "spectate": la telecamera segue il supporto, con il pesante sempre addosso; "gamemode survival" la
#                    riporta sul giocatore, e il tp al suo posto; "debug wear off"; il telaio di oggi, "debug wear
#                    scrap"; "debug wear off"; 2 s dopo ciascuno; F5 due volte riporta la prima persona. Fra le due tute
#                    si resta senza: cambiando torso sul posto, per un tick o due il client avrebbe il torso dell'una e
#                    la velocita' dell'altra, e scriverebbe una riga "View" in piu'
#   7. fine          creativa, tp in 0,5 -60 -5,5 rivolto a sud
# Gli esiti attesi (design exoframe pesante §10.2, con la portata sulle entita' a 4,5, §3.4; il secondo supporto, §11):
#   bersaglio  in piedi: tp, raggio      accovacciato: tp, raggio  su 1.20.1-fabric            sulle altre tre
#   vicino     -180.0 63.4092, 4,982     -180.0 57.4413, 4,144     rotto e posato              rotto e posato
#   barca      -180.0 56.5, 5,342        -                         posata sul vicino           posata sul vicino
#   mezzo      -170.6816 53.6944, 5,528  -170.6816 46.8566, 4,787  non mirato (il centro a     rotto e posato
#                                                                  6,264 dagli occhi in piedi)
#   lontano    -122.2818 46.8557, 6,106  -122.2818 39.9108, 5,443  non mirato (in piedi oltre  non mirato in piedi,
#                                                                  5,75, poi scartato)         rotto e posato
#                                                                                              accovacciato
#   alto       -90.0 -66.6553, 3,861     -                         non mirato (il centro a     posato in 2 -53 0
#                                                                  8,737 dai piedi)
#   pulsante   -180.0 -74.2575, 4,073    -                         non mirato (8,529)          premuto
#   coniglio   90.0 68.8509, 4,241       90.0 62.9203, 3,361       colpito                     colpito
#   supporto   -90.0 42.3876, 3,723      -90.0 29.3676, 3,156      rotto                       rotto
#   oltre      0.0 31.7887, 4,765        -                         non mirato (oltre i 4,5     non mirato (oltre i 4,5
#                                                                  delle entita'), intero      delle entita'), intero
#   a carponi  -66.5668 -45.3897, 5,478                            non mirato (6,274 dagli     rotto
#                                                                  occhi a carponi)
# Dopo il coniglio colpito in piedi la salute torna a 3 ("data merge"), e accovacciato il pugno la riporta a 2. Perche'
# il percorso prova le due meta' del mixin di Fabric 1.20.1: sul vicino in piedi (4,982) e sul supporto (3,723) la mira
# del gioco (4,5 e 3,0) non arriva, quindi "mirato" prova la portata, e sul coniglio in piedi (4,241) non arriva
# nemmeno la portata sulle entita' di prima, 3,85: "colpito" prova 4,5; il bersaglio alto e il pulsante (3,861 e 4,073)
# la mira del gioco li prenderebbe, quindi "non mirato" prova gli scarti dai piedi; il mezzo in piedi, il lontano
# accovacciato e il caso a carponi stanno dentro 5,75, quindi "non mirato" prova gli scarti dagli occhi, una volta
# provata la portata. Il secondo supporto (4,765) prova l'altro lato: la portata sulle entita' si ferma prima. Sulle
# altre tre varianti gli stessi bersagli provano i modificatori della portata.
# La barca e' uno degli oggetti che non usano il blocco mirato e rifanno un raggio loro dagli occhi, il client e il
# server ciascuno il suo (design exoframe pesante §14.15). Su 1.20.1-fabric quel raggio nel gioco e' lungo 5,0 e a
# 5,342 non arriva: "posata" prova il mixin che lo allunga; sulle altre tre segue la portata.
#
# Controlli dopo l'esecuzione, sugli scatti (arm_measure.sh, salvo oggi), ciascuno con il suo riquadro e l'immagine
# sbagliata ma plausibile che rifiuta:
#   sagoma        differenza piazzato-pesante vuoto e differenza piazzato-oggi vuoto: la riga in fondo dei due
#                 riquadri uguale entro SIL_BOTTOM_TOL (gli stessi piedi); l'altezza del pesante divisa per quella di
#                 oggi fra SIL_RATIO_MIN e SIL_RATIO_MAX centesimi; il riquadro del pesante entro ROW_TOL pixel per
#                 lato da SIL_RECT. Rifiuta il pesante disegnato a 2,75 invece che a 3 (il rapporto 1,45 [calcolo]), il
#                 disegno di oggi al posto del pesante (1,00), un pesante piazzato altrove o di un'altra misura
#   oggi          suit_reference.py compare piazzato-oggi vuoto (design exoframe pesante §14.9): lo scatto intero contro
#                 il riferimento, il telaio di oggi disegnato dai suoi file, in F e visto da S; al piu' REF_MAX pixel
#                 sbagliati, su almeno REF_SUIT_MIN del telaio. Rifiuta un telaio di oggi che sullo schermo non e' piu'
#                 quello dei suoi file, anche con la stessa sagoma: un cambio nel disegno comune alle due corporature o
#                 nelle tinte (provato con le due scambiate, 9055 pixel), uno scatto fatto con un altro atlante (provato
#                 con il suo spostato di un texel, 3984). Un cambio nei file, scatti compresi, non lo vede, perche' il
#                 riferimento li legge: la guardia ai file e' check_art.sh. Guarda una vista sola, da davanti, di
#                 giorno e con i pezzi interi: non vede il dietro del telaio, ne' la passata delle luci che manca,
#                 perche' di giorno i colori sono gli stessi
#   indossato     magenta indossato-pesante e magenta indossato-oggi: l'altezza del primo divisa per quella del secondo
#                 fra WORN_RATIO_MIN e WORN_RATIO_MAX centesimi; la riga in fondo del pesante al piu' WORN_BOTTOM_MAX
#                 (i piedi nello scatto, con 2 pixel di margine dal bordo); la riga in cima e quella in fondo del
#                 pesante entro ROW_TOL da quelle di WORN_RECT (la larghezza no: le braccia oscillano, design exoframe
#                 pesante §10.3). Rifiuta il pesante disegnato a 2,75 (0,87 [calcolo]), il disegno di oggi con la
#                 grandezza del pesante (circa 0,6 [calcolo]), il telaio di oggi al suo posto (il rapporto e' 1,00, ma
#                 le righe sono la 221 e la 451), la telecamera a un'altra distanza (a 4 blocchi il rapporto e' 1,32, a
#                 5,75 la riga in fondo e' 465 [calcolo]), un pesante tagliato dal bordo dello scatto e la testa della
#                 tuta senza il limite di 20 gradi (design exoframe pesante §3.2): all'inclinazione 36 l'elmo scende
#                 con lo sguardo e la cima sta alla riga 238 [calcolo], 4 righe sotto quella di WORN_RECT
#   cella         luci di cella-buio almeno CELL_MIN e lontane da quelle di cella-giorno al piu' un ventesimo di queste
#                 (al buio la cella e' quella di giorno: la luce piena non dipende dalla luce del posto); il riquadro
#                 delle luci di cella-buio dentro CELL_RECT. Di giorno si conta solo li' dentro, perche' fuori la misura
#                 prende per luci anche gli anelli color rame degli avambracci (78 pixel, le facce di sotto, in ombra),
#                 che al buio non si accendono; al buio si conta su tutto lo scatto, e cosi' il riquadro dice anche che
#                 non si accende altro. Rifiuta un pesante senza il suo strato delle luci (0 luci al buio) o con la
#                 maschera di oggi (268, tutte fuori da CELL_RECT [calcolo]), e la cella fuori posto
#   finestra      differenza finestra finestra-invisibile in WINDOW_RECT, le colonne fra i due bracci della tuta (le
#                 braccia oscillano da ferme, design exoframe pesante §10.3, e lo scatto intero ne avrebbe la
#                 differenza anche con la finestra chiusa): almeno PILOT_MIN pixel, il pilota senza torso. Rifiuta un
#                 telaio con la finestra chiusa (0 pixel del pilota) e un pilota nascosto senza torso (una regola
#                 che lo nasconde comunque). Con il telaio nudo e con tutti i pezzi la regola del pesante e quella di
#                 oggi nascondono le stesse parti: l'elmo e le braccia senza torso li prova PilotPoseTest
#   torso         differenza torso torso-invisibile in TORSO_RECT, le colonne di WINDOW_RECT dalla riga 0 al fondo di
#                 WINDOW_RECT (il busto e la testa della tuta, senza le braccia): al piu' TORSO_MAX pixel, due scatti
#                 identici (design exoframe pesante §10.3): con il torso il pilota non si vede. Con tutti i pezzi la
#                 regola nasconde tutto il pilota, quindi rifiuta una parte del pilota, o il suo secondo strato della
#                 skin, che resta disegnata e si vede: fuori dal torso o dalla testa della tuta (con il sollevamento di
#                 48 il pilota li toccherebbe, design exoframe pesante §3.1) o da una finestra che il torso non chiude
#                 (che da sola, con il pilota nascosto, la prova HeavyGeometryTest). La riga dice anche la
#                 differenza nello scatto intero, che con le braccia fa migliaia di pixel: il riquadro le esclude
#   accovacciato  (design exoframe pesante §14.13) il pilota del telaio nudo con Maiusc tenuto, in due viste, misurate
#                 in TORSO_RECT come torso. Accovacciandosi la tuta, disegnata tre volte piu' grande, scende tre volte
#                 tanto, e il pilota deve scendere e arretrare con lei. Da dietro, differenza china-retro
#                 china-retro-invisibile: al piu' TORSO_MAX pixel. Rifiuta la testa del pilota che esce dal collo della
#                 tuta (288 pixel con il pilota lasciato dov'era). Di fronte, differenza china-fronte
#                 china-fronte-invisibile: ogni lato del riquadro del pilota nella finestra entro ROW_TOL pixel da
#                 CROUCH_RECT. Rifiuta anche un pilota che arretra dalla parte sbagliata, davanti al busto
#                 (65x80+448+274), e uno che non si disegna (nessun pixel), che da dietro non si vedono. Un pilota che
#                 scende e non arretra puo' passare: e' largo da 54 a 66 pixel, secondo la skin e l'oscillazione delle
#                 braccia, e a 54 sta ancora entro ROW_TOL [calcolo]; lo ferma PilotPoseTest. Da dietro passa anche un
#                 pilota rimasto in piedi, se Maiusc si perde in quella sola vista, perche' in piedi da dietro non si
#                 vede comunque: che la tuta sia china si guarda in china-retro
# I controlli del braccio in prima persona, con i nomi di m3d_shots.sh e gli aiuti di measure_lib.sh che le due sequenze
# condividono (design M3 §13 e design exoframe pesante §10.4), sugli scatti dei passi 8 e 9 e dell'esecuzione B; il
# braccio in prima persona non oscilla da fermo, quindi due scatti si confrontano anche dove c'e' il braccio:
#   controllo     sagoma base-prima base-senza: il braccio del gioco, almeno CONTROL_MIN pixel, nulla in mirino,
#                 barra e HUD, il riquadro nel quarto in basso a destra. Rifiuta uno strumento rotto (uno scatto senza
#                 braccio uguale all'altro, un avviso rimasto in uno solo dei due): se fallisce e' sbagliato lo
#                 strumento, non la mod
#   criteri       sagoma braccio-pesante tuta-senza destra: i criteri (b) e (c) di design M3 §13 (nulla in mirino,
#                 barra e HUD della mano; copertura fra COVER_MIN e COVER_MAX centesimi di punto), il riquadro nel
#                 quarto in basso a destra e ogni suo lato entro ROW_TOL pixel da ARM_RECT. Rifiuta un braccio o
#                 un suo pezzo che entra nella barra (a K 1,9 barra 1764, riquadro 325x209+635+331, design exoframe
#                 pesante §10.4), un avambraccio di un'altra misura (provato con uno piu' largo di 18 pixel, 249x170) e
#                 il braccio del pesante con i numeri di oggi (il palmo, K e lo
#                 spostamento del telaio di oggi), che non sta sulla mano del gioco base [stima]
#   nudo          magenta braccio-nudo; sagoma braccio-nudo nudo-senza destra; uguali base-prima braccio-nudo
#                 base-senza: nessun magenta (il telaio nudo non ha pezzi), i criteri (b) e (c) e il quarto in basso a
#                 destra, e il braccio del gioco non disegnato insieme (come solo-tuta). Rifiuta i pezzi disegnati sul
#                 telaio nudo, un braccio nudo fuori dai criteri e il braccio del pilota disegnato insieme
#   solo-tuta     uguali base-prima braccio-pesante base-senza: dei pixel della sagoma del braccio del gioco, uguali in
#                 base-prima e in braccio-pesante al piu' uno ogni SAME_FACTOR. Rifiuta il braccio del pilota disegnato
#                 insieme a quello della tuta; dietro la tuta con i pezzi ne resta poco, e lo ferma nudo (vedi
#                 SAME_FACTOR)
#   mappa         magenta di mappa nella meta' sinistra e in quella destra dello schermo (480x540+0+0 e
#                 480x540+480+0), almeno MAP_MIN_HALF ciascuna: le due braccia del pesante. Rifiuta un braccio solo
#   mancino-controllo
#                 sagoma mancino/base-mancino mancino/base-senza sinistra: almeno CONTROL_MIN pixel, il riquadro nella
#                 meta' sinistra. Rifiuta un'opzione della mano che non ha avuto effetto (un problema dello strumento)
#   mancino       sagoma mancino/braccio-mancino mancino/tuta-senza sinistra: i criteri (b) e (c) con l'HUD della
#                 sinistra, il riquadro nel quarto in basso a sinistra; il magenta di braccio-mancino fra
#                 MIRROR_MIN_PCT e MIRROR_MAX_PCT % di quello di braccio-pesante; il riquadro specchiato
#                 (X' = 960 - X - L) entro MIRROR_TOL pixel per lato da ARM_RECT. Rifiuta il braccio destro disegnato
#                 al posto del sinistro, e un sinistro altrove o di un'altra misura
# I controlli dell'esecuzione C, sui suoi log:
#   mira          per ogni bersaglio, in ogni posa, e per il caso a carponi, la prima riga "Aim pose=<posa>
#                 rot=<yaw>,<pitch>" di percorso/client.log con la posa e la rotazione del suo tp, a quattro decimali,
#                 ha "hit=<atteso>": "BLOCK x,y,z" della cella dove l'esito e' rotto, posato o premuto, "ENTITY
#                 minecraft:rabbit" ed "ENTITY minecraft:armor_stand" dove e' colpito o rotto, MISS dove non e' mirato.
#                 E' la riga del primo tick dopo il tp, prima del clic (la rotazione e' solo di quel tp): le righe dopo
#                 il clic, con il mondo cambiato dall'esito, non contano, perche' un blocco rotto, posato o rimesso
#                 cambia il colpo sulla stessa rotazione. Rifiuta il mixin che non si applica e i modificatori assenti
#                 (vicino e supporto in piedi MISS; il coniglio in piedi MISS con la portata di prima), una portata
#                 sulle entita' troppo lunga (il secondo supporto mirato, da 4,77 in su), gli scarti spenti (su
#                 1.20.1-fabric mezzo, lontano accovacciato, alto, pulsante e caso a carponi mirati: un client che mira
#                 cio' che il server poi rifiuta, e che l'esito letto sul server da solo non vede) e un client che non
#                 scrive la riga. Prova anche la grandezza del client da fermo: con altri occhi il raggio cade altrove,
#                 e un client che sotto le lastre o sotto la pietra avesse un'altra posa non scriverebbe la riga di
#                 quella posa
#   mosso         nessuna riga "moved wrongly" in percorso/server.log: una guardia su uno scarto grosso, che in
#                 sopravvivenza il server scrive quando la posizione mandata dal client sta, in orizzontale, a piu' di
#                 0,25 blocchi da quella che calcola lui nello stesso tick. Non prova la grandezza del client, che da
#                 fermo prova mira e in movimento bordo: il pesante cammina a 0,12 blocchi per tick e corre a 0,15,
#                 quindi un client con un riquadro sbagliato che urta resta sotto la soglia, e il server lo rimanda
#                 indietro senza scrivere nulla. Rifiuta una riga "moved wrongly"
#   bordo         (design exoframe pesante §6.2, §11) il pesante in piedi contro i tappeti della seconda galleria, nel
#                 client: le righe "Move pose=<posa> pos=<x>,<y>,<z>" di percorso/client.log, la posizione del client a
#                 ogni tick in cui cambia, dalla prima con la posizione del tp che comincia la galleria (EDGE_START)
#                 alla prima con la posa CROUCHING dopo di lei, estremi compresi. Almeno una riga STANDING ha x di
#                 almeno EDGE_MIN (W ha portato il client contro i tappeti, dove si ferma a 23,6: il pesante e' largo
#                 0,8), e nessuna ha x oltre EDGE_MAX o y diversa da EDGE_Y. Senza la prima riga o senza l'ultima e' KO.
#                 Rifiuta un client piu' basso del server, che sta in piedi sotto quel soffitto: sale sul tappeto, e il
#                 server lo rimanda indietro in silenzio, di continuo, finche' W e' tenuto. Provato nel client di
#                 1.20.1-fabric con l'altezza del telaio di oggi al posto di quella del pesante, mentre il controllo del
#                 passo 2 sul server vale lo stesso: la y va fra -60 e -59,9375 e la x fra 23,6000, 23,6196 e 23,6539
#                 (23,6634 al primo urto), e ciascuna delle due, da sola, basta a rifiutarlo. Rifiuta anche un client
#                 che non scrive la riga. Guarda il pesante in piedi: accovacciato e a carponi la grandezza del client
#                 la prova mira, da fermo
#   visuale       (design exoframe pesante §6.2, §12.7) quanto il gioco allarga o stringe la visuale, nel client: tutte
#                 le righe "View fov=<valore>" di percorso/client.log, una a ogni tick in cui il valore cambia, sono
#                 esattamente VIEWS, in ordine: 1.0000 senza tuta e poi nel pesante, che cammina, si ferma, si
#                 accovaccia e resta a 0 RE; 1.1000 in spettatore, sempre con il pesante a 0 RE, perche' in spettatore
#                 si vola e il gioco allarga la visuale di un decimo; 1.0000 di nuovo in sopravvivenza; 0.9250 nel
#                 telaio di oggi, che la visuale la stringe ancora, ed e' la premessa: la riga vede una visuale stretta
#                 quando c'e'; 1.0000 di nuovo senza tuta. Rifiuta la lentezza del pesante che stringe la visuale
#                 (0.7750, e 0.5825 a 0 RE), un telaio di oggi che non la stringe piu', un salto della visuale quando
#                 si esce (una riga stretta e poi di nuovo 1.0000) e un client che non scrive la riga, come nelle
#                 cartelle fatte prima che la riga ci fosse. Il salto si vede solo nelle uscite in cui c'e': senza la
#                 regola che lo evita, 2 su 8 (misurato su 1.21.1-neoforge), quindi un'esecuzione sola puo' non vederlo
#   telecamera    (design exoframe pesante §14.8) la distanza della telecamera in terza persona, nel client: tutte le
#                 righe "Camera dist=<valore>" di percorso/client.log, una a ogni fotogramma in terza persona in cui il
#                 valore cambia, sono esattamente CAMERAS, in ordine: 6.0000 nel pesante, una volta e mezza i 4 blocchi
#                 del gioco; 4.0000 quando segue il supporto, anche se chi guarda porta il pesante; 6.0000 di nuovo sul
#                 giocatore; 4.0000 senza tuta e nel telaio di oggi, che resta come nel gioco. Rifiuta una telecamera
#                 che nel pesante non si allontana (4.0000 e basta), una che si allontana anche nel telaio di oggi (un
#                 altro 6.0000 e un altro 4.0000 in fondo), una distanza decisa da chi sta alla tastiera e non da chi la
#                 telecamera segue (6.0000 4.0000), e un aggancio che non c'e', che non scrive nessuna riga. La scrive
#                 l'aggancio: dice la distanza chiesta, prima che il gioco la accorci contro i blocchi. Che il gioco la
#                 usi davvero lo dicono le righe in cima e in fondo di indossato
# Da guardare, non misurati: vuoto e piazzato-* (il pesante con i suoi pezzi, il telaio di oggi piu' basso, nello
# stesso posto), indossato-* (le due tute dipinte, da dietro, i piedi dentro lo scatto), cella-* (la cella rossa al
# centro della schiena, sopra il mirino, accesa al buio), finestra (il busto e la testa del pilota nella finestra),
# torso (il torso chiuso, nessun pezzo del pilota fuori), china-fronte e china-retro (la tuta china, il pilota nella
# finestra e nessuna testa sopra il collo), braccio-pesante (il pugno intero in basso a destra, accanto
# alla barra), mappa (le due braccia ai lati della mappa), pugno-* (la spada e il piccone nei pugni, da dietro, di
# fronte e di tre quarti), china-pugno (il pesante accovacciato, con spada e piccone nei pugni come in pugno-piccone),
# china-oggi (il telaio di oggi accovacciato: spada e piccone escono dal fondo degli avambracci, che coprono quasi tutti
# i pugni) e mancino/braccio-mancino (lo specchio di braccio-pesante). Le regole degli scatti misurati
# (tools/client/README.md): il primo almeno 12 s dopo il primo passo; nessun "gamemode"; 3 s dopo che cambia
# l'oggetto in mano, e nessun oggetto che sblocca ricette prima di uno scatto misurato (la mappa non ne sblocca; spada
# e piccone, dati dopo l'ultimo scatto misurato, solo in quelli del passo 10); le viste da osservatore e in terza
# persona con l'interfaccia nascosta (F1), che toglie anche chat e avvisi, tranne le due della cella; le viste del
# braccio in prima persona con l'interfaccia visibile, perche' con F1 il gioco non disegna la mano. Nella
# scatola buia l'interfaccia resta visibile: e' un margine, perche' client_shot.sh rifiuta come schermo vuoto uno scatto
# con meno di 64 colori, e cella-buio ne ha 423, 173 anche fuori dalla barra degli oggetti, dalla mano vuota e dal
# mirino. Nessuno dei loro pixel e' rosso lampada al buio, e cella-giorno, dove si guarda solo CELL_RECT, ha la stessa
# interfaccia, cosi' i due scatti si confrontano.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo; la configurazione dei mixin solo di Fabric
# nei jar la prova il controllo (e3) di check_jars.sh, e il mixin applicato nel jar la checklist sul PC); della portata,
# la mira in creativa (su 1.20.1-fabric quella del gioco con gli scarti, provata nello spike 2, design exoframe pesante
# §10.2), la rottura tenendo premuto, i tick in cui client e server non sono d'accordo sulla posa, la composizione con i
# mixin di altre mod (docs/compat.md) e, fra gli oggetti che rifanno un raggio loro (design exoframe pesante §14.15),
# quelli diversi dalla barca: secchio e pennello li provano i test in mondo, gli altri usano il raggio della barca e del
# secchio; la visuale del pesante di corsa o con una pozione di lentezza (il conto e' provato in SuitFovTest; in volo la
# guarda visuale, da spettatore); la telecamera del pesante fra pareti e soffitti, che il gioco accorcia con i suoi
# raggi, quella di chi guarda un altro giocatore e quella di un giocatore ingrandito o rimpicciolito (il conto e'
# provato in SuitCameraTest); l'evento di NeoForge e un'altra mod che cambiano la stessa distanza (docs/compat.md); le
# ombre, spente nelle esecuzioni A e B; il pilota in piedi da dietro, camminando, e con il solo elmo o le
# sole braccia (la regola del pesante e' provata in PilotPoseTest); il pilota accovacciato che guarda in su, con la
# testa che oltre i 30 gradi esce dalla schiena della tuta senza torso, accettato (design exoframe pesante §14.13);
# l'oggetto nel pugno, che si guarda negli scatti del passo 10 e non si misura: le braccia oscillano da ferme, e una
# posa ferma vorrebbe un mixin solo per una prova
# (design exoframe pesante §10.3). E' una deviazione da design exoframe pesante §6.1, che mette l'oggetto nel pugno fra
# i controlli: l'impugnatura nella mano del pesante la provano i JUnit di PilotPoseTest. La testa della tuta del
# pesante, ferma a 20 gradi in giu', la sequenza la vede solo all'inclinazione 36, in indossato (vedi sopra); a 60
# gradi la prova SuitRendererImplTest: in terza persona la telecamera segue il beccheggio, e la testa a 60 e a 20 gradi
# sarebbe in due viste diverse (design exoframe pesante §3.2). Non prova nemmeno l'oggetto in mano al mancino in terza
# persona, l'oscillazione del colpo e il cambio d'oggetto con il braccio del pesante, la mappa nella seconda mano e
# altre grandezze dell'interfaccia; la morte, il rientro, la raccolta e un mondo riaperto con un pesante; il nuoto (la
# posa a carponi la vede solo la C, per la mira); un secondo giocatore.
#
# Dura otto o nove minuti a cache calde, quasi tutti delle tre esecuzioni di client_shot.sh (misurati 498 s su
# 1.21.1-neoforge: 244 s la A, 85 s la B, 152 s la C, il resto i controlli; prima degli scatti accovacciati,
# di pugno-spada e di pugno-piccone, 466-507 s sulle quattro varianti: 195-219, 82-99 e 149-168 s).
# La prima esecuzione di una variante dopo un riavvio della macchina, che compila la variante, dura di piu';
# misurate quando le gallerie stavano nella A: 489, 109 e 136 s su 1.21.1-neoforge (764 s, la prima in assoluto, con i
# demoni di Gradle freddi), 277, 118 e 150 s su 1.20.1-forge (576 s), 250, 93 e 128 s su 1.20.1-fabric (497 s) e 246,
# 104 e 134 s su 1.21.1-fabric (514 s). I riquadri, i rapporti e i conti dei pixel del pesante, qui
# e accanto alle soglie, sono misurati su 1.21.1-neoforge.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, tutti valutati anche dopo
# un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se le tre esecuzioni sono uscite con
# 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). Se un'esecuzione fallisce, quelle
# dopo non partono; i controlli sugli scatti girano solo se ci sono tutti e trentatre' gli scatti, ventinove della A e
# quattro della B, e quelli della C solo se percorso/client.log e percorso/server.log ci sono e non sono vuoti. Con
# M4P1_SOLO_CONTROLLI=1 lo script salta le tre esecuzioni e rifa' i controlli sugli scatti e sui log che le cartelle
# hanno gia' (per fissare soglie e riquadri senza riavviare il client): un log-check.txt non vuoto nella cartella, in
# <cartella>/mancino o in <cartella>/percorso fa fallire anche cosi', e anche uno che manca (quell'esecuzione non e'
# arrivata in fondo al controllo dei log), e la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata,
# solo i controlli)". Uscita 2: uso sbagliato, anche una variante che non e' delle quattro, o numpy che manca (lo vuole
# oggi), prima di ogni altra cosa (e anche con M4P1_SOLO_CONTROLLI=1). Le variabili d'ambiente sono quelle di
# client_shot.sh (EXO_ACCEPT_EULA obbligatoria); EXO_SHOT_MAIN_HAND, EXO_SHOT_PLAIN_VIEW, EXO_SHOT_SPAWN_ANIMALS ed
# EXO_SHOT_AIM_LOG le imposta questo script per ogni esecuzione, qualunque valore abbiano nell'ambiente di chi lo
# chiama. Istruzioni in tools/client/README.md.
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
    echo "Uso: EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh <variante> <cartella>" >&2
    exit 2
fi
variant=$1
out=$2
SOLO=${M4P1_SOLO_CONTROLLI:-}
u=${EXO_SHOT_USER:-Exo}

# --- riquadri e soglie ----------------------------------------------------------------------------------------------
# I riquadri si misurano sulla prima variante, 1.21.1-neoforge, e si scrivono qui con il valore misurato accanto (design
# exoframe pesante §8); un riquadro vuoto fa scrivere al suo controllo il riquadro misurato, con KO "da misurare".
# Il pesante piazzato in F, visto da S: il riquadro di "differenza piazzato-pesante vuoto" (misurato 152x224+404+123,
# 20456 pixel).
SIL_RECT=152x224+404+123
# Il telaio di oggi piazzato in F, visto da S, contro il riferimento (oggi): i pixel sbagliati al piu', nello scatto
# intero, e quelli del telaio almeno, perche' un riferimento vuoto non ne avrebbe di sbagliati contro uno scatto senza
# telaio (misurati 0 sbagliati su 12762 sulle quattro varianti).
REF_MAX=20
REF_SUIT_MIN=10000
# Il pesante indossato, dipinto, da dietro: il riquadro di "magenta indossato-pesante", di cui il controllo legge solo
# la riga in cima e quella in fondo (la larghezza segue le braccia, che oscillano: design exoframe pesante §10.3).
# Misurato 203x226+378+234, 21605 pixel: le righe 234 e 459. La cima e'
# l'elmo: con il limite della testa della tuta (design exoframe pesante §3.2) resta a 20 gradi in giu' invece dei 36
# dell'inclinazione, e una testa senza il limite, che scende con lo sguardo, porta la cima alla riga 238, 4 righe sotto,
# oltre ROW_TOL: indossato la rifiuta [calcolo]. Il fondo sono i piedi.
WORN_RECT=203x226+378+234
# Le luci del pesante piazzato in F2, al buio, dall'osservatore: il riquadro di "luci cella-buio" (misurato
# 50x20+455+229, la faccia della cella fra le sue lamelle) allargato di 8 pixel per lato.
CELL_RECT=66x36+447+221
# Le luci di cella-buio: la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su
# 1.21.1-neoforge (588, come di giorno in CELL_RECT; di giorno in tutto lo scatto 666, con i 78 degli anelli).
CELL_MIN=290
# I rapporti fra le altezze, in centesimi: il pesante piazzato e quello di oggi visti da S (misurato 1,59, 224 su 141
# pixel; il pesante disegnato a 2,75 darebbe 1,45 [calcolo]); il pesante e quello di oggi indossati, da dietro con
# l'inclinazione 36 (misurato 0,98, 226 su 231 pixel: la telecamera sta a 6 blocchi dal pesante e a 4 da quello di oggi,
# design exoframe pesante §14.8; il pesante disegnato a 2,75 darebbe 0,87 [calcolo]).
SIL_RATIO_MIN=154
SIL_RATIO_MAX=168
WORN_RATIO_MIN=93
WORN_RATIO_MAX=107
# La riga in fondo del pesante indossato, al piu': i piedi dentro lo scatto, con 2 pixel di margine dal bordo, la riga
# 539 (misurata 459).
WORN_BOTTOM_MAX=537
# Pixel di scarto ammessi fra le righe in fondo dei due telai piazzati, gli stessi piedi (misurate 346 e 344).
SIL_BOTTOM_TOL=4
# Il pilota dalla finestra del pesante nudo, di fronte: il riquadro della differenza finestra finestra-invisibile nelle
# colonne fra i due bracci della tuta, allargato di 4 pixel per lato dentro quelle colonne (misurato 58x65+451+308,
# 2440 pixel, nessuno nelle righe da 340 a 349, coperte dalla traversa bassa della gabbia; le colonne sono da 435 a
# 524: la differenza delle braccia, che oscillano, finisce alla 434 e comincia alla 525, dove i pistoni delle spalle
# passano davanti al busto).
WINDOW_RECT=66x73+447+304
# I pixel del pilota in WINDOW_RECT, almeno: la meta', arrotondata per difetto alla decina, del valore misurato su
# 1.21.1-neoforge (2440).
PILOT_MIN=1220
# Con il torso, i pixel diversi in TORSO_RECT fra il pilota disegnato e quello invisibile, al piu': due scatti identici
# (design exoframe pesante §10.3). TORSO_RECT sono le colonne di WINDOW_RECT, dalla riga 0 al fondo di WINDOW_RECT,
# cioe' 66x377+447+0 (misurati 0 pixel; nello scatto intero, tutti nelle braccia, che oscillano, 4659: il conto cambia
# da un'esecuzione all'altra).
TORSO_MAX=8
# Il pilota del pesante nudo accovacciato, di fronte, dalla finestra: il riquadro di "differenza china-fronte
# china-fronte-invisibile" in TORSO_RECT (misurato 50x47+455+306, 1499 pixel, lo stesso riquadro calcolato in
# design exoframe pesante §14.13). Da dietro la soglia e' TORSO_MAX (misurati 0 pixel).
CROUCH_RECT=50x47+455+306
# Il braccio del gioco senza tuta, base-prima contro base-senza (e lo stesso nel mancino): almeno tanti pixel, la meta'
# arrotondata per difetto alla decina di quelli misurati su 1.21.1-neoforge (18075, nel riquadro 161x149+677+391; nel
# mancino 18075 in 161x149+122+391, come in m3d_shots.sh). Se sono meno, o fuori dal quarto della mano, e' sbagliato lo
# strumento, non la mod.
CONTROL_MIN=9030
# Criterio (c) di design M3 §13: il braccio copre fra il 3 % e il 14 % dello schermo, qui in centesimi di punto.
COVER_MIN=300
COVER_MAX=1400
# Il braccio del gioco, se fosse disegnato insieme a quello della tuta, lascerebbe uguali allo scatto senza tuta i
# pixel della sua sagoma che la tuta non copre: se ne ammette al piu' uno su venti, come in m3d_shots.sh. Quella
# sagoma ha 18075 pixel, 903 ammessi; la tuta con i pezzi (braccio-pesante) ne lascia scoperti 432, il telaio nudo
# (braccio-nudo) 1819 (misurati su 1.21.1-neoforge). Quindi un braccio disegnato dietro la tuta solo-tuta puo' non
# vederlo, e lo ferma di sicuro nudo.
SAME_FACTOR=20
# Mappa a due mani: il magenta di ciascuna meta' dello schermo, almeno: la meta', arrotondata per difetto alla decina,
# della meta' con meno magenta misurata su 1.21.1-neoforge (8469 a sinistra, nel riquadro 257x113+56+427, e 10429 a
# destra, in 262x119+637+421). Un braccio solo ne lascerebbe una a zero.
MAP_MIN_HALF=4230
# Il braccio del pesante in prima persona: il riquadro di "sagoma braccio-pesante tuta-senza destra", misurato su
# 1.21.1-neoforge (23186 pixel, copertura 4,47 %) con la mano aperta (design exoframe pesante §16). La colonna 670, la
# prima fuori dalla barra, e' la punta delle dita, la stessa del telaio nudo (190x166+670+374); i pezzi dell'avambraccio
# cominciano alla 678.
ARM_RECT=231x166+670+374
# Il braccio del mancino e' lo specchio del destro: il magenta fra l'80 % e il 120 % di quello del destro e il riquadro
# specchiato (X' = 960 - X - L) entro 12 pixel per lato da ARM_RECT, come in m3d_shots.sh.
MIRROR_MIN_PCT=80
MIRROR_MAX_PCT=120
MIRROR_TOL=12
# Pixel di scarto ammessi per un lato o una riga di un riquadro misurato.
ROW_TOL=2
# Il bordo dei tappeti della seconda galleria, nelle righe "Move" del client (bordo, vedi il commento di testa): la
# posizione del tp che la comincia, come la scrive il client; la x che almeno una riga in piedi raggiunge; la x che
# nessuna riga passa; la y dell'erba. Il pesante, largo 0,8, si ferma 0,4 prima dei tappeti, che cominciano a x 24:
# 23,6000 (misurato sulle quattro varianti). Un client piu' basso del server, al primo passo sul tappeto, e' gia' a
# 23,6196 (misurato su 1.20.1-fabric): EDGE_MAX sta a meta' fra i due, cosi' la x lo rifiuta anche da sola.
EDGE_START=22.5000,-60.0000,10.5000
EDGE_MIN=23.59
EDGE_MAX=23.61
EDGE_Y=-60.0000
# Le righe "View" del client nella C (visuale, vedi il commento di testa), tutte e in ordine: senza tuta e nel pesante,
# in spettatore, di nuovo in sopravvivenza, nel telaio di oggi, di nuovo senza tuta.
VIEWS="1.0000 1.1000 1.0000 0.9250 1.0000"
# Le righe "Camera" del client nella C (telecamera, vedi il commento di testa), tutte e in ordine: sul giocatore nel
# pesante, sul supporto, di nuovo sul giocatore nel pesante, sul giocatore senza tuta e nel telaio di oggi.
CAMERAS="6.0000 4.0000 6.0000 4.0000"
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# Lo scheletro comune delle sequenze, gli aiuti delle misure e quelli del braccio, che vogliono COVER_MIN, COVER_MAX e
# SAME_FACTOR gia' impostate. Una variante che non e' delle quattro esce con 2 prima di ogni altra cosa, anche in "solo
# controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
# Il controllo oggi vuole numpy: se manca, suit_reference.py lo dice adesso, non dopo le tre esecuzioni.
python3 -I -c 'import numpy' 2>/dev/null || { python3 -I "$here/suit_reference.py"; exit 2; }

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
    # 6. la cella: il pesante lasciato con V in F2, guardato da dietro con l'interfaccia visibile (vedi il commento di
    # testa), di giorno, quando chat e barra delle azioni sono vuote, e nella scatola buia, da cui si esce prima della
    # fine
    "tp $u 0.5 -60 30.5 180 0" "$W heavy scrap" "@attendi 2" "@tieni v 2" "@attendi 1"
    "execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=30.5,distance=..0.2]"
    "$F1" "tp $u 0.5 -60 35.5 180 -15" "@attendi 8" "@scatto cella-giorno"
    "fill -6 -61 24 6 -54 37 minecraft:stone hollow" "@attendi 8" "@scatto cella-buio"
    "fill -6 -60 24 6 -54 37 minecraft:air" "@attendi 2"
    # 7. il pilota, di fronte, con l'interfaccia nascosta: dalla finestra del pesante nudo, in piedi e accovacciato, poi
    # con il torso; e da dietro il pesante nudo accovacciato; ogni volta anche invisibile (design exoframe pesante §3.2,
    # §10.3, §14.13)
    "tp $u 0.5 -60 -20.5 180 15" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 15" "$W heavy bare" "@attendi 3"
    "$F1" "$F5" "$F5" "@attendi 3" "@scatto finestra" "$INV" "@attendi 1" "@scatto finestra-invisibile" "$VIS"
    "@tieni shift 4 china-fronte 3" "$INV" "@attendi 1" "@tieni shift 4 china-fronte-invisibile 3" "$VIS"
    "$W heavy scrap" "@attendi 3" "@scatto torso" "$INV" "@attendi 1" "@scatto torso-invisibile" "$VIS"
    "$W heavy bare" "tp $u 0.5 -60 -20.5 180 30" "@attendi 3" "$F5" "$F5" "@attendi 3"
    "@tieni shift 4 china-retro 3" "$INV" "@attendi 1" "@tieni shift 4 china-retro-invisibile 3" "$VIS"
    "$F5" "$F5" "$F1" "$W off"
    # 8. il braccio in prima persona, con l'interfaccia visibile (il passo 7 l'ha rimostrata): senza tuta, poi il
    # pesante dipinto e il pesante nudo, ogni volta anche da invisibile (design exoframe pesante §6.1, §10.4)
    "tp $u 0.5 -60 0.5 0 15" "@attendi 3" "@scatto base-prima" "$INV" "@attendi 1" "@scatto base-senza" "$VIS"
    "@attendi 1" "$W heavy scrap 0 FF00FF FF00FF" "@attendi 3" "@scatto braccio-pesante" "$INV" "@attendi 1"
    "@scatto tuta-senza" "$VIS" "@attendi 1" "$W heavy bare" "@attendi 3" "@scatto braccio-nudo" "$INV"
    "@attendi 1" "@scatto nudo-senza" "$VIS" "@attendi 1"
    # 9. la mappa a due mani, guardando in basso
    "$W heavy scrap 0 FF00FF FF00FF" "item replace entity $u weapon.mainhand with minecraft:filled_map"
    "tp $u 0.5 -60 0.5 0 50" "@attendi 3" "@scatto mappa" "item replace entity $u weapon.mainhand with minecraft:air"
    "tp $u 0.5 -60 0.5 0 15" "@attendi 1"
    # 10. il pugno, in terza persona con l'interfaccia nascosta (design exoframe pesante §10.4): da dietro e di fronte,
    # poi di tre quarti, con la testa girata di 90 gradi e il corpo indietro di 50: da dietro, di fronte dal lato della
    # spada e di fronte da quello del piccone, li' anche da accovacciato, con il pesante e con il telaio di oggi (design
    # exoframe pesante §14.13, §14.10)
    "item replace entity $u weapon.mainhand with minecraft:iron_sword"
    "item replace entity $u weapon.offhand with minecraft:iron_pickaxe"
    "tp $u 0.5 -60 -20.5 180 35" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 35" "@attendi 3"
    "$F1" "$F5" "@attendi 3" "@scatto pugno-retro"
    "$F5" "tp $u 0.5 -60 -20.5 180 -35" "@attendi 3" "@scatto pugno-fronte"
    "$F5" "$F5" "tp $u 0.5 -60 -20.5 180 35" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 35"
    "tp $u 0.5 -60 -20.5 270 35" "@attendi 3" "@scatto pugno-tre-quarti"
    "$F5" "tp $u 0.5 -60 -20.5 180 0" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 0"
    "tp $u 0.5 -60 -20.5 270 -20" "@attendi 3" "@scatto pugno-spada"
    "tp $u 0.5 -60 -20.5 90 -20" "@attendi 3" "@scatto pugno-piccone" "@tieni shift 4 china-pugno 3"
    "$W scrap" "@attendi 3" "@tieni shift 4 china-oggi 3" "$F5" "$F1"
    "item replace entity $u weapon.mainhand with minecraft:air"
    "item replace entity $u weapon.offhand with minecraft:air" "$W off"
    # 11. fine: in prima persona, con l'interfaccia visibile, all'aperto, per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15" "@attendi 4"
)
shots_a=(vuoto piazzato-pesante piazzato-oggi indossato-pesante indossato-oggi cella-giorno cella-buio finestra
    finestra-invisibile china-fronte china-fronte-invisibile torso torso-invisibile china-retro china-retro-invisibile
    base-prima base-senza braccio-pesante tuta-senza braccio-nudo nudo-senza mappa pugno-retro pugno-fronte
    pugno-tre-quarti pugno-spada pugno-piccone china-pugno china-oggi)
# L'esecuzione B, mancina: il braccio del gioco e quello del pesante dipinto, ogni volta anche da invisibile.
steps_b=(
    "@attendi $FIRST_WAIT" "tp $u 0.5 -60 0.5 0 15" "@scatto base-mancino" "$INV" "@attendi 1" "@scatto base-senza"
    "$VIS" "@attendi 1" "$W heavy scrap 0 FF00FF FF00FF" "@attendi 3" "@scatto braccio-mancino" "$INV" "@attendi 1"
    "@scatto tuta-senza" "$VIS" "$W off" "@attendi 2"
)
shots_b=(base-mancino base-senza braccio-mancino tuta-senza)
# L'esecuzione C, le gallerie, il percorso, la visuale e la telecamera (vedi il commento di testa): nel percorso i piedi
# in 0,5 -60 0,2, la mira con il tp.
# Su 1.20.1-fabric gli scarti della mira tolgono il mezzo, il lontano accovacciato, l'alto, il pulsante e il caso a
# carponi.
fabric120=false
[ "$variant" = 1.20.1-fabric ] && fabric120=true
T="tp $u 0.5 -60.0 0.2" # seguito da imbardata e inclinazione
STAND='summon minecraft:armor_stand 3.5 -60 0.2 {Tags:["exo"]}' # il supporto, e il suo ripristino
FAR_STAND='summon minecraft:armor_stand 0.5 -60 4.5 {Tags:["far"]}' # il secondo, oltre la portata sulle entita'
steps_c=()
# hit_floor <x> <y> <z>: un blocco del pavimento mirato e preso: il clic sinistro lo rompe (la cella vuota, poi
# rimessa), il destro posa un blocco sopra (poi tolto). Prima del destro si aspetta: il server manda il blocco rimesso
# solo al tick dopo, e un clic che il client legge prima di riceverlo non mira nulla e va perso (misurati 3 su 60)
hit_floor() {
    steps_c+=("@click sinistro" "@attendi 1" "execute if block $1 $2 $3 minecraft:air"
        "setblock $1 $2 $3 minecraft:slime_block" "@attendi 1" "@click destro" "@attendi 1"
        "execute if block $1 $(($2 + 1)) $3 minecraft:slime_block" "setblock $1 $(($2 + 1)) $3 minecraft:air")
}
# miss_floor <x> <y> <z>: un blocco del pavimento non mirato: i due clic non cambiano nulla
miss_floor() {
    steps_c+=("@click sinistro" "@attendi 1" "execute if block $1 $2 $3 minecraft:slime_block" "@click destro"
        "@attendi 1" "execute if block $1 $(($2 + 1)) $3 minecraft:air")
}
# 1. preparazione: niente piu' animali nati da soli, via quelli nati prima (con il marcatore, che non lascia "kill"
# senza bersagli), sopravvivenza, i bersagli del percorso, lo slime in mano, il pesante
steps_c+=("@attendi $FIRST_WAIT" "gamerule doMobSpawning false" "summon minecraft:marker 0.5 -59 0.5"
    "kill @e[type=!minecraft:player]" "gamemode survival $u"
    "setblock 0 -61 -3 minecraft:slime_block" "setblock 1 -61 -4 minecraft:slime_block"
    "setblock 4 -61 -3 minecraft:slime_block" "setblock 2 -52 0 minecraft:slime_block"
    "setblock 0 -52 -2 minecraft:stone" "setblock 0 -52 -1 minecraft:oak_button[face=wall,facing=south]"
    'summon minecraft:rabbit -1.2 -60 0.2 {NoAI:1b,Tags:["exo"]}' "$STAND" "$FAR_STAND"
    "item replace entity $u weapon.mainhand with minecraft:slime_block 64" "$W heavy scrap" "@attendi 2")
# 2. gallerie (design exoframe pesante §6.2, §10.2): in piedi sotto 5 passa; sopra i tappeti, in piedi, fermo al bordo,
# dove bordo legge le righe "Move" del client; accovacciato passa
steps_c+=("fill 24 -55 -3 28 -55 3 minecraft:glass" "fill 24 -55 7 28 -55 13 minecraft:glass"
    "fill 24 -60 7 28 -60 13 minecraft:white_carpet"
    "tp $u 22.5 -60 0.5 -90 0" "@attendi 1" "@tieni w 5"
    "execute if entity @a[name=$u,x=29.5,y=-61,z=-2,dx=20,dy=3,dz=4]"
    "tp $u 22.5 -60 10.5 -90 0" "@attendi 1" "@tieni w 3"
    "execute unless entity @a[name=$u,x=24.05,y=-61,z=6,dx=20,dy=3,dz=8]"
    "@tieni shift+w 12" "execute if entity @a[name=$u,x=29.5,y=-61,z=8,dx=20,dy=3,dz=4]")
# 3. in piedi
steps_c+=("$T -180.0 63.4092")
hit_floor 0 -61 -3
# la barca, che rifa' un raggio suo (design exoframe pesante §14.15), piu' in la' sullo stesso blocco: posata, poi tolta
steps_c+=("item replace entity $u weapon.mainhand with minecraft:oak_boat" "$T -180.0 56.5" "@click destro"
    "@attendi 1" "execute if entity @e[type=minecraft:boat]" "kill @e[type=minecraft:boat]"
    "item replace entity $u weapon.mainhand with minecraft:slime_block 64")
steps_c+=("$T -170.6816 53.6944")
if [ "$fabric120" = true ]; then miss_floor 1 -61 -4; else hit_floor 1 -61 -4; fi
steps_c+=("$T -122.2818 46.8557" "@click sinistro" "@attendi 1" "execute if block 4 -61 -3 minecraft:slime_block")
steps_c+=("$T -90.0 -66.6553" "@click destro" "@attendi 1")
if [ "$fabric120" = true ]; then
    steps_c+=("execute if block 2 -53 0 minecraft:air")
else
    steps_c+=("execute if block 2 -53 0 minecraft:slime_block" "setblock 2 -53 0 minecraft:air")
fi
# il pulsante di legno torna su da solo dopo 30 tick: nessun ripristino
steps_c+=("$T -180.0 -74.2575" "@click destro" "@attendi 0.5")
if [ "$fabric120" = true ]; then
    steps_c+=("execute if block 0 -52 -1 minecraft:oak_button[powered=false]")
else
    steps_c+=("execute if block 0 -52 -1 minecraft:oak_button[powered=true]" "@attendi 2"
        "execute if block 0 -52 -1 minecraft:oak_button[powered=false]")
fi
# il coniglio, a 4,241 dagli occhi, dentro la portata sulle entita' di 4,5: colpito, e la salute rimessa a 3
steps_c+=("$T 90.0 68.8509" "@click sinistro" "@attendi 1"
    "execute if entity @e[type=minecraft:rabbit,tag=exo,nbt={Health:2.0f}]"
    "data merge entity @e[type=minecraft:rabbit,tag=exo,limit=1] {Health:3.0f}")
steps_c+=("$T -90.0 42.3876" "@click sinistro" "@click sinistro" "@attendi 1"
    "execute unless entity @e[type=minecraft:armor_stand,tag=exo]" "$STAND")
# il secondo supporto, che comincia a 4,749 dagli occhi, oltre la portata sulle entita': due colpi e resta intero
steps_c+=("$T 0.0 31.7887" "@click sinistro" "@click sinistro" "@attendi 1"
    "execute if entity @e[type=minecraft:armor_stand,tag=far]")
# 4. accovacciato: le due lastre sopra la testa, e il pesante alto 4,125 (piu' di 4,05, meno di 4,2)
steps_c+=("setblock 0 -56 0 minecraft:stone_slab[type=top]" "setblock 0 -56 -1 minecraft:stone_slab[type=top]"
    "@attendi 1" "execute unless entity @a[name=$u,x=0,y=-55.8,z=-1,dx=1,dy=0,dz=1]"
    "execute if entity @a[name=$u,x=0,y=-55.95,z=-1,dx=1,dy=0,dz=1]")
steps_c+=("$T -180.0 57.4413")
hit_floor 0 -61 -3
steps_c+=("$T -170.6816 46.8566")
if [ "$fabric120" = true ]; then miss_floor 1 -61 -4; else hit_floor 1 -61 -4; fi
steps_c+=("$T -122.2818 39.9108")
if [ "$fabric120" = true ]; then miss_floor 4 -61 -3; else hit_floor 4 -61 -3; fi
steps_c+=("$T 90.0 62.9203" "@click sinistro" "@attendi 1"
    "execute if entity @e[type=minecraft:rabbit,tag=exo,nbt={Health:2.0f}]")
steps_c+=("$T -90.0 29.3676" "@click sinistro" "@click sinistro" "@attendi 1"
    "execute unless entity @e[type=minecraft:armor_stand,tag=exo]" "$STAND"
    "setblock 0 -56 0 minecraft:air" "setblock 0 -56 -1 minecraft:air")
# 5. a carponi: prima il tp che porta sotto la pietra, guardando in basso, e il pesante alto 1,65 (piu' di 1,6, meno di
# 1,7); poi, gia' a carponi, il tp che mira (vedi il commento di testa)
steps_c+=("setblock 60 -58 0 minecraft:stone" "setblock 64 -55 2 minecraft:slime_block"
    "tp $u 60.5 -60.0 0.5 -66.5668 60" "@attendi 3"
    "execute unless entity @a[name=$u,x=60,y=-58.3,z=0,dx=0,dy=0,dz=0]"
    "execute if entity @a[name=$u,x=60,y=-58.4,z=0,dx=0,dy=0,dz=0]"
    "tp $u 60.5 -60.0 0.5 -66.5668 -45.3897" "@click sinistro" "@attendi 1")
if [ "$fabric120" = true ]; then
    steps_c+=("execute if block 64 -55 2 minecraft:slime_block")
else
    steps_c+=("execute if block 64 -55 2 minecraft:air")
fi
# 6. visuale e telecamera (design exoframe pesante §6.2, §12.7, §14.8): il pesante a 0 RE, all'aperto, in terza persona;
# in spettatore sul supporto; di nuovo sul giocatore; senza tuta, il telaio di oggi, senza tuta; poi la prima persona
steps_c+=("execute as $u run exoframe debug energy 0" "@attendi 2" "tp $u 40.5 -60 -20.5 0 15" "$F5" "@attendi 2"
    'summon minecraft:armor_stand 40.5 -60 -12.5 {Tags:["visto"]}' "@attendi 1" "gamemode spectator $u"
    "spectate @e[type=minecraft:armor_stand,tag=visto,limit=1] $u" "@attendi 2" "gamemode survival $u"
    "tp $u 40.5 -60 -20.5 0 15" "@attendi 2" "$W off" "@attendi 2" "$W scrap" "@attendi 2" "$W off" "@attendi 2"
    "$F5" "$F5")
# 7. fine: in prima persona, con l'interfaccia visibile, all'aperto, in creativa, per i tre scatti di client_shot.sh
steps_c+=("gamemode creative $u" "tp $u 0.5 -60 -5.5 0 15" "@attendi 4")
# Le righe "Aim" attese dal controllo mira: nome|posa|imbardata|inclinazione|colpo su 1.20.1-fabric|colpo altrove.
AIM_TARGETS=(
    "vicino|STANDING|-180.0|63.4092|BLOCK 0,-61,-3|BLOCK 0,-61,-3"
    "barca|STANDING|-180.0|56.5|BLOCK 0,-61,-3|BLOCK 0,-61,-3"
    "mezzo|STANDING|-170.6816|53.6944|MISS|BLOCK 1,-61,-4"
    "lontano|STANDING|-122.2818|46.8557|MISS|MISS"
    "alto|STANDING|-90.0|-66.6553|MISS|BLOCK 2,-52,0"
    "pulsante|STANDING|-180.0|-74.2575|MISS|BLOCK 0,-52,-1"
    "coniglio|STANDING|90.0|68.8509|ENTITY minecraft:rabbit|ENTITY minecraft:rabbit"
    "supporto|STANDING|-90.0|42.3876|ENTITY minecraft:armor_stand|ENTITY minecraft:armor_stand"
    "oltre|STANDING|0.0|31.7887|MISS|MISS"
    "vicino|CROUCHING|-180.0|57.4413|BLOCK 0,-61,-3|BLOCK 0,-61,-3"
    "mezzo|CROUCHING|-170.6816|46.8566|MISS|BLOCK 1,-61,-4"
    "lontano|CROUCHING|-122.2818|39.9108|MISS|BLOCK 4,-61,-3"
    "coniglio|CROUCHING|90.0|62.9203|ENTITY minecraft:rabbit|ENTITY minecraft:rabbit"
    "supporto|CROUCHING|-90.0|29.3676|ENTITY minecraft:armor_stand|ENTITY minecraft:armor_stand"
    "carponi|SWIMMING|-66.5668|-45.3897|MISS|BLOCK 64,-55,2"
)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4p1"
    fresh "$out" "${shots_a[@]}"
    fresh "$out/mancino" "${shots_b[@]}"
    fresh "$out/percorso"
    # via anche i log del percorso di un'altra volta: li leggono i controlli della C
    rm -f "$out/percorso/client.log" "$out/percorso/server.log"
    EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=true EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false \
        run_shots A "$out" "${steps_a[@]}" \
        && EXO_SHOT_MAIN_HAND=left EXO_SHOT_PLAIN_VIEW=true EXO_SHOT_SPAWN_ANIMALS=false EXO_SHOT_AIM_LOG=false \
            run_shots B "$out/mancino" "${steps_b[@]}" \
        && EXO_SHOT_MAIN_HAND=right EXO_SHOT_PLAIN_VIEW=false EXO_SHOT_SPAWN_ANIMALS=true EXO_SHOT_AIM_LOG=true \
            run_shots C "$out/percorso" "${steps_c[@]}"
else
    logs_read A "$out"
    logs_read B "$out/mancino"
    logs_read C "$out/percorso"
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
# ratio <a> <b>: a / b con due decimali, "-" se b non e' positivo.
ratio() { awk -v a="$1" -v b="$2" 'BEGIN { if (b > 0) printf "%.2f", a / b; else printf "-" }'; }
# between <a> <b> <min> <max>: a / b fra min e max centesimi, estremi compresi (b positivo).
between() { [ "$2" -gt 0 ] && [ $(($1 * 100)) -ge $(($3 * $2)) ] && [ $(($1 * 100)) -le $(($4 * $2)) ]; }
# Gli scatti dell'esecuzione B.
mancino="$out/mancino"

checks() {
    local heavy today dark day hl ha hx hy tl ta tx ty rest rect got want measured pilot torso_rect same whole n
    local good m1 m2 m3 ref pct left ll la lx ly mx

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

    # oggi: il telaio di oggi del passo 4, con i sei pezzi Rottame nuovi e la cella carica, contro lo stesso disegnato
    # dai suoi file
    today=$(python3 -I "$here/suit_reference.py" compare "$out/piazzato-oggi.png" "$out/vuoto.png" \
        --camera 0.5,-60,-8.5,0,0 --suit standard:0.5,-60,0.5:180:armed:0:on 2>/dev/null || echo "misura-non-riuscita")
    n=$(val "$today" sbagliati)
    good=1
    [ "$(val "$today" pixel)" -ge "$REF_SUIT_MIN" ] && [ "$n" -ge 0 ] && [ "$n" -le "$REF_MAX" ] && good=0
    verdict oggi "$good" "piazzato-oggi contro il riferimento $today" \
        "almeno $REF_SUIT_MIN pixel della tuta, al piu' $REF_MAX sbagliati"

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

    # cella: le luci del pesante piazzato, al buio come di giorno, nel loro riquadro; di giorno si contano solo li'
    # dentro (con CELL_RECT ancora vuoto, in tutto lo scatto)
    dark=$(take_measure luci "$out/cella-buio.png")
    day=$(take_measure luci "$out/cella-giorno.png" ${CELL_RECT:+"$CELL_RECT"})
    box "$dark"
    rest=1
    [ "$(val "$dark" luci)" -ge "$CELL_MIN" ] && close "$(val "$dark" luci)" "$(val "$day" luci)" && rest=0
    rect=1
    [ -n "$CELL_RECT" ] && inside "$CELL_RECT" && rect=0
    got="cella-buio $dark; cella-giorno${CELL_RECT:+ in CELL_RECT} $day"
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

    # accovacciato: il pilota del pesante nudo con Maiusc tenuto, in TORSO_RECT come per torso: da dietro non si vede,
    # di fronte si vede dalla finestra, nel suo riquadro
    same=$(take_measure differenza "$out/china-retro.png" "$out/china-retro-invisibile.png" \
        ${torso_rect:+"$torso_rect"})
    pilot=$(take_measure differenza "$out/china-fronte.png" "$out/china-fronte-invisibile.png" \
        ${torso_rect:+"$torso_rect"})
    box "$pilot"
    rest=1
    n=$(val "$same" pixel)
    [ "$n" -ge 0 ] && [ "$n" -le "$TORSO_MAX" ] && rest=0
    rect=1
    if [ -n "$CROUCH_RECT" ]; then
        rect_of "$CROUCH_RECT"
        [ "$BL" -gt 0 ] && near "$ROW_TOL" $((BX - RX)) $((BY - RY)) $((BX + BL - RX - RL)) $((BY + BA - RY - RA)) \
            && rect=0
    fi
    got="china-retro $same; china-fronte $pilot"
    want="in TORSO_RECT ${torso_rect:-(da WINDOW_RECT, vuoto)}: da dietro al piu' $TORSO_MAX pixel diversi; di fronte"
    want+=" ogni lato del riquadro entro $ROW_TOL pixel da CROUCH_RECT ${CROUCH_RECT:-(vuoto)}"
    judge accovacciato "$rest" "$rect" "$CROUCH_RECT" "$got" "$want" "${BL}x${BA}+${BX}+${BY}"

    # controllo: il braccio del gioco senza tuta; se fallisce e' sbagliato lo strumento, non la mod
    m1=$(take_measure sagoma "$out/base-prima.png" "$out/base-senza.png")
    good=1
    [ "$(val "$m1" pixel)" -ge "$CONTROL_MIN" ] && [ "$(val "$m1" mirino)" -eq 0 ] \
        && [ "$(val "$m1" barra)" -eq 0 ] && [ "$(val "$m1" hud)" -eq 0 ] && lower_right "$m1" && good=0
    want="pixel >= $CONTROL_MIN, mirino=0 barra=0 hud=0, $RIGHT: se non e' cosi' e' sbagliato lo strumento"
    verdict controllo "$good" "$m1" "$want o lo scatto senza braccio, non la mod"

    # criteri: il braccio del pesante nei criteri (b) e (c), nel quarto in basso a destra e nel suo riquadro
    heavy=$(take_measure sagoma "$out/braccio-pesante.png" "$out/tuta-senza.png" destra)
    box "$heavy"
    hl=$BL ha=$BA hx=$BX hy=$BY
    rest=1
    criteria_bc "$heavy" && lower_right "$heavy" && rest=0
    rect=1
    if [ -n "$ARM_RECT" ]; then
        rect_of "$ARM_RECT"
        [ "$hl" -gt 0 ] && near "$ROW_TOL" $((hx - RX)) $((hy - RY)) $((hx + hl - RX - RL)) $((hy + ha - RY - RA)) \
            && rect=0
    fi
    want="$CRITERIA, $RIGHT; ogni lato del riquadro entro $ROW_TOL pixel da ARM_RECT ${ARM_RECT:-(vuoto)}"
    judge criteri "$rest" "$rect" "$ARM_RECT" "$heavy" "$want" "${hl}x${ha}+${hx}+${hy}"

    # nudo: il braccio del telaio nudo, senza pezzi, nei criteri, senza il braccio del gioco
    m1=$(take_measure magenta "$out/braccio-nudo.png")
    m2=$(take_measure sagoma "$out/braccio-nudo.png" "$out/nudo-senza.png" destra)
    m3=$(take_measure uguali "$out/base-prima.png" "$out/braccio-nudo.png" "$out/base-senza.png")
    good=1
    [ "$(val "$m1" magenta)" -eq 0 ] && criteria_bc "$m2" && lower_right "$m2" && not_base_arm "$m3" && good=0
    verdict nudo "$good" "$m1; $m2; $m3" "magenta=0; $CRITERIA, $RIGHT; $SAME"

    # solo-tuta: il braccio del gioco non si disegna insieme a quello del pesante
    m1=$(take_measure uguali "$out/base-prima.png" "$out/braccio-pesante.png" "$out/base-senza.png")
    good=1
    not_base_arm "$m1" && good=0
    verdict solo-tuta "$good" "$m1" "$SAME: il braccio del gioco non si disegna insieme a quello della tuta"

    # mappa: le due braccia del pesante, una per meta' dello schermo
    m1=$(take_measure magenta "$out/mappa.png" 480x540+0+0)
    m2=$(take_measure magenta "$out/mappa.png" 480x540+480+0)
    good=1
    [ "$(val "$m1" magenta)" -ge "$MAP_MIN_HALF" ] && [ "$(val "$m2" magenta)" -ge "$MAP_MIN_HALF" ] && good=0
    verdict mappa "$good" "sinistra $m1; destra $m2" "magenta >= $MAP_MIN_HALF in ciascuna meta': le due braccia"

    # mancino-controllo: il braccio del gioco del mancino, a sinistra; se fallisce e' sbagliato lo strumento
    m1=$(take_measure sagoma "$mancino/base-mancino.png" "$mancino/base-senza.png" sinistra)
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$CONTROL_MIN" ] && [ $((BX + BL)) -le 480 ] && good=0
    want="pixel >= $CONTROL_MIN e riquadro nella meta' sinistra (X + L <= 480): se non e' cosi' l'opzione"
    want+=" mainHand non ha avuto effetto, un problema dello strumento e non della mod"
    verdict mancino-controllo "$good" "$m1" "$want"

    # mancino: il braccio sinistro del pesante, nei criteri, specchio del destro per magenta e riquadro
    left=$(take_measure sagoma "$mancino/braccio-mancino.png" "$mancino/tuta-senza.png" sinistra)
    m1=$(take_measure magenta "$mancino/braccio-mancino.png")
    m2=$(take_measure magenta "$out/braccio-pesante.png")
    ref=$(val "$m2" magenta)
    pct=-1
    [ "$ref" -gt 0 ] && pct=$(($(val "$m1" magenta) * 100 / ref))
    box "$left"
    ll=$BL la=$BA lx=$BX ly=$BY
    mx=$((960 - lx - ll)) # il bordo sinistro del riquadro del mancino, specchiato
    rest=1
    criteria_bc "$left" && lower_left "$left" && [ "$pct" -ge "$MIRROR_MIN_PCT" ] && [ "$pct" -le "$MIRROR_MAX_PCT" ] \
        && rest=0
    rect=1
    if [ -n "$ARM_RECT" ]; then
        rect_of "$ARM_RECT"
        [ "$ll" -gt 0 ] && near "$MIRROR_TOL" $((mx - RX)) $((ly - RY)) $((mx + ll - RX - RL)) \
            $((ly + la - RY - RA)) && rect=0
    fi
    got="$left; $m1, il $pct % del destro ($m2); riquadro specchiato ${ll}x${la}+${mx}+${ly}"
    want="$CRITERIA, $LEFT; magenta fra il $MIRROR_MIN_PCT % e il $MIRROR_MAX_PCT % di quello del destro; ogni lato"
    want+=" del riquadro specchiato entro $MIRROR_TOL pixel da ARM_RECT ${ARM_RECT:-(vuoto)}"
    judge mancino "$rest" "$rect" "$ARM_RECT" "$got" "$want" "specchiato ${ll}x${la}+${mx}+${ly}"
}

# I log dell'esecuzione C.
percorso="$out/percorso"
# I controlli dell'esecuzione C (vedi il commento di testa): mira sulle righe "Aim" di client.log, mosso su server.log,
# bordo sulle righe "Move", visuale sulle righe "View" e telecamera sulle righe "Camera" di client.log.
course_checks() {
    local entry name pose yaw pitch want_f want_o want rot line hit good got=() wrong=() moved edge views cameras
    # mira: per ogni bersaglio la prima riga con la sua posa e la rotazione del suo tp, scritta a quattro decimali con
    # il punto, come la scrive il client
    for entry in "${AIM_TARGETS[@]}"; do
        IFS='|' read -r name pose yaw pitch want_f want_o <<<"$entry"
        want=$want_o
        [ "$fabric120" = true ] && want=$want_f
        rot=$(LC_ALL=C awk -v y="$yaw" -v p="$pitch" 'BEGIN { printf "%.4f,%.4f", y, p }')
        line=$(grep -m 1 -F "Aim pose=$pose rot=$rot hit=" "$percorso/client.log")
        hit="nessuna riga"
        [ -n "$line" ] && hit=${line##*" hit="}
        got+=("$name $pose $hit")
        [ "$hit" = "$want" ] || wrong+=("$name $pose $want, non $hit")
    done
    good=1
    [ "${#wrong[@]}" -eq 0 ] && good=0
    verdict mira "$good" "$(printf '%s; ' "${got[@]}" | sed 's/; $//')" "$(printf '%s; ' "${wrong[@]}" | sed 's/; $//')"
    # mosso: una guardia su uno scarto grosso fra client e server, non sulla grandezza (vedi il commento di testa)
    moved=$(grep -c 'moved wrongly' "$percorso/server.log")
    good=1
    [ "$moved" -eq 0 ] && good=0
    verdict mosso "$good" "righe \"moved wrongly\" in percorso/server.log $moved" "0"
    # bordo: le righe "Move" dal tp che comincia la seconda galleria alla prima accovacciata, estremi compresi; awk
    # scrive le misure ed esce con 0 se il controllo vale
    edge=$(LC_ALL=C awk -v start="$EDGE_START" -v min="$EDGE_MIN" -v max="$EDGE_MAX" -v flat="$EDGE_Y" '
        !match($0, /Move pose=[A-Z_]+ pos=[-0-9.]+,[-0-9.]+,[-0-9.]+/) { next }
        {
            split(substr($0, RSTART, RLENGTH), f, /[ =,]/) # Move, pose, <posa>, pos, <x>, <y>, <z>
            pose = f[3]; x = f[5]; y = f[6]
            if (!lines && x "," y "," f[7] != start) next
            if (!lines++ || x + 0 > top + 0) top = x
            if (!(y in seen)) { seen[y] = 1; ys = ys (ys == "" ? "" : " e ") y }
            if (pose == "STANDING" && x + 0 >= min + 0) pushed = 1
            if (x + 0 > max + 0 || y != flat "") bad = 1
            if (pose == "CROUCHING") { ended = 1; exit }
        }
        END {
            if (!lines) print "nessuna riga Move con pos=" start
            else print lines " righe Move da pos=" start " a " (ended ? "CROUCHING" : "fine log, nessuna CROUCHING") \
                ", x al massimo " top ", y " ys
            exit !(ended && pushed && !bad)
        }' "$percorso/client.log")
    good=$?
    want="righe Move da pos=$EDGE_START a CROUCHING; una STANDING con x >= $EDGE_MIN, nessuna con x oltre $EDGE_MAX o y"
    verdict bordo "$good" "$edge" "$want diversa da $EDGE_Y"
    # visuale: i valori di tutte le righe "View", in ordine, qualunque cosa ci sia dopo "fov="
    views=$(sed -n 's/.*View fov=//p' "$percorso/client.log" | paste -sd ' ')
    good=1
    [ "$views" = "$VIEWS" ] && good=0
    verdict visuale "$good" "righe View fov= in percorso/client.log ${views:-nessuna}" "$VIEWS"
    # telecamera: i valori di tutte le righe "Camera", in ordine, come per visuale
    cameras=$(sed -n 's/.*Camera dist=//p' "$percorso/client.log" | paste -sd ' ')
    good=1
    [ "$cameras" = "$CAMERAS" ] && good=0
    verdict telecamera "$good" "righe Camera dist= in percorso/client.log ${cameras:-nessuna}" "$CAMERAS"
}

want_shots "$out" "" "${shots_a[@]}"
want_shots "$out/mancino" mancino/ "${shots_b[@]}"
# Diciannove: i quattordici di checks e i cinque di course_checks, sui log della C.
run_checks checks 19
if [ -s "$percorso/client.log" ] && [ -s "$percorso/server.log" ]; then
    course_checks
elif [ "${#problems[@]}" -eq 0 ]; then
    problems+=("mancano o sono vuoti i log dell'esecuzione C: $percorso/client.log e server.log")
fi
finish "$out"
