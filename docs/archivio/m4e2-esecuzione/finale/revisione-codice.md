# Ultima revisione del codice, 4e-2 «La tuta che si apre»

Pacchetto: `codice.diff`, `83ef076..231e2bb`, letto per intero. Gli script (`film.py`, `m4e_shots.sh`, `suit_reference.py`) non li giudico. I
Task 5, 7 e 8 sono ancora aperti: ciò che devono fare non è un rilievo.

**Esito: pronto per l'unione, sì, con una correzione minore di documento. Nessun Critico, nessun Importante, un Minore.**

Segni: **[bytecode]** letto con `javap` nei jar del gioco o della mod; **[fonti]** letto nei sorgenti delle quattro librerie; **[calcolato]** un mio
script di pochi secondi, in `<scratchpad>/m4e2/finale-codice/`.

## Punti di forza

- **Un orologio solo.** Disegno, riquadro, mani, colpo e oggetto in mano leggono `SuitMotion.sinceEntry`, e nessuno tiene un conto suo. Per questo
  i bordi tornano tutti (tabella sotto).
- **La posa è un argomento obbligatorio**: chi disegna una tuta deve dire quanto è aperta. Il braccio in prima persona e l'anteprima, che al
  renderer passano il giocatore locale, non possono aprirsi per sbaglio.
- **Le 39 ossa si riscrivono a ogni passata**, prima di ogni lettura, nelle due versioni della libreria.
- I numeri nel codice, nel file e nella tabella approvata sono gli stessi: li ho confrontati a mano, riga per riga, `snap` compreso.
- Il messaggio del comando e l'annuncio non si fidano di ciò che ricevono, e il server non tiene traccia della prova.

## Rilievi

### Critici

Nessuno.

### Importanti

Nessuno.

### Minori

**1. `docs/compat.md:243` dice il falso su chi apre la tuta.**
- *Che cosa c'è*: «Quanto è aperta la tuta lo dicono i primi due chiamanti, **per ora solo con la prova** di `/exoframe debug opening`
  (`DebugOpening.pose` …)». Era vero dopo il Task 2. Dal Task 4 `SuitLayer.java:59` chiede `SuitMotion.opening`, cioè il tempo dall'ingresso.
- *Perché conta*: è il contratto del renderer, la voce che si apre prima di toccarlo. Chi la legge crede che in gioco la tuta non si apra mai, e lo
  stesso documento dice il contrario alle righe 229 e 283.
