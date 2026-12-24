# Rapporto: le correzioni finali ai documenti della 4p-2

Commit `48e6719` "docs: le correzioni dell'ultima revisione della 4p-2", sul ramo `m4p2-ondata` del clone, sopra la BASE `09dc157`. Firmato, non pushato. Tocca solo i nove documenti dell'incarico: 63 righe aggiunte, 57 tolte.

- Voci dell'elenco applicate: 44 su 44.
- Voci con il giro di parole ritoccato: 6.
- Frasi fuori elenco corrette: 15.

Sigle: P = design del pesante, M3 = design della milestone 3, PIANO = piano della 4p-2, CHK = checklist della 4p-2, RIC = ricognizione della 4p-2. I numeri di riga sono quelli dopo il commit.

## 1. `controlla` e `applica`

- `controlla`: `ok 44 voci, ognuna una volta sola, in 9 file`, uscita 0.
- `applica`: `applicate 44 voci in 9 file`, uscita 0.
- Dopo i ritocchi ho confrontato di nuovo i documenti con l'elenco. I testi nuovi ci sono tutti alla lettera, tranne le voci 4, 12, 19 e 21, cambiate qui sotto. Le frasi delle voci 13 e 14, da togliere, non ci sono più.

## 2. Voci con il giro di parole ritoccato

I fatti non cambiano. Nelle voci 17 e 18 ho ritoccato la frase di prima che segue il testo nuovo, non il testo dell'elenco.

| Voce | Dove | Prima | Adesso | Perché |
|---|---|---|---|---|
| 4 | P:506 | "e la grafica entra quando arriva" | "e la grafica entra quando il sì arriva" | il soggetto di "arriva" sembrava la grafica |
| 12 | `docs/compat.md`:473 | "una perla dell'Ender" | "una perla di ender" | poche righe sopra lo stesso elenco dice "perla di ender", come il gioco in italiano |
| 17 | P:931 | "Se non entra in nessuna delle tre non si muove." | "Chi non entra in nessuna delle tre altezze non si muove." | con il testo nuovo in mezzo "nessuna delle tre" non aveva più il suo nome vicino |
| 18 | P:935 | "Non era voluto, ma non toglie vita" | "Lo spostamento non era voluto, ma non toglie vita" | dopo "Non capita con i blocchi accanto a un portale" il soggetto si era perso |
| 19 | P:974 | "ha poi trovato sbagliato quel conto" | "ha poi trovato sbagliato il conto di questo rilievo" | prima non si parlava di nessun conto |
| 21 | P:995 | "276.480" e "26.654" | "276 480" e "26 654" | il documento separa le migliaia con lo spazio |

## 3. Frasi fuori elenco corrette

### La telecamera, che ora entra con la 4p-3

1. **P:43** (§1.4)
   - Prima: "uno per la telecamera solo se il proprietario la chiede, progettato allora (§5.6)."
   - Adesso: "uno per la telecamera, che il proprietario ha chiesto più lontana il 18/12, si progetta con la 4p-3 (§5.6)."
2. **P:190** (§3.4)
   - Prima: "è fuori dai piani finché il proprietario non la chiede (§5.6)."
   - Adesso: "il proprietario l'ha chiesta più lontana il 18/12, ed entra con la 4p-3 (§5.6)."
3. **P:361** (§5)
   - Prima: "Lo spike 6 è fuori dai piani (§5.6)."
   - Adesso: "Lo spike 6 si fa con la 4p-3 (§5.6)."
4. **P:347** (§4.5)
   - Prima: "e la 4p-3 cambia solo i tre file e gli scatti di riferimento."
   - Adesso: "e per la grafica la 4p-3 cambia solo i tre file e gli scatti di riferimento."
5. **P:431** (tabella di §6, riga della 4p-3, colonna "Contenuto")
   - Aggiunto: "la telecamera in terza persona più lontana (§5.6);", prima di "gli scatti di riferimento della 4p-1 e della 4p-2 rifatti".
   - Perché: la tabella elenca ciò che entra in ogni parte (la riga della 4p-2 ha anche le cose arrivate a lavoro in corso), e senza la telecamera l'elenco non era più vero.
