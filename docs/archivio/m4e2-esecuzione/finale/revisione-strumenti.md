# Ultima revisione degli strumenti di misura, 4e-2 «La tuta che si apre»

Pacchetto: `strumenti.diff`, `83ef076..e43fea9`, tutto `tools/` tranne `check_jars.sh`, letto per intero. Il codice Java l'ha già giudicato un
altro: l'ho aperto solo per sapere che cosa misurano gli script.

**Esito: pronto per l'unione, sì, con correzioni. Nessun Critico, nessun Importante, cinque Minori.** Il primo conviene farlo prima delle corse
finali di `m4e_shots.sh` sulle due 1.21.1: è una riga, e senza può bocciare il codice giusto.

Parole: un *disegno* è ciò che disegna il gioco, trenta al secondo; un *fotogramma* è del film, sessanta al secondo. **[contato]** vuol dire letto
nei `.csv` dei film e nei registri che ci sono ancora; **[calcolato]** è un mio conto su quei dati, o con il disegnatore del repository; **[javap]**
letto nei jar del gioco. Gli script stanno in `<scratchpad>/m4e2/finale-strumenti/`. Quello da cui partono gli altri,
`<scratchpad>/m4e2/finale-strumenti/rifai.py`, rifà le classi di `film.py` dai `.csv` dei 124
ingressi giusti, e tornano tutte.

## Punti di forza

- **Una misura che non riesce fa cadere il suo controllo**, per ogni strada che ho seguito: film o scatto vuoto, che manca, di un'altra misura,
  senza vernice, `.csv` vecchio. Un film troncato cade se taglia l'apertura, e passa solo se dentro c'è tutta e mezzo secondo dopo (provato).
- **Gli zeri non sono a vuoto**: accanto a ogni «0 pixel» c'è ciò che dev'esserci, e la propria tuta e il telaio in vista devono essersi aperti.
- Le soglie delle pose ferme sono fondate: 5 pixel sbagliati al più, 10 ammessi, 17 per l'osso più piccolo dimenticato.
- `apre` è stretta dove serve: solo dopo la tuta chiusa, una volta sola, i due lati insieme, con la vernice di quella larghezza.
- I README dicono quasi sempre che cosa non si prova. Quattro rilievi su cinque sono frasi che dicono un po' più, o un po' altro, di ciò che si vede.

## Rilievi

### Critici e Importanti

Nessuno.

### Minori

**1. `tools/client/film.py:290`: in `oggi/ritorno`, sulle due 1.21.1, il tempo dell'elmo parte dalla schermata di caricamento. Un ritorno giusto è
a sette fotogrammi dal rosso.**
- *Che cosa c'è*: `course` conta `ms` dal primo fotogramma che non è `prima` né `vuoto`. Sulle 1.21.1 chi torna dal Nether vede la texture del
  portale a tutto schermo [javap, uguale nei due jar]: è viola, quindi `altro`, con la cima alla riga 0. Il conto parte da lì e non dalla tuta. Su
  1.20.1 quella schermata non è viola, è `vuoto`, e non succede.
- *I numeri* [contato]: in 7 ritorni giusti su 1.21.1-neoforge il caricamento dura 10-15 fotogrammi. In due la telecamera sale ancora dopo che la
  tuta è comparsa, e la cima resta alta per altri 183 e 134 ms: contati da `film.py` sono 383 e 384. Da 450 in poi la cima conta, e a 490 il
  controllo cade. Allungando il caricamento in quei `.csv` [calcolato], un film cade da 19 fotogrammi (ne aveva 12), l'altro da 22 (ne aveva 15),
  gli altri cinque da 31. Su 1.20.1-forge la stessa attesa ne dura 18-23; su 1.21.1-fabric non l'ha ancora misurata nessuno.
- *Perché conta*: il codice giusto cade, e la riga dice che l'elmo è rimasto su mezzo secondo a chi torna dal Nether: si cerca un difetto che non c'è.
- *Il minore rinviato* è questa riga, ma con un'altra causa: la tuta vista nel Nether, nei dieci ritorni, è sempre `prima`, e non fa partire il conto.
- *Rimedio*, una riga: contare dal primo fotogramma con le luci della schiena,
  `next((at for at, scene in zip(when, measured) if 2 * scene.lights >= reference.lights), None)`. Provato sui `.csv`: lo stesso `ms` in tutti e 124
  gli ingressi, 0 nei 10 ritorni, e nessuno cade fino a 90 fotogrammi di caricamento. Nel `--selftest` un caso in più: mezzo secondo di schermo
  magenta prima della tuta.

