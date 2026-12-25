# Lente `checklist`

Esito: **with fixes**. La checklist e il pacchetto dei venti telai sono giusti nei comandi, nelle scritte delle due versioni, nei numeri e nelle promesse, ma nell'ordine in cui si fanno il passo 5 lascia addosso il pesante e i passi 6, 7 e 8 guardano nel posto sbagliato. Basta un `wear off` in fondo al passo 5, e un `/tp` con il mezzogiorno nel passo 17: due righe di testo, senza toccare codice né grafica.

## checklist-1 (important, in_this_piece, tutte e quattro (documento)): Il passo 5 finisce con il pesante addosso, e i passi 6, 7 e 8 sono scritti per occhi alti 1,62: si guarda il cielo invece della cella, della mano e degli occhi

`docs/test-in-gioco/m4p3-grafica-pesante.md:124`

- **Che cosa succede.** Chi fa la checklist nell'ordine, come chiede la riga 82, chiude il passo 5 con `/exoframe debug wear heavy scrap 0 A03020 303030`, uno screenshot e F5, e nessuno gli dice di togliere la tuta. I suoi occhi restano a 4,455 blocchi invece di 1,62. Passo 6: dei sei `/tp` scritti per vedere schiena, cella, fianchi, mano e gomito, nessuno mostra ciò che promette: si vedono la cima dell'elmo e degli spallacci in fondo allo schermo, oppure solo il cielo. "Nessuna striscia" risulta OK senza aver guardato nulla, ed è la prova che serve proprio alla scheda grafica vera. Passo 7: dal pilastro gli occhi rossi non sono sullo schermo, quindi un difetto finto; "da terra" si guarda il cielo, e allontanandosi gli occhi si vedono bene, il contrario di ciò che è scritto. Passo 8: di fronte al pesante con i pezzi, dove il testo dice "nulla", gli occhi sono accesi: un altro difetto finto. Se ne accorge l'assistente sul PC, che si ferma o riporta esiti sbagliati al proprietario.
- **Prove.** La catena: riga 124 (ultimo comando del passo 5, `wear heavy scrap`, poi "F5 (la prima persona)."), riga 125 (passo 6: `/tp` e `debug place heavy scrap`), 136 (passo 7), 139-143 (passo 8), 144 (passo 9, che rimette la tuta). Fra la riga 112 (fine del passo 3) e la 149 (fine del passo 9) non c'è nessun `wear off`. `debug place` non toglie la tuta a chi lo scrive (command/ExoframeCommand.java:454-479); la toglie solo `wear off`. L'altezza degli occhi: frame/SuitSize.java:97-104, 1,62 per 2,75 = 4,455, la stessa scritta in m4p1-pesante-dentro-e-fuori.md. Le viste disegnate con la telecamera di tools/client/suit_reference.py, 960x540, alle due altezze (pixel della tuta; pixel accesi). Passo 6: schiena 91 224 e 776 da terra, 32 012 e 0 dal pesante; cella da sotto 127 458 e 1286 contro 2322 e 0; fianchi 51 119 contro 25 073; mano e polso 278 360 contro 34 489 (il solo elmo); gomito 262 465 contro 610. Passo 7 dal pilastro: 184 pixel accesi in 56x14+452+275 da terra (gli stessi misurati nel client), 0 dal pesante. Passo 7 a 8 blocchi: 0 contro 54. Passo 8 di fronte, pesante con i pezzi: 1 contro 39. Nessuno ha provato quest'ordine: in W/task-13-prove/viste-1.21.1-neoforge/passi.txt i passi vanno 6, 2, 3 (che finisce con `wear off`), 4, 7, 8, e solo dopo 5 e 9. Le sei viste vengono dal passo 14 della checklist della 4p-1, dove il passo prima finisce con `wear off`.
- **Smentite provate.** Ho cercato un `wear off` o un "senza tuta" nei passi 5-8, nella preparazione e nelle regole generali: non ci sono (la riga 90 spiega solo il comando). Ho controllato se `debug place` o `/tp` tolgono la tuta: no. Ho controllato se le viste reggono anche da 4,455: le ho disegnate, e non reggono. La persona può capirlo da sola e togliersi la tuta, ma il testo si presenta come completo ("qui sotto c'è tutto ciò che occorre sapere") e il passo 6 può passare senza che nulla lo smentisca.
- **Rimedio.** Alla riga 124, in fondo al passo 5: "F5 (la prima persona) e `/exoframe debug wear off`." Una riga sola: i passi 6, 7 e 8 non vogliono la tuta, e il 9 la rimette da sé. La tiene una corsa usa e getta su una variante che fa i passi 5, 6, 7 e 8 in quest'ordine, partendo dallo stato in cui il 5 lascia, e confronta le sei viste e gli occhi (184 pixel) come nel Task 13.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, important, da correggere prima dell'unione: True. Ho provato a smentirlo e non ci riesco: la catena porta al risultato sbagliato.

