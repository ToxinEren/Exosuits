# Task 8 — Checklist e documenti: rapporto

**Stato: i testi sono finiti, con `@@` dove vanno i numeri delle corse finali** (1° gennaio 2027, 09:35 UTC). Clone
`<scratchpad>/m4e2/cloni/documenti`, ramo `m4e2-documenti`, BASE `06c9ca5`, non mandato sul server.
Prove in `task-8-prove/`; copie di lavoro in `<scratchpad>/m4e2/t8/`.

| Commit | |
|---|---|
| `1a3a084` | docs: la tuta che si apre in README, compat.md, grafica e checklist di prima, i numeri finali ancora da mettere |
| `eb7d0f0` | docs: la checklist della 4e intera, e il design M4 §23 con la 4e-2 fatta |
| `ca533bd` | docs: chi entra planando o nell'affondo del tridente, fra i limiti; che cosa misura l'elmo negli ingressi filmati |

Nessun codice, nessuno script: `src/` è l'albero della BASE (`ec69df5`).

## Che cosa c'è

- **La checklist** (`m4e-animazioni.md`) è quella dei due pezzi, e si fa una volta. I passi tengono i numeri, perché il 12, il 13 e il
  15 li citano altri documenti. I controlli nuovi stanno dentro i passi di prima: 2-4 l'apertura, con i due telai, di corsa, a testa
  girata e con lo scudo; 4 il confronto dei due colpi; 5 la pausa, l'uscita dal mondo e la morte a metà; 7 l'inventario aperto subito;
  10 senza elmo, con un braccio solo e nudi; 11 in piedi; 15 chi guarda sta davanti, e prova anche la morte a metà. Le domande nuove
  sono la 3 (quale colpo, e quanto forte) e la 4 (la velocità).
- **Quanto dura**, contando i comandi con il passo di prima: 1-9 e 17 circa sedici minuti, 10-14 nove, 15 dieci. La tabella dei passi
  li divide così che nessuna variante chieda più di mezz'ora.
- **Il design M4**: §23.3, §23.5, §23.7, §23.8 e §23.12 corretti dove erano falsi, §23.13 nuova, §9 con le domande 19 e 20, le righe di
  §6 e §11 che davano la 4e-2 per futura, `Net` e `FrameEntry.enter` fra le classi (§23.6).
- **`docs/compat.md`**: chi apre la tuta, il nuoto fuori dai limiti, i 16 blocchi, la prova di `debug_opening`; e tre limiti dichiarati
  che non c'erano: l'elmo nella spalla a testa girata, chi entra planando, chi entra nell'affondo del tridente.
- **Gli altri**: `README.md`, `docs/arte/README.md` (una sezione sul movimento scelto), `tools/README.md`, le checklist `m3b`, `m4a`, `m4b`,
  `m4d` e `m4p3`, il design del pesante (riga 35) e il README delle anteprime. Questi ultimi non stanno nell'elenco del brief: li ho
  toccati perché dicevano che l'apertura non c'era, o chiamavano difetto un braccio che si scosta.

## Le prove nel client vero, usa-e-getta

| Giro | Dove | Che cosa | Esito |
|---|---|---|---|
| 1, `prova1.sh` | 1.21.1-neoforge e 1.20.1-forge, server dedicato | i passi 1-14 in ordine, con i comandi della pagina in chat | uscita 0 le due volte, nessun comando rifiutato, `log-check` vuoti |
| 2, `solo.py` | le stesse, **in giocatore singolo** | i passi 2, 5 e 7, con i sottotitoli e l'audio scritto in un file | 1.20.1 intera; su 1.21.1 il rientro nel mondo è mancato per un clic sbagliato dello script |
| 3, `solo2.py` | 1.21.1-neoforge, in giocatore singolo | i passi 1-9 della pagina finale, in ordine | uscita 0 |

**Il giocatore singolo nel cloud si può provare**: un mondo con il solo `level.dat`, e OpenAL che scrive in un file invece di cercare una
scheda audio. Gli attacchi, accanto ai passi, sono in `suoni-*.txt`:

- a ogni ingresso un pistone e un colpo solo, da 0,52 a 0,65 secondi dopo; anche con l'inventario aperto e da una barca;
- Esc a metà: la tuta ferma dietro il menu, e un colpo solo poco dopo la ripresa, sette volte su sette;
- nessun colpo uscendo dal mondo a metà, rientrandoci, morendo con la tuta aperta, o morendo a metà al rallentatore.