- *Come ho provato a smentirmi*: ho cercato la frase altrove (c'è solo lì) e riletto le altre voci nuove di `compat.md` contro il codice: le altre
  tornano. Non è nell'elenco dei minori né fra le righe che il Task 8 nomina.
- *Rimedio*: «…lo dicono i primi due chiamanti: la tuta indossata con `SuitMotion.opening`, il telaio piazzato con la sola prova
  (`DebugOpening.pose`), letti una volta per disegno». Può farlo il Task 8, purché stia nel suo elenco. Nello stesso giro: design M4, riga 1426,
  «`PilotPose` e `PlayerRendererMixin` non cambiano», che §23.6 smentisce.

## Il pezzo intero: che cosa ho guardato, e torna

### Un orologio, sei lettori

Chi legge: `SuitLayer.java:59` (disegno), `PilotPose.java:354` (oggetto in mano), `SuitMotion.mayBeOpen` (riquadro), `SuitHands.java:59` e
`FirstPersonArm.java:228` (mani), `SuitClosing.java:62` (colpo). Il contatore cresce in `ClientLevel.tickNonPassenger` e in `tickPassenger`, prima
del tick dell'entità; l'evento di fine tick viene dopo [bytecode, quattro jar].

| Bordo | Disegno e oggetto | Riquadro | Colpo |
|---|---|---|---|
| annuncio, primo tick | chiusa (conto 0) | largo subito | no |
| dodicesimo tick, conto 11-11,99 | ancora aperta | largo | no |
| tredicesimo, conto 12 | `REST`, la stessa istanza | stretto | sì, alla fine di quel tick |
| pausa | ferma: contatore e frazione di tick fermi | com'era | non si ripete |
| più tick in un fotogramma | salta delle pose | concorde | uno, perché l'evento scatta a ogni tick |
| `play` a metà | riparte da chiusa | largo | uno, 12 tick dopo; il conto di prima non conta |
| `debug opening` tenuto, entrando o uscendo | resta a quella percentuale, oggetto compreso | largo | cade lo stesso al suo tick |
| morte, uscita a metà | la tuta non c'è più | quello del gioco | no |
| rinascita, altra dimensione, fuori vista e ritorno | oggetto nuovo: chiusa | stretto | no, vale infinito anche il conto di prima |
| dietro la telecamera e ritorno | stesso oggetto, il conto va avanti | concorde | sì, al suo tick |

[calcolato, `clock.py`] Un modello dei lettori su 4 000 sequenze a caso (ingressi, uscite, `play`, `off`, percentuali, pause, più tick per fotogramma,
oggetti nuovi): mai una tuta aperta con il riquadro stretto, un colpo solo per ogni ingresso intero, e al colpo l'ultimo pezzo è chiuso.

La figura dell'inventario usa sempre la frazione 1 [bytecode]: è avanti di meno di un tick sul mondo, oggetto compreso. Non si vede.

### Chi disegna una tuta, e le ossa

- I posti sono quattro: `SuitLayer`, `ExoframeEntityRenderer`, `SuitPreview` (sempre `REST`) e `FirstPersonArm` (`renderArm`, sempre `REST`).
- In tutte e quattro le librerie `defaultRender` e `reRender` chiamano `preRender`, e quindi `applyBaseTransformations`, prima di leggere un osso
  [fonti]. `updatePosition` e `updateRotation` segnano l'osso come cambiato, e `tickAnimation` riporta indietro solo quelli non segnati.
- Casi cercati apposta: un'eccezione a metà disegno (il disegno dopo riscrive tutto, e il campo torna a `REST` nel `finally`); F3+T (ossa nuove, a
  zero); un osso che manca (si salta); la passata delle luci (stessi numeri). In nessuno resta la posa di un'altra tuta.
- La scala non la tocca nessuno, e le ossa fuori dalle 39 non le muove nessuno.

### Server e client di età diverse, entità sconosciute, molti giocatori

- **Server nuovo, client della 4e-1**: `suit_motion` è identico. `debug_opening` il client non lo conosce: su 1.21.1-neoforge l'invio si salta
  (`NetImpl.sendToPlayer`), altrove il pacchetto si ignora; e parte solo se un operatore usa il comando.
- **Server della 4e-1, client nuovo**: la tuta si apre, perché basta l'annuncio. Server più vecchio: nessun annuncio, tuta chiusa.
- **Entità che il client non conosce**: `accept` dà falso, per tutti e due i messaggi. Un identificativo non indica mai un'altra entità in un altro
  mondo dello stesso server.
- **Molti giocatori**: un pacchetto piccolo per ingresso a chi è entro 160 blocchi; sul client, a ogni tick, una lettura e una scrittura in una mappa
  per giocatore in vista. Le mappe sono concorrenti: vanno bene anche alle mod che leggono il riquadro da un altro thread.

### Altre mod, rispetto al pezzo di prima

- **`LivingEntity`**: due `@Shadow` e un'interfaccia in più in un mixin che c'era già, solo client. I campi esistono, privati e con quei nomi, nei
  quattro jar del gioco, e li scrive solo `updateSwimAmount`; nei quattro jar della mod, costruiti dal clone del Task 4 che ha lo stesso `src/`, sono
  rimappati giusti [bytecode]. Due mod possono leggere lo stesso campo privato: nessun conflitto nuovo.
- **`PlayerRenderer.scale`**: passa anche la frazione di tick. Una mod che ferma quel metodo prima della coda toglieva già il sollevamento del pilota;
  adesso, in più, l'oggetto del pesante può restare indietro di meno di un tick, per 0,6 secondi.
- **La libreria**: chi ascolta l'evento prima del disegno può ancora muovere le ossa, ma la passata delle luci le riscrive. Nessun uso noto.
- **Chi sostituisce il disegno del giocatore** non mostra la tuta, come prima; il colpo di chiusura si sente lo stesso, come già il suono d'ingresso.

### I margini del riquadro

[calcolato, `extent.py`, dalla geometria] Da ferma la tuta arriva al più a 1,797 e 2,202 blocchi dal centro, in ogni stato dei pezzi e in tutti i
dodici tick; il riquadro copre 1,80 e 2,20. In alto 3,29 su 3,47 e 5,12 su 5,45.

