# Ondata di correzioni, 4e-2 «La tuta che si apre»: rapporto

**Stato: finito** (1° gennaio 2027, 08:54-10:20 UTC). Tutti e dieci i punti sono fatti. `m4e_shots.sh` intera e vera passa, 48 controlli su
48, su 1.21.1-neoforge e su 1.21.1-fabric, dove non era mai girata. Clone `<scratchpad>/m4e2/cloni/ondata`,
ramo `m4e2-ondata`, BASE `3cad9a8870bcdb02fcccfa108f5ba99aac8674a7`, non mandato sul server. Prove in `finale/ondata-prove/`; corse, film e
copie di lavoro in `<scratchpad>/m4e2/ondata/`.

| Commit | |
|---|---|
| `341f488` | tools: i film della tuta che si apre, le braccia aperte troppo a lungo e il telaio rimasto sotto |
| `6d41e05` | frame: l'annuncio non sposta il giocatore locale che il server ha gia' mandato altrove |
| `fb72883` | client: quando cade il colpo di chiusura lo decide un metodo puro, con le sue prove |
| `a9051ea` | test: ogni stato visivo di un pezzo si apre come quello integro |
| `078fddf` | commenti: la posa del modello, il suono che non viene dal server, un pacchetto per giocatore |
| `926a045` | tools: m4e_shots.sh, i tempi e le misure anche di 1.21.1-fabric |

**Conti nuovi, per variante: 624 JUnit (erano 621) e 376 test in mondo (erano 375).** L'ultimo commit viene dopo le corse vere e cambia solo
commenti dello script e README: il codice di `m4e_shots.sh` è lo stesso, confrontato senza i commenti.

## Che cosa c'è, punto per punto

**Gli script**

1. **Il tempo dell'elmo parte dalle luci della schiena** (`film.py`, `course` e `from_behind`), come nel rimedio.
2. **`braccia=<ms>`**, l'ultima voce della riga di un ingresso, dal primo fotogramma con la tuta all'ultimo `apre`; ogni ingresso la vuole
   non oltre 690 o 670. In 152 ingressi giusti è da 400 a 517, e nel pesante da 333 a 517. Quando le braccia cominciano a richiudersi sta
   adesso in «Non prova», e la frase delle pose ferme che lo lasciava ai film è corretta.
3. **Dopo ogni ingresso, sul server, in F non c'è un telaio**: `gone`, il contrario di `standing`, che c'era già; quindici comandi in più. Le
   frasi che promettevano «mai tutti e due insieme» lo dicono delle sole uscite, e per gli ingressi dicono chi prova che cosa.
4. **Un tick prima, un tick dopo, un KO solo o più d'uno, la macchina lenta**: due capoversi in `tools/client/README.md`, dopo la tabella dei
   difetti messi apposta; il criterio, in due righe, anche in testa allo script.
5. **L'elenco dei posti** che tengono i numeri del movimento, o ne vengono: in fondo a `tools/art/README.md`.
6. **Dal triage**: `reference()` porta la riga `ERRORE:` nel `KO`, con la stessa funzione di `film()`; le anteprime misurate una volta sola;
   la riga su `pose/<c>-anteprima`; «le tre esecuzioni».

**Il codice**

7. **`SuitMotion.accept`**: il giocatore locale si sposta solo se è entro 16 blocchi (`LOCAL_RANGE`) dal posto dell'annuncio. Più lontano
   resta dov'è **e guarda dove guardava**: lo yaw fa parte della posizione che gli ha mandato il gioco, e cambiarlo gli girerebbe la visuale.
   Il resto dell'annuncio vale anche per lui.
8. **`SuitClosing.sounds`**, puro: riceve il conto del tick prima (null se non c'è) e il tick in cui la tuta si chiude (vuoto se non c'è);
   `tick` lo chiama e basta. Le prove di `closes` sono rimaste.
9. **`OpeningBonesTest.everyStateOfAPieceMovesTheSame`**: le tre regioni dei quattro stati, e la decalcomania, come `_s0_p1`.
10. **I tre commenti.** Per `NetImpl.sendBundled` ho riletto il gioco [javap]: chi riceve rilascia una copia sua, e chi manda legge il buffer
    senza spostarlo. Il commento dice la ragione che resta: due connessioni, ognuna sul suo thread, non hanno mai lo stesso oggetto.

