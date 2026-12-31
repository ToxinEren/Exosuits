#!/usr/bin/env bash
# La sequenza della parte 4b ("riparare" e "verniciare") nel client vero (design M4 §19.5 e §21.9): un'esecuzione di
# client_shot.sh con i passi qui sotto, e poi i controlli che lo script fa da se' sugli scatti con arm_measure.sh. Prova
# la riparazione alla stazione in sopravvivenza, con "Repair" pagato dalla seconda mano e "Max: N" pagato dalla barra, e
# il kit di riparazione da campo su un telaio piazzato e dentro la tuta, e fra i due, in creativa, la stazione con la
# cella scelta, che non ha nulla da dipingere; poi, in sopravvivenza, la vernice, con il colore in prova prima del clic
# e le tinte che il clic paga, e i preset di colori: quello che si salva e si applica, e il file che il server legge
# quando il mondo nasce e riscrive quando si salva.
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
#   2. ricette      un lingotto di rame, uno di ferro e una tinta lime nell'inventario sbloccano le ricette: il rame
#                   quella del kit, come le altre della mod ("recipe take" riesce solo se il giocatore la conosce), il
#                   ferro e la tinta quelle del gioco base, cosi' i lingotti e le tinte dei passi dopo non ne sbloccano
#                   altre; poi i tre oggetti si tolgono (il ferro sarebbe materiale per la stazione, e la tinta
#                   accenderebbe la sua casella nella tavolozza) e "@attendi 12", perche' l'avviso delle ricette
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
#                   con il lingotto di ferro e "1"; "Repair" acceso e "Max: 1"; i pezzi del pannello del telaio con il
#                   bordo scuro dei pezzi rotti e la tuta scura nell'anteprima; il lingotto nel posto della seconda
#                   mano, sotto la schermata, e in prima persona, nella mano sinistra, a sinistra della schermata. Sotto
#                   la riparazione "Primary" premuto, le sedici tinte sotto il velo, perche' il giocatore non ne ha, e
#                   il colore del livello acceso, perche' e' gratis; delle righe dei preset la 1 e la 2 "empty" e la 3
#                   con sei caselle blu e sei ciano, il preset del file con cui il mondo nasce (qui sotto,
#                   PRESET_START); "apply" spento e "save" acceso in tutte e tre
#   6. ripara       clic su "Repair" (punto 412,160): il server ripara l'elmo di un'unita', da 0 a 45, e prende il
#                   lingotto dalla seconda mano ("execute unless data" la vuole vuota); il puntatore nel punto neutro;
#                   scatto riparato, da guardare: "Damaged" in giallo, "45 / 180", la barra gialla a un quarto e il
#                   bordo giallo dell'elmo; il riquadro spento, con il lingotto sotto il velo e senza numero (il conto
#                   e' 0), e "Repair" e "Max: 0" spenti; la seconda mano vuota anche sul client, con la schermata
#                   aperta: il posto sotto la schermata non c'e' piu' e la mano sinistra non ha il lingotto. Il
#                   menu della stazione non ha la seconda mano, e il server, che a ogni tick manda al client solo il
#                   menu aperto, dopo un pagamento dalla seconda mano manda al client quel posto, con il pacchetto di
#                   un posto dell'inventario, che il client applica con qualunque menu aperto (design M4 §19.4, scelta
#                   9)
#   7. tutto        tre lingotti di ferro nel primo posto della barra ("execute if data" li vuole li'); 3 s dopo,
#                   quando il nome del ferro sopra la barra degli oggetti e' sparito, clic su "Max: 3" (punto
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
#   9 bis. cella    ancora in creativa, dove una tinta non manca mai: a mano vuota, come al passo 5, un clic destro apre
#                   la stazione, sull'elmo, e uno sul posto della cella (punto 222,260) la sceglie; il puntatore nel
#                   punto neutro; scatto cella-scelta, da guardare: il bordo bianco sulla cella, "Cell", "10000 / 10000
#                   RE" e la barra rossa piena; il riquadro del materiale vuoto, "Repair", "Max: 0", "Primary" e
#                   "Secondary" spenti; il velo sulle sedici tinte e, alla loro destra, sulle due meta' del colore del
#                   livello, perche' con la cella non c'e' nulla da dipingere (design M4 §21.4, punto 4, e §21.11).
#                   Escape chiude la schermata, e con lei si perde la scelta: al passo 11 la stazione si apre di nuovo
#                   sull'elmo, con "Primary"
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
#  11. pezzi        ancora in sopravvivenza, come fino alla fine: via la tuta (/exoframe debug wear off) e cio' che e'
#      interi       nella seconda mano, e 19 lingotti di ferro nel secondo posto della barra, che non e' quello in mano.
#                   Un clic destro riapre la stazione, uno su "All" (punto 276,260) sceglie i sei pezzi e uno su
#                   "Max: 19" (punto 519,160) li ripara tutti: tre unita' al torso, da 45, e quattro a ognuno dei
#                   quattro pezzi ancora rotti; il server le prende tutte ("execute unless data" vuole vuoto il posto)
#  12. tinte        sei tinte lime, una per pezzo, nel quarto posto della barra; il puntatore nel punto neutro; scatto
#                   tinta-prima, da guardare: "All pieces" e i sei pezzi con il bordo della scelta, la tuta con i colori
#                   del livello, e nella tavolozza la sola lime accesa
#  13. in prova     il puntatore sulla lime (punto 478,224), senza cliccare; scatto tinta-prova, da guardare: l'anello
#                   attorno alla lime, il primario dei sei pezzi in lime, e nella riga dei costi "Lime Dye" e "Cost: 6,
#                   you have 6". Il server conta ancora sei tinte: chi prova non paga
#  14. via, e       il puntatore nel punto neutro: scatto tinta-via, uguale a tinta-prima. Poi un clic su "Secondary"
#      secondario   (punto 516,196) e il puntatore di nuovo sulla lime: scatto prova-secondario, da guardare: in lime le
#                   sole parti del secondario, nessuna sulle gambe, e "Cost: 4, you have 6"; un clic su "Primary" (punto
#                   388,196) torna al primario
#  15. dipinge      un clic sulla lime: il server dipinge i sei pezzi e prende le sei tinte ("execute unless data" vuole
#                   vuoto il posto); scatto dipinto, da guardare: la tuta in lime, la riga dei costi vuota, perche' un
#                   clic riuscito non ha una risposta (design M4 §21.3, punto 7), e la lime accesa anche senza tinte,
#                   perche' le regioni scelte ce l'hanno gia' (design M4 §21.4, punto 2)
#  16. salva        un clic su "save" del preset 1 (punto 748,354), che e' gratis; scatto preset-salvato, da guardare:
#                   nella prima riga dei preset sei caselle lime e sei scure al posto di "empty"
#  17. livello,     un clic sul colore del livello (punto 564,236), senza tinte; scatto colore-livello, da guardare: la
#      e tinte      tuta con i colori di prima e la lime sotto il velo. Poi il puntatore su "apply" del preset 3 (punto
#      che mancano  704,426), che ne vuole sei blu e quattro ciano; scatto tinte-mancanti, da guardare: la tuta in blu e
#                   ciano, il suggerimento "Apply preset 3" con "4 × Cyan Dye" e "6 × Blue Dye" in rosso, e sotto, non
#                   coperta, la riga dei costi con "Preset 3" e, in rosso, "Dyes: 10, you lack 10". Una farina d'ossa
#                   nel secondo posto della barra, un clic (punto 232,470) che la prende sul cursore ("execute unless
#                   data" vuole vuoto il posto) e il puntatore di nuovo su "apply"; scatto tinte-mancanti-cursore, da
#                   guardare: la farina d'ossa al posto del suggerimento, e la stessa riga dei costi. Poi "clear" la
#                   toglie dal cursore
#  18. preset in    altre sei tinte lime, e il puntatore su "apply" del preset 1 (punto 704,354), senza cliccare; scatto
#      prova        preset-prova, da guardare: la tuta in lime, il suggerimento "Apply preset 1" e "6 × Lime Dye" a
#                   destra del puntatore, fuori dall'anteprima, e nella riga dei costi "Preset 1" e "Dyes: 6". Il server
#                   conta ancora sei tinte
#  19. applica      il clic: il server prende le sei tinte; scatto preset-applicato, uguale a preset-salvato
#  20. nel mondo    Escape chiude la schermata, e il giocatore va in 0,5 -60 7,5, rivolto a nord: il telaio, che guarda
#                   a sud come chi ne e' uscito al passo 4, si vede da davanti; scatto dipinto-nel-mondo, da guardare:
#                   le piastre in lime
#  21. addosso      dal posto del passo 9, a mano vuota, un clic destro fa entrare il giocatore nel telaio ("execute
#                   unless entity" non lo trova piu')
#  22. fine         tp in 0,5 -60 -5,5, con la tuta dipinta addosso, per i tre scatti di client_shot.sh, back, front e
#                   quarter, da guardare anche loro: le piastre in lime sulla tuta indossata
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
#                   "Max: 3" paga le unita' che servono e porta il pezzo al massimo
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
# Quattordici sono della vernice e dei preset (design M4 §21.9). La tuta dell'anteprima si guarda nel suo ritaglio
# (CLIP_RECT), e due scatti della stessa tuta li' sono uguali al pixel:
#   tavolozza       nella casella della lime (LIME_RECT) almeno PALETTE_MIN pixel del suo colore in tinta-prima, con sei
#                   tinte per sei pezzi, e nessuno in colore-livello, senza tinte: sotto il velo
#   velo-livello    fra cella-scelta e tutto, lo stesso telaio con l'elmo scelto, almeno VEIL_MIN pixel diversi in
#                   ognuna delle due finestre del colore del livello (TIER_PRIMARY_RECT e TIER_SECONDARY_RECT): senza
#                   nulla da dipingere ha il velo anche lui, perche' il clic non fa nulla (design M4 §21.11). E nel
#                   resto della vaschetta (TRAY_RECT) nessuno: la cornice resta com'era, e le sedici tinte hanno il
#                   velo in creativa come in tutto, dove le tinte mancano. Senza questo passerebbe anche uno scatto
#                   senza la schermata, che nelle due finestre cambia piu' pixel del velo (provato su una copia della
#                   cartella: 480 e 432, e 9596 nella vaschetta)
#   prova-colore    fra tinta-prova e tinta-prima almeno TRIAL_MIN pixel diversi nel ritaglio, e in ogni pezzo almeno i
#                   suoi (PIECES); in tinta-prova almeno TRIAL_LIME_MIN del colore delle piastre in lime
#                   (LIME_ON_SUIT); fra tinta-via e tinta-prima nessuno in tutta la schermata (SCREEN_RECT): la tuta
#                   prova il colore sotto il puntatore, in tutti e sei i pezzi, e via il puntatore non ne resta nulla.
#                   Pezzo per pezzo, perche' un elmo, un braccio o una gamba che resta com'era lascia la somma sopra la
#                   meta', e i controlli dopo confrontano scatti a cui mancherebbe lo stesso pezzo
#   regioni         fra prova-secondario e tinta-prima almeno SECONDARY_MIN pixel diversi nel ritaglio, e meno della
#                   meta' di quelli del primario, e in ognuno dei quattro pezzi che un secondario ce l'hanno almeno i
#                   suoi (SECONDARY_PIECES); e in prova-secondario almeno SECONDARY_LIME_MIN del colore delle piastre in
#                   lime: con "Secondary" si provano le sole parti del secondario, tutte, e nella stessa tinta
#   costo           fra tinta-prova e tinta-prima almeno COST_MIN pixel diversi nella riga dei costi (COST_RECT), in un
#                   riquadro alto almeno COST_HEIGHT_MIN: due righe, il nome della tinta e il conto; e in tinta-prova
#                   nessun pixel rosso (RED), perche' le sei tinte bastano
#   vernice         fra dipinto e tinta-prova nessun pixel diverso nel ritaglio: cio' che si vede prima di pagare e'
#                   cio' che si compra (design M4 §21.3, punto 6); e fra dipinto e tinta-prima nessuno nella riga dei
#                   costi: il clic non ha una risposta
#   predefinito     fra colore-livello e tinta-prima nessun pixel diverso nel ritaglio: senza tinte si torna ai colori
#                   di prima
#   tinte-mancanti  nella riga dei costi (COST_RECT) di tinte-mancanti almeno LACK_MIN pixel rossi (RED), quante tinte
#                   mancano, e nessuno diverso da tinte-mancanti-cursore, che non ha il suggerimento: il suggerimento
#                   non copre la riga (design M4 §21.4, punto 6), che c'e' anche con un oggetto sul cursore (punto 8).
#                   Quanto e' alto il suggerimento lo decide il gioco: se cambiasse, i JUnit di StationLayout non lo
#                   vedrebbero. Dove lo mette il gioco copre la fine della riga, 1200 pixel, e questo controllo
#                   fallisce (provato una volta su 1.21.1-neoforge)
#   preset-salva    nelle tre righe dei preset (PRESETS_RECT) almeno PRESET_MIN pixel lime in preset-salvato, piu' di
#                   cinque caselle, tutti dentro la prima (PRESET1_RECT), e nessuno in dipinto: "save" mette i colori
#                   dei sei pezzi del telaio nel suo preset, e solo in quello
#   preset-prova    fra preset-prova e dipinto nessun pixel diverso nel ritaglio: il preset in prova e' il telaio
#                   com'era quando si e' salvato
#   preset-applica  lo stesso fra preset-applicato e dipinto: ed e' cio' che il clic paga
#   mondo           in dipinto-nel-mondo almeno WORLD_MIN pixel del colore delle piastre in lime alla luce del giorno
#                   (LIME_IN_WORLD), e in ogni pezzo almeno i suoi (WORLD_PIECES), in un riquadro largo almeno
#                   WORLD_WIDTH_MIN e alto almeno WORLD_HEIGHT_MIN; e nessuno in kit-telaio-dopo, dentro FRAME_RECT: il
#                   telaio piazzato e' dipinto anche lui, in tutti e sei i pezzi, da una spalla all'altra e fino ai
#                   piedi
#   addosso         in front, lo scatto finale da davanti, almeno WORN_MIN pixel dello stesso colore (LIME_IN_WORLD), in
#                   tutto lo scatto, che ha l'interfaccia nascosta: il telaio dipinto alla stazione resta dipinto quando
#                   lo si indossa. Vede la tuta tornata bruna, non un pezzo solo: le braccia oscillano, e un riquadro
#                   per pezzo qui non si puo' fissare. Per questo i tre scatti finali vanno anche guardati
#   preset-file     nella terza riga dei preset di rotto (PRESET3_RECT) almeno PRESET_MIN pixel blu, il primario di sei
#                   pezzi: il server ha letto il file con cui il mondo nasce; e il file che il mondo ha alla fine, letto
#                   da preset_file.py, ha nel preset 1 la lime sui sei pezzi, il 2 vuoto e il 3 di prima: il server
#                   l'ha riscritto
# Le regole degli scatti misurati (tools/client/README.md): il primo almeno 12 s dopo il primo passo; nessun avviso
# delle ricette (il rame, il ferro e la tinta del passo 2 le sbloccano all'inizio, poi 12 s); niente "gamemode" negli
# 11 s prima di uno scatto misurato; 4 s dopo un messaggio sulla barra delle azioni (il kit, /exoframe debug wear) e 3 s
# dopo che cambia l'oggetto in mano, il cui nome resta sopra la barra degli oggetti (design M4 §19.5); il puntatore nel
# punto neutro in tutti e due gli scatti di un confronto nella schermata. Con tre eccezioni, che servono ai controlli:
# kit-telaio viene 1,5 s dopo il clic del kit, con il messaggio ancora sulla barra delle azioni (sbiadisce solo nel suo
# ultimo secondo) e finita l'attesa di 20 tick del kit, che si vede sul suo posto della barra degli oggetti; il
# puntatore di tinta-prova, prova-secondario, tinte-mancanti, tinte-mancanti-cursore e preset-prova sta sul widget, e di
# quegli scatti si guardano solo il ritaglio e la riga dei costi, dove il widget e il suo suggerimento non arrivano (per
# la riga dei costi lo prova tinte-mancanti); e quattro riquadri vengono dalle misure, non da una disposizione:
# FRAME_RECT, OFFHAND_RECT e HAND_RECT dalle differenze della prima variante misurata, in kit-telaio, in seconda-mano e
# nella mano di kit-tuta (FRAME_RECT e HAND_RECT allargati di 8 pixel per lato, dentro lo scatto), e NUMBER_RECT dal "1"
# di rotto, misurato sulle quattro varianti. Sulle altre varianti i controlli vogliono gli stessi cambi negli stessi
# posti.
#
# Non prova: il jar di produzione (il client gira nell'ambiente di sviluppo); i suoni (il client non ha audio); il
# consumo del kit sul telaio piazzato (al passo 9 la creativa non lo consuma), l'attesa fra due usi, il kit tenuto nella
# seconda mano, uno scudo o un cibo nella seconda mano al posto della farina d'ossa, il kit con nulla da riparare e
# altrove, il telaio bloccato di un altro e due giocatori sullo stesso telaio (li provano i test in mondo di
# RepairKitGameTests e la checklist per il PC); "Repair" con tutti i pezzi scelti, le risposte not_needed, none_needed e
# missing, l'ordine del pagamento e il cursore, il registro che rifiuta la scrittura (li provano i test in mondo di
# RepairGameTests); il rifiuto del server quando le tinte mancano o non bastano, l'ordine del loro pagamento, un colore
# che nessuna tinta fa, "All" con pezzi gia' di quel colore, due giocatori con i loro preset, i preset in sola lettura
# (li provano i test in mondo di PaintGameTests e PresetGameTests); la vernice sul pesante, che ha il secondario anche
# nelle gambe (il colore in prova sull'anteprima lo guarda m4p2_shots.sh); un riavvio vero del server con gli stessi
# preset; i testi dei suggerimenti dei widget e del kit, che si guardano e non si misurano; un materiale diverso nella
# config e la frazione cambiata; le altre scale dell'interfaccia e il gioco in italiano. Sono nella checklist per il PC
# della parte, docs/test-in-gioco/m4b-riparare-verniciare.md (design M4 §19.5 e §21.9).
#
# Dura da quattro a cinque minuti: misurati 232-281 s sulle quattro varianti, di cui 191-243 s l'esecuzione di
# client_shot.sh. Le misure della riparazione e del kit sono uguali al pixel sulle quattro varianti, salvo i pixel del
# telaio di kit-telaio (da 125208 a 125266, sempre nello stesso riquadro) e alcune parti di kit-tuta, la mano destra, il
# primo posto e gli angoli a sinistra, che cambiano di qualche pixel o di qualche decina (i valori accanto alle soglie,
# piu' sotto); quelle della vernice e dei preset lo sono anche loro, pezzo per pezzo, salvo addosso, che cambia un poco
# da una corsa all'altra, e velo-livello, misurato solo su 1.21.1-neoforge.
#
# Uscita: una riga "ok <nome>: <misure>" o "KO <nome>: <misure> (atteso ...)" per controllo, ventitre' controlli tutti
# valutati anche dopo un fallimento; l'ultima riga e' "OK <variante>: scatti in <cartella>" (uscita 0) se client_shot.sh
# e' uscito con 0 e ogni controllo e' ok, altrimenti "FAIL <variante>: ..." su stderr (uscita 1). I controlli girano
# solo se ci sono tutti e ventidue gli scatti. Con M4B_SOLO_CONTROLLI=1 lo script salta l'esecuzione e rifa' i
# controlli sugli scatti che la cartella ha gia' (per fissare le soglie senza riavviare il client): un log-check.txt non
# vuoto nella cartella fa fallire anche cosi', e anche uno che manca (l'esecuzione non e' arrivata in fondo al controllo
# dei log); la riga finale e' "OK <variante>: scatti in <cartella> (esecuzione saltata, solo i controlli)". Uscita 2:
# uso sbagliato, anche una variante che non e' delle quattro, prima di ogni altra cosa (e anche con
# M4B_SOLO_CONTROLLI=1); o la cartella, o il file dei preset, che non si crea.
# Le variabili d'ambiente sono quelle di client_shot.sh (EXO_ACCEPT_EULA obbligatoria); EXO_SHOT_PRESET_FILE la imposta
# questo script, qualunque valore abbia nell'ambiente di chi lo chiama. Istruzioni in tools/client/README.md.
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
SOLO=${M4B_SOLO_CONTROLLI:-}
# Lo scheletro comune delle sequenze e gli aiuti delle misure. Una variante che non e' delle quattro esce con 2 prima di
# ogni altra cosa, anche in "solo controlli".
source "$here/measure_lib.sh" || exit 2
known_variant "$variant" || exit 2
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
# Della vernice e dei preset (design M4 §21.4): la schermata, il ritaglio dell'anteprima, la riga dei costi, la casella
# della tinta lime nella tavolozza, la vaschetta con le sedici tinte e il colore del livello, le due finestre di questo,
# il primario sopra e il secondario sotto, e i colori del primo preset, che StationLayoutTest tiene uguali al codice;
# quelli del terzo, 72 pixel piu' in basso (le righe dei preset sono alte 36), e di tutti e tre insieme.
SCREEN_RECT=632x464+164+38
CLIP_RECT=184x232+596+74
COST_RECT=260x38+518+448
LIME_RECT=24x20+466+214
TRAY_RECT=256x48+324+212
TIER_PRIMARY_RECT=24x20+552+216
TIER_SECONDARY_RECT=24x18+552+238
PRESETS_RECT=144x88+534+346
PRESET1_RECT=144x16+534+346
PRESET3_RECT=144x16+534+418
# I colori della barra della durata, RRGGBB: integro e danneggiato; il bianco del numero del riquadro del materiale; e
# il rosso di cio' che non basta, nella riga dei costi.
GREEN=55FF55
YELLOW=FFFF55
WHITE=FFFFFF
RED=FF5555
# Le tinte (design M4 §21.2): la lime che dipinge, com'e' nella tavolozza e nei preset, sulla tuta dell'anteprima e sul
# telaio nel mondo, di giorno (il colore piu' frequente delle sue piastre), piazzato o indossato, e il blu e il ciano,
# primario e secondario del preset che il mondo ha gia' all'inizio.
LIME=80C71F
LIME_ON_SUIT=538214
LIME_IN_WORLD=497211
BLUE=3C44AA
CYAN=169C9C

