### Spec Compliance

- ✅ Conforme. Gli 11 file del commit (solo documenti, nessuno sotto `src/` o `graphify-out/`) coprono le sette richieste della prima metà del secondo tempo; non ho trovato richieste mancanti né aggiunte fuori posto. Le tre aggiunte dichiarate (`m4a`/`m4a1`/`m4c` sulle righe note, README sullo smontaggio da dentro, riga 4p-2 in §6) servono a non lasciare frasi false.
- Controllato contro il codice a HEAD:
  - Smontaggio da dentro: `FrameInteractions.unmount` toglie il primo pezzo rimasto solo se `eyesInside` e se fascia e cella non danno nulla; `onInteract` controlla il permesso prima, quindi il telaio bloccato di un altro resta fuori. README r11, §13 r974, §6 e la parentesi di M3 §5.4 (r188) tornano.
  - Tre altezze e posa: `PortalArrival.settle` prova `floor(y)+1` e le due dopo, poi `resetPosition()` e `setPose(SWIMMING)`, ed esclude lo spettatore. Torna (§13 r971-972).
  - Chi non si sposta: `SuitTick.tick` chiama `settle` solo se `!pos.equals(r.lastPos)`. Torna (§13 r973).
  - I quattro rilievi di §13 r970-974 combaciano con `onda/rilievi-8c.md`: tutti minor, due nati con la correzione del portale (viaggio-2 e viaggio-3), due preesistenti.
- Controllato nei passi nominati:
  - `m3b`: passi 20, 37, 38 e sezione 3. Nessuna sequenza smonta da terra il telaio di oggi (`@click destro maiuscole` sta solo in `m4p2_shots.sh`, sul pesante).
  - `m3c`: passi 76, 77, 88, 102; la riga "entrare in un telaio senza cella" (r149) e la riga "dentro una tuta senza cella" (r166) esistono con quel testo.
  - `m4p1`: l'elenco dei passi in testa combacia con i punti 2, 3, 10, 13 e 15 della nota.
  - Conteggi delle righe note: 4 e 5 (`m4a`, `m4a1`, `m4c`), 4+2 (`m4b1`), 3+2 (`m4d`). Tornano.
  - `frameUnderYourFeetComesApartFromInside` esiste (§13, "li tengono i test in mondo") e `docs/compat.md` r466 ha il limite del telaio bloccato.
- "Missing sound for event": `due_suoni.txt` e `due_suoni_bytecode.txt` sostengono ciò che scrive `tools/client/README.md` (stesse due righe, prima dell'apertura dell'audio, voci assenti nei due `sounds.json`). Che compaiano "anche su un PC" è una deduzione dal bytecode, come dice il rapporto.
- ⚠️ Non verificabile dal diff, per chi coordina:
  - Le strade di 1.20.1 per cui si cambia dimensione a metà tick (ricompensa di un progresso, altra mod) vengono da una lettura del bytecode che non ho rifatto.
  - L'elenco "per l'ultima metà" del rapporto non nomina per nome ciò che l'avviso segnala sulla checklist nuova: `m4p2-pesante-banco-e-stazione.md` r42 dice ancora 315 test (il conto del compito è 316) e, cercando "riquadro", "da dentro" e "pozzo", non ho visto lo smontaggio da dentro il riquadro (passo 27, r268; letta solo la sua apertura). Va messo nell'ultima metà.

### Strengths

- Le note dicono che cosa è cambiato e dove, con passi verificabili; i motivi sbagliati di "Già verificato" sono corretti in una nota, senza riscrivere il paragrafo datato.
- La riga generica "`Missing sound for event`: niente audio" del README degli strumenti è sostituita dalle due righe esatte, così un altro suono mancante non passa più per innocuo.
- §13 distingue i rilievi nati con la correzione da quelli preesistenti e dichiara il caso non coperto.
- Il rapporto segnala da sé l'errore nel messaggio di commit e il buco in M3 §5.4 (poi chiuso in 0710fed).

### Issues

#### Critical (Must Fix)
Nessuno.

#### Important (Should Fix)
Nessuno.

#### Minor (Nice to Have)

- `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md` r973: "e nemmeno uno spettatore" è appeso alla riga che comincia con "su 1.20.1". La guardia sullo spettatore vale su tutte e quattro le varianti e non è il terzo rilievo (è un'aggiunta fatta con le correzioni), quindi si può leggere come un caso del solo 1.20.1. Basta staccarla: "Con l'occasione, nemmeno uno spettatore si sposta più, su tutte le varianti".
- Messaggio di fba2373: dice che anche la risposta "dentro una tuta senza cella" vale "solo da fuori", mentre ora quella risposta si può vedere (la nota in `m3c-giocarci.md` r91 lo dice giusto). Il rapporto lo segnala già; il commit è sul ramo, si lascia com'è.

### Assessment

**Task quality:** Approved

**Reasoning:** Le affermazioni sul gioco combaciano con il codice a HEAD e con i quattro rilievi, e i passi nominati dicono ciò che le note attribuiscono loro. Restano due rifiniture di testo, nessuna blocca.