**2. `tools/client/film.py:287-294`, `tools/client/m4e_shots.sh:586`: quanto restano aperte le braccia non lo guarda nessun controllo.**
- *Che cosa c'è*: `ms` viene dalla cima della vernice, cioè dal solo elmo. Alle braccia si chiede solo di essere chiuse nell'ultimo mezzo secondo del
  film. Ma la testa dello script (`:115`) e il README (`:343`) dicono che si rifiuta una tuta che «ci mette troppo o troppo poco». E le pose ferme
  scrivono di non provare «la corsa che richiude la tuta»: ciascuna delle due metà la lascia all'altra.
- *I numeri* [calcolato]: con le braccia ferme al massimo per un secondo e mezzo in più passano 124 ingressi su 124; con le braccia che si chiudono
  appena aperte, di nuovo 124 su 124. Nei giusti l'ultimo `apre` viene 333-517 ms dopo che la tuta compare.
- *Come ho provato a smentirmi*: con l'elmo già chiuso poteva mancare la vernice. L'ho disegnata: è 0,966 dell'attesa nel telaio di oggi e 0,998 nel
  pesante, e ne bastano 0,95.
- *Perché conta*: resta una guardia sola, il JUnit che confronta il codice con il file. Oggi i numeri tornano con la tabella approvata (confrontati).
- *Rimedio*: una voce in più nella riga, per esempio `braccia=<ms>`, dal primo fotogramma con la tuta all'ultimo `apre`, e in `build_checks` volerla
  non oltre `$to`. Con quel limite [calcolato] passano i 124 giusti e cadono 113 su 124 con 300 ms in più, tutti con 400. Oppure dirlo in «Non prova».

**3. `tools/client/README.md:330`, `tools/client/m4e_shots.sh:4-5`: «mai tutti e due insieme» negli ingressi non si vede.**
- *Che cosa c'è*: entrando, telaio e tuta stanno nello stesso posto e guardano dalla stessa parte. Prima di questo pezzo un telaio rimasto lì si
  confondeva con la tuta; adesso la tuta si apre e lui no, e nel pesante si vedono quattro braccia, come nell'immagine composta da due scatti veri:
  `<scratchpad>/m4e2/finale-strumenti/doppio-pesante.png`.
- *I numeri* [calcolato]: di quel fotogramma `film.py` dice `apre`, 20 su 20, `altri=0`. La vernice non aiuta: lì è 1,13 dell'attesa, e negli ingressi
  giusti arriva a 1,12.
- *Chi lo vede*: con il telaio di oggi `mani-ingresso`, se il telaio resta: da dentro copre tutto il riquadro del braccio, 87 000 pixel. Con il
  pesante nessuno in questa sequenza. L'ordine dei pacchetti lo prova `enterSendsTheSuitBeforeTheFrameGoes`.
- *Rimedio*: dopo `$IN_PLACE` un passo sul server, `execute unless entity @e[type=redstone_exoframes:<tipo>,x=0.5,y=-60,z=0.5,distance=..0.5]`, che
  ferma la corsa se in F c'è ancora un telaio; nei due testi «mai tutti e due insieme» detto delle sole uscite, e una riga in «Non prova».

**4. `tools/client/README.md:372` e `:399`, `tools/client/m4e_shots.sh:173-174`: che cosa pensare quando cadono due o tre ingressi.**
- *Un tick prima* «sta nella tolleranza», dice il testo. Non con il telaio di oggi: cadono 23 ingressi su 62, cioè quasi ogni corsa; nel pesante 2 su
  62. *Un tick dopo*, che il testo non nomina, passa sempre, 124 su 124 [calcolato].
- *Una macchina lenta*: subito sotto il README dice che un ingresso può cadere per un disegno lento, e di rifare la corsa. Se il gioco ne disegna 20 al
  secondo cade un ingresso del telaio di oggi su dieci, a 15 uno su sette: una corsa giusta su due, e due su tre [calcolato]. `client_shot.sh` controlla che non
  manchino fotogrammi al film, non che il gioco tenga i suoi trenta.
