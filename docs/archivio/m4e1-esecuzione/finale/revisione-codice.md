# Revisione finale del codice della 4e-1

Pacchetto `codice.diff` letto per intero, da `9e1bc38` a `97c6d34`, con i file attorno dove serviva. I fatti del gioco e dei loader li ho letti con `javap` nei quattro jar. Nessuna build, nessun client, nessun server. Su una copia mia `check_sources.sh` dà `OK sources`.

**In breve**: nessun Critico, nessun Importante, un Minore. Il codice può andare alle corse finali.

## Punti di forza

- **L'ordine regge fino al client.** In `FrameEntry` ogni rifiuto torna prima di qualunque invio, e in ingresso, uscita e morte prima parte ciò che compare. Su 1.20.1-forge, la sola variante non ancora filmata, l'annuncio entra nella stessa coda dei pacchetti del gioco e resta in ordine [javap]. Vale anche per 1.21.1-neoforge; il doppio passaggio è solo di 1.21.1-fabric, come dice §23.8.
- **Il gestore è piccolo e copre i casi difficili**: chi cavalca, i pacchetti di un tick divisi in due fotogrammi, uno scivolamento già in corso, l'entità sconosciuta. Il conto per oggetto toglie da sé rinascita e cambio di dimensione.
- **Le mani non possono restare giù.** `SuitHands` non ha uno stato suo: chiede il gesto a ogni tick e smette da sola. L'ho seguito con R lasciato a metà, R oltre la fine, una schermata aperta, V, la morte, la pausa, l'uscita dal mondo e un ingresso con R già premuto.
- **`Handouts` e `PortalArrival`** cambiano poco e in un punto solo. Il registro si aggiorna sempre prima della consegna: non ho trovato una strada che perda o raddoppi qualcosa, a mano, da dentro, da fuori o alla stazione.
- I test sull'ordine leggono i pacchetti veri, con un controllo positivo che impedisce di passare a vuoto.

## Rilievi

### Critici

Nessuno.

### Importanti

Nessuno.

### Minori

1. **Chi entra nuotando compare coricato, e la tuta si rialza in circa 0,65 secondi** — `frame/SuitMotion.java:102-125`.
   - **Scenario.** Un telaio sul fondo di un lago: si può piazzare lì, e chi esce sott'acqua lo lascia lì. Il giocatore ci arriva nuotando di scatto, a mano vuota, e clicca. Il telaio in piedi sparisce, e al suo posto la tuta compare orizzontale e poi si alza. Lo vede chi guarda e chi entra in terza persona; con il pesante sono quasi cinque blocchi di tuta.
   - **Perché.** `accept` raddrizza corpo, testa e gambe, non la posa del nuoto. `PlayerRenderer.setupRotations` corica il modello secondo `getSwimAmount`, che `LivingEntity.updateSwimAmount` fa calare di 0,09 a tick solo da quando la posa cambia: 13 tick per chi entra, uno o due in più per chi guarda, che riceve la posa dal server [javap, 1.20.1-forge e 1.21.1-neoforge]. Lo stesso vale per chi arriva a carponi da un cunicolo.
   - **Ho provato a smentirlo.** `SuitMovement` spegne il nuoto, ma non quel valore; `enter` non guarda né l'acqua né la posa; il clic funziona anche nuotando. La ricognizione lo aveva dedotto (`pilota.md:142`), ma il design, `docs/compat.md` e il piano della checklist non lo dicono.
   - **Perché conta.** Contraddice la promessa del pezzo, "subito dritto". È raro, dura poco, non fa danni e c'era già prima: per questo è minore.
   - **Rimedio.** Ora una riga fra i limiti di `docs/compat.md` e una nella checklist (Task 8): i due campi sono privati, e qui i mixin nuovi sono esclusi. Quello vero sta bene nella 4e-2, che riapre il disegno: `PilotPose.onScale` gira già dopo quella rotazione e può toglierla nei primi tick di un ingresso, con i soli metodi pubblici.

### Che cosa i test nuovi non vedrebbero

Il codice di oggi è giusto in tutti e quattro i casi.

- Una mappa di `SuitMotion.ENTRIES` che confronta per uguaglianza: il rinato erediterebbe il conto (è fra i minori, sotto).
- Gli slot mandati in un'uscita rifiutata (anche questo sotto).
- `SuitHands` che abbassa una mano sola: i film hanno la seconda mano vuota. Resta alla checklist, con lo scudo.
- La posa di chi entra: i film sono sull'erba, il test guarda corpo, testa e gambe.

## Non giudicato