**Il testo.** Riga 124: l'ultimo comando del passo 5 è `/exoframe debug wear heavy scrap 0 A03020 303030`, poi c'è solo F5. Fra la riga 112 (fine del passo 3) e la 149 (fine del passo 9) non c'è nessun `wear off` né un "senza tuta". Ho seguito tutta la checklist con uno script (tuta, ora, posto a ogni passo): 6, 7 e 8 sono i soli passi scritti per occhi da terra che cominciano con il pesante addosso.

**Il codice.** `ExoframeCommand.place` (454-479) non tocca la tuta di chi lo scrive. `FramePlacement.place` non conta i giocatori nel riquadro. Quindi `debug place` riesce e non avverte. Gli occhi stanno a 4,455 (`FrameBuild.java:31`, `SuitSize.java:84-104`; lo prova in gioco `HeavyFrameGameTests.java:237`).

**Le viste**, ridisegnate da me con le funzioni di `suit_reference.py`: stessi numeri del rilievo. Da 1,62 tornano con gli scatti veri dell'autore: 91 224, 127 458 e 262 465 pixel, con 2, 7 e 3 sbagliati. Con il pesante addosso:
- passo 6: schiena 32 012 pixel e cella 0; cella da sotto 2322 (la cima dell'elmo) e 0; fianchi 25 073; mano 34 489 (l'elmo); gomito 610, cioè cielo;
- passo 7: dal pilastro 0 pixel rossi contro 184. Tenendo lo sguardo sull'elmo gli occhi si vedono già a tre blocchi (398 pixel) e a otto sono 54; da terra 0;
- passo 8, di fronte, il pesante con i pezzi: 39 contro 1.

Nel passo 6, con F1 premuto, il gioco non disegna nemmeno il braccio (`GameRenderer.renderItemInHand` guarda `hideGui`, visto con `javap` su 1.20.1 e 1.21.1): nulla sullo schermo ricorda che la tuta è addosso.

**Nessuna decisione lo vuole così.** Lo studio (`prove.md` §4.1), il brief e il rapporto del Task 13 non ne parlano. In `passi.txt` il passo 6 è stato provato per primo, senza tuta, e il 5 dopo l'8.

Importante: il passo 6 è la sola prova delle strisce su una scheda grafica vera, e chi è al PC non può chiedere.

**Sul rimedio**: Il rimedio è giusto e piccolo: `F5 (la prima persona) e /exoframe debug wear off` in fondo alla riga 124, come già fanno le righe 112, 149, 156 e 164.

**Non rompe nulla.** I passi 6, 7 e 8 non usano mai la tuta, e il 9 la rimette da sé (riga 144). `wear off` è meglio di V: V lascerebbe un pesante in piedi a 0,5/0,5, dove si allinea il passo 9.

**Non è del tutto completo: manca il passo 19 (riga 224).** Fa rifare 7, 8, 9 e poi la telecamera del passo 2, che finisce con il pesante addosso (riga 104). Il 19 si ripete "con una mod alla volta", o a gruppi (passo 15 di `m4d-grafica.md`), e il telaio indossato resta salvato con il mondo. Il secondo giro ricomincerebbe quindi dal passo 7 con gli occhi a 4,455 e gli stessi difetti finti. Aggiungere lì: "rientra in `prova-4p3`, togli la tuta se l'hai addosso (`/exoframe debug wear off`), e rifai i passi 7, 8 e 9...".

**La corsa usa e getta non serve.** Dopo `wear off` lo stato è quello da cui l'autore ha già preso le sei viste e gli occhi, e il ritorno a 1,62 lo prova il test in mondo (`HeavyFrameGameTests.java:239-240`). È solo testo: nessuna corsa da rifare.

**Dove scriverlo.** Nel file del ramo, non nella bozza `t13/bozza` da cui `unisci.py` rifà la checklist: è indietro di alcune righe (numeri finali, domanda 4), e rigenerarla le perderebbe.

**Come chiarirlo**:

## checklist-2 (minor, in_this_piece, tutte e quattro (documento)): Il passo 17 comincia in fondo alla vasca d'acqua del passo 16, e non rimette il mezzogiorno

`docs/test-in-gioco/m4p3-grafica-pesante.md:193`