# --- il file dei preset ---------------------------------------------------------------------------------------------
# Quello con cui nasce il mondo, che la sequenza scrive nella cartella, e quello che client_shot.sh ci riporta alla fine
# (EXO_SHOT_PRESET_FILE, design M4 §21.9).
PRESET_START=$out/preset-di-partenza.dat
PRESET_END=$out/redstone_exoframes_presets.dat

# --- soglie ---------------------------------------------------------------------------------------------------------
# Ciascuna e' la meta', arrotondata per difetto alla decina e mai sotto 10, del valore misurato su 1.21.1-neoforge, la
# prima variante (fra parentesi; lo stesso sulle altre tre varianti, dove non e' detto altro). Tre non sono la meta',
# che non basterebbe, e ognuna dice perche': PRESET_MIN, WORLD_WIDTH_MIN e WORLD_HEIGHT_MIN.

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
# I pixel della casella della tinta lime che hanno il suo colore, con sei tinte per sei pezzi: tavolozza (misurati 240,
# nel riquadro 20x12+468+218; sotto il velo 0).
PALETTE_MIN=120
# I pixel di ogni finestra del colore del livello che cambiano quando prende il velo: velo-livello (misurati 320 e 320
# su 1.21.1-neoforge, nei riquadri 20x16+554+218 e 20x16+554+240, tutto il disegno del velo; 0 prima che ce l'avesse).
# La meta' di quelli che cambiano in una tinta accesa quando prende lo stesso velo: 320 anche li', nella lime, fra
# tinta-prima e colore-livello, nel riquadro 20x16+468+216.
VEIL_MIN=160
# I pixel dell'anteprima che cambiano quando il puntatore va sulla lime, e quelli che prendono il colore piu' frequente
# delle piastre dipinte: prova-colore (misurati 14747, nel riquadro 167x197+604+97: le piastre dei sei pezzi, di fronte;
# e 6293, nello stesso riquadro; 0 prima).
TRIAL_MIN=7370
TRIAL_LIME_MIN=3140
# Gli stessi pixel pezzo per pezzo: il nome (sinistra e destra sono quelle dello scatto), un riquadro senza nemmeno un
# pixel degli altri pezzi, e il minimo (misurati 1926, 6112, 647, 642, 1318 e 1313). Di chi e' ogni pixel lo dice la
# stessa prova con un pezzo scelto alla volta, fatta una volta su 1.21.1-neoforge: 1926 dell'elmo, 8650 del torso, 713 e
# 708 delle braccia, 1369 e 1381 delle gambe, nessuno di due pezzi, e insieme i 14747.
PIECES=("elmo 65x39+655+97 960" "torso 133x62+621+136 3050" "braccio-sx 37x31+604+198 320"
    "braccio-dx 37x31+734+198 320" "gamba-sx 35x53+650+241 650" "gamba-dx 36x53+690+241 650")