- *Perché conta*: chi vede tre KO su sette legge lì che non è l'orologio, e rifà la corsa.
- *Rimedio*: correggere la frase, e aggiungere il criterio: se ne cade uno solo è un disegno lento; se cadono in più d'uno, o ancora la volta dopo,
  no. La macchina lenta si vede nel `.csv`: nel tratto `apre` ogni disegno dura due righe uguali, non tre o più.

**5. `tools/art/README.md:748-749`: «chi ne cambia uno lo cambia nei due posti» non basta.**
- I numeri approvati stanno anche nei punti calcolati a mano del `--selftest` di `suit_reference.py` (`:772`, `:851`), in `SuitOpeningTest` e in
  `OpeningBonesTest`; e da loro vengono, in `m4e_shots.sh`, `LASTS_*`, `WIDE_*`, `STRIPS`, `ABOVE` con `EYES_ABOVE`, `DOCKED_*` e `OWN_*`.
- *Perché conta*: è il primo posto che apre chi deve portare nel gioco un movimento nuovo. Cambia due file, e cadono prove e controlli che non sa
  legati al movimento. È un bene che cadano; manca l'elenco.
- *Rimedio*: una frase con quell'elenco.

## Le cinque domande

**Il difetto più semplice, e la corsa giusta rifiutata.** Le corse giuste sono le quattro intere del Task 5, con i limiti di adesso; per le pose ferme
anche le due intere del Task 3, per i ritorni ogni film in cui il difetto messo apposta non li toccava.

| Controllo | Il difetto più semplice: cade? | Giusti rifiutati |
|---|---|---|
| `<c>/fermo` | `aperta` che non è aperta: sì, 13 e 9 pixel su 50 e 30 | 0 su 8 |
| `<c>/ingresso-*` | non si apre, un vuoto, storta, un braccio solo, si riapre: sì. L'elmo fermo: 124 su 124. Le braccia a metà: 124 su 124, per il solo `largo`. Le braccia troppo a lungo, il telaio rimasto sotto, un tick dopo: **no** (rilievi 2, 3, 4) | 0 su 124 |
| `<c>/uscita-*` | telaio e tuta insieme, una tuta che si rivede: sì | 0 su 48 |
| `oggi/mani-*` | il braccio della tuta subito: sì | 0 su 8 |
| `oggi/indossa`, `oggi/ritorno` | si apre, o compare aperta: sì, dal giro 1 | 0 su 10 ritorni, ma vedi il rilievo 1 |
| `pose`, le file | un osso fermo, la posa di un altro: sì, nel client vero | 0 su 60 |
| `pose/<c>-braccio` | il braccio con la posa della propria tuta: sì, nel client vero | 0 su 12 |
| `pose/<c>-anteprima` | sì per come è fatta; rossa si è vista solo con scatti falsati, mai per un'anteprima aperta | 0 su 12 |
| `pose/buio-*` | le luci senza la posa: sì, `buio-100` | 0 su 12 |

Un ingresso giusto cade se il disegno che precede la tuta dura più di un tick. Nei 124 film il conto era già oltre un tick in uno, nel pesante, che lo
regge [calcolato]; nei registri dei Task 6 e 9 in due dei 72 ingressi di chi gioca [contato]. Stima: fra una corsa giusta su trenta e una su otto.

**Le soglie.** Il film è sempre a 60 al secondo e il gioco ha il tetto a 30 (`client_shot.sh:575`): una macchina più veloce non cambia nulla; una più
lenta, rilievo 4.

| Soglia | Giusti | Sbagliati | Margine |
|---|---|---|---|
| bordi, 14 pixel | primo disegno fino a 9 | già aperta di quattro tick: tutti | se il primo disegno tarda di 33 ms cadono 18 ingressi di oggi su 62, nessuno del pesante |
| `ms`, 490-690 e 470-670 | 533-633 e 500-600 | 8 o 18 tick | 43 e 30 ms in basso |
| `largo`, tre quarti | 89-107 e 63-78, ne servono al più 78 e 58 | senza apertura 14-17 | 11 e 5 pixel |
| vernice, 95 centesimi | almeno 0,979 | senza elmo, di oggi 0,86 circa | buono |
| `OPEN_MAX`, 10 | al più 5 | almeno 17; 70 per tre punti su cento | buono |
| `muove`, metà delle luci | al più 56 | 3258 | largo |

