# Task 6 — Chi guarda (una prova da buttare): rapporto

**Stato: finito**, 1° gennaio 2027, 05:35 UTC; due ore, con le attese. Clone
`<scratchpad>/m4e2/cloni/guarda`, ramo `m4e2-guarda`, BASE `27a1edfc340bb6fff696a02d986e99e55a23e9b5`. Nessun
commit: il codice è da buttare, e resta come patch. Prove in `task-6-prove/`; registri, log e dieci film da riguardare (gli altri
occupavano 11 GB e li ho tolti) in `<scratchpad>/m4e2/t6/`.

## In breve

- **Un altro che entra si vede bene**, sui due telai, su 1.21.1-neoforge, 1.20.1-forge e 1.21.1-fabric. Dal primo fotogramma la tuta
  sta al posto del telaio, dritta, a gambe ferme; si apre e si richiude una volta in dodici tick; chi ha cliccato sparisce da dove
  era in quello stesso fotogramma. Niente scivola.
- **Uscendo**, o morendo, resta una tuta sola, il telaio, dritto e nello stesso posto.
- **Una cosa da decidere** (sotto, "Il fotogramma in mezzo"): circa un cambio su cento ha un fotogramma disegnato fra un pacchetto e
  l'altro. §23.3 dice che può capitare. Dura un fotogramma solo e sta al posto giusto; ma nell'ingresso nel pesante si vede il
  giocatore fra le gambe del telaio ancora chiuso, e all'uscita telaio e tuta ci sono insieme, che §23.1 vuole mai.

## Come si guarda

- Il giocatore finto è quello dei test in mondo (`GameTestsImpl`), con un nome e la sua pelle. Lo muove un comando da buttare,
  `/guarda`, con un copione a tick contati.
- **Il clic** passa da `ServerGamePacketListenerImpl.handleInteract`, la strada di un clic vero, che arriva a `FrameEntry.enter`. Ogni
  tick vale come quello di un giocatore connesso: prima si sposta, poi, dopo i livelli, `doTick()`, come fa la sua connessione.
- **Quando cade il clic conta.** Appena prima del tick i pacchetti del gioco arrivano subito dopo il nostro annuncio, e coprirebbero un
  difetto; appena dopo, arrivano quasi un tick più tardi. Dalla seconda corsa in poi i clic cadono metà e metà.
- **Il client scrive che cosa disegna** a ogni fotogramma (`guarda.log`), e il numero del fotogramma sta anche sullo schermo, in alto a
  sinistra. Così ogni fotogramma di un film ha accanto la posizione, il corpo, le gambe, la posa e l'apertura di chi si vede.
  Nessun fotogramma del gioco manca dai film.
- I telai sono dipinti di colori che nel mondo non ci sono, per contarne i pixel.

## Che cosa si vede

195 ingressi (171 di un finto, 24 di chi guarda) e 195 uscite (13 morendo), in sei corse, senza contare i guasti messi apposta. In
ogni riga il numero è quello degli ingressi, tutti puliti dove non dico altro: dal primo fotogramma con la tuta, a 0,000 blocchi dal
telaio, corpo e testa a 0,0 gradi dal suo yaw, gambe ferme, in piedi, un solo movimento, e il colpo di chiusura al tick 12. Le righe
una per una sono in `misure/tabella-*.txt`, le strisce in `strisce/`.

| Scena | neoforge | forge | fabric | Che cosa si vede |
|---|---|---|---|---|
| Il finto fermo e che cammina | sì | sì | sì | con la sua pelle e il nome; passa dai punti del comando (`finti-*`, `finto-cammina-*`) |
| Entra da 3 blocchi, di lato e di corsa; visto da davanti, di tre quarti e da dietro | 12 | 12 | 6, solo oggi | corre, e nel fotogramma dopo c'è la tuta al posto del telaio (`oggi-*`, `pesante-*`) |
| Due della stessa corporatura a cinque tick, e insieme, con un telaio fermo in mezzo | 18 | 12 | 12 | ognuna segue il suo conto; il telaio in mezzo **non cambia un pixel** in 2 958 fotogrammi di 21 film (`due-*`) |
| Entra mentre si apre la propria tuta, in terza persona | 24 | 12 | 12 | due movimenti diversi insieme, anche fra telaio di oggi e pesante (`propria-*`); su fabric due hanno un fotogramma in mezzo, qui sotto |
| Entra nuotando | 6 | 2 | 2 | in piedi dal primo fotogramma, sul fondo della vasca (`nuoto-*`) |
| Il passo 15 della checklist: di corsa muovendo il mouse, da fermo, muore | 8 | 8 | 8 | con la testa che si stava girando, lo stesso (`passo15-*`) |
| Entra e corre via; muore a metà dell'apertura | 6 | 4 | 4 | la tuta si apre correndo; morendo resta il telaio, chiuso, e il colpo non cade (`dopo-*`) |
| Da una barca; con armatura e scudo | 4 | 4 | 4 | la barca resta vuota; lo scudo segue il braccio del pesante; uscendo l'armatura torna nello stesso fotogramma (`barca-*`, `vestito-*`) |
| Rete a singhiozzo: il server fermo 0,6 s attorno all'ingresso, poi i tick tutti insieme | 5 | 5 | 5 | in tre, chi corre via si vede dal primo fotogramma già un passo avanti (0,1-0,3 blocchi), perché il passo è arrivato insieme all'ingresso; un'uscita su forge ha un fotogramma in mezzo (`singhiozzo-*`) |