## Dove un rimedio non bastava, o non era esatto

- **La macchina lenta nel `.csv`**: «due righe uguali, non tre o più» non vale nemmeno nelle corse giuste: di 1 666 disegni del gioco, 1 348
  sono due righe, 166 una e 149 tre. Il README dice «otto volte su dieci; se sono quasi sempre tre o più, la macchina è lenta».
- **L'elenco del rilievo 5** aveva dei buchi: ho aggiunto `openingMargin` di `FrameBuild`, `ROW_X`, `STAYS_MIN`, `OPEN_MAX` e i due test in
  mondo che contano i tick. Un movimento più largo di `openingMargin` non fa cadere nessuna prova, e l'elenco lo dice.
- **Il selettore di F** guarda entro 0,2 blocchi e non 0,5, perché è quello di `standing`: un telaio piazzato sta nel punto esatto.

Nessuna soglia è stata allargata.

## Rosso e poi verde

**`film.py --selftest`.** Rosso sul codice di prima (`film-selftest-rosso.txt`): 63 casi su 137, perché `braccia` non c'è, e fra questi:

```
mezzo secondo di schermo magenta prima della tuta   atteso ms=0    trovato ms=700
```

Verde: `OK film`, in 36 secondi. Poi sette difetti nel codice nuovo, uno alla volta (`film-difetti-selftest.txt`), tutti presi: con il conto
di prima cade quel caso e nessun altro; con `braccia` contata male, da 8 a 25 casi.

**`braccia` nella sequenza** (`braccia-montate.txt`, `braccia-aperte.png`): tre ingressi veri per corporatura, montati con le braccia ferme
al massimo mentre l'elmo si chiude. Con la sequenza di prima passano tutti e 18; con quella nuova cadono tutti e 12 quelli da 300 e da 500
millisecondi in più, e uno dei sei da 200. Sui `.csv` dei 124 ingressi di prima (`conti.txt`), con 300 ne cadono 113, con 600 tutti.
I 39 montaggi sbagliati di prima, rifatti con la sequenza finale (`ingressi-montati-di-prima.txt`), cadono ancora tutti tranne il pesante
senza elmo finché è aperto, come già scritto nel README.

**Il telaio rimasto in F** (`telaio-rimasto.txt`, `telaio-rimasto.png`), nel client vero su 1.21.1-neoforge, con un difetto messo apposta in
una copia (il telaio non si toglie). Il film lo dà per giusto, con i due telai, e il comando nuovo ferma la corsa:

```
ERRORE: comando rifiutato o non riuscito: "execute unless entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-60,z=0.5,distance=..0.2]"
ingresso-1 fotogrammi=180 prima=17 dopo=137 vuoti=0 altri=0 apre=26 largo=106 ms=567 braccia=450
```

**`reference()`** (`osso-sconosciuto.txt`), con un osso che il disegnatore non conosce: prima `A a 0 misura-non-riuscita`, adesso
`… ERRORE: la geometria '…/exoframe.geo.json': l'osso antennaDestra non e' uno della mod`.

**I test Java** (`java-rosso.txt`, `java-difetti-apposta.diff`), su 1.21.1-neoforge, con `accept` di prima e un difetto per ciascuno degli altri
due punti. Cadono i quattro nuovi e nessun altro:

```
SuitClosingTest.whoIsSeenForTheFirstTimeMakesNoSound(): seen for the first time at tick 12 ==> expected: <false> but was: <true>
SuitClosingTest.whoHasNoSuitMakesNoSound(): without the suit at tick 12 ==> expected: <false> but was: <true>
OpeningBonesTest.everyStateOfAPieceMovesTheSame(): STANDARD pieceRightArm_s1_p1 at 50, against pieceRightArm_s0_p1 ==> …
announced_local_player_far_away_stays_there failed … the local player from 16.1 blocks from (-4856598.5, …) …, expected (-4856582.4, …)
```

Il test in mondo prova il giocatore locale e un altro, da 15,9, da 16,1 e da 3 000 blocchi: posto, sguardo, corpo, gambe, posa e conto.

## Le corse vere