- **Che cosa succede.** L'ultima voce del passo 16 porta in fondo alla vasca con `/tp @s 67.5 -60 60.5 180 15` e finisce con "F5 due volte (la prima persona)". Il passo 17 dice "Con il pesante addosso, di giorno e poi di notte, guardalo da dietro e di fronte" senza nessun `/tp`. La persona confronta quindi "Semplice", "Sofisticata" e "Favolosa!" sott'acqua, con la tuta velata e più scura, e i due screenshot chiesti mostrano la vasca. Poi esce dal mondo con l'ora che ha messo per ultima, la notte: se il passo 19 non si fa (il caso di chi non ha mod di grafica), il passo 20 comincia a mezzanotte, e lì si chiede al secondo giocatore quanto si nota una striscia scura di pochi pixel.
- **Prove.** Riga 190 (il `/tp` nella vasca), 192 (F5), 193-197 (passo 17: l'unico `/tp` è quello della stazione, nella voce "Scala"). La riga 80 promette "Ogni passo ti porta dove serve con `/tp`". La vasca della riga 181 ha l'acqua a X 61-74, Z 54-67 e fino a Y -53,11; gli occhi del pesante sono a Y -55,545, la telecamera da dietro in (67,5; -53,99; 66,3) e di fronte in (67,5; -57,10; 54,7): tutti e tre in acqua. Il ciclo del giorno è fermo (riga 96), e dopo la riga 182 nessun comando rimette il mezzogiorno in quel mondo. L'autore ha provato il passo 17 altrove, all'aperto, a 42,5/-7,5 e 0,5/0,5 (le corse `semplice` e `favolosa`).
- **Smentite provate.** Sott'acqua la tuta si vede ancora (l'ho guardata nello scatto `16-acqua` dell'autore), quindi un disegno rotto si noterebbe lo stesso, e una persona attenta esce dalla vasca: per questo è minore. Il passo 19, se si fa, rimette il mezzogiorno, perché rifà i passi 8 e 9.
- **Rimedio.** All'inizio del passo 17: "Allinea con `/tp @s 0.5 -60 60.5 180 15`" (lo stesso posto dei passi 15 e 16, fuori dall'acqua). In fondo, prima di "Salva ed esci dal mondo": `/time set noon`. La tiene la rilettura dei passi in ordine, con posto e ora scritti alla fine di ognuno.
- **Cambia un pixel**: False. **Fiducia**: high

**Secondo lettore**: confirmed, minor, da correggere prima dell'unione: True. Vero alla lettera, in tutte e due le parti.

**Il posto.** L'ultimo `/tp` prima del passo 17 è quello della riga 190, in fondo alla vasca, e la riga 192 rimette solo la prima persona. Per la voce "Grafica" il passo 17 non ha nessun `/tp` (il solo è alla riga 195, per la stazione), mentre la riga 80 dice "Ogni passo ti porta dove serve con `/tp`". Ho rifatto i conti:
- l'acqua va da X 61 a 74, da Z 54 a 67, fino a Y -53,11;
- gli occhi sono a Y -55,545;
- la telecamera è a (67,5; -53,99; 66,3) da dietro e a (67,5; -57,10; 54,7) di fronte.

Sono tutti e tre in acqua. Lo scatto `16-acqua` dell'autore mostra la scena: tuta leggibile ma velata, attorno vetro e acqua. L'autore ha provato il passo 17 all'aperto, a 42,5 e a 0,5 (`passi.txt` di `favolosa` e `semplice`). Nessuna decisione scritta vuole la vasca.

**L'ora.** Dopo la riga 182 nessun comando rimette il mezzogiorno in `prova-4p3`, e il ciclo del giorno è fermo (riga 96). Chi segue "di giorno e poi di notte" esce di notte. Senza il passo 19, il 20 comincia a mezzanotte e chiede quanto si nota una striscia scura di pochi pixel. Con il 19, è il passo 7 rifatto, quello degli occhi di giorno, a cominciare di notte.

Resta minore: in acqua la tuta si vede, "il disegno non cambia" resta vero, e una persona attenta esce dalla vasca da sola. Da solo non fermerebbe l'unione. Va corretto adesso perché è la stessa pagina e la stessa correzione del rilievo 1, e una correzione successiva può arrivare a prove già fatte.

**Sul rimedio**: Giusto, completo e piccolo.

**Il posto va bene.** 0,5/60,5 è libero: il vetro dei passi 15 e 16 sta a X 36-45 e 60-74, il letto a X 20. Ho disegnato le due viste da lì, con inclinazione 15: da dietro la tuta sta tutta nello scatto (`230x299+365+236`), di fronte arriva giusto al bordo in basso (`254x306+353+234`). È anche la vista adatta al braccio in prima persona, la stessa inclinazione del passo 13.