**L'uscita**: il telaio compare nello stesso fotogramma in cui sparisce la tuta, a 0,000 blocchi da lei e con lo stesso yaw; chi esce
gli passa attraverso e si ferma un blocco più avanti (`*-uscita-*`).

**Ognuna il suo movimento**, contato sui pixel (`misure/larghezze-due-a-cinque-tick.txt`): mentre la prima si apre da 150 a 188 pixel la
seconda resta a 149, ferma; cinque tick dopo fa lo stesso, mentre la prima si richiude.

**Il colpo di chiusura** qui non si sente, e si conta dove il client lo suona: uno per ingresso, al suo tick 12. Nessuno per chi è morto
prima. Negli ingressi con l'annuncio tolto apposta nessuno.

## I difetti di prima si vedrebbero

Tre guasti messi apposta con il comando, due ingressi per variante: se qui non si vedessero, il resto non direbbe nulla.

| Guasto | Che cosa si vede |
|---|---|
| senza l'annuncio (`guasto-annuncio-*`) | la tuta compare a 3,4-3,8 blocchi dal telaio, girata di 90 gradi, che corre; scivola, e resta storta di 50 gradi fino all'uscita |
| senza gli slot nello stesso tick (`guasto-slot-*`) | uno o due fotogrammi con il giocatore e basta, né telaio né tuta; uscendo, uno o due con telaio e tuta insieme |
| senza tutti e due, cioè come prima della 4e-1 (`guasto-tutti-*`) | tutte e due le cose |

Il fotogramma vuoto e quello doppio si vedono solo quando il clic cade appena dopo il tick: 6 volte su 6, e 0 su 6 quando cade appena
prima. Chi rifà una prova così non tenga il clic sempre prima.

## Il fotogramma in mezzo

§23.3 lo dice: "l'ordine serve solo per il fotogramma che cadesse fra un pacchetto e l'altro". Nei film è caduto tre volte su 390
cambi, ogni volta per un fotogramma del gioco solo, sempre al posto giusto e dritto:

| | Dove | Che cosa si vede |
|---|---|---|
| fra l'annuncio e gli slot | fabric, ingresso nel pesante, `propria-pesante-pesante-1`, film 45, gioco 3657, 36 ms | **si vede**: il giocatore in piedi fra le gambe del telaio ancora chiuso (`in-mezzo-ingresso-dentro-*`) |
| fra gli slot e il telaio tolto | fabric, ingresso in quello di oggi, `propria-oggi-oggi-1`, film 47, gioco 3150, 55 ms | telaio e tuta insieme. Non sono più "uguali": la tuta è già al tick 1,1 dell'apertura, 0,6 pixel l'elmo e 1,4 le braccia. A occhio non si distingue (`in-mezzo-ingresso-doppio-*`) |
| fra il telaio nuovo e gli slot | forge, uscita, `singhiozzo-corre-3`, film 209, gioco 1381, 31 ms | telaio e tuta insieme, uguali: non si distingue (`in-mezzo-uscita-doppia-*`) |

**Da dove viene.** L'annuncio, gli slot e il telaio tolto (`SuitMotion.announce`, `SuitMotion.sendArmor`, `frame.discard()`) partono in
tre invii separati, e sul client sono tre lavori separati della sua coda. Se la coda si svuota fra l'uno e l'altro il gioco disegna
quel che c'è. L'apertura conta dall'annuncio, non da quando il telaio sparisce: per questo con la 4e-2 i due possono essere diversi.
Su una rete vera, se si perde il pacchetto in mezzo, può durare di più: qui non l'ho provato. Non ho corretto nulla.

**Quanto spesso.** Due finti che entrano ed escono di continuo, senza film, contati dal registro (`misure/conta-dei-cambi.txt`):

| | neoforge, tre corse | fabric | forge |
|---|---|---|---|
| ingressi con il giocatore nel telaio ancora chiuso | 8 su 468 | 0 su 252 | 0 su 252 |
| uscite con telaio e tuta insieme | 3 su 468 | 2 su 252 | 0 su 252 |