6. **`README.md`:11**
   - Prima: "La grafica del pesante arriva con la parte 4p-3, la telecamera più lontana in terza persona, chiesta dal proprietario, in una parte dopo."
   - Adesso: "La grafica del pesante arriva con la parte 4p-3, e con lei la telecamera più lontana in terza persona, chiesta dal proprietario."
7. **CHK:30**
   - Prima: "Arriva in una parte dopo."
   - Adesso: "Arriva anche lei con la parte 4p-3."
   - Perché: alla lettera era vera, ma accanto alla voce sopra ("la grafica vera arriva con la parte 4p-3") si leggeva come un'altra parte, ancora dopo. La voce 43 corregge la stessa frase nel design.

### Il sì alle anteprime e gli occhi rossi

Il sì alle anteprime dell'11/12 c'è dal 18/12, quindi queste due frasi si leggevano come una condizione già soddisfatta.

8. **P:23** (§1.2)
   - Prima: "dopo il sì del proprietario alle anteprime. Fino ad allora un segnaposto (§4.5)."
   - Adesso: "dopo il sì del proprietario alle anteprime, compresa quella nuova con gli occhi rossi (§6.3). Fino ad allora un segnaposto (§4.5)."
9. **P:41** (§1.4, che la voce 3 cita come fonte della regola)
   - Prima: "prima del sì esplicito del proprietario alle anteprime (il silenzio non vale come sì)."
   - Adesso: "prima del sì esplicito del proprietario alle anteprime, compresa quella nuova con gli occhi rossi (§6.3; il silenzio non vale come sì)."

### Che cosa è cambiato nel telaio di oggi

10. **`README.md`:11**, l'elenco che comincia con "Il telaio di oggi è quello di prima, salvo": mancavano le due differenze che la voce 11 aggiunge a §12.13.
    - Prima: "può ritrovarcisi sopra (`docs/compat.md`, "Limiti noti e rinvii")."
    - Adesso: "può ritrovarcisi sopra (`docs/compat.md`, "Limiti noti e rinvii"), e un telaio piazzato riletto dal disco ha subito i suoi pezzi e le sue luci; uscendo dal telaio di oggi, infine, la visuale si riallarga al più due tick prima."
11. **PIANO:27**, che cita §2.6, completato dalla voce 10
    - Prima: "con due sole eccezioni volute dal proprietario: la ricetta della stazione e le luci spente senza cella o a 0 RE."
    - Adesso: "con due eccezioni volute dal proprietario: la ricetta della stazione e le luci spente senza cella o a 0 RE; le altre differenze, nate con i Task 8b, 8c e 8e, sono in design §12.13."

### Chi riceve un oggetto giocatore nuovo tornando dall'End

12. **`docs/compat.md`:52**
    - Prima: "ritorno dall'End: un `ServerPlayer` nuovo ha i soli valori base"
    - Adesso: "ritorno dall'End, su 1.21.1 solo il primo: un `ServerPlayer` nuovo ha i soli valori base"
13. **M3:491** (§12.5)
    - Prima: "ritorno dall'End: un `ServerPlayer` nuovo non ha modificatori; §12.3"
    - Adesso: "ritorno dall'End, su 1.21.1 solo il primo: un `ServerPlayer` nuovo non ha modificatori; §12.3"
14. **M3:478** (§12.4)
    - Prima: "finché arriva il pacchetto nuovo (al primo tick del record, §12.3)."
    - Adesso: "finché arriva il pacchetto nuovo (con un oggetto giocatore nuovo, al primo tick del record, §12.3)."
    - Perché: con lo stesso oggetto non nasce un record nuovo. Controllato in `frame/SuitTick.java`: un cambio di dimensione da solo non manda nulla. Il pacchetto parte quando cambiano gli effetti, lo stato dell'energia o la condizione dei pezzi, e al più ogni 5 tick finché ci sono consumi o usura da mandare.

### Il numero dei test in mondo

15. **PIANO:707** (Task 10b, passo 2): "oggi 312 test" è diventato "oggi 316 test", e `312 test` è diventato `316 test` nel `grep` dello stesso passo.
    - Perché: la tabella del piano, corretta dalle voci 25-28, dice 316 per il Task 10b, come il README. Il `grep` corretto trova le 3 righe che il passo chiede, l'altro ne trova 0.