# I pixel dell'anteprima che cambiano con "Secondary" al posto di "Primary": regioni (misurati 3926, nel riquadro
# 158x141+609+96: poco piu' di un quarto dei 14747 del primario, e nessuno sulle gambe, che un secondario non ce
# l'hanno), e quelli che prendono li' il colore piu' frequente delle piastre dipinte (misurati 1675, nel riquadro
# 154x141+611+96; 0 prima).
SECONDARY_MIN=1960
SECONDARY_LIME_MIN=830
# I pixel di SECONDARY_MIN pezzo per pezzo, come in PIECES (misurati 353, 1856, 480 e 480). Con un pezzo scelto alla
# volta, una volta su 1.21.1-neoforge: 353 dell'elmo, 2613 del torso, che ha anche le spalle, e 480 di ogni braccio,
# insieme i 3926.
SECONDARY_PIECES=("elmo 62x25+657+96 170" "torso 108x94+634+121 920" "braccio-sx 34x85+611+152 240"
    "braccio-dx 34x85+731+152 240")
# I pixel della riga dei costi che compaiono con il puntatore sulla lime, e quanto e' alto il loro riquadro: costo
# (misurati 1060, nel riquadro 190x34+524+450: "Lime Dye" e "Cost: 6, you have 6"). Una riga sola e' alta al piu' 16.
# Di rossi nessuno, perche' le tinte bastano: quando non bastano sono quelli di LACK_MIN, qui sotto.
COST_MIN=530
COST_HEIGHT_MIN=30
# I pixel rossi della riga dei costi quando le tinte non bastano: tinte-mancanti (misurati 840, nel riquadro
# 210x16+524+468: "Dyes: 10, you lack 10").
LACK_MIN=420
# I pixel del colore di un preset con lo stesso primario sui sei pezzi: preset-salva e preset-file (misurati 960, nel
# riquadro largo 130 e alto 16: sei caselle di 10x16, una ogni due). Non la meta', per cui basterebbero tre caselle:
# sopra le 800 di cinque.
PRESET_MIN=810
# I pixel del telaio piazzato con il colore delle piastre dipinte, da sei blocchi: mondo (misurati 7341, nel riquadro
# 182x216+389+98; 0 in kit-telaio-dopo). E pezzo per pezzo, come in PIECES (misurati 886, 3114, 250, 250, 836 e 836). Di
# chi e' ogni pixel lo dice un telaio dipinto davvero tranne un pezzo alla volta, una volta su 1.21.1-neoforge: 892
# dell'elmo, 4241 del torso, 259 di ogni braccio e 845 di ogni gamba.
WORLD_MIN=3670
WORLD_PIECES=("elmo 70x40+445+98 440" "torso 132x76+414+138 1550" "braccio-sx 35x45+391+198 120"
    "braccio-dx 35x45+534+198 120" "gamba-sx 32x58+443+256 410" "gamba-dx 32x58+485+256 410")