Con i film fanno 10 ingressi su 1 167 (0,9 %) e 6 uscite su 1 167 (0,5 %), mai più di un fotogramma. Sette degli otto di neoforge
cadono nei primi venti secondi di ingressi, sei nella stessa corsa; l'ottavo, e due delle tre uscite, mentre un altro programma teneva
occupata la macchina. Un fotogramma né con l'uno né con l'altra, o con la tuta fuori posto: **mai**, su 2 334 cambi. Chi entra e si
guarda in terza persona riceve gli stessi pacchetti: un film di `m4e_shots.sh` che cade per un solo fotogramma di troppo al cambio
potrebbe essere questo [dedotto, non visto].

## Da sapere

1. **Il posto di chi guarda nel passo 15 non mostra l'apertura.** Da lì, di lato, le braccia si aprono verso chi guarda e si vede solo
   l'elmo che sale (`passo15-*`). Per la 4e-2 la checklist lo metta davanti o di tre quarti.
2. **Chi muore con la tuta aperta la lascia chiusa di colpo**, in un fotogramma (`dopo-*-muore-*`). È il telaio piazzato, che è sempre
   chiuso (§23.4).
3. **Chi prende un danno appena entrato fa un passo**: è il gioco, che muove le gambe di chi è colpito. L'ho visto in due film a nuoto
   della prima corsa, in cui il finto affogava. Non c'entra con l'ingresso.
4. **Su 1.21.1-fabric l'annuncio arriva davvero dopo gli slot**, 304 volte su 307, perché passa due volte dalla coda; sulle altre due mai.
   Gira però sempre prima del disegno, e la tuta non si è mai vista fuori posto. Il ritorno al posto del telaio dichiarato in
   `docs/compat.md` non è capitato, nemmeno con il singhiozzo.
5. Per il Task 8: nella checklist l'avviso al passo 15 ("nel cloud nessuna prova può mostrarlo, perché lì il giocatore è uno solo") e in
   §23.8 "non li ha mai provati nessuno" non sono più veri.

**Che cosa non prova.** Il secondo giocatore è finto: nessun client suo, nessuna rete vera né ritardo; i jar di sviluppo; 30 fotogrammi al
secondo senza scheda grafica; nessun suono sentito. Il passo 15, con due giocatori, resta utile, ma non è più il primo a guardare.

## Per riusarla

`git apply task-6-prove/guarda.patch` su un clone di `27a1edf`, poi, dietro `posto.sh` e senza altro che giri:
`CLONE=<clone> bash task-6-prove/strumenti/scene.sh <variante> <cartella> finto singoli-oggi …` (i gruppi in testa allo script). Poi
`tabella.py <cartella>` per le righe, `leggi.py prove <cartella> <uscita> <film>…` per le strisce, `conta.py <cartella>` per i cambi.

## Corse

| Corsa | Variante | Ingressi | |
|---|---|---|---|
| `neoforge-1` | 1.21.1-neoforge | 42 | 36 del finto; qui i clic cadono tutti prima del tick. Le ultime otto scene non sono entrate: il finto rifatto dopo la morte nasceva morto, errore mio, corretto |
| `forge-1` | 1.20.1-forge | 56 | 6 con un guasto |
| `neoforge-2` | 1.21.1-neoforge | 18 | le scene che mancavano, 6 con un guasto |
| `fabric-1` | 1.21.1-fabric | 59 | 6 con un guasto |
| `neoforge-3`, `forge-3` | | 29 e 9 | singhiozzo, barca, armatura, e su neoforge le coppie, il nuoto e la propria con i clic metà e metà |
| `conta-*` | tutte e tre | 972 | senza film, per contare i cambi |

Nessun film ha perso un fotogramma, e nei log nessun avviso della mod (`log-check.txt` vuoto in tutte).

## File e autorevisione

- Nel clone: `frame/Guarda`, `client/GuardaClient`, `mixin/client/GuardaMixin` nuovi, e agganci di una o due righe in `GameTestsImpl`,
  `SuitMotion`, `SuitLayer`, `ExoframeEntityRenderer`, `SuitClosing`, i due init e i due elenchi dei mixin. Niente di tutto questo
  va unito. Gli agganci leggono e scrivono righe: non cambiano che cosa si disegna, tranne i guasti, spenti.
- Nessun test, nessun comando di fine task: il codice è da buttare.
- Due errori miei nella prima corsa, trovati leggendola e corretti: il finto rinato morto, e quello che affogava alla terza vasca. Le
  scene toccate sono rifatte in `neoforge-2` e `neoforge-3`.
- Il grafo non l'ho toccato.