## Che cosa le prove non vedrebbero

Un difetto plausibile per parte, che passerebbe JUnit, test in mondo, `check_jars.sh` e `m4e_shots.sh`. **Nel codice di oggi non ce n'è nessuno**:
ognuno l'ho controllato leggendo. Non sono rilievi.

| Parte | Il difetto che passerebbe | Perché | Costo di una prova |
|---|---|---|---|
| `SuitOpening` e `suit_opening.json` | lo stesso tempo sbagliato nei due, per esempio le braccia che si raddrizzano fra 6 e 8 invece che fra 5 e 8 | il JUnit confronta i due fra loro, il riferimento legge lo stesso file; a parte sono fissati solo i massimi e i tick di chiusura | nessuna: la tabella approvata si confronta a occhio, e oggi torna |
| `OpeningBones` | le piastre di un braccio negli stati 1 (danneggiato) o 3 (rotto) legate all'altro braccio | `OpeningBonesTest.java:68` chiede solo che si muovano; i punti si provano su `_s0_p1`, gli scatti sugli stati 0 e 2 | due righe: ogni stato ha lo stesso `Move` di `_s0_p1` |
| `SuitRendererImpl.draw` | nessuno trovato: senza `this.opening` cadono S2 e S3, con la posa in `renderArm` cade S5 | | |
| `SuitLayer` | la frazione di tick sbagliata (0, o un altro dei sei `float` in fila): la tuta va a scatti, venti al secondo | le pose ferme non hanno tempo; i filmati misurano la durata con 50 ms di tolleranza. Oggi l'ordine è giusto [bytecode] | si vede a occhio, sul PC |
| `PilotPose` | `onScale` che non annota la frazione di tick: lo scudo segue a scatti il braccio del pesante | il JUnit prova la trasformazione, non gli agganci; nessuna sequenza ripetibile ha un oggetto nell'altra mano | come sopra |
| `SuitClosing.tick` | chi si vede la prima volta che parte da 0, o il suono nel posto di chi ascolta | il giro non ha un test, e nel cloud non si sente | un metodo puro (minore del Task 4, sotto) |
| `cullingBox` | nessuno trovato nei numeri; che il gioco lo chieda davvero non lo prova nessuno, ma l'aggancio è quello di prima | | |
| `SwimPose` e il mixin | un solo campo azzerato, o la chiamata tolta da `accept` | su un server il mixin non c'è; `check_jars.sh` guarda i nomi; l'ingresso a nuoto è stato filmato una volta e non è in nessuna sequenza | il passo 11 della checklist, che il Task 8 riscrive: tenerlo |
| `debug opening` | `off` che non arriva a chi si è allontanato (sotto) | il test guarda a chi parte il messaggio, non chi aveva avuto quello di prima | non serve: è un comando di prova |
| `check_jars.sh` | il solo `swimAmount` mancante su NeoForge | sta dentro `swimAmountO` | vedi il triage |

## Non giudicato

- **Chi entra planando con le elitre** compare disteso per uno o due tick, finché il server non spegne il volo; **chi entra nell'affondo del
  tridente** gira finché l'affondo dura, al più un secondo. §23.8 nomina solo chi nuota o va a carponi, e prima era uguale.
- **Il fotogramma fra un pacchetto e l'altro**, con telaio chiuso e tuta già un poco aperta insieme: §23.3 lo ammette, l'apertura si conta
  dall'annuncio per progetto (§23.4), e il Task 6 l'ha misurato (3 cambi su 390). Se va detto fra i limiti lo decide il Task 8.
- **La prova di `debug opening` è del giocatore, non della tuta**, e chi si allontana oltre 160 blocchi senza perderlo di vista (un server
  con la vista oltre 10 chunk) non riceve `off`: lo vede aperto finché non lo perde. Riguarda solo chi prova, ed è scritto fra le trappole.
- **Un pacchetto di risorse con ossa girate** in quelle 39 perderebbe il giro, perché la rotazione si scrive da zero: i documenti parlano solo di
  ridipingere, e due test vietano ossa girate nella geometria della mod.