Dal commit `078fddf`, da un clone pulito (`sequenza-intera-*.txt`, `csv/`, `misure-corse-intere.txt`):

| | 1.21.1-neoforge | 1.21.1-fabric, la prima volta |
|---|---|---|
| controlli | **48 su 48**, `OK` | **48 su 48**, `OK` |
| durata | 601 s | 606 s |
| `ms`, oggi e pesante | 550-583, 533-584 | 550-633, 500-584 |
| `braccia` | 400-483, 333-400 | 417-450, 334-384 |
| caricamento prima del ritorno | 11 fotogrammi viola | 15 fotogrammi viola |
| pose ferme, pixel sbagliati | al più 5 | al più 5 |

Su Fabric non è caduto nulla; ho guardato comunque i fotogrammi (`strisce-1.21.1-fabric.png`): i due telai si aprono e si richiudono, e
dal Nether, dopo la schermata viola, la tuta compare chiusa. I controlli nuovi passano anche sui film delle due corse intere di prima, 96 su
96 (`ricontrollo-corse-di-prima.txt`). Con questi due sono **152 ingressi giusti**: gli intervalli scritti nello script non si allargano.

## Comandi di fine task

Su un albero con lo stesso `src/` dei commit (`fine-task.txt`):

```
build e collectJar delle quattro varianti: uscita 0
JUnit 1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge: 624 test ciascuna, 0 falliti, in errore o saltati
OK 1.20.1-forge: 376 test obbligatori passati, nessun avviso fuori elenco
OK 1.20.1-fabric: 376 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-fabric: 376 test obbligatori passati, nessun avviso fuori elenco
OK 1.21.1-neoforge: 376 test obbligatori passati, nessun avviso fuori elenco
OK sources, OK jars, OK data, OK art, OK arm_measure, OK passi, OK measure_lib, OK suit_reference: 96 casi, OK film
```

E di nuovo i controlli che non vogliono il posto pesante sull'ultimo commit, `926a045`, a cartella pulita (`fine-task-leggeri.txt`): tutti
`OK`. `src/` non cambia da `078fddf`, quindi build e test restano quelli.

## File cambiati

`tools/client/film.py`, `tools/client/m4e_shots.sh`, `tools/client/README.md`, `tools/art/README.md`; `frame/SuitMotion.java`,
`client/SuitClosing.java`, `frame/FrameSounds.java`, `compat/impl/SuitModelItem.java`, `compat/impl/NetImpl.java`;
`gametest/SuitMotionGameTests.java`, `SuitClosingTest.java`, `OpeningBonesTest.java`. Nulla sotto le risorse, `docs/` o `graphify-out/`.

## Da sapere

1. **Due testi non miei dicono ancora il vecchio.** Design M4 §23.12: il gestore mette al posto «anche il giocatore locale, sempre»; ora è
   entro 16 blocchi. `docs/compat.md:45`: «uno per giocatore, perché su 1.20.1 è un buffer che chi lo riceve rilascia», la ragione che ho
   tolto da `NetImpl`. (La riga 566 il coordinatore l'ha già detta al Task 8.)
2. **Il grafo è indietro**: `SuitClosing.sounds`, `SuitMotion.LOCAL_RANGE`, i quattro test nuovi; in `film.py` `from_behind`; in
   `m4e_shots.sh` `gone` e `said_by`; i capoversi dei README.
3. **`926a045` è venuto dopo gli altri cinque**, che in un clone per le corse finali (`cloni/corse2`) ho visto già ripresi: va preso anche
   lui. Sono solo commenti e README, e nessuna corsa va rifatta per questo.
4. **I film delle due corse** (2,8 GB) sono in `ondata/corse/intera-*`; quando non servono più si possono buttare.

## Autorevisione

- Riletto il diff intero. Corretto prima dei commit: il riquadro di scarto nell'elenco dei numeri (avevo scritto che ogni voce fa cadere una
  prova, e quella no), e la schermata viola, che è di chi torna dal Nether e non di ogni cambio di dimensione.
- Un limite di `braccia`: dice fino a quando un lato è in fuori più di 14 pixel, non quando la braccia è a riposo. Per questo il margine fra
  i giusti (517) e il limite (670) è di 150 millisecondi, e un ritardo più corto lo vede solo `SuitOpeningTest`.