## 4. Notato e lasciato com'è

**Frasi vicine a quelle corrette, ma ancora vere**

- P:246 e P:730 (la telecamera "in una parte dopo la 4p-1"), P:508 ("la 9 apre lo spike 6"), PIANO:13 e PIANO:671.
- `docs/compat.md`:86 e M3:717: `respawn` crea un giocatore nuovo "come la rinascita o il ritorno dall'End". Un ritorno che lo crea c'è su tutte e due le versioni.
- CHK:43 e P:474, il caso con il tappeto di `arrivalInsideTheFloorIsLiftedOntoIt`: dicono che cosa fa il test.
- Le frasi generiche sul telaio di oggi com'era: P:24, P:47 (già fra le sezioni superate di P:746), P:430, P:845, PIANO:5, CHK:25.
- Nel PIANO e nella RIC, i conti dei test dei task di prima (296, 310, 312, 315): giusti per quel momento.

**Da sapere, non nato con queste correzioni**

- P:40 (§1.4) dice ancora "Nessuna differenza nel telaio di oggi", senza rimandare alle eccezioni di §2.6. P:746 non lo mette fra le sezioni superate.
- P:431 dice "i colori predefiniti per corporatura se il proprietario li vuole (domanda 3)": la risposta c'è dal 18/12, si parte dal Rottame.
- §6.3 non nomina la telecamera. La distanza e gli agganci li decide il design della 4p-3 (§5.6), quindi il posto è quello.
- PIANO:47 elenca i task che toccano `src/` ("non l'8b e l'8c") senza l'8e. PIANO:616 e 626 raccontano l'8e con la ragione di allora, il gradino accanto al portale.
- CHK:294, l'elenco delle annotazioni da riportare, non nomina quella che la voce 35 aggiunge al passo 22. Vale solo con una finestra più larga di 16:9, e `m4d-grafica.md` fa lo stesso.

**Fuori dai nove documenti**

Nessuna frase è diventata falsa, quindi non ho aggiunto un decimo documento.

- `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md`:54 e 322: la telecamera "arriva in una parte dopo". È vero, ma non dice che è la 4p-3.
- `docs/superpowers/plans/2026-11-15-m3c1-consumare.md`:32, 807, 1019 e 1030 mettono il ritorno dall'End fra gli oggetti nuovi, senza la distinzione di 1.21.1. È un piano chiuso.
- `docs/memoria/LEGGIMI.md`:36 elenca ancora la telecamera come "lo spike 6", mentre la riga 25 dice già che entra con la 4p-3. È di chi coordina.
- I due Javadoc di `PortalArrival.settle` e di `SuitTick` restano sbagliati in `src/`. La voce 21 lo scrive già in P:995, per chi riapre quei file.
- Il grafo è indietro: è cambiato il titolo di §5.6. Non l'ho rifatto.

## 5. Comandi prima del commit

| Comando | Esito |
|---|---|
| `git diff --check` | nessuna uscita, 0 |
| `git diff --stat` | 9 file, solo quelli dell'incarico, +63 −57 |
| file toccati in `src/`, `tools/`, `docs/memoria/`, `graphify-out/`, `.superpowers/` | nessuno |
| colonne delle tabelle toccate | uguali su ogni riga: PIANO 36-39 (19), P 427-431 (4), P 551-570 (2), `m3b-entrare-e-uscire.md` 79-89 (5) |
| nomi e dati personali nelle parole aggiunte | nessuno (la riga 138 del design generale ha già il nome del proprietario nella parte non toccata) |
| `grep -c '296 test\|nove ricette\|senza ricetta' README.md` | 0, come chiede il piano |
| `grep -c 'm4p2_shots\|316 test\|m4p2-pesante-banco-e-stazione' README.md` | 3, come chiede il piano |

Dopo il commit: la firma c'è (`gpgsig`), il genitore è la BASE, `git status` è pulito, `git show --check` esce con 0.

Non ho avviato build, client o server: nessuna di queste frasi è stata riprovata nel gioco. I fatti nuovi vengono dall'elenco e dall'incarico.