**Che cosa le prove hanno cambiato nella pagina.** In creativa E apre un'altra scheda, e la figura è tagliata: il passo 7 passa prima in
sopravvivenza. Su 1.21.1 il gioco taglia la figura sul riquadro, e le braccia che si aprono non si vedono: lo dico. La morte al
rallentatore stava a quattro blocchi dal telaio di prima, e se ne vedevano due: l'ho spostata. A testa girata, di fronte, l'elmo nella
spalla si vede come due piastre che si toccano. Il pilota del pesante si vede, se manca il torso. Dietro il menu di pausa si vedono
solo le piastre ai lati, e su 1.21.1 sfocate.

Le strisce e gli scatti sono in `strisce/`. Ogni comando della pagina è stato scritto in chat almeno una volta (`comandi.py`), e ogni
scritta fra virgolette sta nel file della lingua del gioco o della mod, o è una di quelle composte della pagina di prima (`scritte.py`).

## Ogni attesa nuova, e la riga che la fa vera

| Passo | Riga |
|---|---|
| 1, la risposta di `debug opening off` | `ExoframeCommand.java:222` |
| 2 e 4, una volta sola, l'elmo per ultimo, il colpo con lui | `SuitOpening.java:30` e `:34`, `SuitClosing.java:51` |
| 2, `play` senza pistone; 5, la prova che resta al giocatore | `DebugOpening.java:88` e `:94` |
| 2 e 15, chi esce o muore lascia una tuta chiusa | `ExoframeEntityRenderer.java:75` |
| 4, lo scudo segue il braccio | `PilotPose.java:275` |
| 5, in pausa una volta; fuori dal mondo, rientrando e morendo nessuna | `SuitClosing.java:51`, e il conto per oggetto di `SuitMotion.java:165` |
| 10, l'elmo e poi il torso; un braccio solo; nudi | `FrameInteractions.java:256`, `SuitOpening.java:77` |
| 11, in piedi | `SuitMotion.java:159` |

## Dove c'è `@@`, e che cosa ci va