**Che cosa sbaglierebbero insieme il gioco e il riferimento**, e chi lo dice. Le ampiezze: `SuitOpeningTest` e i punti a mano. I perni e la cerniera:
`OpeningBonesTest`, sui file veri. Quando si apre: i punti a mano al 50 %. Quando finisce: `SuitOpeningTest`, e `ms` per l'elmo. Quando comincia a
richiudersi, e con che corsa: nessuno, tranne la tabella approvata, e oggi torna. Il rilievo 2 ne copre un pezzo.

**Chi li lancia fra un anno** si ferma in tre posti: davanti a tre KO su sette (rilievo 4), a un movimento nuovo (rilievo 5) e a una fila di
`misura-non-riuscita` senza un perché (`reference()`, nel triage).

## Non giudicato

- **I film sono di prima dell'ingresso in un pacco solo** (`9d6476c`): con il codice unito li rifà il Task 7, e anche le due Fabric.
- **Un film può avere buchi fino a due fotogrammi al secondo**: era così nella 4e-1. In 286 film ce ne sono tre, di un fotogramma.
- **`M4E_SOLO_POSE=1` vuole ffmpeg**, che alle pose non serve: è scritto.
- **Il riquadro di scarto più largo** non lo guarda nessuno script: sta nei JUnit, ed è del codice.
- **`indossa` e `ritorno` con il solo telaio di oggi**, e gli ingressi solo da dietro: il disegno è lo stesso, e il piano chiedeva questo.
- **Se cambia la grafica i riquadri si rimisurano** (`EYES_*`, `DOCKED_*`, `OWN_*`): come nelle sequenze di prima.
- **`tools/client/README.md:510`** dice ancora «le due esecuzioni»: è una parola.

## Triage dei minori

| Minore | Verdetto | Perché |
|---|---|---|
| Task 5, `film.py:290` | **correggere ora** | è il rilievo 1, con la causa giusta |
| Task 3, `reference()` butta la riga `ERRORE:` (`m4e_shots.sh:639`) | **correggere ora** | il riferimento rifiuta apposta un osso o una voce che non conosce; chi aggiunge qualcosa alla geometria vede fino a dodici controlli con `misura-non-riuscita`, e nessun perché. Tre righe, come `film()` |
| Task 1, la misura contro le anteprime fatta una volta (`README.md:453`) | **correggere ora** | una frase |
| Task 5, `largo` senza un rosso in cui cada da sola | può restare | cade da sola con le braccia a metà, 124 su 124, e al 60 % 114 [calcolato] |
| Task 3, `<c>-anteprima` non prova che le due prove fossero in corso | può restare | lo prova `<c>-braccio`, con scatti fatti dopo e le stesse prove; una riga di commento se si apre il file |
| Task 1, `selftest()` lunga | può restare | nessun effetto su chi la lancia |
| Ruling P2, mai sopra 70 | superato | è 10 |
| Ruling P5, 490 e 470 | regge | un'apertura di dieci tick passa in 37 ingressi su 124, quindi in pratica mai in tutti e 14 |
| Ruling P1, P3 e P4, e i minori dei Task 2 e 4 | non miei | li ha già giudicati `revisione-codice.md`. Per la console: `m4e_shots.sh` dà `debug opening` senza un giocatore a ogni corsa, quindi può restare |

## Verdetto

**Pronto per l'unione: sì, con correzioni.** Le misure sono solide e cadono quando devono; ciò che manca sono una riga di `film.py`, da fare prima
delle corse finali sulle 1.21.1, un conto per le braccia, e quattro o cinque frasi che dicano di più su come leggere un KO.

## Come ho lavorato

Solo lettura del checkout. I `.csv` e gli scatti delle corse dei Task 5, 6 e 9; `javap` su tre jar; script di pochi secondi a priorità minima, tranne
uno, `<scratchpad>/m4e2/finale-strumenti/dentro.py`, che disegna il telaio visto da dentro e ne ha
presi 31. Niente Gradle, client, server o film.