# Quanto e' grande il riquadro di quei pixel: non la meta' di 182x216, che la darebbe anche mezzo telaio, ma qualche
# riga e qualche colonna meno. Senza l'elmo e' alto 206, con le gambe non dipinte 153; e cade anche con un orlo solo che
# resta com'era, i piedi o i due lati, che le meta' dei pezzi non vedono.
WORLD_WIDTH_MIN=175
WORLD_HEIGHT_MIN=210
# I pixel dello stesso colore con la tuta dipinta addosso, in tutto lo scatto finale da davanti: addosso (misurati da
# 17893 a 17946 in cinque corse su 1.21.1-neoforge, da 17935 a 18605 in sei sulle altre tre varianti; 0 con la tuta non
# dipinta). La meta' della piu' bassa.
WORN_MIN=8940
# Il primo passo: vedi il commento di testa.
FIRST_WAIT=12

# --- passi ----------------------------------------------------------------------------------------------------------
NEUTRAL="@punta 10 10" # il puntatore fuori dalla schermata
# La farina d'ossa del passo 10: nella seconda mano, e quattro in tutto. "clear" con 0 conta senza togliere, uguale
# sulle due versioni (nei dati il conteggio e' Count:4b su 1.20.1 e count:4 su 1.21.1); se non ne trova fallisce.
BONE_IN_OFFHAND="execute if data entity $u Inventory[{Slot:-106b,id:\"minecraft:bone_meal\"}]"
BONE_COUNT="execute store result score #farina exo_m4b run clear $u minecraft:bone_meal 0"
BONE_FOUR="execute if score #farina exo_m4b matches 4"
# Le sei tinte lime dei passi 12 e 18, una per pezzo, nel quarto posto della barra: contate allo stesso modo, e sparite
# quando il server le ha prese.
LIME_SIX="item replace entity $u hotbar.3 with minecraft:lime_dye 6"
LIME_THERE="execute if data entity $u Inventory[{Slot:3b,id:\"minecraft:lime_dye\"}]"
LIME_COUNT="execute store result score #tinte exo_m4b run clear $u minecraft:lime_dye 0"
LIME_STILL="execute if score #tinte exo_m4b matches 6"
LIME_GONE="execute unless data entity $u Inventory[{Slot:3b}]"