| Dove | Che cosa |
|---|---|
| `README.md:11` | togliere `@@` se tutto è passato sulle quattro |
| `README.md:35` | i test in mondo di ciascuna variante (375 prima dell'ondata) |
| `docs/compat.md:48`, due volte | togliere `@@` quando `m4e_shots.sh` è passata sulle quattro |
| `m4e-animazioni.md:43` e `:54` | il giorno; a `:54` anche togliere `@@` davanti a "sulle quattro" |
| `m4e-animazioni.md:45` | i JUnit di ciascuna variante (621 prima), i nuovi della 4e-2 (21 prima), i casi di `SuitClosingTest` (4 prima) |
| `m4e-animazioni.md:47` e `:52` | i test in mondo (375 prima), i nuovi della 4e-2 (6 prima), con il nome di quello dei 16 blocchi se è nuovo |
| `m4e-animazioni.md:67` | le sequenze di prima e il server dedicato |
| design M4 `:1307` | il giorno |
| design M4 `:1579` | se a riposo i due Fabric sono uguali al byte |
| design M4 `:1580` | il massimo di pixel sbagliati sulle quattro |
| design M4 `:1581`, due volte | quanti ingressi nelle corse finali; i millisecondi sulle quattro |
| design M4 `:1586`, due volte | JUnit e test in mondo |
| design M4 `:1587`, due volte | le altre sequenze e il server dedicato |

## Fine task

Su `eb7d0f0`, poi solo documenti (`fine-task.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`,
`OK suit_reference: 96 casi`, `OK film`. `names.py`: nessuna riga nuova in nessun file (`nomi.sh`). Build, JUnit e test in mondo non li
ho rifatti, perché `src/` non cambia: restano 621 e 375.

## Da sapere

1. **Il limite dei 16 blocchi è scritto come sarà nell'ondata**, che nel mio clone non c'è: `compat.md:48` e `:566`, design M4 §23.3,
   §23.7, §23.12 e §23.13. Se l'ondata cambia qualcosa (il numero, il test), quelle righe vanno con lei. Lo stesso per i quarantotto
   controlli e gli undici minuti di `m4e_shots.sh`, in `README.md:43`, nella checklist e in §23.13.
2. **Il fotogramma con telaio e tuta insieme all'uscita** non l'ho messo fra i limiti di `compat.md`: a occhio non si vede. Sta nel design.
3. **`docs/memoria/LEGGIMI.md:29`** dice ancora che nessuno ha visto che cosa vede un altro giocatore. E la prova in giocatore singolo,
   con l'audio, potrebbe stare in `come-si-fa.md`: è un modo nuovo di provare i suoni.
4. Lo scatto di riferimento `1.21.1-neoforge-entrato-subito.png` resta buono: con il codice nuovo, a 0 secondi, la piastra destra è
   appena scostata.
5. Il grafo è indietro: i titoli nuovi di `docs/` (§23.13, la sezione di `docs/arte/README.md`).

## Per rifarle

`strumenti/prova1.sh <variante> <cartella>` vuole `client_shot.sh` con i passi `@chat`, `@chatl`, `@giu`, `@su`, `@premi`, `@lascia` e
`@muovi`, in `t8/strumenti/`. `solo2.py <variante> <cartella>`, con `solo.init.gradle`, `mondo.py` e `audio.py`, vuole il `level.dat` di un
server di prova già girato. Tutti dietro `posto.sh`.

# Giro di correzioni 1 (commit `bc45171`, sopra `ca533bd`)

File: `README.md`, `docs/test-in-gioco/m3b-entrare-e-uscire.md`, `docs/test-in-gioco/m4e-animazioni.md`. Nessuna corsa del client.

## I rilievi

1. **`m3b-entrare-e-uscire.md:50`**: i jar della 4e-2 sono quelli con cui `/exoframe debug opening off`, *scritto con la tuta addosso*,
   risponde "Suit opening back to normal".
2. **`m4e-animazioni.md`, passo 3, "Guardandoti intorno"**: prima di V, `/tp @s 0.5 -60 0.5 180 0`.
3. **Quando finisce la prova** (`m4e-animazioni.md`, "I comandi di prova", e `README.md`): anche morendo, cambiando dimensione o uscendo
   dal mondo. Nella checklist c'è anche `play`, che la toglie pure lui (`DebugOpening.java:88`).

## I passi 2-15 riletti con la sola domanda dello stato

La regola che mancava sta ora una volta sola, prima dei passi: il telaio resta dove sta chi esce, girato dove guarda
(`FrameEntry.leaveFrame`), e per questo il passo rimette al posto giusto con un `/tp` prima di V.

| Passo | Che cosa dava per buono | Corretto |
|---|---|---|
| 4, di corsa | l'uscita che si guarda, di fronte, con il pesante al suo posto: W o il mouse della corsa lo spostano | `/tp @s 20.5 -60 0.5 180 0` prima di F5 |
| 5, morire | la tuta, girata di lato dopo il rientro, morendo si raddrizza di colpo: lo si vede negli scatti della prova in giocatore singolo, e il passo 2 chiama difetto un telaio girato | detto lì, e in "Cosa sembra strano" |
| 6, e poi 7 | la barca "davanti a te", e il telaio del 7 dritto, dopo il mouse che il 6 fa muovere | `/tp @s 40.5 -60 0.5 180 35` al posto di "abbassa lo sguardo" |
| 9, il rimedio | si rimetteva la tuta senza dire che prima si muore | "muori lo stesso, e dopo "Rinasci"" |
| 10 | il tasto tenuto più di due decimi di secondo ripete il clic: dalla testa esce anche la cella, e poi non si entra | come rimettere ciò che esce di troppo |
| 12 | il telaio ancora a 80.5 dopo "guarda dritto in basso"; gli oggetti, che si raccolgono solo stando lì | `/tp` prima di V, e "resta dove sei" |
| 15 | che bastasse "senza muovere il mouse" dopo una corsa in cui lo si muove; da dove rientra nel pesante; lo scambio dei ruoli, che rifatto da "Preparate" avrebbe l'uscita rifiutata, perché lì c'è il telaio in cui è morto | `/tp <secondo>` prima di ogni V, e ogni posto scritto; i passi che la tuta fa verso chi guarda, se lui tiene W, non sono un difetto |
| 16, oltre la domanda | 2, 3, 7 e 8 rifatti da soli: il 2 vuole la tuta addosso, il 7 la prima persona e un telaio a 40.5 | i comandi da mettere in mezzo |

Niente da correggere nei passi 2, 7, 8, 11, 13 e 14. Che cosa si ha in mano e la modalità tornano in tutti; al 15 mancava solo "a mano
vuota" per il secondo giocatore.

## Controlli

- **`giro.py`** (`task-8-prove/strumenti/`) legge i passi 2-15 nell'ordine della pagina e segue posto, sguardo, telai e telecamera di chi
  prova e del secondo, come se avessero tenuto W e mosso il mouse ogni volta che il testo lo lascia fare. Su `ca533bd` 24 segni, 12 per
  ciascuno dei due percorsi (1.20.1, e 1.21.1 con la morte al rallentatore): passi 3, 4, 7, 12 e 15. Su `bc45171` nessuno, e nessuno sui
  passi che il 16 fa rifare. Le uscite sono in `task-8-prove/giro-1/`. È uno strumento da buttare, che riconosce le parole di questa
  pagina; le mani, la modalità e i clic di troppo li ho riletti a mano.
- `comandi.py`, `scritte.py`, `nomi.sh`: un solo comando mai scritto in una corsa (il `/tp` nuovo del passo 6), la scritta nuova
  sta nel file della lingua della mod, 0 nomi nelle righe cambiate. `OK sources`. `git diff --check` pulito.
- Le righe con `@@` sono le stesse di prima, agli stessi numeri.

## Da sapere

1. **I quattro `/tp` nuovi dei passi 3, 4, 6 e 12 sono venuti dopo le prove nel client**, e la pagina lo dice. Tre ripetono comandi già
   provati; quello del passo 6 ha di nuovo solo l'inclinazione, che è quella dello scatto della barca vuota.
2. Da qui la pagina si corregge direttamente: `t8/checklist.py`, che l'aveva scritta, resta alla versione di `ca533bd`.

# Secondo giro: i numeri delle prove finali (commit `45a8cd1`, ramo `m4e2-documenti-2`, BASE `e2a9a91`)

File: `README.md`, `docs/compat.md`, design M4, `docs/test-in-gioco/m4e-animazioni.md`. In `README.md` e `docs/` resta un solo `@@`, quello
di `docs/memoria/LEGGIMI.md:24`, che non è mio.

## I numeri

Presi da `task-8-numeri-finali.md` e riletti nei log delle quattro corse di `m4e_shots.sh` (`strumenti/finali.py`, uscita in
`task-8-prove/giro-2/corse-finali.txt`): tornano tutti. I test nuovi li ho contati nei sorgenti (`strumenti/conta.py`, `test-nuovi.txt`).

| Dove | Che cosa c'è adesso |
|---|---|
| `README.md:11`, `compat.md:48` due volte | "sulle quattro varianti" |
| `README.md:35` | 376 test in mondo |
| checklist, "Già verificato" | 1° gennaio; 624 JUnit, nuovi della 4e-2 ventiquattro (`OpeningBonesTest` 4, `SuitClosingTest` 6, gli altri come prima); 376 test in mondo, nuovi sette, con `announcedLocalPlayerFarAwayStaysThere`; 48 controlli sulle quattro; le sequenze di prima, con la 3a su una variante sola |
| design M4 §23 | 1° gennaio 2027 |
| design §23.13 | a riposo uguale al byte sulle quattro; al più 5 pixel sulle quattro; 180 ingressi, 56 nelle corse finali; elmo 533-633 e 500-600 ms; 624 e 376; le altre sequenze, e il server con 34 e 28 controlli |

`braccia` non era nel file dei numeri: nei log delle corse finali è 400-483 e 333-517, dentro il 400-517 e 333-517 che il README degli
strumenti dà per gli ingressi di prima. Nel design c'è l'intervallo di tutti e 180.

## Gli altri punti

- **I 16 blocchi** (`SuitMotion.accept`, `LOCAL_RANGE`): entro 16 si sposta; più lontano resta dov'è *e guarda dove guardava*, e il resto
  dell'annuncio vale anche per lui. `compat.md:48` e `:566`, design §23.3, §23.7 (con il nome del test), §23.12 due volte; §23.13 andava già
  bene.
- **`m4e_shots.sh`**: il comando sul telaio che non c'è più (`compat.md:48`, design §23.7 e §23.13, tabella della checklist), `braccia`
  (§23.5, S7, e §23.13), il tempo dell'elmo contato dalle luci (§23.13). I 48 controlli e i 577-657 secondi restano.
- **`compat.md:45`**: la ragione di un pacchetto per giocatore è quella del commento di `NetImpl.sendBundled`.
- **Passo 10, il secondo braccio**: "mira un poco a sinistra *del centro*, ancora fra le sbarre del petto", e non "a sinistra del petto".
  Da dove sta chi prova il riquadro del telaio finisce a 14 gradi dal centro, 96 pixel su 960x540, cioè sul bordo interno della finestra:
  più in là il clic passa accanto al telaio. Un poco a sinistra il clic è sul lato destro del telaio (`ClickZones.onRightSide`), e il
  braccio torna da dove era venuto [calcolo, non provato nel client].
- **Il colpo di chiusura**: la domanda 3 della checklist e la domanda 19 del design dicono del video del 1° gennaio, con A e B. Nessun testo
  dice che il proprietario ha già scelto.

## Controlli

Su `45a8cd1` (`task-8-prove/fine-task-giro-2.txt`): `OK sources`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`, `OK measure_lib`,
`OK suit_reference: 96 casi`, `OK film`. `names.py` sui quattro file: 0 nelle righe cambiate. `git diff --check` pulito. `giro.py`: 0 segni.
`src/` e `tools/` non cambiano.