**Non rompe nulla.** Il passo 18 sta in un altro mondo e si mette l'ora da sé; il 19 e il 20 vogliono il giorno.

**Una forma più corta**, che copre tutte e due le cose e aggiunge il comando della notte, che oggi il passo non dice: "Allinea con `/tp @s 0.5 -60 60.5 180 15` (fuori dalla vasca). Con il pesante addosso, di giorno e poi di notte (`/time set midnight`; alla fine `/time set noon`), guardalo da dietro e di fronte...".

È solo testo, da scrivere nel file del ramo: nessuna corsa da rifare.

**Come chiarirlo**:

## Minori rimandati


## Visti e lasciati

- m4p3-grafica-pesante.md:57, "i passi da 2 a 9 sono stati provati": vero passo per passo; che non lo siano nell'ordine sta già nel primo rilievo, e corretto quello la frase regge.
- m4p3-grafica-pesante.md:96, "sulle due 1.20.1 anche quelli della portata di secchi, barche e pennello": su 1.20.1-forge il solo aggancio nuovo è quello del pennello (gli altri stanno nel mixin di Fabric); la frase parla delle due insieme e non cambia nulla per chi prova.
- m4p3-grafica-pesante.md:17, "ne copre circa la metà": si può leggere dello schermo o del telaio di oggi; il conto del design (8,3 % contro 15,8 % dello schermo) la rende vera, ed è una questione di parole.
- m4p3-grafica-pesante.md:16, 18 pixel a 5 blocchi e una ventina a 10-12: il mio conto, mirando all'elmo, dà 24, 30 e 26; è lo stesso ordine, e il testo dice "circa" e "numeri calcolati".
- m4p3-grafica-pesante.md:156, anche il passo 11 non ha un `/tp`: la persona resta davanti alla stazione, il pesante ci sta, e l'inventario si vede uguale.
- m4p3-grafica-pesante.md:186, "Fai uno screenshot" della cecità non dice di quale delle due tute: vanno bene tutte e due, il testo dice come si vedono.
- m4p3-grafica-pesante.md:205, `/kill` "toglierebbe anche i telai": il server li ricrea entro una decina di secondi, ma non ripeterlo resta il consiglio giusto, perché cambierebbe la misura.
- Lo scatto `occhi-giorno` ha accanto altri due pesanti che al passo 7 non ci sono o stanno dall'altro lato: la riga 65 avverte che lo sfondo può essere diverso, e il passo guarda solo gli occhi.
- Il salto della telecamera, la testa che esce dalla schiena, le cosce davanti alla finestra, la cecità tutta nera, l'inventario che non contiene il pesante: voluti o accettati dal design §14.8 e §14.13, e la checklist lo dice nei passi.
- La domanda aperta sul piano del servizio esterno e la frase sui server dedicati: escluse dall'incarico.

## Controllati e giusti