- La tuta che si apre (§23.4-§23.5): è il pezzo dopo.
- All'uscita il telaio prende la direzione dello sguardo e non del corpo: §23.10 lo lascia fuori.
- Su 1.21.1-fabric, con più tick consegnati insieme, chi è entrato e ha già camminato torna un attimo al posto del telaio: dichiarato in §23.8, va nella checklist.
- Chi entra da una barca muovendo il mouse può vedere la visuale tornare indietro: è il secondo teletrasporto del gioco, già nella checklist prevista.
- Chi comincia a vedere chi entra proprio fra l'ingresso e l'invio dopo, al più due tick: su 1.21.1 lo vede scivolare, su 1.20.1 può vederlo spostato per un po'. È come il gioco fa comparire un giocatore dopo ogni teletrasporto breve.
- Al bordo della vista si può vedere il telaio e non ancora chi entra: l'attimo vuoto resta, a una distanza dove non si nota.
- Chi guarda molto sopra il pesante può non vedere la tuta fino al tick dopo, perché il riquadro di chi entra cresce lì: al più 50 ms, in fondo allo schermo, e c'era già.
- Un braccio ancora alzato dal clic di prima, se si è montato un pezzo o una cella meno di 0,3 secondi prima di entrare: è un altro clic, al più due tick.
- Il mantello che ondeggia dopo lo spostamento: è del gioco.
- Il clic destro tenuto che monta ed entra, o entra e usa ciò che c'è davanti: domanda 13 ancora aperta, design del pesante §12.14.
- R che nasconde anche scudo, arco e mappa: lo vuole §23.3.
- In prima persona, uscendo, la mano torna di colpo: §23.3 parla solo dell'ingresso.
- In creativa, con l'inventario pieno, ciò che cade si cancella calpestandolo: regola del gioco, scritta in `docs/compat.md`.
- I dieci secondi valgono anche per gli altri giocatori: è il ruling P6.
- In un pozzo con l'inventario pieno anche in mano, ciò che si butta con Q torna in mano dopo due secondi: si ributta e si continua, e nei conti si finisce entro i dieci secondi.
- Chi arriva da un'altra dimensione dove di lato non c'è posto sale ancora sopra l'ostacolo: limite scritto in §12.14.
- Un errore negli invii di `enter` lascerebbe il telaio visibile accanto alla tuta, perché partono prima di `discard`: non ho trovato nulla che possa lanciare lì.

## I minori rimandati

| Minore | Giudizio |
|---|---|
| Task 6, Javadoc di `FrameAttributes` | **superato**: corretto in `b8239d8` |
| Task 1, le luci non contano nelle uscite: scriverlo | **può restare** al Task 7, solo testo |
| Task 1, il riferimento di `uscita` e l'ordine in `whole()` | **correggere ora**, prima delle corse finali: senza, uno sfarfallio telaio, tuta, telaio passa. La classe di ogni fotogramma è già nel `.csv` |
| Task 1, i due commenti di `measure_lib.sh` | **superato**: fatto nel Task 2 |
| Task 1, caso di `--selftest` senza un rosso, `film()` che butta l'errore, `wait` senza limite | **può restare**: il controllo fallisce comunque, si perde solo il perché |
| Task 6, quattro frasi nei documenti | **può restare** al Task 8 |
| Task 2, passo 14 di `m3b` e design del pesante :1001 | **può restare** al Task 8. Anche la riga 93 della stessa checklist è ormai falsa |
| Task 2, commento di `m3b_shots.sh:18-20` | **può restare** al Task 7 |
| Task 2, nessun `EQUIPMENT` in un'uscita rifiutata | **può restare**: i due rifiuti tornano prima dell'invio (`FrameEntry.java:223-232`). Se si tocca la classe per il test qui sotto, sono poche righe in più |
| Task 2, Javadoc di `GameTestKit` | **superato**: `GameTestKit.java:112` |
| Task 5, tre frasi di `docs/compat.md` | **può restare** al Task 8 |
| Task 3, il conto dell'ingresso dopo una rinascita | **correggere ora**: bastano `accept`, `GameTests.respawn` e `sinceEntry` infinito, dentro `announcedPlayerStandsStraightInTheFrame`. Il conto lo userà la 4e-2 |
| Task 3, `entity-broadcast-range-percentage` sopra 100 | **può restare** al Task 8, in una voce sola di `docs/compat.md` con il nuoto e il caso di 1.21.1-fabric |

Sui ruling non ho obiezioni. P3 e P6 li ho riscontrati nel codice e nei jar.

## Verdetto

**Pronto per l'unione: sì**, dopo i Task 7 e 8. Ingresso, uscita e morte fanno ciò che il design chiede sulle quattro varianti e con le due corporature. L'unico rilievo nuovo è un limite raro da scrivere, e le due correzioni consigliate ora riguardano le prove, non il codice della mod.
