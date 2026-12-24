### Conformita' alla specifica

- ❌ Una riga da correggere: `docs/compat.md:86` dice ancora "le nove ricette per chiave e per forma, i loro avanzamenti di sblocco" (vedi Important). Il resto e' conforme.
  - Ricette: `tools/gen_data.py` ha `BKB`/`BRB`/`BKB` e `CCC`/`IAI`/`IRI`, `C` resta il lingotto, `K` il blocco, `A` solo `minecraft:anvil`, `T` tolto. I JSON dei due alberi (due nuovi per albero, `station.json` cambiato) corrispondono alla tabella del design §12.9. Lo sblocco del pesante e' al lingotto di rame.
  - Scheda: `ModCreativeTabs.java`, `HEAVY_EXOFRAME` subito dopo `EXOFRAME`.
  - Suggerimento: `ExoframeItem.java`, due righe grigie dopo le bandierine e prima dei comandi, da uno `switch` esaustivo senza `default` (`ownTooltipKeys`); chiavi in `TEXT_KEYS`; testi identici al design §12.10, solo in `en_us.json`.
  - Icona: griglia `HEAVY_EXOFRAME` in `tools/gen_placeholders.py` con i soli simboli gia' in uso, modello aggiornato.
  - Test, `craftingGrid`, `check_jars.sh` (f3), `tools/README.md`: presenti. Ogni file elencato dal task ha il suo blocco nel diff; nessun file in piu', nulla sotto `graphify-out/`, nessun mixin, pacchetto o evento nuovo.
- ⚠️ Non verificabile dal diff: `git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` vuoto. Il diff del task non li tocca; il rapporto dichiara vuoto il confronto con `main`.

### Punti di forza

- `DataGameTests.nearMissesCraftNothing`: ogni caso verifica prima la premessa (la griglia giusta da' un oggetto; il posto cambiato teneva l'ingrediente atteso), poi il rifiuto. Il caso "un solo lingotto" distingue una ricetta che accetta il lingotto in un posto soltanto.
- Il rosso e' documentato con i messaggi (`task-2-prove/rosso.txt`, sei prove) e `difetti.txt` mostra undici difetti messi apposta, ciascuno visto dalla prova giusta. Il diff non ne porta traccia.
- `assertTooltip` ora chiama il `tooltip` dell'oggetto della pila e riceve le righe attese: le tre chiamate di prima controllano le stesse righe, e la prova del pesante copre ordine, colore e assenza del proprietario.
- Evidenze coerenti con il rapporto: 484 JUnit e 298 test in mondo per variante (`junit.txt`, `test-in-mondo.txt`), `controlli.txt` tutto OK, senza avvisi.
- Icona guardata (`icona-confronto.png`): sagoma larga, nettamente diversa da `exoframe.png`; `scheda-e-suggerimenti.png` mostra ordine e righe sulle quattro varianti.

### Problemi

#### Critical
Nessuno.

#### Important
- `docs/compat.md:86`: nella voce di `GameTests` resta "le nove ricette per chiave e per forma". Con questo task sono dieci. Il vincolo "i documenti restano veri nello stesso task" e il task stesso ("`docs/compat.md` (dieci ricette)") chiedono la correzione; e' stata fatta solo l'altra occorrenza (riga 339). Correzione: "nove" -> "dieci" in quella frase.

#### Minor
Nessuno.

### Controlli fatti fuori dal diff

- Rischio: conteggi o affermazioni vecchi altrove (nove ricette, 42 file, diciotto file, pesante senza ricetta o con l'icona di oggi). `grep` su `tools`, `src`, `docs/compat.md`: resta solo `docs/compat.md:86`.
- Rischio: altri chiamanti di `craftingGrid` che usano la lettera `T` tolta. Chiamanti: `DataGameTests` e `SurvivalGameTests.java:454`; nessuna riga di forma con `T` trovata, e i 298 test passano.
- Rischio: valori diversi dal design. Letti §12.9 e §12.10: coincidono.
- Nessun test rilanciato: il codice letto non lascia dubbi che le esecuzioni riportate non coprano.

### Valutazione

**Qualita' del task:** Needs fixes

**Motivo:** codice, dati e prove sono corretti e conformi; manca solo la correzione di un conteggio in `docs/compat.md:86`, una parola.