steps=(
    # 1. attesa
    "@attendi $FIRST_WAIT"
    # 2. ricette: il rame sblocca quella del kit (e solo allora "recipe take" riesce), il ferro quelle del gioco base;
    # la tinta lime le sue; poi i tre oggetti si tolgono, e l'avviso delle ricette sparisce
    "give $u minecraft:copper_ingot" "give $u minecraft:iron_ingot" "give $u minecraft:lime_dye" "@attendi 2"
    "recipe take $u redstone_exoframes:repair_kit" "clear $u minecraft:copper_ingot" "clear $u minecraft:iron_ingot"
    "clear $u minecraft:lime_dye" "@attendi 12"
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
    # 7. tutto: tre lingotti nel primo posto della barra, e "Max: 3" li prende tutti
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
    # 9 bis. la cella scelta, ancora in creativa: a mano vuota la stazione aperta e il clic sul posto della cella. La
    # scelta si perde con la schermata, e il kit in mano lo rimette il passo 10
    "item replace entity $u weapon.mainhand with minecraft:air" "tp $u 0.5 -60 0.5 0 60" "@attendi 1" "@click destro"
    "@attendi 2" "@clic 222 260" "$NEUTRAL" "@attendi 1" "@scatto cella-scelta" "@tieni Escape 0.2" "@attendi 1"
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
    # 11. "All" e "Max: 19": tre lingotti al torso, da 45, e quattro a ognuno dei quattro pezzi rotti; sei pezzi interi
    "execute as $u run exoframe debug wear off" "item replace entity $u weapon.offhand with minecraft:air"
    "tp $u 0.5 -60 0.5 0 60" "item replace entity $u hotbar.1 with minecraft:iron_ingot 19"
    "execute if data entity $u Inventory[{Slot:1b,id:\"minecraft:iron_ingot\"}]" "@attendi 2" "@click destro"
    "@attendi 2" "@clic 276 260" "@attendi 1" "@clic 519 160" "@attendi 1"
    "execute unless data entity $u Inventory[{Slot:1b}]"
    # 12. sei lime, il puntatore fuori: la tavolozza
    "$LIME_SIX" "$LIME_THERE" "$NEUTRAL" "@attendi 1" "@scatto tinta-prima"
    # 13. il puntatore sulla lime, senza cliccare: la prova e la riga dei costi; il server ne ha ancora sei
    "@punta 478 224" "@attendi 1" "@scatto tinta-prova" "$LIME_COUNT" "$LIME_STILL"
    # 14. via dalla tinta; poi "Secondary" e di nuovo la lime; poi "Primary"
    "$NEUTRAL" "@attendi 1" "@scatto tinta-via"
    "@clic 516 196" "@punta 478 224" "@attendi 1" "@scatto prova-secondario" "@clic 388 196"
    # 15. il clic sulla lime dipinge i sei pezzi e prende le sei lime
    "@clic 478 224" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto dipinto"
    # 16. "salva" del preset 1
    "@clic 748 354" "$NEUTRAL" "@attendi 1" "@scatto preset-salvato"
    # 17. il colore del livello, gratis; poi, senza tinte, il puntatore su "applica" del preset 3, prima con il cursore
    # vuoto e poi con una farina d'ossa, che "clear" non troverebbe altrove
    "@clic 564 236" "$NEUTRAL" "@attendi 1" "@scatto colore-livello"
    "@punta 704 426" "@attendi 1" "@scatto tinte-mancanti"
    "item replace entity $u hotbar.1 with minecraft:bone_meal 1" "@attendi 1" "@clic 232 470" "@attendi 1"
    "execute unless data entity $u Inventory[{Slot:1b}]" "@punta 704 426" "@attendi 1"
    "@scatto tinte-mancanti-cursore" "clear $u minecraft:bone_meal"
    # 18. altre sei lime, e il puntatore su "applica" del preset 1, senza cliccare: il server ne ha ancora sei
    "$LIME_SIX" "$LIME_THERE" "@attendi 2" "@punta 704 354" "@attendi 1" "@scatto preset-prova"
    "$LIME_COUNT" "$LIME_STILL"
    # 19. il clic applica il preset e prende le sei lime
    "@clic 704 354" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto preset-applicato"
    # 20. chiusa la schermata, il telaio dipinto visto da davanti
    "@tieni Escape 0.2" "tp $u 0.5 -60 7.5 180 0" "@attendi 2" "@scatto dipinto-nel-mondo"
    # 21. il telaio si indossa, con la mano vuota: i tre scatti di client_shot.sh hanno la tuta dipinta
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 1" "@click destro" "@attendi 2"
    "execute unless entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]"
    # 22. fine, all'aperto per i tre scatti di client_shot.sh
    "tp $u 0.5 -60 -5.5 0 15"
)
shots=(rotto riparato tutto chiusa kit-prima kit-telaio kit-telaio-dopo cella-scelta tuta-prima tuta-kit tinta-prima
    tinta-prova tinta-via prova-secondario dipinto preset-salvato colore-livello tinte-mancanti tinte-mancanti-cursore
    preset-prova preset-applicato dipinto-nel-mondo)