- **L'attributo `scale` di 1.21.1**: i margini del riquadro non crescono con lui. Era già così per la tuta chiusa.
- **Chi passa a spettatore nei 0,6 secondi** sente il colpo senza vedere la tuta: vuole un operatore, e dura un istante.
- **Chi muore con la tuta aperta** lascia un telaio chiuso di colpo; **l'uscita con `exitHoldSeconds` a 0** tronca l'apertura: §23.4 li dice.
- **L'elmo nello spallaccio** a testa molto girata: §23.8 lo dichiara.
- **Quale suono, e quanto forte**: si decide a orecchio sul PC (§23.4). Per la checklist: con i sottotitoli accesi i due candidati si leggono uguali,
  come un blocco posato (`subtitles.block.generic.place`, nei file delle due versioni).

## Triage dei minori

| Minore | Verdetto | Perché |
|---|---|---|
| Task 1, `tools/client/README.md`: la misura contro le anteprime fatta una volta sola | può restare al Task 8 | è una frase |
| Task 1, `selftest()` lunga | **può restare** | nessun effetto su chi la lancia |
| Ruling P1, le prove sul codice vero | resta valido | il cancello è passato |
| Ruling P2, la soglia mai sopra 70 | **superato** | misurata e fissata a 10; un osso dimenticato ne dà almeno 17 |
| Task 2, `README.md` senza `debug opening` | può restare al Task 8 | documento |
| Task 2, il commento di `SuitModelItem.java:44` | **correggere ora** | è in `src/`: il Task 8 tocca solo documenti, e le corse del Task 7 vogliono il codice finale |
| Task 2, `debug opening` dalla console senza un test | **può restare** | `m4e_shots.sh` lo dà senza un giocatore, via RCON, a ogni corsa di `pose`: se il ramo si rompe la corsa si ferma |
| Task 4, il limite «chi entra nuotando» in `compat.md` | Task 8 | con la voce (riga 563) cambiano anche «Restano tre casi» (562) e «Il primo caso si è visto nel client vero» (567) |
| Task 4, `SuitClosing.java:62-66` senza un test | **correggere ora** | è il solo lettore dell'orologio con una memoria sua, e nessuna prova ripetibile lo guarda: il conto dei colpi è stato fatto una volta, con una copia strumentata |
| Task 4, `check_jars.sh`: `swimAmount` dentro `swimAmountO` | **può restare** | su NeoForge i nomi sono gli stessi in sviluppo e in produzione: uno sbagliato fermerebbe già il client di sviluppo |
| Task 4, il Javadoc di `FrameSounds` («tutti dal server», il rimando a `SuitClosing`) | **correggere ora** | come `SuitModelItem`: una riga in `src/`, nella stessa ondata |
| Task 4, la mano del pilota con `play` in prima persona | Task 8 | una riga di checklist |
| Task 3, `pose/<c>-anteprima` da sola non prova che le due prove fossero in corso | può restare (strumenti) | lo prova `pose/<c>-braccio` della stessa corsa, con le stesse due prove; basta un commento |
| Task 3, `reference()` butta la riga `ERRORE:` | può restare (strumenti) | il controllo cade lo stesso, con `misura-non-riuscita`; chi lo lancia perde solo il perché |

Da aggiungere all'elenco del Task 8: il Minore 1; e `docs/compat.md:47`, «Che cosa vede un altro giocatore non l'ha ancora filmato nessuno», che con il
Task 6 non è più vero (il suo rapporto nomina la checklist e §23.8, non questa riga). Se l'ondata apre `OpeningBonesTest`, le due righe sugli stati 1 e
3 valgono la spesa.

## Verdetto

**Pronto per l'unione: sì, con correzioni minori.** Il codice fa ciò che chiedono §23.4-§23.9 e le decisioni del piano: a ogni bordo i lettori
dell'orologio sono d'accordo, nessun disegno può ereditare la posa di un altro, e un client o un server di un'altra età non si rompono. Resta una frase
falsa in `compat.md`, e tre minori di poche righe in `src/` da prendere prima delle corse finali.

## Come ho lavorato

Solo lettura del checkout; `javap` sui quattro jar del gioco e sui quattro della mod; le fonti delle quattro librerie; due script di pochi secondi, a
priorità minima. Niente Gradle, client o server: i 621 JUnit, i 375 test in mondo e i filmati li prendo dai rapporti dei task.