- m4p3-grafica-pesante.md:96-233: percorsi in ordine tutti i passi, una volta per versione, con tuta, mano, inventario, modalità, ora, posto, F1 e F5; a parte i due rilievi ogni passo trova ciò che gli serve, e F1 e F5 tornano sempre pari.
- m4p3-grafica-pesante.md:78-80, 193-203, 226: una quarantina di scritte del gioco confrontate con i file di lingua italiano e inglese delle due versioni (menu, opzioni, rete locale, effetti, risposte in chat): tutte giuste, compresa "Allow Cheats" contro "Allow Commands".
- m4p3-grafica-pesante.md:102-106: a 6 blocchi il pesante sta intero nello schermo (righe 239-515 da dietro a 20 gradi, 237-527 di fronte a -20), a 4 il bordo in basso lo taglia; il telaio di oggi a 4 è alto 276 pixel contro 277.
- m4p3-grafica-pesante.md:107-112: il tetto è di 170 blocchi e lascia cinque blocchi liberi; il clic per rientrare arriva sul pesante.
- m4p3-grafica-pesante.md:116-119: nelle tre viste i due pesanti stanno dal lato scritto e interi; il nudo ha la cella carica perché nasce da `wear` e V, non da `place`.
- m4p3-grafica-pesante.md:136-138 (senza tuta addosso): dal pilastro 184 pixel accesi in 56x14+452+275, da terra a tre blocchi 0, più lontano al più 8.
- m4p3-grafica-pesante.md:139-142 (senza tuta addosso): le luci elencate di fronte e di spalle sono quelle che il disegno accende, nessuna in più; di tre quarti il pesante con i pezzi non ne ha.
- m4p3-grafica-pesante.md:15: con i pezzi montati le piastre coprono sensore e spie da ogni lato, a 4 e 8 blocchi, da terra e da 4,455 (48 viste per altezza e distanza ogni 15 gradi); senza pezzi si vedono quelle scritte e mai le spie delle braccia.
- m4p3-grafica-pesante.md:16, 226: con la testa dritta 0 pixel fino a 6 blocchi e al più 8 oltre; con la testa verso chi guarda 0 a 4 blocchi, poi si vedono fino a 12.
- m4p3-grafica-pesante.md:154 e client/BuildLook.java (22 px per blocco): il pesante gira nel riquadro della stazione senza toccarlo, raggio 38,2 pixel su 46, altezza 108,3 su 110.
- m4p3-grafica-pesante.md:161: il torso tolto con Maiusc e clic non finisce in mano, e il clic dopo fa entrare: è ciò che la corsa `resto` dell'autore ha controllato.
- m4p3-grafica-pesante.md:180-182: i `/fill` della galleria e della vasca stanno nel limite del comando e non toccano gli altri posti; il clic sul letto dagli occhi a 4,455 arriva sul letto; il rifiuto è in frame/SuitRestrictions.java:35 e la discesa dalle cavalcature in frame/SuitTick.java:163-166.
- m4p3-venti-telai/pack.mcmeta e data/venti/{functions,function}: formato 15 con 15-48, le due cartelle per le due versioni con lo stesso contenuto, venti posti per funzione, colonna di 10 blocchi, `return 1`; una seconda esecuzione trova i posti presi e il conteggio a 60 blocchi resta 20.
- m4p3-grafica-pesante.md:207-218: `/reload` prende il pacchetto nuovo, le risposte delle due versioni sono quelle scritte, il calo e i millisecondi tornano con l'esempio (100 e 80 danno 0,20); i venti pesanti negli scatti dell'autore sono tutti interi.
- m4p3-grafica-pesante.md:201: "quasi le stesse facce": 2824 contro 2672 con i pezzi.
- m4p3-grafica-pesante.md:39: i test nuovi per classe (13, +1, +1, 2, +1, +3, 2) tornano con il sorgente confrontato con la base.
- m4p3-grafica-pesante.md:5: i quattro jar della parte pesano fra 1,50 e 1,52 MB, quelli di main fra 1,18 e 1,20.
- m4p3-grafica-pesante.md:92, 244: le due righe della mod esistono (client/SuitDraw.java:98, SuitRendererImpl.java:158); le cinque righe note ci sono con il livello scritto nei log delle sedici corse finali, e le altre che ci sono vengono dal gioco, dai loader o dall'ambiente di sviluppo, nessuna dalla mod.
- m4p3-grafica-pesante.md: tutti gli scatti nominati esistono, e quelli degli occhi, della fila e dei pugni mostrano ciò che i passi 4, 7, 8 e 14 dicono.
- m4p3-grafica-pesante.md:21, 224: i rimandi al passo 24, al punto 11 della nota e alla riga 24 della 4p-1, e al punto B e ai passi 13 e 15 di m4d-grafica.md, portano dove dicono.
- m4p3-grafica-pesante.md:241: il numero di screenshot chiesti per passo è quello dei passi.
- m4p3-grafica-pesante.md:250-255: nessuna delle quattro domande ha già una risposta in §3.12, §14.1 o regole.md; la domanda 4 dice le stesse cose di §3.11 e §15 (sei fori per spallaccio, contati nello scatto) e il README ha la sezione Crediti.

## Non controllati

- I passi con i jar di produzione, a partire dal passo 1: lo dice il primo avvio di ognuno dei quattro jar sul PC.
- I puntini lungo i bordi e i fotogrammi al secondo su una scheda grafica vera: li dicono il passo 6, fatto senza tuta addosso, e il passo 18 sul PC.
- Il secondo giocatore e lo spettatore (passo 20): ho rifatto solo i conti delle viste e degli occhi; la striscia della testa da 35 gradi in su l'ho presa dal rapporto del Task 13 senza ricalcolarla. Lo chiude una partita in rete locale con due client.
- La stazione con la scala dell'interfaccia a 3 e 4 (passo 17): nel cloud solo la 2; basta uno scatto con una finestra più grande.
- Le mod di grafica (passo 19): nel cloud non ci sono; lo dice il PC del proprietario.
- La frase sui server dedicati alla riga 53: la controlla chi coordina, con l'esito dei quattro server in corso.