# --- l'esecuzione ---------------------------------------------------------------------------------------------------
if [ "$SOLO" != 1 ]; then
    echo "=== $variant m4b"
    fresh "$out" "${shots[@]}"
    mkdir -p "$out" || { echo "ERRORE: non riesco a creare la cartella $out" >&2; exit 2; }
    python3 -I "$here/preset_file.py" write "$PRESET_START" "$variant" "$u" "3:$BLUE/$CYAN" || exit 2
    EXO_SHOT_PRESET_FILE=$PRESET_START run_shots "" "$out" "${steps[@]}"
else
    logs_read "" "$out"
fi

# --- controlli sugli scatti -----------------------------------------------------------------------------------------
# I tre preset di un file, come li scrive preset_file.py, su una riga sola; "misura-non-riuscita" se il file non c'e' o
# non si legge: verdict fa fallire il controllo.
presets() {
    local lines
    lines=$(python3 -I "$here/preset_file.py" read "$1" "$u" 2>/dev/null) || lines=misura-non-riuscita
    echo "${lines//$'\n'/; }"
}
checks() {
    local m1 m2 m3 m4 m5 m6 m7 m8 good got want sum
    local broken="$out/rotto.png" repaired="$out/riparato.png" full="$out/tutto.png" kit_before="$out/kit-prima.png"
    local kit_message="$out/kit-telaio.png" kit_after="$out/kit-telaio-dopo.png" suit_before="$out/tuta-prima.png"
    local suit_kit="$out/tuta-kit.png" closed="$out/chiusa.png" cell="$out/cella-scelta.png"
    local plain="$out/tinta-prima.png" trial="$out/tinta-prova.png" away="$out/tinta-via.png"
    local secondary="$out/prova-secondario.png" painted="$out/dipinto.png" saved="$out/preset-salvato.png"
    local tier="$out/colore-livello.png" preset_trial="$out/preset-prova.png" applied="$out/preset-applicato.png"
    local lacking="$out/tinte-mancanti.png" lacking_held="$out/tinte-mancanti-cursore.png"
    local world="$out/dipinto-nel-mondo.png" worn="$out/front.png" start end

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

    m1=$(take_measure colore "$plain" "$LIME" "$LIME_RECT")
    m2=$(take_measure colore "$tier" "$LIME" "$LIME_RECT")
    good=1
    [ "$(val "$m1" colore)" -ge "$PALETTE_MIN" ] && [ "$(val "$m2" colore)" -eq 0 ] && good=0
    want="in $LIME_RECT lime $LIME >= $PALETTE_MIN con sei tinte per sei pezzi, e 0 senza tinte: sotto il velo"
    verdict tavolozza "$good" "tinta-prima $m1; colore-livello $m2" "$want"

    m1=$(take_measure differenza "$cell" "$full" "$TIER_PRIMARY_RECT")
    m2=$(take_measure differenza "$cell" "$full" "$TIER_SECONDARY_RECT")
    m3=$(take_measure differenza "$cell" "$full" "$TRAY_RECT")
    good=1
    [ "$(val "$m1" pixel)" -ge "$VEIL_MIN" ] && [ "$(val "$m2" pixel)" -ge "$VEIL_MIN" ] \
        && [ "$(val "$m3" pixel)" -eq $(($(val "$m1" pixel) + $(val "$m2" pixel))) ] && good=0
    want="pixel >= $VEIL_MIN in $TIER_PRIMARY_RECT e in $TIER_SECONDARY_RECT: con la cella scelta le due finestre del"
    want+=" colore del livello hanno il velo; e in $TRAY_RECT nessun altro: nel resto della vaschetta le tinte hanno il"
    want+=" velo come prima"
    verdict velo-livello "$good" "cella-scelta contro tutto: primario $m1; secondario $m2; vaschetta $m3" "$want"

    m1=$(take_measure differenza "$trial" "$plain" "$CLIP_RECT")
    m2=$(take_measure colore "$trial" "$LIME_ON_SUIT" "$CLIP_RECT")
    m3=$(take_measure differenza "$away" "$plain" "$SCREEN_RECT")
    good=1
    by_piece differenza "$trial" "$plain" "${PIECES[@]}" && [ "$(val "$m1" pixel)" -ge "$TRIAL_MIN" ] \
        && [ "$(val "$m2" colore)" -ge "$TRIAL_LIME_MIN" ] && [ "$(val "$m3" pixel)" -eq 0 ] && good=0
    want="in $CLIP_RECT pixel >= $TRIAL_MIN fra tinta-prova e tinta-prima, in ogni pezzo almeno i suoi"
    want+=" ($PIECES_WANT), e $LIME_ON_SUIT >= $TRIAL_LIME_MIN in tinta-prova: la tuta in prova; in tutta la schermata"
    want+=" 0 pixel fra tinta-via e tinta-prima: via il puntatore, via la prova"
    got="tinta-prova contro tinta-prima $m1, per pezzo $PIECES_GOT; lime $m2; tinta-via contro tinta-prima $m3"
    verdict prova-colore "$good" "$got" "$want"

    # m1 e' ancora la prova del primario
    m2=$(take_measure differenza "$secondary" "$plain" "$CLIP_RECT")
    m3=$(take_measure colore "$secondary" "$LIME_ON_SUIT" "$CLIP_RECT")
    good=1
    by_piece differenza "$secondary" "$plain" "${SECONDARY_PIECES[@]}" \
        && [ "$(val "$m2" pixel)" -ge "$SECONDARY_MIN" ] && [ $(($(val "$m2" pixel) * 2)) -lt "$(val "$m1" pixel)" ] \
        && [ "$(val "$m3" colore)" -ge "$SECONDARY_LIME_MIN" ] && good=0
    want="in $CLIP_RECT pixel >= $SECONDARY_MIN, e meno della meta' di quelli del primario, in ogni pezzo almeno i suoi"
    want+=" ($PIECES_WANT), e $LIME_ON_SUIT >= $SECONDARY_LIME_MIN in prova-secondario: le sole parti del secondario,"
    want+=" tutte, in lime"
    got="prova-secondario contro tinta-prima $m2, per pezzo $PIECES_GOT; il primario $(val "$m1" pixel); lime $m3"
    verdict regioni "$good" "$got" "$want"

    m1=$(take_measure differenza "$trial" "$plain" "$COST_RECT")
    m2=$(take_measure colore "$trial" "$RED" "$COST_RECT")
    box "$m1"
    good=1
    [ "$(val "$m1" pixel)" -ge "$COST_MIN" ] && [ "$BA" -ge "$COST_HEIGHT_MIN" ] && [ "$(val "$m2" colore)" -eq 0 ] \
        && good=0
    want="pixel >= $COST_MIN in $COST_RECT, alti almeno $COST_HEIGHT_MIN: il nome della tinta e, sotto, quante ne"
    want+=" servono e quante ce ne sono; e rosso $RED = 0 in tinta-prova: le tinte bastano"
    verdict costo "$good" "tinta-prova contro tinta-prima $m1; rosso $m2" "$want"

    m1=$(take_measure differenza "$painted" "$trial" "$CLIP_RECT")
    m2=$(take_measure differenza "$painted" "$plain" "$COST_RECT")
    good=1
    [ "$(val "$m1" pixel)" -eq 0 ] && [ "$(val "$m2" pixel)" -eq 0 ] && good=0
    want="0 pixel in $CLIP_RECT fra dipinto e tinta-prova: si compra cio' che la prova mostrava; e 0 in $COST_RECT fra"
    want+=" dipinto e tinta-prima: nessuna risposta"
    verdict vernice "$good" "dipinto contro tinta-prova $m1; la riga dei costi contro tinta-prima $m2" "$want"

    m1=$(take_measure differenza "$tier" "$plain" "$CLIP_RECT")
    good=1
    [ "$(val "$m1" pixel)" -eq 0 ] && good=0
    verdict predefinito "$good" "colore-livello contro tinta-prima $m1" \
        "0 pixel in $CLIP_RECT: con zero tinte il telaio torna quello di prima della vernice"

    m1=$(take_measure colore "$lacking" "$RED" "$COST_RECT")
    m2=$(take_measure differenza "$lacking" "$lacking_held" "$COST_RECT")
    good=1
    [ "$(val "$m1" colore)" -ge "$LACK_MIN" ] && [ "$(val "$m2" pixel)" -eq 0 ] && good=0
    want="in $COST_RECT rosso $RED >= $LACK_MIN, quante tinte mancano, e 0 pixel fra i due scatti: il suggerimento non"
    want+=" copre la riga dei costi, che c'e' anche con un oggetto sul cursore"
    verdict tinte-mancanti "$good" "tinte-mancanti $m1; contro tinte-mancanti-cursore $m2" "$want"

    m1=$(take_measure colore "$saved" "$LIME" "$PRESETS_RECT")
    m2=$(take_measure colore "$painted" "$LIME" "$PRESETS_RECT")
    box "$m1"
    good=1
    [ "$(val "$m1" colore)" -ge "$PRESET_MIN" ] && inside "$PRESET1_RECT" && [ "$(val "$m2" colore)" -eq 0 ] && good=0
    want="lime $LIME >= $PRESET_MIN in $PRESETS_RECT, tutta dentro $PRESET1_RECT, e 0 prima di salvare: il preset 1,"
    want+=" con tutte e sei le caselle"
    verdict preset-salva "$good" "preset-salvato $m1; dipinto $m2" "$want"

    m1=$(take_measure differenza "$preset_trial" "$painted" "$CLIP_RECT")
    good=1
    [ "$(val "$m1" pixel)" -eq 0 ] && good=0
    verdict preset-prova "$good" "preset-prova contro dipinto $m1" \
        "0 pixel in $CLIP_RECT: il preset in prova e' il telaio com'era quando e' stato salvato"

    m1=$(take_measure differenza "$applied" "$painted" "$CLIP_RECT")
    good=1
    [ "$(val "$m1" pixel)" -eq 0 ] && good=0
    verdict preset-applica "$good" "preset-applicato contro dipinto $m1" \
        "0 pixel in $CLIP_RECT: il preset applicato e' il telaio com'era quando e' stato salvato"

    m1=$(take_measure colore "$world" "$LIME_IN_WORLD" "$FRAME_RECT")
    m2=$(take_measure colore "$kit_after" "$LIME_IN_WORLD" "$FRAME_RECT")
    box "$m1"
    good=1
    by_piece colore "$world" "$LIME_IN_WORLD" "${WORLD_PIECES[@]}" && [ "$(val "$m1" colore)" -ge "$WORLD_MIN" ] \
        && [ "$BL" -ge "$WORLD_WIDTH_MIN" ] && [ "$BA" -ge "$WORLD_HEIGHT_MIN" ] && [ "$(val "$m2" colore)" -eq 0 ] \
        && good=0
    want="$LIME_IN_WORLD >= $WORLD_MIN in $FRAME_RECT, in un riquadro largo almeno $WORLD_WIDTH_MIN e alto almeno"
    want+=" $WORLD_HEIGHT_MIN, in ogni pezzo almeno i suoi ($PIECES_WANT), e 0 in kit-telaio-dopo: anche il telaio"
    want+=" piazzato e' dipinto, tutto"
    verdict mondo "$good" "dipinto-nel-mondo $m1, per pezzo $PIECES_GOT; kit-telaio-dopo $m2" "$want"

    m1=$(take_measure colore "$worn" "$LIME_IN_WORLD")
    good=1
    [ "$(val "$m1" colore)" -ge "$WORN_MIN" ] && good=0
    want="$LIME_IN_WORLD >= $WORN_MIN in tutto lo scatto: il telaio dipinto alla stazione, indossato, resta dipinto"
    verdict addosso "$good" "front $m1" "$want"

    m1=$(take_measure colore "$broken" "$BLUE" "$PRESET3_RECT")
    start=$(presets "$PRESET_START")
    end=$(presets "$PRESET_END")
    want="1 helmet=$LIME/- torso=$LIME/- left_arm=$LIME/- right_arm=$LIME/- left_leg=$LIME/- right_leg=$LIME/-; 2 empty"
    want+="; ${start##*; }"
    good=1
    [ "$(val "$m1" colore)" -ge "$PRESET_MIN" ] && [ "$end" = "$want" ] && good=0
    want="blu $BLUE >= $PRESET_MIN in $PRESET3_RECT di rotto: il server ha letto il file; alla fine $want: l'ha"
    want+=" riscritto con il preset 1, e il 3 e' quello di prima"
    verdict preset-file "$good" "rotto $m1; il file all'inizio: $start; alla fine: $end" "$want"
}

want_shots "$out" "" "${shots[@]}"
run_checks checks 23
finish "$out"
